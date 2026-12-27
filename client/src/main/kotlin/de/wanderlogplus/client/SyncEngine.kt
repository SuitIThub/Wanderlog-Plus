package de.wanderlogplus.client

import de.wanderlogplus.shared.sync.EntityStore
import de.wanderlogplus.shared.sync.EntityType
import de.wanderlogplus.shared.sync.FieldChange
import de.wanderlogplus.shared.sync.Hlc
import de.wanderlogplus.shared.sync.HlcClock
import de.wanderlogplus.shared.sync.applyChanges
import de.wanderlogplus.shared.sync.encode
import de.wanderlogplus.shared.sync.parse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

sealed interface SyncResult {
    data class Ok(val pushed: Int, val pulled: Int, val rejected: Int = 0) : SyncResult
    data class Failed(val kind: ApiErrorKind, val message: String) : SyncResult
}

class SyncEngine(
    private val api: SyncApi,
    private val store: EntityStore,
    private val outbox: Outbox,
    private val state: SyncStateStore,
    private val clock: HlcClock,
    private val tx: Transactor = NoTransaction,
    private val now: () -> Long = System::currentTimeMillis,
    private val zone: ZoneId = ZoneId.systemDefault(),
) {
    private val mutex = Mutex()

    private class Counts(var pushed: Int = 0, var pulled: Int = 0, var rejected: Int = 0)

    /** Server clock from the latest health call, for the drift message. */
    private var serverTime: Long? = null

    suspend fun sync(): SyncResult = mutex.withLock {
        try {
            if (state.pendingReset) {
                resetCursorAndOutbox()
                state.pendingReset = false
            }
            val health = api.health()
            serverTime = health.serverTime
            val known = state.epoch
            if (known == null) state.epoch = health.epoch
            else if (known != health.epoch) {
                resetCursorAndOutbox()
                state.epoch = health.epoch
            }
            // An older app version skipped records of types it did not know, and its cursor went past them: read
            // everything once more after an update that knows more types (records already there change nothing).
            if (state.pulledTypes != KNOWN_TYPES) {
                state.since = 0
                state.pulledTypes = KNOWN_TYPES
            }
            val counts = Counts()
            try {
                pushAll(counts)
                pullAll(counts)
            } catch (e: ApiException) {
                if (e.kind != ApiErrorKind.CURSOR_AHEAD) throw e
                resetCursorAndOutbox()
                pushAll(counts)
                pullAll(counts)
            }
            state.lastSyncAt = now()
            state.lastError = if (counts.rejected > 0) "${counts.rejected} Änderung(en) vom Server abgelehnt" else null
            SyncResult.Ok(counts.pushed, counts.pulled, counts.rejected)
        } catch (e: ApiException) {
            failed(e.kind, if (e.kind == ApiErrorKind.CLOCK_DRIFT) driftMessage() else messageFor(e.kind))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Message omitted on purpose: it could carry field values.
            failed(ApiErrorKind.SERVER, "Unerwarteter Fehler beim Synchronisieren")
        }
    }

    private fun failed(kind: ApiErrorKind, message: String): SyncResult.Failed {
        state.lastError = message
        return SyncResult.Failed(kind, message)
    }

    /**
     * Same as an epoch change, but keeps the stored epoch: the whole local field state is re-pushed. Only flags the
     * reset; the next [sync] performs it under the mutex, so it cannot interleave with a running sync.
     */
    fun resetLocalCursor() {
        state.pendingReset = true
    }

    private fun resetCursorAndOutbox() = tx.run {
        state.since = 0
        // The store already holds every pending local change, so the full state supersedes the queue.
        while (true) {
            val pending = outbox.peek(RESET_DRAIN)
            if (pending.isEmpty()) break
            outbox.remove(pending.map { it.seq })
        }
        outbox.add(localFieldState())
    }

    /**
     * Device fields as stored. Importer-written fields are skipped (reserved on push; the importer regenerates them).
     * Server-written fields (conflict winners, `_conflict.*`, revives) are re-labelled to this device's node id,
     * keeping wallMillis and counter, so they survive on a fresh server.
     */
    private fun localFieldState(): List<FieldChange> = store.all().flatMap { r ->
        r.fields.mapNotNull { (field, fv) ->
            if (field == "_source" || field == "_sourceId" || field.startsWith("_base.")) return@mapNotNull null
            val node = Hlc.parse(fv.hlc).nodeId
            when (node) {
                "importer" -> null
                "server" -> {
                    val h = Hlc.parse(fv.hlc)
                    FieldChange(r.type, r.id, field, fv.value, Hlc(h.wallMillis, h.counter, clock.nodeId).encode())
                }
                else -> FieldChange(r.type, r.id, field, fv.value, fv.hlc)
            }
        }
    }

    private suspend fun pushAll(counts: Counts) {
        while (true) {
            val block = outbox.peek(BLOCK).toMutableList()
            if (block.isEmpty()) return
            while (block.isNotEmpty()) {
                try {
                    val response = api.push(block.map { it.change })
                    response.maxHlc?.let { clock.receive(Hlc.parse(it)) }
                    outbox.remove(block.map { it.seq })
                    counts.pushed += block.size
                    break
                } catch (e: ApiException) {
                    val n = rejectedIndex(e)
                    if (n == null || n < 1 || n > block.size) throw e
                    outbox.remove(listOf(block.removeAt(n - 1).seq))
                    counts.rejected++
                }
            }
        }
    }

    private fun rejectedIndex(e: ApiException): Int? {
        if (e.kind != ApiErrorKind.BAD_REQUEST || e.code !in REJECT_CODES) return null
        return CHANGE_NO.find(e.message ?: return null)?.groupValues?.get(1)?.toIntOrNull()
    }

    private suspend fun pullAll(counts: Counts) {
        do {
            val page = api.pull(state.since, BLOCK)
            tx.run {
                for (record in page.records) {
                    val changes = record.fields.map { (field, fv) -> FieldChange(record.type, record.id, field, fv.value, fv.hlc) }
                    store.applyChanges(changes)
                    changes.forEach { clock.receive(Hlc.parse(it.hlc)) }
                }
                state.since = page.nextSeq
            }
            counts.pulled += page.records.size
        } while (page.hasMore)
    }

    private fun driftMessage(): String {
        val fmt = DateTimeFormatter.ofPattern("dd.MM. HH:mm")
        fun at(ms: Long) = fmt.format(Instant.ofEpochMilli(ms).atZone(zone))
        val server = serverTime ?: return messageFor(ApiErrorKind.CLOCK_DRIFT)
        return "Uhrzeit des Geräts weicht stark ab (Server: ${at(server)}, Gerät: ${at(now())})"
    }

    private fun messageFor(kind: ApiErrorKind) = when (kind) {
        ApiErrorKind.NETWORK -> "Server nicht erreichbar"
        ApiErrorKind.UNAUTHORIZED -> "Token ungültig"
        ApiErrorKind.PROTOCOL -> "App-Version passt nicht zum Server"
        ApiErrorKind.CLOCK_DRIFT -> "Uhrzeit des Geräts weicht stark ab"
        ApiErrorKind.CURSOR_AHEAD -> "Sync-Zustand passt nicht zum Server"
        ApiErrorKind.BAD_REQUEST -> "Server hat Änderungen abgelehnt"
        ApiErrorKind.SERVER -> "Serverfehler"
        ApiErrorKind.NOT_CONFIGURED -> "Import nicht konfiguriert"
    }

    private companion object {
        val KNOWN_TYPES = EntityType.entries.map { it.name }.sorted().joinToString(",")
        const val BLOCK = 500
        const val RESET_DRAIN = 1000
        val REJECT_CODES = setOf("invalid_change", "invalid_hlc", "reserved_field", "reserved_node")
        val CHANGE_NO = Regex("""change #(\d+)""")
    }
}

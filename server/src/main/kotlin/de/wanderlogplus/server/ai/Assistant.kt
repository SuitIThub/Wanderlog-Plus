package de.wanderlogplus.server.ai

import de.wanderlogplus.shared.model.Criteria
import de.wanderlogplus.shared.model.CriterionScore
import de.wanderlogplus.shared.model.EntityCodec
import de.wanderlogplus.shared.model.Place
import de.wanderlogplus.shared.model.PlaceDossier
import de.wanderlogplus.shared.model.PlaceStatus
import de.wanderlogplus.shared.model.PlacePoi
import de.wanderlogplus.shared.model.PlacePoints
import de.wanderlogplus.shared.model.PoiKinds
import de.wanderlogplus.shared.model.Region
import de.wanderlogplus.shared.model.SavedPlace
import de.wanderlogplus.shared.sync.AssessConfig
import de.wanderlogplus.shared.sync.Assessment
import de.wanderlogplus.shared.sync.DossierResult
import de.wanderlogplus.shared.sync.EntityRecord
import de.wanderlogplus.shared.sync.EntityStore
import de.wanderlogplus.shared.sync.EntityType
import de.wanderlogplus.shared.sync.JobItem
import de.wanderlogplus.shared.sync.ReelCandidate
import de.wanderlogplus.shared.sync.Worth
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.roundToInt

/** A place the model found in a reel, before geocoding and research. */
data class FoundPlace(
    val name: String, val localName: String?, val city: String?, val country: String?, val kind: String, val evidence: String,
    /** District or neighbourhood (Umeda, Hamamatsucho); helps to find the right branch. */
    val area: String? = null,
    /** What the reel is about; false for places only named for orientation (stations, landmarks in the background). */
    val main: Boolean = true,
    /** What the post says about this place (dish, closing day, best time), short German sentences without the post's story. */
    val facts: List<String> = emptyList(),
    /** Spots belonging to this place that the post shows or names, not located yet. */
    val spots: List<FoundSpot> = emptyList(),
)

/** A spot of a place found in a reel (entrance, viewpoint, hidden corner, stall); [kind] is a [PoiKinds] key. */
data class FoundSpot(val name: String, val localName: String? = null, val kind: String = PoiKinds.OTHER, val note: String = "")

/** Facts kept per place found in a reel, and characters per fact. */
const val MAX_PLACE_FACTS = 4
const val MAX_PLACE_FACT_CHARS = 200

/** A general travel tip the model found in a reel or post (not tied to one place), before checking. */
data class FoundTip(val claim: String, val topic: String, val evidence: String)

/** What a reel or post is about: a sentence, the places it shows and the general tips it gives. */
data class Analysis(val summary: String?, val places: List<FoundPlace>, val tips: List<FoundTip>)

/** Tips taken from one post at most. */
const val MAX_TIPS = 12

/** How far from the trip a reel's place may be to count as "on the route", in km (as for regions). */
const val ON_ROUTE_KM = 50.0

/** How many places are researched at the same time unless configured (WLP_RESEARCH_PARALLELISM). */
const val DEFAULT_RESEARCH_PARALLELISM = 10

internal val WORTH_SCALE = """Gesamtfazit "worth": MUST = muss man gesehen haben, WORTH = lohnt sich, OPTIONAL = wenn Zeit ist, SKIP = eher auslassen."""

/** The criteria part of a prompt: what to score (1–5, higher = better for the travellers) and the user's own wishes. */
internal fun criteriaPrompt(config: AssessConfig): String = buildString {
    val chosen = config.criteria.mapNotNull { Criteria.byKey(it) }.ifEmpty { Criteria.DEFAULT.mapNotNull { Criteria.byKey(it) } }
    append("Bewerte jedes dieser Kriterien mit 1–5 Punkten (5 = am besten für die Reisenden) und einer kurzen Notiz:\n")
    chosen.forEach { append("- ").append(it.key).append(" (").append(it.label).append("): ").append(it.question).append('\n') }
    append("Leite daraus ein Gesamtfazit ab (verdict: 1–2 Sätze) und die Stufe worth. ").append(WORTH_SCALE).append('\n')
    append("Jede Region der Reise wird ohnehin besucht: werte nie die Anreise in die Region ab, nur einen Abstecher innerhalb der Region.\n")
    config.extraPrompt.trim().takeIf { it.isNotEmpty() }?.let { append("Wünsche der Reisenden: ").append(it.take(1000)).append('\n') }
}

/** Criteria scores from a model answer, limited to the chosen keys, labels filled in, scores clamped to 1–5. */
internal fun parseCriteria(arr: JsonArray?, config: AssessConfig): List<CriterionScore> {
    val allowed = config.criteria.ifEmpty { Criteria.DEFAULT }.toSet()
    return arr.orEmpty().mapNotNull { e ->
        val o = e as? JsonObject ?: return@mapNotNull null
        val key = o.str("key")?.lowercase()?.takeIf { it in allowed } ?: return@mapNotNull null
        val score = (o["score"] as? JsonPrimitive)?.let { it.intOrNull ?: it.content.toDoubleOrNull()?.roundToInt() }?.coerceIn(1, 5) ?: return@mapNotNull null
        CriterionScore(key, Criteria.byKey(key)?.label ?: key, score, o.str("note").orEmpty())
    }.distinctBy { it.key }
}

internal fun parseWorth(s: String?): Worth? = s?.let { w -> Worth.entries.firstOrNull { it.name == w.uppercase() } }

/**
 * The assistant's work: find places in a reel (frames, sound, caption), locate them, check whether they fit the
 * trip, research them on the web (insider tips, hidden spots, good-to-know, criteria scores and verdict, in German);
 * research saved places the same way; and judge saved places cheaply by criteria without web search.
 * Prompts never contain booking data, only place names, regions, categories and reel content.
 */
class Assistant(
    private val model: ChatModel,
    private val geocoder: Geocoder,
    /** Web research per place: Parallel when configured, else the chat model's web search. */
    private val researcher: PlaceResearcher = OpenRouterResearcher(model),
    /** Model for judging places (text only); the media [model] by default. */
    private val textModel: ChatModel = model,
    /** Finds a reel's places (Google Places, then Photon); the [geocoder] by default. Spots near a place use the [geocoder]. */
    private val placeFinder: Geocoder = geocoder,
    /** Places researched at the same time. */
    val parallelism: Int = DEFAULT_RESEARCH_PARALLELISM,
) {

    /** Places named or shown in the reel or post and the general travel tips it gives; both may be empty. */
    fun analyze(caption: String?, media: Media, context: TripContext): Analysis {
        val system = """
            Du analysierst einen Instagram-Reel oder -Post (Video, Bild oder Bildergalerie) für eine Japanreise.
            Text auf den Bildern und Folien ist oft der eigentliche Inhalt: lies ihn genau.
            1. Finde die konkreten Orte, die gezeigt, gesagt oder in der Beschreibung erwähnt werden:
            Sehenswürdigkeiten, Restaurants, Cafés, Läden, Bars, Aussichtspunkte, Onsen. Keine ganzen Länder oder Präfekturen.
            Nutze Schilder und Texte in den Bildern, das Gesprochene und die Beschreibung (oft steht der Ort nach 📍).
            Unterscheide: role "main" = ein Ort, um den es im Beitrag geht (meist einer, bei Listen mehrere);
            role "reference" = nur zur Orientierung genannt oder im Hintergrund zu sehen (Bahnhof „2 min from …“, Stadtviertel,
            ein Wahrzeichen in der Kulisse). Stadtviertel nur als area angeben, nicht als eigenen Ort.
            2. Finde allgemeine Reisetipps (Guides, „Tipps und Tricks“): Etikette, Verkehr, Geld und Bezahlen, Apps, Buchen,
            Sparen, Hacks. Jeder Tipp als eigenständige, überprüfbare Aussage auf Deutsch, so wie der Beitrag sie behauptet.
            Aussagen zu einem oder zwei konkreten Orten (Ruhetag, bestes Gericht, Wartezeit, bester Zeitpunkt, Trick vor Ort)
            gehören in facts dieser Orte, nicht in tips.
            3. facts eines Orts: bis zu 4 Aussagen, die der Beitrag über genau diesen Ort macht, je ein kurzer Satz auf Deutsch,
            nur die Aussage selbst, nichts über den Beitrag, die Person oder die Geschichte drumherum.
            4. spots eines Orts: bis zu $MAX_POIS konkrete Stellen, die zu genau diesem Ort gehören und im Beitrag gezeigt oder genannt
            werden: ein bestimmter Eingang, Aussichtspunkt, eine versteckte Ecke, ein Stand oder Lokal auf dem Gelände, die Haltestelle.
            Solche Stellen nicht als eigenen Ort in locations angeben, sondern beim übergeordneten Ort; nenne ihn dann mit
            role "main", auch wenn der Beitrag nur die Stelle zeigt. Eigenständige Ziele bleiben eigene Orte.
            Nur Stellen aus dem Beitrag, nichts aus eigenem Wissen ergänzen; ohne solche Stellen "spots": [].
            Antworte nur mit JSON: {"summary": "1 Satz auf Deutsch, worum es im Beitrag geht",
            "locations": [{"name": "üblicher Name in lateinischer Schrift", "localName": "japanischer Name oder null",
            "area": "Stadtteil/Viertel oder null", "city": "Stadt", "country": "Land", "kind": "sight|food|shopping|nightlife|other",
            "role": "main|reference", "evidence": "kurz, woran du den Ort erkennst", "facts": ["…"],
            "spots": [{"name": "konkreter Name", "localName": "japanischer Name oder null", "kind": "entrance|viewpoint|hidden|station|food|parking|other",
            "note": "kurz auf Deutsch, was es dort gibt oder wie man hinkommt"}]}],
            "tips": [{"claim": "die Aussage", "topic": "Thema in 1–3 Wörtern", "evidence": "woher (Folie 3, gesprochen, Beschreibung)"}]}
            Die Orte mit role "main" zuerst.
            Wenn kein konkreter Ort erkennbar ist: "locations": []. Ohne allgemeine Tipps: "tips": [].
        """.trimIndent()
        val parts = buildList {
            add(AiPart.Text("Orte der Reise (zur Orientierung): " + context.regionNames.joinToString(", ").ifBlank { "unbekannt" }))
            add(AiPart.Text("Beschreibung des Beitrags:\n" + (caption?.take(4000) ?: "(keine)")))
            media.frames.forEach { add(AiPart.Image(it)) }
            media.audio?.let { add(AiPart.Audio(it)) }
        }
        val o = OpenRouterModel.jsonObjectIn(model.complete(system, parts, webSearch = false))
        val found = (o["locations"] as? JsonArray).orEmpty().mapNotNull { e ->
            val l = e as? JsonObject ?: return@mapNotNull null
            val name = l.str("name") ?: return@mapNotNull null
            FoundPlace(
                name, l.str("localName"), l.str("city"), l.str("country"), l.str("kind") ?: "other", l.str("evidence").orEmpty(),
                area = l.str("area"), main = l.str("role")?.lowercase() != "reference",
                facts = (l["facts"] as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content?.trim()?.takeIf { f -> f.isNotEmpty() } }
                    .take(MAX_PLACE_FACTS).map { it.take(MAX_PLACE_FACT_CHARS) },
                spots = parseSpots(l["spots"] as? JsonArray),
            )
        }.distinctBy { (it.name + "|" + it.city).lowercase() }.take(MAX_PLACES)
        val tips = (o["tips"] as? JsonArray).orEmpty().mapNotNull { e ->
            val t = e as? JsonObject ?: return@mapNotNull null
            FoundTip(t.str("claim")?.trim() ?: return@mapNotNull null, t.str("topic").orEmpty().trim(), t.str("evidence").orEmpty().trim())
        }.distinctBy { it.claim.lowercase() }.take(MAX_TIPS)
        return Analysis(o.str("summary"), found, tips)
    }

    /** Coordinates, distance to the trip and the full research for one place found in a reel. */
    fun research(p: FoundPlace, context: TripContext, config: AssessConfig = AssessConfig(), say: (String) -> Unit = {}, deep: Boolean = p.main): ReelCandidate {
        say("Lage wird gesucht (Photon) …")
        val (hit, issue) = locate(p, say)
        val near = hit?.let { context.nearest(it.lat, it.lng) }
        if (hit != null) {
            say("Lage: " + (hit.address ?: "gefunden") + near?.let { (a, km) -> " · " + String.format(java.util.Locale.GERMAN, "%.1f", km) + " km bis " + a.name }.orEmpty())
        }
        val points = locateSpots(p.spots, hit, p.name, p.city, placeFinder)
        if (points.isNotEmpty()) say("Punkte aus dem Beitrag: ${points.count(PlacePoints::hasPosition)} von ${points.size} mit Lage")
        context.alreadySaved(p.name, hit?.lat, hit?.lng, hit?.googlePlaceId)?.let { s ->
            say("Bereits gespeichert als „${s.name}“, Recherche übersprungen")
            return ReelCandidate(
                name = p.name, city = p.city, lat = hit?.lat, lng = hit?.lng, address = hit?.address, category = categoryOf(p.kind),
                distanceKm = 0.0, nearestAnchor = s.name, onRoute = true, evidence = p.evidence, positionIssue = issue,
                main = p.main, googlePlaceId = hit?.googlePlaceId, savedPlaceId = s.savedPlaceId, reelFacts = p.facts,
                reelPoints = points,
            )
        }
        val r = if (!deep) { say("Nur zur Orientierung genannt, ohne Recherche"); null } else try {
            val trip = near?.let { (a, km) -> "aus einem Reel; " + String.format(java.util.Locale.GERMAN, "%.1f", km) + " km bis " + a.name }.orEmpty()
            val evidence = listOfNotNull(
                p.area?.let { "Stadtteil: $it" }, p.evidence.ifBlank { null },
                p.facts.takeIf { it.isNotEmpty() }?.joinToString("; ", "Laut Beitrag: "),
                points.takeIf { it.isNotEmpty() }?.joinToString("; ", "Stellen im Beitrag: ", transform = PlacePoints::text),
            ).joinToString("; ")
            researcher.research(ResearchQuery(p.name, p.localName, p.city, p.country, p.kind, evidence, trip, hit?.googlePlaceId), config, say)
        } catch (e: AiFailed) {
            say("Recherche fehlgeschlagen (${e.code})")
            null // a place without research is still worth showing
        }
        val d = r?.dossier?.let { it.copy(pois = locatePois(it.pois, hit?.lat, hit?.lng, p.name, p.city, geocoder, placeFinder)) }
        if (r != null) say(poiLine(r.dossier.pois.size, d?.pois?.size ?: 0))
        return ReelCandidate(
            name = p.name,
            city = p.city,
            lat = hit?.lat,
            lng = hit?.lng,
            address = hit?.address,
            category = r?.category?.uppercase()?.takeIf { it in CATEGORIES } ?: categoryOf(p.kind),
            description = r?.description.orEmpty(),
            tips = d?.tips.orEmpty(),
            hints = d?.hints.orEmpty(),
            worth = parseWorth(r?.worth),
            worthReason = d?.verdict.orEmpty(),
            distanceKm = near?.second?.let { (it * 10).roundToInt() / 10.0 },
            nearestAnchor = near?.first?.name,
            onRoute = near != null && near.second <= ON_ROUTE_KM,
            evidence = p.evidence,
            sources = d?.sources.orEmpty(),
            dossier = d,
            positionIssue = issue,
            main = p.main,
            googlePlaceId = hit?.googlePlaceId,
            reelFacts = p.facts,
            reelPoints = points,
        )
    }

    /**
     * Coordinates of a reel place: the full name with city, the local name, the bare name; then ever shorter names
     * ("Sunshine 60 Observatory TENBOU PARK" -> "Sunshine 60") with the city. With a known city every hit must lie
     * within [CITY_MAX_KM] of it ([SHORT_NAME_MAX_KM] for shortened names), so a namesake elsewhere ("Mizuno" in
     * Yokohama for an Osaka okonomiyaki place) is never taken; without one, a place in Japan must be in Japan.
     * Returns the hit or why there is none ("not_found", "unavailable").
     */
    internal fun locate(p: FoundPlace, say: (String) -> Unit = {}): Pair<GeoHit?, String?> = try {
        val city = p.city?.takeIf { it.isNotBlank() }?.let { placeFinder.find(it) }
        val inJapan = p.country.isNullOrBlank() || p.country.lowercase().let { "jap" in it || it == "jp" || "日本" in it }
        fun fits(h: GeoHit, maxKm: Double): Boolean = when {
            city != null -> distanceKm(city.lat, city.lng, h.lat, h.lng) <= maxKm
            inJapan -> h.country == null || h.country.equals("JP", ignoreCase = true) || "japan" in h.country.lowercase() || "日本" in h.country
            else -> true
        }
        val full = listOfNotNull(
            listOfNotNull(p.name, p.area, p.city).joinToString(" "), listOfNotNull(p.name, p.city).joinToString(" "), p.localName, p.name,
        ).distinct()
        full.firstNotNullOfOrNull { q ->
            placeFinder.find(q)?.let { h -> if (fits(h, CITY_MAX_KM)) h else { say("„$q“ liegt zu weit weg (Namensvetter?), verworfen"); null } }
        }?.let { return it to null }
        val words = p.name.trim().split(Regex("\\s+"))
        val shortHit = city?.takeIf { words.size > 2 }?.let {
            (words.size - 1 downTo 2).asSequence()
                .map { k -> words.take(k).joinToString(" ") }
                .filter { it.length >= 4 }
                .firstNotNullOfOrNull { short ->
                    placeFinder.find("$short ${p.city}")
                        ?.takeIf { h -> fits(h, SHORT_NAME_MAX_KM) }
                        ?.also { say("Lage über den kürzeren Namen „$short“ gefunden") }
                }
        }
        if (shortHit != null) shortHit to null else { say("Lage nicht gefunden"); null to "not_found" }
    } catch (e: GeocoderUnavailable) {
        say("Ortsdienst (Photon) antwortet nicht, Lage fehlt")
        null to "unavailable"
    }

    /** Researches several reel places at once (at most [parallelism] at a time), keeping their order. */
    fun researchAll(
        found: List<FoundPlace>,
        context: TripContext,
        config: AssessConfig,
        progress: JobProgress = JobProgress.NONE,
        onDone: (Int) -> Unit = {},
    ): List<ReelCandidate> {
        // The places the reel is about first; references after them.
        val keyed = found.sortedBy { !it.main }.mapIndexed { i, p -> "place-$i" to p }
        progress.items(keyed.map { (k, p) -> JobItem(k, listOfNotNull(p.name, p.city).joinToString(", ")) })
        return inParallel(keyed, onDone) { (key, p) ->
            progress.item(key, state = "RUNNING")
            val c = research(p, context, config, progress.sayFor(key, p.name))
            if (c.savedPlaceId != null) {
                progress.item(key, state = "DONE", detail = "bereits gespeichert")
            } else if (!p.main) {
                progress.item(key, state = "DONE", detail = "nur erwähnt (Bezugspunkt)")
            } else if (c.dossier == null) {
                progress.item(key, state = "FAILED", detail = "ohne Recherche, nur Lage")
                progress.step("${p.name}: ohne Recherche übernommen", JobProgress.WARN)
            } else {
                progress.item(key, state = "DONE", detail = worthText(c.worth))
                progress.step("${p.name}: fertig, ${worthText(c.worth)}", JobProgress.OK)
            }
            c
        }
    }

    /** Web research for saved places of the trip: full dossier, worth and (for places without one) a description. */
    fun researchSaved(
        store: EntityStore,
        ids: List<String>,
        config: AssessConfig,
        now: () -> Long,
        progress: JobProgress = JobProgress.NONE,
        /** Called on the research thread as soon as one place has its result. */
        onResult: (DossierResult) -> Unit = {},
        onDone: (Int) -> Unit = {},
    ): List<DossierResult> {
        val data = TripData.from(store)
        val wanted = data.saved.filter { it.id in ids }
        if (wanted.size < ids.size) progress.step("${ids.size - wanted.size} Orte nicht gefunden (gelöscht?)", JobProgress.WARN)
        val nameOf = wanted.associate { it.id to (data.places[it.placeId]?.name ?: "?") }
        progress.items(wanted.map { s -> JobItem(s.id, nameOf.getValue(s.id) + (s.regionId?.let { data.regions[it]?.name }?.let { ", $it" }.orEmpty())) })
        return inParallel(wanted, onDone) { s ->
            val p = data.places[s.placeId]
            val name = nameOf.getValue(s.id)
            val say = progress.sayFor(s.id, name)
            progress.item(s.id, state = "RUNNING")
            val region = s.regionId?.let { data.regions[it]?.name }
            val others = data.saved.filter { it.regionId == s.regionId && it.id != s.id && it.status != PlaceStatus.DROPPED }
                .mapNotNull { o -> data.places[o.placeId]?.name?.takeIf { n -> n.isNotBlank() }?.let { n -> if (o.status == PlaceStatus.PLANNED) "$n (eingeplant)" else n } }
                .take(15)
            val trip = listOfNotNull(region?.let { "Region $it" }, others.takeIf { it.isNotEmpty() }?.joinToString(", ", "dort auch hinterlegt: ")).joinToString("; ")
            val reelFacts = s.dossier?.reelFacts.orEmpty()
            val evidence = listOfNotNull(
                p?.description?.take(300)?.takeIf { it.isNotBlank() },
                reelFacts.takeIf { it.isNotEmpty() }?.joinToString("; ", "Laut Reel: "),
            ).joinToString("; ").take(600)
            val query = ResearchQuery(p?.name ?: "?", null, region, "Japan", s.category.name.lowercase(), evidence, trip, p?.googlePlaceId?.takeIf { it.isNotBlank() })
            val r = try {
                researcher.research(query, config, say)
            } catch (e: AiFailed) {
                say("Recherche fehlgeschlagen (${e.code})")
                null
            }
            val result = r?.let {
                val pois = locatePois(it.dossier.pois, p?.lat, p?.lng, p?.name.orEmpty(), region, geocoder, placeFinder)
                say(poiLine(it.dossier.pois.size, pois.size))
                DossierResult(s.id, parseWorth(it.worth), it.description, it.dossier.copy(researchedAt = now(), pois = pois, reelFacts = reelFacts))
            }
            result?.let(onResult)
            if (result == null) {
                progress.item(s.id, state = "FAILED", detail = "kein Ergebnis")
                progress.step("$name: kein Ergebnis", JobProgress.WARN)
            } else {
                progress.item(s.id, state = "DONE", detail = worthText(result.worth))
                progress.step("$name: fertig, ${worthText(result.worth)}", JobProgress.OK)
            }
            result
        }.filterNotNull()
    }

    /** Judges the given saved places by the chosen criteria (all without judgement when [ids] is empty), in batches; no web search. */
    fun assess(
        store: EntityStore,
        ids: List<String>,
        config: AssessConfig = AssessConfig(),
        progress: JobProgress = JobProgress.NONE,
        /** Called after every batch with its judgements. */
        onBatch: (List<Assessment>) -> Unit = {},
    ): List<Assessment> {
        val data = TripData.from(store)
        val wanted = if (ids.isEmpty()) data.saved.filter { it.worth == null } else data.saved.filter { it.id in ids }
        val batches = (wanted.size + ASSESS_BATCH - 1) / ASSESS_BATCH
        progress.step(if (wanted.isEmpty()) "Keine Orte ohne Einschätzung" else "${wanted.size} Orte, $batches Durchgänge zu höchstens $ASSESS_BATCH")
        val system = """
            Du bewertest Orte einer Japanreise danach, wie lohnenswert ein Besuch ist, für Reisende mit begrenzter Zeit.
            ${criteriaPrompt(config)}
            Antworte nur mit JSON: {"results": [{"id": "die gegebene id", "criteria": [{"key": "…", "score": 1-5, "note": "kurz, Deutsch"}],
            "worth": "MUST|WORTH|OPTIONAL|SKIP", "verdict": "Gesamtfazit, 1–2 Sätze auf Deutsch"}]}
        """.trimIndent()
        return wanted.chunked(ASSESS_BATCH).withIndex().flatMap { (bi, batch) ->
            progress.step("Durchgang ${bi + 1}/$batches: ${batch.size} Orte werden eingeschätzt …")
            val lines = batch.joinToString("\n") { s ->
                val p = data.places[s.placeId]
                listOfNotNull(
                    "id=${s.id}",
                    "name=${p?.name ?: "?"}",
                    s.regionId?.let { data.regions[it]?.name }?.let { "region=$it" },
                    "kategorie=${s.category.name}",
                    p?.rating?.let { "bewertung=$it (${p.numRatings ?: 0})" },
                    p?.description?.take(300)?.let { "info=$it" },
                ).joinToString("; ")
            }
            val o = OpenRouterModel.jsonObjectIn(textModel.complete(system, listOf(AiPart.Text(lines)), webSearch = false))
            val known = batch.map { it.id }.toSet()
            (o["results"] as? JsonArray).orEmpty().mapNotNull { e ->
                val r = e as? JsonObject ?: return@mapNotNull null
                val id = r.str("id")?.takeIf { it in known } ?: return@mapNotNull null
                val worth = parseWorth(r.str("worth")) ?: return@mapNotNull null
                Assessment(id, worth, r.str("verdict") ?: r.str("reason").orEmpty(), parseCriteria(r["criteria"] as? JsonArray, config))
            }.also(onBatch)
        }
    }

    private fun <T, R> inParallel(items: List<T>, onDone: (Int) -> Unit, work: (T) -> R): List<R> {
        if (items.isEmpty()) return emptyList()
        val pool = Executors.newFixedThreadPool(minOf(parallelism.coerceAtLeast(1), items.size))
        val done = AtomicInteger()
        try {
            return pool.invokeAll(items.map { item -> Callable { work(item).also { onDone(done.incrementAndGet()) } } }).map { it.get() }
        } finally {
            pool.shutdownNow()
        }
    }

    companion object {
        const val MAX_PLACES = 8

        /** A hit for a shortened name must lie this close to the named city. */
        const val SHORT_NAME_MAX_KM = 25.0

        /** How far from its city a reel place may lie (city areas plus their outskirts). */
        const val CITY_MAX_KM = 40.0
        const val ASSESS_BATCH = 25
        internal val CATEGORIES = setOf("SIGHT", "FOOD", "SHOPPING", "NIGHTLIFE", "OTHER")

        fun categoryOf(kind: String) = when (kind.lowercase()) {
            "sight" -> "SIGHT"
            "food" -> "FOOD"
            "shopping" -> "SHOPPING"
            "nightlife" -> "NIGHTLIFE"
            else -> "OTHER"
        }
    }
}

/** The trip's places, regions and saved places from the server's store (deleted records skipped). */
internal class TripData(val places: Map<String, Place>, val regions: Map<String, Region>, val saved: List<SavedPlace>) {
    companion object {
        fun from(store: EntityStore): TripData {
            fun <T> live(type: EntityType, decode: (EntityRecord) -> T): List<T> =
                store.all(type).filter { !it.isDeleted }.mapNotNull { r -> try { decode(r) } catch (e: Exception) { null } }
            return TripData(
                live(EntityType.PLACE) { EntityCodec.decode<Place>(it) }.associateBy { it.id },
                live(EntityType.REGION) { EntityCodec.decode<Region>(it) }.associateBy { it.id },
                live(EntityType.SAVED_PLACE) { EntityCodec.decode<SavedPlace>(it) },
            )
        }
    }
}

/** Research with the chat model's web search plugin (OpenRouter), used when no Parallel key is configured. */
class OpenRouterResearcher(private val model: ChatModel) : PlaceResearcher {
    override fun research(query: ResearchQuery, config: AssessConfig, say: (String) -> Unit): ResearchOutcome? {
        say("Recherche mit Websuche (OpenRouter) …")
        val system = """
            Du recherchierst für eine Reise-App im Web zu einem Ort und schreibst sachlich auf Deutsch, wie ein guter Reiseführer.
            Suche Bewertungen, praktische Hinweise, Geheimtipps von Einheimischen und Kennern, versteckte Ecken in der Nähe und Dinge, die man vorher wissen sollte.
            ${criteriaPrompt(config)}
            Antworte nur mit JSON: ${RESEARCH_JSON_SHAPE}
        """.trimIndent()
        return parseResearch(OpenRouterModel.jsonObjectIn(model.complete(system, listOf(AiPart.Text(researchPrompt(query))), webSearch = true)), config, emptyList())
    }
}

/** The JSON shape both researchers ask for. */
internal const val RESEARCH_JSON_SHAPE = """{"description": "2–4 Sätze auf Deutsch, was der Ort ist und was ihn ausmacht",
"category": "SIGHT|FOOD|SHOPPING|NIGHTLIFE|OTHER",
"criteria": [{"key": "Kriterium", "score": 1-5, "note": "kurz"}], "worth": "MUST|WORTH|OPTIONAL|SKIP", "verdict": "Gesamtfazit, 1–2 Sätze",
"insiderTips": ["Geheimtipps, höchstens 4"], "hiddenSpots": ["versteckte Ecken oder kleine Orte in der Nähe, höchstens 4"],
"goodToKnow": ["Gut zu wissen, höchstens 4"], "tips": ["praktische Tipps, höchstens 4"], "hints": ["Warnungen/Hinweise, höchstens 4"],
"nearbyPoints": [{"name": "konkreter Name, z. B. Nordeingang, Aussichtsplattform, nächster Bahnhof", "kind": "entrance|viewpoint|hidden|station|food|parking|branch|other", "note": "kurz, Deutsch", "lat": 0, "lng": 0}],
"reservation": {"need": "REQUIRED|RECOMMENDED|NOT_NEEDED|UNKNOWN", "opensDaysBefore": "Zahl oder null", "opensOn": "yyyy-MM-dd oder null", "byDaysBefore": "Zahl oder null", "note": "ein Satz, Deutsch"}}
reservation: ob man reservieren oder Tickets vorab kaufen muss (REQUIRED), es sich empfiehlt (RECOMMENDED) oder nicht nötig ist (NOT_NEEDED); UNKNOWN, wenn unklar. opensDaysBefore: die Buchung öffnet so viele Tage vor dem Besuch; opensOn: feste Freischaltung an einem Datum; byDaysBefore: spätestens so viele Tage vorher reservieren (weil es sonst ausgebucht ist). Nur angeben, was du gefunden hast, sonst null.
nearbyPoints: höchstens 6 konkrete Punkte, die zum Ort gehören oder direkt daneben liegen (weitere Eingänge/Tore, Aussichtspunkte, die versteckten Ecken, nächster Bahnhof). lat/lng nur, wenn du sie sicher kennst, sonst 0.
Alle Texte auf Deutsch, auch wenn die Quellen englisch oder japanisch sind (Namen dürfen bleiben).
Hat der Ort mehrere Filialen: Schreibe über die Filiale, die Stadtteil und Hinweise meinen, und nenne höchstens 3 andere Filialen derselben Stadt als nearbyPoints mit kind "branch" (Name mit Stadtteil, z. B. „Stand Fuji Ebisu“)."""

internal fun researchPrompt(q: ResearchQuery) = buildString {
    append("Ort: ").append(q.name)
    q.localName?.let { append(" (").append(it).append(")") }
    q.city?.let { append(", ").append(it) }
    q.country?.let { append(", ").append(it) }
    append("\nArt: ").append(q.kind)
    if (q.evidence.isNotBlank()) append("\nBekannt: ").append(q.evidence)
}

/** A research answer (from either researcher) as outcome; [extraSources] are pages found before (search). */
internal fun parseResearch(o: JsonObject, config: AssessConfig, extraSources: List<String>): ResearchOutcome {
    fun strings(key: String) = (o[key] as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.content?.trim()?.takeIf { s -> s.isNotEmpty() } }.take(4)
    return ResearchOutcome(
        description = o.str("description").orEmpty(),
        category = o.str("category"),
        worth = o.str("worth"),
        dossier = PlaceDossier(
            criteria = parseCriteria(o["criteria"] as? JsonArray, config),
            verdict = o.str("verdict") ?: o.str("worthReason").orEmpty(),
            insiderTips = strings("insiderTips"),
            hiddenSpots = strings("hiddenSpots"),
            goodToKnow = strings("goodToKnow"),
            tips = strings("tips"),
            hints = strings("hints"),
            sources = extraSources.distinct().take(ParallelResearcher.MAX_SOURCES),
            pois = parsePois(o["nearbyPoints"] as? JsonArray),
            reservation = parseReservation(o["reservation"] as? JsonObject),
        ),
    )
}

/** The research's "reservation" object; unknown values become UNKNOWN or null, dates must be yyyy-MM-dd. */
internal fun parseReservation(o: JsonObject?): de.wanderlogplus.shared.model.ReservationAdvice? {
    o ?: return null
    fun int(k: String) = (o[k] as? JsonPrimitive)?.content?.toIntOrNull()?.takeIf { it in 0..400 }
    val need = o.str("need")?.uppercase()?.let { v -> de.wanderlogplus.shared.model.ReservationNeed.entries.firstOrNull { it.name == v } }
        ?: de.wanderlogplus.shared.model.ReservationNeed.UNKNOWN
    val opensOn = o.str("opensOn")?.trim()?.takeIf { Regex("""\d{4}-\d{2}-\d{2}""").matches(it) }
    return de.wanderlogplus.shared.model.ReservationAdvice(need, int("opensDaysBefore"), opensOn, int("byDaysBefore"), o.str("note").orEmpty().trim().take(300))
}

/** Raw related spots from a research answer (coordinates unchecked; 0 = unknown). */
internal fun parsePois(arr: JsonArray?): List<PlacePoi> = arr.orEmpty().mapNotNull { e ->
    val p = e as? JsonObject ?: return@mapNotNull null
    val name = p.str("name")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
    fun num(k: String) = (p[k] as? JsonPrimitive)?.content?.toDoubleOrNull() ?: 0.0
    PlacePoi(name.take(120), PoiKinds.normalize(p.str("kind")), num("lat"), num("lng"), p.str("note").orEmpty().take(300))
}.distinctBy { it.name.lowercase() }.take(MAX_POIS)

/** At most this many related spots per place. */
internal const val MAX_POIS = 6

/** Related spots farther than this from the place are dropped (wrong coordinates or a namesake elsewhere). */
internal const val MAX_POI_KM = 3.0

/**
 * Keeps only spots with believable coordinates near ([lat], [lng]): the model's own when within [MAX_POI_KM],
 * else the geocoder's hit for the spot's name (with place and [city]) when within range; the rest is dropped.
 * Without an anchor nothing is kept.
 */
internal fun locatePois(
    pois: List<PlacePoi>, lat: Double?, lng: Double?, placeName: String, city: String?, geocoder: Geocoder,
    /** Finds other branches (small shops OpenStreetMap often lacks); the [geocoder] by default. */
    branchFinder: Geocoder = geocoder,
): List<PlacePoi> {
    if (lat == null || lng == null || (lat == 0.0 && lng == 0.0)) return emptyList()
    return pois.mapNotNull { p ->
        // Other branches may lie anywhere in the city, all other spots right at the place.
        val maxKm = if (p.kind == PoiKinds.BRANCH) Assistant.CITY_MAX_KM else MAX_POI_KM
        fun near(a: Double, b: Double) = !(a == 0.0 && b == 0.0) && distanceKm(lat, lng, a, b) <= maxKm
        val finder = if (p.kind == PoiKinds.BRANCH) branchFinder else geocoder
        if (near(p.lat, p.lng)) return@mapNotNull p
        val hit = listOf(
            listOfNotNull(p.name, placeName.ifBlank { null }, city).joinToString(" "),
            listOfNotNull(p.name, city).joinToString(" "),
        ).distinct().firstNotNullOfOrNull { q ->
            val h = try { finder.find(q) } catch (e: Exception) { null }
            h?.takeIf { near(it.lat, it.lng) }
        }
        hit?.let { p.copy(lat = it.lat, lng = it.lng) }
    }
}

/** The spots a reel names at a place, as the model gave them. */
internal fun parseSpots(arr: JsonArray?): List<FoundSpot> = arr.orEmpty().mapNotNull { e ->
    val s = e as? JsonObject ?: return@mapNotNull null
    val name = s.str("name")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
    FoundSpot(name.take(120), s.str("localName")?.trim()?.ifEmpty { null }, PoiKinds.normalize(s.str("kind")), s.str("note").orEmpty().trim().take(300))
}.distinctBy { it.name.lowercase() }.take(MAX_POIS)

/** A hit this close to the place is the place itself: the search did not know the spot. */
private const val PLACE_ITSELF_KM = 0.015

/**
 * The spots of a reel with their positions near the place's own ([place]), at most [MAX_POI_KM] away. Unlike a
 * research's related spots nothing is dropped: a spot that was not found (or only the place itself) keeps 0/0, so the
 * app can still take it over as text.
 */
internal fun locateSpots(spots: List<FoundSpot>, place: GeoHit?, placeName: String, city: String?, finder: Geocoder): List<PlacePoi> = spots.map { s ->
    val hit = place?.let { at ->
        listOfNotNull(listOfNotNull(s.name, placeName, city).joinToString(" "), s.localName, listOfNotNull(s.name, city).joinToString(" "))
            .distinct().firstNotNullOfOrNull { q ->
                val h = try { finder.find(q) } catch (e: Exception) { null }
                h?.takeIf {
                    val km = distanceKm(at.lat, at.lng, it.lat, it.lng)
                    km > PLACE_ITSELF_KM && km <= MAX_POI_KM && (it.googlePlaceId == null || it.googlePlaceId != at.googlePlaceId)
                }
            }
    }
    PlacePoi(s.name, s.kind, hit?.lat ?: 0.0, hit?.lng ?: 0.0, s.note)
}

/** Log line about related spots: how many came back and how many have a checked position. */
internal fun poiLine(found: Int, kept: Int): String = when {
    found == 0 -> "Keine Punkte vor Ort gefunden"
    else -> "Punkte vor Ort: $kept von $found mit gesicherter Lage"
}

package de.wanderlogplus.app.ui.todos

import androidx.compose.runtime.compositionLocalOf
import androidx.lifecycle.ViewModel
import de.wanderlogplus.app.files.AttachmentFiles
import de.wanderlogplus.app.ui.chat.MentionOption
import de.wanderlogplus.app.ui.chat.Mentions
import de.wanderlogplus.app.ui.trip.EditFn
import de.wanderlogplus.client.LocalEditor
import de.wanderlogplus.client.TripSnapshot
import de.wanderlogplus.shared.model.EntityCodec
import de.wanderlogplus.shared.model.GuideTarget
import de.wanderlogplus.shared.model.GuideTargetType
import de.wanderlogplus.shared.model.Ids
import de.wanderlogplus.shared.model.Todo
import de.wanderlogplus.shared.sync.ChatRef
import de.wanderlogplus.shared.sync.EntityType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive

const val TODOS_ROUTE = "mehr/todos"

/** What the to-do views can do; the app's [TodosViewModel], a recorder in tests. */
interface TodoActions {
    /** Adds [todo] at the end of the open ones, under [id]. */
    fun add(todo: Todo, id: String = Ids.newId())

    /** Writes the fields that differ, so an edit never reverts what the other phone changed meanwhile. */
    fun save(before: Todo, after: Todo)
    fun setDone(id: String, done: Boolean)
    fun move(id: String, up: Boolean)
    fun delete(id: String)
}

/** Everything the to-do views need from the app: writing, opening a linked page, and pictures (null: none here). */
class TodoUi(
    val actions: TodoActions,
    val onOpen: (GuideTarget) -> Unit,
    val files: AttachmentFiles? = null,
    val onAddPhotos: ((todoId: String) -> Unit)? = null,
    val onOpenPhoto: ((todoId: String, index: Int) -> Unit)? = null,
)

/** Null hides the to-dos on places, days, stays and rides. */
val LocalTodoUi = compositionLocalOf<TodoUi?> { null }

class TodosViewModel(
    private val edit: EditFn,
    /** Process-wide scope for writes: leaving a screen must not cancel a pending write. */
    private val writeScope: CoroutineScope,
    private val now: () -> Long = System::currentTimeMillis,
) : ViewModel(), TodoActions {
    private val _error = MutableStateFlow<String?>(null)

    /** Exception class name of the last failed action (never data); null when fine. */
    val error: StateFlow<String?> = _error

    fun consumeError() { _error.value = null }

    private fun write(action: (LocalEditor, TripSnapshot) -> Unit): Job = writeScope.launch {
        try {
            edit(action)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _error.value = e.javaClass.simpleName
        }
    }

    override fun add(todo: Todo, id: String) { write { e, s -> e.addTodo(s, todo, id) } }
    override fun save(before: Todo, after: Todo) { write { e, _ -> e.setChanged(EntityType.TODO, before.id, EntityCodec.fields(before), EntityCodec.fields(after)) } }
    override fun setDone(id: String, done: Boolean) {
        val at = if (done) JsonPrimitive(now()) else JsonNull
        write { e, _ -> e.set(EntityType.TODO, id, mapOf("doneAt" to at)) }
    }
    override fun move(id: String, up: Boolean) { write { e, s -> e.moveTodo(s, id, up) } }
    override fun delete(id: String) { write { e, s -> e.deleteTodo(s, id) } }
}

/** The kinds a to-do can be linked to, as the "@" mentions of the chat name them. */
internal fun GuideTargetType.refType(): String = when (this) {
    GuideTargetType.PLACE -> ChatRef.PLACE
    GuideTargetType.DAY -> ChatRef.DAY
    GuideTargetType.STAY -> ChatRef.STAY
    GuideTargetType.TRAIN -> ChatRef.TRAIN
    GuideTargetType.FLIGHT -> ChatRef.FLIGHT
}

/** What a to-do can be linked to, with name and second line: the chat's "@" list without guides and regions. */
internal fun linkOptions(snapshot: TripSnapshot): List<Pair<GuideTarget, MentionOption>> {
    val kinds = GuideTargetType.entries.associateBy { it.refType() }
    return Mentions.options(snapshot).mapNotNull { o -> kinds[o.ref.type]?.let { GuideTarget(it, o.ref.id) to o } }
}

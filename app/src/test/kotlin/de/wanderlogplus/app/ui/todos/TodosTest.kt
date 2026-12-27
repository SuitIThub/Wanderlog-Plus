package de.wanderlogplus.app.ui.todos

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import de.wanderlogplus.app.testing.Fixtures
import de.wanderlogplus.app.testing.recordScreenshot
import de.wanderlogplus.app.ui.WanderlogPlusTheme
import de.wanderlogplus.app.ui.logistics.LogisticsDetailScreen
import de.wanderlogplus.app.ui.places.PlaceDetailScreen
import de.wanderlogplus.client.TripSnapshot
import de.wanderlogplus.shared.model.GuideTarget
import de.wanderlogplus.shared.model.GuideTargetType
import de.wanderlogplus.shared.model.Todo
import de.wanderlogplus.shared.sync.ChatCard
import de.wanderlogplus.shared.sync.ChatTodo
import de.wanderlogplus.shared.sync.EntityType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h900dp-xhdpi")
class TodosTest {
    @get:Rule val rule = createComposeRule()

    private class Recorder : TodoActions {
        val log = mutableListOf<String>()
        val added = mutableListOf<Pair<Todo, String>>()
        val saved = mutableListOf<Pair<Todo, Todo>>()
        override fun add(todo: Todo, id: String) { added += todo to id }
        override fun save(before: Todo, after: Todo) { saved += before to after }
        override fun setDone(id: String, done: Boolean) { log += "done $id $done" }
        override fun move(id: String, up: Boolean) { log += "move $id $up" }
        override fun delete(id: String) { log += "delete $id" }
    }

    private val rec = Recorder()
    private val opened = mutableListOf<GuideTarget>()
    private val temple = GuideTarget(GuideTargetType.PLACE, "s-tempel")
    private val day2 = GuideTarget(GuideTargetType.DAY, "2027-04-02")
    private val gone = GuideTarget(GuideTargetType.TRAIN, "weg")
    private val todos = listOf(
        Todo("a", "Melonpan probieren", "Am besten **frisch**, vormittags.", sortKey = "B", links = listOf(temple, day2, gone)),
        Todo("b", "Ekiben für die Fahrt kaufen", sortKey = "C", links = listOf(GuideTarget(GuideTargetType.TRAIN, "tr-1"))),
        Todo("c", "Adapter besorgen", doneAt = 5),
    )
    private var snap by mutableStateOf(Fixtures.trip().copy(todos = todos))

    private fun show(content: @Composable (TripSnapshot) -> Unit) = rule.setContent {
        WanderlogPlusTheme {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                CompositionLocalProvider(LocalTodoUi provides TodoUi(rec, onOpen = { opened += it }, onAddPhotos = { rec.log += "photo $it" })) { content(snap) }
            }
        }
    }

    private fun tap(tag: String) { rule.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick); rule.waitForIdle() }

    @Test fun listShowsOpenOnesExpandsAndFoldsFinishedOnes() {
        show { TodosScreen(it, onBack = {}) }
        rule.onNodeWithText("2 offen").assertExists()
        rule.onNodeWithTag("todo-c").assertDoesNotExist()
        rule.onNodeWithTag("todo-body-a").assertDoesNotExist()
        tap("todo-head-a")
        rule.onNodeWithTag("todo-body-a").assertExists()
        rule.onNodeWithTag("todo-link-TRAIN-weg").assertDoesNotExist()
        rule.onRoot().recordScreenshot("todos-list")
        tap("todo-link-PLACE-s-tempel")
        assertEquals(listOf(temple), opened)
        tap("todo-check-a")
        tap("todo-photo-a")
        tap("todos-done")
        tap("todo-check-c")
        assertEquals(listOf("done a true", "photo a", "done c false"), rec.log)
    }

    @Test fun movesAndDeletesFromTheMenuAfterAsking() {
        show { TodosScreen(it, onBack = {}) }
        tap("todo-head-b")
        tap("todo-menu-b"); tap("todo-up")
        tap("todo-menu-b"); tap("todo-delete")
        assertEquals(listOf("move b true"), rec.log)
        tap("todo-delete-confirm")
        assertEquals(listOf("move b true", "delete b"), rec.log)
    }

    @Test fun addingNeedsATitleAndTakesLinksFromTheSearch() {
        show { TodosScreen(it, onBack = {}) }
        tap("todo-add")
        rule.onNodeWithTag("todo-save").assertIsNotEnabled()
        rule.onNodeWithTag("todo-title").performTextInput(" Onsen ")
        tap("todo-link-add")
        rule.onNodeWithTag("todo-link-search").performTextInput("berg")
        rule.waitForIdle()
        tap("todo-pick-PLACE-s-tempel")
        tap("todo-link-done")
        tap("todo-save")
        assertEquals(listOf(Todo("", "Onsen", links = listOf(temple))), rec.added.map { it.first })
    }

    @Test fun editingKeepsWhatWasNotChanged() {
        show { TodosScreen(it, onBack = {}) }
        tap("todo-head-b"); tap("todo-edit-b")
        rule.onNodeWithTag("todo-body").performTextInput("mit Aal")
        tap("todo-save")
        assertEquals(listOf(todos[1] to todos[1].copy(body = "mit Aal")), rec.saved)
    }

    @Test fun placeNoteShowsLinkedOnesAndAddsLinkedOnes() {
        show { PlaceDetailScreen(it, "s-tempel", onBack = {}, onSaveNote = { _, _ -> }, onSetStatus = { _, _ -> }) }
        tap("tab-note")
        rule.onNodeWithTag("todo-a").assertExists()
        rule.onNodeWithTag("todo-b").assertDoesNotExist()
        tap("todo-head-a")
        // The place itself is not offered as a link on its own page.
        rule.onNodeWithTag("todo-link-PLACE-s-tempel").assertDoesNotExist()
        rule.onNodeWithTag("todo-link-DAY-2027-04-02").assertExists()
        rule.onRoot().recordScreenshot("todos-place")
        rule.onNodeWithTag("todo-add-here").performSemanticsAction(SemanticsActions.OnClick)
        rule.onNodeWithTag("todo-title").performTextInput("Goshuin holen")
        tap("todo-save")
        assertEquals(listOf(temple), rec.added.single().first.links)
    }

    @Test fun trainShowsItsToDos() {
        show { LogisticsDetailScreen(it, EntityType.TRAIN, "tr-1", onBack = {}) }
        rule.onNodeWithTag("todo-b").assertExists()
        rule.onNodeWithTag("todo-a").assertDoesNotExist()
    }

    @Test fun chatCardWritesOnlyWhenTappedAndThenSaysSo() {
        val card = ChatCard(ChatCard.KIND_TODO, "Melonpan", todo = ChatTodo(ChatTodo.ADD, null, "Melonpan", "frisch", listOf(day2)))
        show { ChatTodoCard(card, "m1-0", it) }
        assertTrue(rec.added.isEmpty())
        tap("chat-todo-apply-m1-0")
        val (todo, id) = rec.added.single()
        assertEquals(Todo("", "Melonpan", "frisch", links = listOf(day2)), todo)
        snap = snap.copy(todos = todos + todo.copy(id = id))
        rule.waitForIdle()
        rule.onNodeWithText("Angelegt").assertExists()
        rule.onNodeWithTag("chat-todo-apply-m1-0").assertDoesNotExist()
        rule.onRoot().recordScreenshot("todos-chat-card")
    }

    @Test fun chatCardsForExistingOnes() {
        val done = ChatCard(ChatCard.KIND_TODO, "x", todo = ChatTodo(ChatTodo.DONE, "a"))
        val update = ChatCard(ChatCard.KIND_TODO, "x", todo = ChatTodo(ChatTodo.UPDATE, "b", body = "neu"))
        val missing = ChatCard(ChatCard.KIND_TODO, "x", todo = ChatTodo(ChatTodo.DONE, "zzz"))
        show { s -> androidx.compose.foundation.layout.Column { ChatTodoCard(done, "1", s); ChatTodoCard(update, "2", s); ChatTodoCard(missing, "3", s) } }
        tap("chat-todo-apply-1"); tap("chat-todo-apply-2")
        assertEquals(listOf("done a true"), rec.log)
        assertEquals(listOf(todos[1] to todos[1].copy(body = "neu")), rec.saved)
        rule.onNodeWithTag("chat-todo-apply-3").assertDoesNotExist()
        rule.onNodeWithText("Dieses To-do gibt es nicht mehr.").assertExists()
    }
}

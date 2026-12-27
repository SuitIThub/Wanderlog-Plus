package de.wanderlogplus.client

import de.wanderlogplus.shared.model.Attachment
import de.wanderlogplus.shared.model.Endpoint
import de.wanderlogplus.shared.model.GuideTarget
import de.wanderlogplus.shared.model.GuideTargetType
import de.wanderlogplus.shared.model.Todo
import de.wanderlogplus.shared.model.Todos
import de.wanderlogplus.shared.model.Train
import de.wanderlogplus.shared.sync.EntityType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TodosTest {
    private val f = EditorFixture()
    private fun titles() = Todos.open(f.snapshot().todos).map { it.title }

    @Test
    fun `new to-dos go to the end and keep text and links`() {
        val day = GuideTarget(GuideTargetType.DAY, "2027-05-19")
        f.editor.addTodo(f.snapshot(), Todo("", "Melonpan", "Am besten **frisch**", links = listOf(day)))
        f.editor.addTodo(f.snapshot(), Todo("", "Ekiben"))
        assertEquals(listOf("Melonpan", "Ekiben"), titles())
        val first = f.snapshot().todos.first { it.title == "Melonpan" }
        assertEquals("Am besten **frisch**", first.body)
        assertEquals(listOf(day), first.links)
        assertEquals(listOf("Melonpan"), Todos.linkedTo(day, f.snapshot().todos).map { it.title })
    }

    @Test
    fun `the same chat card on two phones is one to-do`() {
        f.editor.addTodo(f.snapshot(), Todo("", "Melonpan"), id = "fixed")
        f.editor.addTodo(f.snapshot(), Todo("", "Melonpan"), id = "fixed")
        assertEquals(listOf("fixed"), f.snapshot().todos.map { it.id })
    }

    @Test
    fun `moving swaps neighbours and stops at the ends`() {
        val ids = listOf("A", "B", "C").map { t -> f.editor.addTodo(f.snapshot(), Todo("", t)) }
        f.editor.moveTodo(f.snapshot(), ids[2], up = true)
        assertEquals(listOf("A", "C", "B"), titles())
        f.editor.moveTodo(f.snapshot(), ids[0], up = false)
        assertEquals(listOf("C", "A", "B"), titles())
        f.editor.moveTodo(f.snapshot(), ids[2], up = true)
        assertEquals(listOf("C", "A", "B"), titles())
    }

    @Test
    fun `moving works with equal sort keys`() {
        listOf("a", "b", "c").forEach { f.seedEntity(EntityType.TODO, it, Todo(it, it.uppercase(), sortKey = "V")) }
        f.editor.moveTodo(f.snapshot(), "c", up = true)
        assertEquals(listOf("A", "C", "B"), titles())
    }

    @Test
    fun `finished ones are listed last ticked first and after the open ones`() {
        val link = GuideTarget(GuideTargetType.PLACE, "s")
        val all = listOf(Todo("1", "alt", doneAt = 10, links = listOf(link)), Todo("2", "neu", doneAt = 20, links = listOf(link)), Todo("3", "offen", links = listOf(link)), Todo("4", "fremd"))
        assertEquals(listOf("neu", "alt"), Todos.done(all).map { it.title })
        assertEquals(listOf("offen", "neu", "alt"), Todos.linkedTo(link, all).map { it.title })
    }

    @Test
    fun `deleting takes the pictures along, others stay`() {
        val id = f.editor.addTodo(f.snapshot(), Todo("", "Melonpan"))
        f.editor.addAttachment(EntityType.TODO, id, "h1", "a.jpg", "image/jpeg", 1, PHOTO)
        f.editor.addAttachment(EntityType.STAY, "st", "h2", "b.jpg", "image/jpeg", 1, PHOTO)
        assertEquals(1, f.snapshot().photosFor(EntityType.TODO, id).size)
        f.editor.deleteTodo(f.snapshot(), id)
        assertTrue(f.snapshot().todos.isEmpty())
        assertEquals(listOf("h2"), f.snapshot().attachments.map(Attachment::fileHash))
    }

    private fun train(id: String, from: String, to: String, time: String, journey: String? = "j") =
        Train(id, depart = Endpoint(from, date = "2027-05-19", time = time), arrive = Endpoint(to, date = "2027-05-19", time = time), journeyId = journey)

    @Test
    fun `links follow a ride that is merged or replaced`() {
        val b = GuideTarget(GuideTargetType.TRAIN, "b")
        f.seedEntity(EntityType.TRAIN, "a", train("a", "Kyoto", "Nagoya", "09:00"))
        f.seedEntity(EntityType.TRAIN, "b", train("b", "Nagoya", "Tokyo", "10:00"))
        val id = f.editor.addTodo(f.snapshot(), Todo("", "Ekiben", links = listOf(b)))
        f.editor.replaceJourney(f.snapshot(), "j", listOf(train("x", "Kyoto", "Tokyo", "11:00", null)))
        val expected = listOf(GuideTarget(GuideTargetType.TRAIN, "a"))
        assertEquals(expected, f.snapshot().todos.single { it.id == id }.links)

        f.seedEntity(EntityType.TRAIN, "c", train("c", "Tokyo", "Nikko", "13:00", null))
        val second = f.editor.addTodo(f.snapshot(), Todo("", "Aussicht", links = listOf(GuideTarget(GuideTargetType.TRAIN, "c"))))
        f.editor.mergeMoves(f.snapshot(), EntityType.TRAIN, "a", "c")
        assertEquals(expected, f.snapshot().todos.single { it.id == second }.links)
    }
}

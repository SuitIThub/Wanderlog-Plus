package de.wanderlogplus.client

import de.wanderlogplus.shared.model.PlacePoi
import de.wanderlogplus.shared.model.SavedPlace
import de.wanderlogplus.shared.sync.EntityType
import kotlin.test.Test
import kotlin.test.assertEquals

class PlacePointsEditorTest {
    private val f = EditorFixture()

    @Test
    fun `deleting a place deletes its own points only`() {
        f.seedEntity(EntityType.SAVED_PLACE, "s1", SavedPlace("s1", "p1"))
        f.seedEntity(EntityType.SAVED_PLACE, "s2", SavedPlace("s2", "p2"))
        f.editor.addPoints("s1", listOf(PlacePoi("Nordtor"), PlacePoi("Teestand")))
        f.editor.addPoints("s2", listOf(PlacePoi("Nordtor")))
        f.editor.deleteSavedPlace(f.snapshot(), "s1")
        assertEquals(listOf("s2"), f.snapshot().placePoints.map { it.savedPlaceId })
    }

    @Test
    fun `adding the same point again changes nothing but a deleted one comes back`() {
        val p = PlacePoi("Nordtor", lat = 35.0, lng = 135.0)
        repeat(2) { f.editor.addPoints("s1", listOf(p), f.snapshot().placePoints) }
        val id = f.snapshot().placePoints.single().id
        f.editor.delete(EntityType.PLACE_POINT, id)
        assertEquals(0, f.snapshot().placePoints.size)
        f.editor.addPoints("s1", listOf(p), f.snapshot().placePoints)
        assertEquals(id, f.snapshot().placePoints.single().id)
    }
}

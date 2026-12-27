package de.wanderlogplus.shared.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlacePointsTest {
    private val gate = PlacePoi("Nordtor", PoiKinds.ENTRANCE, 35.0, 135.0, "leer")
    private val view = PlacePoi("Yotsutsuji", PoiKinds.VIEWPOINT, 35.001, 135.001)

    @Test
    fun `the same name or the same spot of one kind is one point`() {
        assertTrue(PlacePoints.same(gate, PlacePoi("nord-tor", PoiKinds.OTHER)))
        assertTrue(PlacePoints.same(gate, gate.copy(name = "North Gate")))
        assertFalse(PlacePoints.same(gate, gate.copy(name = "Stand", kind = PoiKinds.FOOD)))
        assertFalse(PlacePoints.same(PlacePoi("A"), PlacePoi("B"))) // both without a position
        // Two stalls next to each other stay two.
        assertFalse(PlacePoints.same(PlacePoi("A", PoiKinds.FOOD, 35.0, 135.0), PlacePoi("B", PoiKinds.FOOD, 35.0002, 135.0)))
    }

    @Test
    fun `adding skips what is there and repeats in the new ones`() {
        assertEquals(listOf(gate, view), PlacePoints.add(listOf(gate), listOf(gate.copy(note = "x"), view, view)))
    }

    @Test
    fun `own points come first and hide the research's twin`() {
        val d = PlaceDossier(pois = listOf(gate.copy(note = "Recherche"), view))
        assertEquals(listOf(gate, view), PlacePoints.all(listOf(gate), d))
        assertEquals(listOf(view), PlacePoints.researched(listOf(gate), d))
        assertEquals(listOf(gate), PlacePoints.all(listOf(gate), null))
    }

    @Test
    fun `a point as text`() {
        assertEquals("Nordtor (Eingang): leer", PlacePoints.text(gate))
        assertEquals("Yotsutsuji (Aussichtspunkt)", PlacePoints.text(view))
    }

    @Test
    fun `one point has one id, another position another`() {
        assertEquals(PlacePoints.id("s", gate), PlacePoints.id("s", gate.copy(name = "nordtor", note = "x")))
        assertEquals(4, setOf(PlacePoints.id("s", gate), PlacePoints.id("t", gate), PlacePoints.id("s", view), PlacePoints.id("s", gate.copy(lat = 35.001))).size)
    }

    @Test
    fun `points of one place by name`() {
        val all = listOf(PlacePoint("1", "s").with(view), PlacePoint("2", "t").with(gate), PlacePoint("3", "s").with(gate))
        assertEquals(listOf(gate, view), PlacePoints.of("s", all).map { it.poi })
    }
}

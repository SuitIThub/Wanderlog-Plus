package de.wanderlogplus.app.ui.places

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import de.wanderlogplus.app.testing.Fixtures
import de.wanderlogplus.app.ui.WanderlogPlusTheme
import de.wanderlogplus.app.ui.trip.PlaceSearchModel
import de.wanderlogplus.client.GeoPlace
import de.wanderlogplus.client.InMemoryOutbox
import de.wanderlogplus.client.LocalEditor
import de.wanderlogplus.client.TripSnapshot
import de.wanderlogplus.shared.model.PlaceDossier
import de.wanderlogplus.shared.model.PlacePoi
import de.wanderlogplus.shared.model.PlacePoint
import de.wanderlogplus.shared.model.PoiKinds
import de.wanderlogplus.shared.sync.EntityType
import de.wanderlogplus.shared.sync.HlcClock
import de.wanderlogplus.shared.sync.InMemoryEntityStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w400dp-h2400dp")
class PlacePointsUiTest {
    @get:Rule val rule = createComposeRule()

    private val own = PlacePoi("Teestand", PoiKinds.FOOD, 35.021, 135.781)
    private val found = PlacePoi("Nordtor", PoiKinds.ENTRANCE, 35.022, 135.782)

    private fun trip(points: List<PlacePoi> = emptyList(), dossier: PlaceDossier? = null) = Fixtures.trip().let { s ->
        s.copy(
            savedPlaces = s.savedPlaces.map { if (it.id == "s-tempel") it.copy(dossier = dossier) else it },
            placePoints = points.map { point(it) } + PlacePoint("other", "s-nudel", "Anderswo"),
        )
    }

    private fun point(p: PlacePoi) = PlacePoint("id-" + p.name, "s-tempel").with(p)

    private fun show(snap: TripSnapshot, points: PointActions?) = rule.setContent {
        WanderlogPlusTheme { PlaceDetailScreen(snap, "s-tempel", onBack = {}, onSaveNote = { _, _ -> }, onSetStatus = { _, _ -> }, points = points) }
    }

    private fun click(tag: String) = rule.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)

    @Test fun aPointCanBeAddedWithoutAnyResearch() {
        var add = 0
        show(trip(), PointActions({ add++ }) { _, _ -> })
        click("tab-research")
        rule.onNodeWithText("PUNKTE VOR ORT").assertExists()
        click("point-add")
        assertEquals(1, add)
    }

    @Test fun onlyOwnPointsCanBeChanged() {
        val changes = mutableListOf<Pair<PlacePoint, PlacePoi?>>()
        show(trip(listOf(own), PlaceDossier(pois = listOf(found))), PointActions(null) { o, n -> changes += o to n })
        click("tab-research")
        rule.onNodeWithText("🚪 Nordtor (Eingang)").assertExists()
        rule.onNodeWithTag("point-edit-1").assertDoesNotExist()
        click("point-edit-0")
        rule.onNodeWithTag("point-note").performTextInput("nur bar")
        click("point-save")
        assertEquals(point(own) to own.copy(note = "nur bar"), changes.single())
        click("point-edit-0")
        click("point-delete")
        assertEquals(1, changes.size) // asks first
        click("point-delete")
        assertNull(changes.last().second)
    }

    @Test fun aSearchHitBecomesANamedPoint() {
        val hit = GeoPlace("Haltestelle Berg", "Bergstadt", 35.019, 135.779, "public_transport", "station")
        val model = PlaceSearchModel({ _, _, _ -> error("not searched") }, { _, _ -> null }, null).apply { selected = hit }
        var saved: PlacePoi? = null
        rule.setContent { WanderlogPlusTheme { PlacePointAddScreen(model, null, onSave = { saved = it }, onBack = {}) } }
        click("search-add")
        rule.onNodeWithTag("point-name").performTextReplacement("Bus nach oben")
        click("point-save")
        assertEquals(PlacePoi("Bus nach oben", PoiKinds.STATION, 35.019, 135.779), saved)
    }

    @Test fun viewModelWritesSinglePoints() {
        val store = InMemoryEntityStore()
        val editor = LocalEditor(store, InMemoryOutbox(), HlcClock("dev", now = { 1000L }))
        fun points() = TripSnapshot.from(store.all()).pointsFor("s-tempel")
        val vm = PlacesViewModel(
            { MutableStateFlow<TripSnapshot?>(trip()) }, { it(editor, trip().copy(placePoints = points())) }, CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
        )
        vm.addPoint("s-tempel", own)
        vm.addPoint("s-tempel", found)
        assertEquals(listOf(found, own), points().map { it.poi })
        assertEquals(null, store.get(EntityType.SAVED_PLACE, "s-tempel"))
        vm.changePoint(points().last(), own.copy(name = "Teehaus"))
        assertEquals(listOf("Nordtor", "Teehaus"), points().map { it.name })
        vm.changePoint(points().first(), null)
        assertEquals(listOf("Teehaus"), points().map { it.name })
        // The old name and position are free again, the renamed point stays.
        vm.addPoint("s-tempel", own)
        vm.addPoint("s-tempel", found)
        assertEquals(listOf("Nordtor", "Teehaus", "Teestand"), points().map { it.name })
    }

    @Test fun mapShowsOwnPointsAndOffersToAddOne() {
        var add = 0
        rule.setContent { WanderlogPlusTheme { PlaceMapScreen(trip(listOf(own), PlaceDossier(pois = listOf(found))), "s-tempel", onBack = {}, onAddPoint = { add++ }) } }
        rule.onNodeWithText("3 Punkte").assertExists()
        click("place-map-add")
        assertEquals(1, add)
    }
}

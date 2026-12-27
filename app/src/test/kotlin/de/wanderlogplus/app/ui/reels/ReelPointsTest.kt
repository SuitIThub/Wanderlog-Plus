package de.wanderlogplus.app.ui.reels

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import de.wanderlogplus.app.testing.Fixtures
import de.wanderlogplus.app.ui.WanderlogPlusTheme
import de.wanderlogplus.client.GeoPlace
import de.wanderlogplus.client.InMemoryOutbox
import de.wanderlogplus.client.LocalEditor
import de.wanderlogplus.client.TripSnapshot
import de.wanderlogplus.shared.model.EntityCodec
import de.wanderlogplus.shared.model.PlaceDossier
import de.wanderlogplus.shared.model.PlacePoi
import de.wanderlogplus.shared.model.PlacePoint
import de.wanderlogplus.shared.model.PoiKinds
import de.wanderlogplus.shared.model.SavedPlace
import de.wanderlogplus.shared.sync.AiJobInfo
import de.wanderlogplus.shared.sync.EntityType
import de.wanderlogplus.shared.sync.HlcClock
import de.wanderlogplus.shared.sync.InMemoryEntityStore
import de.wanderlogplus.shared.sync.ReelCandidate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w400dp-h2400dp")
class ReelPointsTest {
    @get:Rule val rule = createComposeRule()

    private val view = PlacePoi("Okuno-in", PoiKinds.VIEWPOINT, 35.021, 135.781, "Blick aufs Tal")
    private val gate = PlacePoi("Nordtor", PoiKinds.ENTRANCE, 35.022, 135.782)
    private val lost = PlacePoi("Geheimgang", PoiKinds.HIDDEN, note = "hinter der Glocke")
    private val saved = ReelCandidate("Alter Bergtempel", lat = 35.02, lng = 135.78, onRoute = true, savedPlaceId = "s-tempel", reelPoints = listOf(view, gate, lost))
    private val new = ReelCandidate("Neuer Schrein", lat = 35.03, lng = 135.79, onRoute = true, reelPoints = listOf(view, lost))

    private fun trip(points: List<PlacePoi> = emptyList()) =
        Fixtures.trip().copy(placePoints = points.map { PlacePoint("id-" + it.name, "s-tempel").with(it) })

    private val store = InMemoryEntityStore()
    private val editor = LocalEditor(store, InMemoryOutbox(), HlcClock("dev", now = { 1000L }))

    @Test fun pointsOfASavedPlaceAreTickedOneByOne() {
        var got: List<ReelCandidate>? = null
        val job = AiJobInfo("j", "reel", 0, "DONE", candidates = listOf(saved))
        rule.setContent { WanderlogPlusTheme { ReelJobScreen(job, trip(listOf(gate)), false, { _, _, f -> got = f }, {}, {}) } }
        rule.onNodeWithTag("reel-point-0-0").assertIsOn()
        rule.onNodeWithTag("reel-point-0-1").assertIsOff().assertIsNotEnabled()
        rule.onNodeWithText("schon am Ort").assertExists()
        rule.onNodeWithText("Ohne Position: kommt als Text in die Recherche").assertExists()
        rule.onNodeWithText("2 Punkte übernehmen").assertExists()
        rule.onNodeWithTag("reel-point-0-2").performSemanticsAction(SemanticsActions.OnClick)
        rule.onNodeWithText("1 Punkt übernehmen").assertExists()
        rule.onNodeWithTag("reel-import").performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(listOf(view), got!!.single().reelPoints)
        assertTrue(got!!.single().reelFacts.isEmpty())
    }

    @Test fun aSavedPlaceOnlyMentionedIsNotTicked() {
        val job = AiJobInfo("j", "reel", 0, "DONE", candidates = listOf(new.copy(reelPoints = emptyList()), saved.copy(main = false)))
        rule.setContent { WanderlogPlusTheme { ReelJobScreen(job, trip(), false, { _, _, _ -> }, {}, {}) } }
        rule.onNodeWithText("1 Ort übernehmen").assertExists()
        rule.onNodeWithTag("reel-references").performSemanticsAction(SemanticsActions.OnClick)
        rule.onNodeWithTag("reel-point-1-0").assertIsOff()
    }

    @Test fun pointsWithoutAPositionBecomeFacts() {
        val p = pickedFor(saved.copy(reelFacts = listOf("Montags zu")), facts = false, points = listOf(view, lost))
        assertEquals(listOf("Geheimgang (Versteckte Ecke): hinter der Glocke"), p.reelFacts)
        assertEquals(listOf(view), p.reelPoints)
        assertEquals(p.reelFacts, placeFactItems(emptyList(), listOf(p)).single().facts)
        assertEquals("Montags zu", pickedFor(saved.copy(reelFacts = listOf("Montags zu")), facts = true, points = emptyList()).reelFacts.single())
    }

    @Test fun importAddsPointsBesideTheOldOnes() {
        val snap = trip(listOf(gate))
        val imported = mutableSetOf<String>()
        val vm = ReelsViewModel({ MutableStateFlow<TripSnapshot?>(snap) }, { it(editor, snap) }, { error("no server needed") }, object : ImportedJobs {
            override fun contains(id: String) = id in imported
            override fun add(id: String) { imported += id }
        }, CoroutineScope(SupervisorJob() + Dispatchers.Unconfined))
        vm.import("j", emptyList(), emptyList(), null, listOf(pickedFor(saved, false, listOf(view, gate))))
        assertEquals(setOf(EntityType.PLACE_POINT), store.all().map { it.type }.toSet())
        assertEquals(listOf(view), TripSnapshot.from(store.all()).pointsFor("s-tempel").map { it.poi })
        assertTrue("j" in imported)
        assertEquals("2 Punkte vor Ort hinzugefügt", vm.message.value)
    }

    @Test fun aNewPlaceBringsItsPointsAlong() {
        val c = new.copy(dossier = PlaceDossier(goodToKnow = listOf("Alt"), researchedAt = 5))
        val id = importPicks(editor, listOf(ReelPick(c, null)), null).single()
        val s = EntityCodec.decode<SavedPlace>(store.get(EntityType.SAVED_PLACE, id)!!)
        assertEquals(listOf(view), TripSnapshot.from(store.all()).pointsFor(id).map { it.poi })
        assertEquals(listOf("Alt", "Geheimgang (Versteckte Ecke): hinter der Glocke"), s.dossier!!.goodToKnow)
        assertEquals(1, s.dossier!!.reelFacts.size)
    }

    @Test fun aNewPositionDropsPointsFarFromIt() {
        val moved = withPosition(new, GeoPlace("X", "", 36.0, 136.0))
        assertEquals(0.0, moved.reelPoints.first().lat, 0.0)
        assertEquals(view, withPosition(new, GeoPlace("X", "", 35.0205, 135.7805)).reelPoints.first())
    }

    @Test fun mapAndLabels() {
        val points = reelMapPoints(saved.copy(dossier = PlaceDossier(pois = listOf(view.copy(note = "Recherche")))))
        assertEquals(listOf("Alter Bergtempel", "Okuno-in", "Nordtor"), points.map { it.name })
        assertEquals("1 Ort, 2 Tipps und 1 Punkt übernehmen", importLabel(1, 2, 1))
        assertEquals("0 Orte übernehmen", importLabel(0, 0))
        assertEquals("Der Tipp wird in die Guides übernommen", importMessage(1, 0, 2))
    }
}

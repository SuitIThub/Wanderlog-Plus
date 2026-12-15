package de.wanderlogplus.app.ui.reels

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import de.wanderlogplus.app.testing.Fixtures
import de.wanderlogplus.app.ui.WanderlogPlusTheme
import de.wanderlogplus.app.ui.places.PLACE_POINT_ID
import de.wanderlogplus.shared.model.PlaceDossier
import de.wanderlogplus.shared.model.PlacePoi
import de.wanderlogplus.shared.model.PoiKinds
import de.wanderlogplus.shared.sync.AiJobInfo
import de.wanderlogplus.shared.sync.ReelCandidate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w400dp-h2400dp")
class ReelMapTest {
    @get:Rule val rule = createComposeRule()

    private val placed = ReelCandidate(
        name = "Sunshine 60 Observatory", city = "Tokio", lat = 35.7295, lng = 139.7178, address = "Ikebukuro, Tokyo",
        distanceKm = 3.2, nearestAnchor = "Hotel Gion", onRoute = true,
    )
    private val missing = ReelCandidate(name = "Geheimbar", city = "Tokio", positionIssue = "not_found")

    @Test fun pointsAreThePinAndTheResearchedSpots() {
        assertTrue(reelMapPoints(missing).isEmpty())
        val withPois = placed.copy(
            dossier = PlaceDossier(pois = listOf(PlacePoi("Eingang Nord", PoiKinds.ENTRANCE, 35.73, 139.718), PlacePoi("ohne Lage"))),
        )
        val points = reelMapPoints(withPois)
        assertEquals(listOf(PLACE_POINT_ID, "poi-0"), points.map { it.id })
        assertEquals(35.7295, points.first().lat, 0.0)
        assertEquals(PoiKinds.ENTRANCE, points[1].kind)
    }

    @Test fun eachPlaceWithAPositionHasAMapButtonTheOthersTheSearch() {
        var shown: Int? = null
        var searched: Int? = null
        val job = AiJobInfo("j", "reel", 0, "DONE", candidates = listOf(placed, missing))
        rule.setContent {
            WanderlogPlusTheme {
                ReelJobScreen(
                    job, Fixtures.trip(), imported = false, onImport = { _, _, _ -> }, onOpenPlaces = {}, onBack = {},
                    onFindPosition = { searched = it }, onShowOnMap = { shown = it },
                )
            }
        }
        rule.onNodeWithTag("reel-show-map-1").assertDoesNotExist()
        rule.onNodeWithTag("reel-find-position-0").assertDoesNotExist()
        rule.onNodeWithTag("reel-show-map-0").performSemanticsAction(SemanticsActions.OnClick)
        rule.onNodeWithTag("reel-find-position-1").performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(0, shown)
        assertEquals(1, searched)
    }

    @Test fun mapScreenNamesThePlaceAndOffersToCorrectIt() {
        var change = 0
        rule.setContent { WanderlogPlusTheme { ReelPlaceMapScreen(placed, onBack = {}, onChangePosition = { change++ }) } }
        rule.onNodeWithText("Sunshine 60 Observatory").assertExists()
        rule.onNodeWithTag("reel-map-where").assertTextContains("Ikebukuro, Tokyo · auf der Route · 3,2 km von Hotel Gion")
        rule.onNodeWithTag("reel-map-change").assertTextContains("Falsch? Position ändern").performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(1, change)
    }

    @Test fun mapScreenWithoutPositionOrChangeHidesTheButton() {
        rule.setContent { WanderlogPlusTheme { ReelPlaceMapScreen(missing, onBack = {}) } }
        rule.onNodeWithText("Keine Kartenposition für diesen Ort.").assertExists()
        rule.onNodeWithTag("reel-map-change").assertDoesNotExist()
    }
}

package de.wanderlogplus.app.ui.places

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import de.wanderlogplus.app.testing.Fixtures
import de.wanderlogplus.app.testing.recordScreenshot
import de.wanderlogplus.app.ui.WanderlogPlusTheme
import de.wanderlogplus.app.ui.reels.ReelJobScreen
import de.wanderlogplus.shared.model.PlaceDossier
import de.wanderlogplus.shared.model.PlacePoi
import de.wanderlogplus.shared.model.PlacePoint
import de.wanderlogplus.shared.model.PoiKinds
import de.wanderlogplus.shared.sync.AiJobInfo
import de.wanderlogplus.shared.sync.ReelCandidate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Records the points on site: in the research tab, the sheet to change one, and a reel's points to pick from. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h1100dp-xhdpi")
class PlacePointsScreenshotTest {
    @get:Rule val rule = createComposeRule()

    private val own = PlacePoi("Teestand am Osttor", PoiKinds.FOOD, 35.021, 135.781, "Matcha-Eis, nur bar")
    private val gate = PlacePoi("Nordtor", PoiKinds.ENTRANCE, 35.022, 135.782, "Weniger Andrang")
    private val trip = Fixtures.trip().let { s ->
        val dossier = PlaceDossier(goodToKnow = listOf("Montags geschlossen."), pois = listOf(gate), researchedAt = 1_790_000_000_000)
        s.copy(savedPlaces = s.savedPlaces.map { if (it.id == "s-tempel") it.copy(dossier = dossier) else it }, placePoints = listOf(PlacePoint("pt", "s-tempel").with(own)))
    }

    private fun show(dark: Boolean, content: @Composable () -> Unit) = rule.setContent {
        WanderlogPlusTheme(darkTheme = dark) { Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { content() } }
    }

    private fun research(dark: Boolean) {
        show(dark) {
            PlaceDetailScreen(trip, "s-tempel", onBack = {}, onSaveNote = { _, _ -> }, onSetStatus = { _, _ -> }, points = PointActions({}) { _, _ -> })
        }
        rule.onNodeWithTag("tab-research").performSemanticsAction(SemanticsActions.OnClick)
        rule.onRoot().recordScreenshot("place-points-" + if (dark) "dark" else "light")
    }

    @Test fun researchLight() = research(dark = false)
    @Test fun researchDark() = research(dark = true)

    @Test fun sheetLight() {
        show(false) { PointSheet("Punkt bearbeiten", own, onSave = {}, onDismiss = {}, onDelete = {}) }
        rule.onNodeWithTag("edit-sheet").recordScreenshot("place-point-sheet-light")
    }

    @Test fun reelLight() {
        val c = ReelCandidate(
            "Alter Bergtempel", "Bergstadt", 35.02, 135.78, distanceKm = 0.0, onRoute = true, savedPlaceId = "s-tempel", reelFacts = listOf("Vor 8 Uhr ist es leer."),
            reelPoints = listOf(PlacePoi("Okuno-in", PoiKinds.VIEWPOINT, 35.021, 135.783, "Blick aufs Tal"), own, PlacePoi("Geheimgang", PoiKinds.HIDDEN, note = "hinter der Glocke")),
        )
        show(false) { ReelJobScreen(AiJobInfo("j", "reel", 0, "DONE", summary = "Morgens am Tempel.", candidates = listOf(c)), trip, false, { _, _, _ -> }, {}, {}, onShowOnMap = {}) }
        rule.onRoot().recordScreenshot("reel-points-light")
    }
}

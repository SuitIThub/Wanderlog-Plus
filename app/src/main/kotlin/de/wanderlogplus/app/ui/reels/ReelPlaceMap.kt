package de.wanderlogplus.app.ui.reels

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.wanderlogplus.app.maps.LocalMapsEnabled
import de.wanderlogplus.app.maps.PlaceMapView
import de.wanderlogplus.app.ui.places.PLACE_POINT_ID
import de.wanderlogplus.app.ui.places.PlaceMapPoint
import de.wanderlogplus.shared.model.PlacePoints
import de.wanderlogplus.shared.model.PoiKinds
import de.wanderlogplus.shared.sync.ReelCandidate

/** Full-size map of candidate [index] of a reel analysis. */
const val REEL_MAP_ROUTE = "mehr/reels/{jobId}/karte/{index}"
fun reelMapRoute(jobId: String, index: Int) = "mehr/reels/${android.net.Uri.encode(jobId)}/karte/$index"

/** The candidate as a pin and its points on site, from the reel and from the research; empty without a position. */
fun reelMapPoints(c: ReelCandidate): List<PlaceMapPoint> {
    val lat = c.lat ?: return emptyList()
    val lng = c.lng ?: return emptyList()
    return buildList {
        add(PlaceMapPoint(PLACE_POINT_ID, c.name.ifBlank { "Ort" }, lat, lng, null))
        PlacePoints.all(c.reelPoints, c.dossier).forEachIndexed { i, p ->
            if (p.lat != 0.0 || p.lng != 0.0) add(PlaceMapPoint("poi-$i", p.name, p.lat, p.lng, PoiKinds.normalize(p.kind), p.note))
        }
    }
}

/**
 * Where a place from a reel is: the map with its pin, below the address and how it lies to the route.
 * [onChangePosition] opens the place search to correct it; null hides the button.
 */
@Composable
fun ReelPlaceMapScreen(candidate: ReelCandidate?, onBack: () -> Unit, modifier: Modifier = Modifier, onChangePosition: (() -> Unit)? = null) {
    val points = remember(candidate) { candidate?.let(::reelMapPoints).orEmpty() }
    var focus by rememberSaveable { mutableStateOf<String?>(null) }
    val accent = MaterialTheme.colorScheme.primary
    Column(modifier.fillMaxSize().testTag("reel-map-screen")) {
        Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("reel-map-back")) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück") }
            Text(candidate?.name?.ifBlank { null } ?: "Karte", style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (points.isEmpty()) {
            Text("Keine Kartenposition für diesen Ort.", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Box(Modifier.fillMaxWidth().weight(1f).background(MaterialTheme.colorScheme.surfaceContainerHigh)) {
                if (LocalMapsEnabled.current) {
                    PlaceMapView(points, accent.toArgb(), Modifier.fillMaxSize(), focus = focus, onSelect = { focus = it })
                }
            }
        }
        if (candidate != null) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val where = listOfNotNull(candidate.address?.ifBlank { null } ?: candidate.city, routeLabel(candidate).takeIf { points.isNotEmpty() })
                if (where.isNotEmpty()) {
                    Text(where.joinToString(" · "), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("reel-map-where"))
                }
                onChangePosition?.let {
                    OutlinedButton(onClick = it, modifier = Modifier.fillMaxWidth().testTag("reel-map-change")) {
                        Text(if (points.isEmpty()) "Position suchen" else "Falsch? Position ändern")
                    }
                }
            }
        }
    }
}

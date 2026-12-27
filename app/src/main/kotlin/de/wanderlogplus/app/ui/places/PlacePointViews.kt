package de.wanderlogplus.app.ui.places

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import de.wanderlogplus.app.maps.LatLngD
import de.wanderlogplus.app.ui.LabeledDropdown
import de.wanderlogplus.app.ui.design.EditSheet
import de.wanderlogplus.app.ui.design.SectionLabel
import de.wanderlogplus.app.ui.design.SurfaceCard
import de.wanderlogplus.app.ui.trip.PlaceSearchModel
import de.wanderlogplus.app.ui.trip.PlaceSearchScreen
import de.wanderlogplus.client.GeoPlace
import de.wanderlogplus.client.TripSnapshot
import de.wanderlogplus.shared.model.PlaceCategory
import de.wanderlogplus.shared.model.PlaceDossier
import de.wanderlogplus.shared.model.PlacePoi
import de.wanderlogplus.shared.model.PlacePoint
import de.wanderlogplus.shared.model.PlacePoints
import de.wanderlogplus.shared.model.PoiKinds

/** Place search to add a point on site to a saved place. */
const val PLACE_POINT_ROUTE = "orte/place/{savedPlaceId}/punkt"
fun placePointRoute(savedPlaceId: String) = "orte/place/${android.net.Uri.encode(savedPlaceId)}/punkt"

/** Own points on site: [onAdd] opens the search (null hides the button), [onChange] replaces a point (null: deletes it). */
data class PointActions(val onAdd: (() -> Unit)?, val onChange: (old: PlacePoint, new: PlacePoi?) -> Unit)

/** The kind a searched place most likely is as a point; changeable before saving. */
fun pointKindOf(p: GeoPlace): String = when {
    p.osmKey == "railway" || p.osmKey == "public_transport" || p.osmValue == "bus_stop" -> PoiKinds.STATION
    p.osmValue == "parking" -> PoiKinds.PARKING
    p.osmValue == "viewpoint" -> PoiKinds.VIEWPOINT
    p.category == PlaceCategory.FOOD -> PoiKinds.FOOD
    else -> PoiKinds.OTHER
}

/** Where the search for a point starts: at the place, else in the middle of its region; null when neither is known. */
fun pointSearchStart(snapshot: TripSnapshot, savedPlaceId: String): LatLngD? {
    val saved = snapshot.savedPlaces.firstOrNull { it.id == savedPlaceId } ?: return null
    snapshot.places[saved.placeId]?.takeIf { !(it.lat == 0.0 && it.lng == 0.0) }?.let { return LatLngD(it.lat, it.lng) }
    val centres = regionCentres(snapshot)
    return saved.regionId?.let { centres[it] } ?: centres.values.firstOrNull()
}

private fun pointLine(p: PlacePoi) =
    poiSymbol(p.kind) + " " + p.name + " (" + PoiKinds.label(p.kind) + ")" + p.note.takeIf { it.isNotBlank() }?.let { " – $it" }.orEmpty()

/**
 * "Punkte vor Ort" of a place: the own ones (with ✎ to change or delete them) and the research's, below them
 * "Punkt hinzufügen". Shows nothing when there is neither a point nor a way to add one.
 */
@Composable
internal fun PlacePointsSection(own: List<PlacePoint>, dossier: PlaceDossier?, accent: Color, actions: PointActions?) {
    val researched = remember(own, dossier) { PlacePoints.researched(own.map { it.poi }, dossier) }
    if (own.isEmpty() && researched.isEmpty() && actions?.onAdd == null) return
    var editing by remember { mutableStateOf<PlacePoint?>(null) }
    SectionLabel("Punkte vor Ort", color = accent)
    if (own.isNotEmpty() || researched.isNotEmpty()) {
        SurfaceCard {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                own.forEachIndexed { i, p ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PointLine(p.poi, accent, Modifier.weight(1f))
                        if (actions != null) {
                            IconButton(onClick = { editing = p }, modifier = Modifier.testTag("point-edit-$i")) {
                                Icon(Icons.Filled.Edit, contentDescription = "„${p.name}“ bearbeiten", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                researched.forEach { PointLine(it, accent) }
            }
        }
    }
    actions?.onAdd?.let { add ->
        TextButton(onClick = add, modifier = Modifier.testTag("point-add")) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.padding(end = 6.dp).size(18.dp))
            Text("Punkt hinzufügen")
        }
    }
    editing?.let { p ->
        PointSheet(
            "Punkt bearbeiten", p.poi,
            onSave = { new -> editing = null; if (new != p.poi) actions?.onChange?.invoke(p, new) },
            onDismiss = { editing = null },
            onDelete = { editing = null; actions?.onChange?.invoke(p, null) },
        )
    }
}

@Composable
private fun PointLine(p: PlacePoi, accent: Color, modifier: Modifier = Modifier) {
    Row(modifier) {
        Text("•", color = accent, modifier = Modifier.padding(end = 8.dp))
        Text(pointLine(p), style = MaterialTheme.typography.bodyMedium)
    }
}

/**
 * Name, kind and note of a point; the position stays. [onDelete] (second tap confirms) only for existing points.
 * Tags: `point-name`, `point-kind`, `point-note`, `point-save`, `point-delete`.
 */
@Composable
internal fun PointSheet(title: String, point: PlacePoi, onSave: (PlacePoi) -> Unit, onDismiss: () -> Unit, onDelete: (() -> Unit)? = null) {
    var name by rememberSaveable(point.name) { mutableStateOf(point.name) }
    var kind by rememberSaveable(point.name) { mutableStateOf(PoiKinds.normalize(point.kind)) }
    var note by rememberSaveable(point.name) { mutableStateOf(point.note) }
    var confirmDelete by remember { mutableStateOf(false) }
    EditSheet(title, onDismiss) {
        OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("point-name"))
        LabeledDropdown(
            tag = "point-kind",
            label = "Art",
            value = PoiKinds.label(kind),
            options = PoiKinds.LABELS.map { (k, l) -> k to poiSymbol(k) + " " + l },
            onSelect = { kind = it },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(note, { note = it }, label = { Text("Notiz (optional)") }, minLines = 2, modifier = Modifier.fillMaxWidth().testTag("point-note"))
        Button(
            onClick = { onSave(point.copy(name = name.trim(), kind = kind, note = note.trim())) },
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth().testTag("point-save"),
        ) { Text("Speichern") }
        onDelete?.let { delete ->
            TextButton(onClick = { if (confirmDelete) delete() else confirmDelete = true }, modifier = Modifier.fillMaxWidth().testTag("point-delete")) {
                Text(if (confirmDelete) "Wirklich löschen?" else "Löschen", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/** Search or pick a spot on the map, then name it: a new point on site; [onSave] gets it. */
@Composable
fun PlacePointAddScreen(model: PlaceSearchModel, start: LatLngD?, onSave: (PlacePoi) -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier) {
    var picked by remember { mutableStateOf<GeoPlace?>(null) }
    PlaceSearchScreen(model = model, start = start, addLabel = "Als Punkt hinzufügen", onAdd = { picked = it }, onBack = onBack, modifier = modifier)
    picked?.let { p ->
        PointSheet("Neuer Punkt vor Ort", PlacePoi(p.name, pointKindOf(p), p.lat, p.lng), onSave = { picked = null; onSave(it) }, onDismiss = { picked = null })
    }
}

package de.wanderlogplus.shared.model

import de.wanderlogplus.shared.query.PlaceMatch
import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * An own point on site of a saved place, added by hand or taken over from a reel. A record of its own, so points that
 * both phones add to one place at the same time all stay.
 */
@Serializable
data class PlacePoint(
    val id: String,
    val savedPlaceId: String = "",
    val name: String = "",
    /** A [PoiKinds] key. */
    val kind: String = PoiKinds.OTHER,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val note: String = "",
) {
    val poi: PlacePoi get() = PlacePoi(name, kind, lat, lng, note)

    /** This point with the name, kind, position and note of [p]. */
    fun with(p: PlacePoi): PlacePoint = copy(name = p.name, kind = p.kind, lat = p.lat, lng = p.lng, note = p.note)
}

/**
 * The points on site of a place come from two sources: the travellers' own ones ([PlacePoint]) and the research's
 * ([PlaceDossier.pois]). A new research replaces only its own.
 */
object PlacePoints {
    /** The id of a new point: the same point (name and position) added on two phones is one. */
    fun id(savedPlaceId: String, p: PlacePoi): String =
        UUID.nameUUIDFromBytes("point:$savedPlaceId:${nameKey(p.name).ifEmpty { p.name }}:${p.lat}:${p.lng}".toByteArray()).toString()

    /** The own points of a saved place, by name. */
    fun of(savedPlaceId: String, all: List<PlacePoint>): List<PlacePoint> =
        all.filter { it.savedPlaceId == savedPlaceId }.sortedWith(compareBy({ it.name.lowercase() }, { it.id }))

    /** Two points of the same kind this close are one spot under two names (the same map entry). */
    private const val SAME_SPOT_KM = 0.005

    fun hasPosition(p: PlacePoi): Boolean = !(p.lat == 0.0 && p.lng == 0.0)

    private fun nameKey(s: String) = s.lowercase().filter { it.isLetterOrDigit() }

    /** The same point: the same name (ignoring case, spaces and punctuation), or the same kind at the same spot. */
    fun same(a: PlacePoi, b: PlacePoi): Boolean {
        val n = nameKey(a.name)
        if (n.isNotEmpty() && n == nameKey(b.name)) return true
        return hasPosition(a) && hasPosition(b) && PoiKinds.normalize(a.kind) == PoiKinds.normalize(b.kind) &&
            PlaceMatch.distanceKm(a.lat, a.lng, b.lat, b.lng) <= SAME_SPOT_KM
    }

    /** [own] with those of [new] that are not there yet. */
    fun add(own: List<PlacePoi>, new: List<PlacePoi>): List<PlacePoi> =
        new.fold(own) { all, p -> if (all.any { same(it, p) }) all else all + p }

    /** What the research found and the travellers do not have themselves. */
    fun researched(own: List<PlacePoi>, dossier: PlaceDossier?): List<PlacePoi> =
        dossier?.pois.orEmpty().filter { r -> own.none { same(it, r) } }

    /** Every point of a place, the own ones first. */
    fun all(own: List<PlacePoi>, dossier: PlaceDossier?): List<PlacePoi> = own + researched(own, dossier)

    /** The point as one sentence, for a point without a position: "Geheimer Aussichtspunkt (Aussichtspunkt): hinter dem Tor". */
    fun text(p: PlacePoi): String = p.name + " (" + PoiKinds.label(PoiKinds.normalize(p.kind)) + ")" + p.note.takeIf { it.isNotBlank() }?.let { ": $it" }.orEmpty()
}

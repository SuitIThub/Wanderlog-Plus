package de.wanderlogplus.shared.model

import de.wanderlogplus.shared.query.PlaceMatch

/**
 * The points on site of a place come from two sources: the travellers' own ones ([SavedPlace.points], added by hand or
 * taken over from a reel) and the research's ([PlaceDossier.pois]). A new research replaces only its own.
 */
object PlacePoints {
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

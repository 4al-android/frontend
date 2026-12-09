package fr.coloc.app.ui.map

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.ColocDetail
import fr.coloc.app.data.model.GeoPoint
import fr.coloc.app.data.model.MapCluster
import fr.coloc.app.data.model.MapColoc
import fr.coloc.app.data.model.MapResults
import fr.coloc.app.data.model.Neighborhood
import java.util.Locale
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt

internal data class MapUiState(
    val home: GeoPoint? = null,
    val results: MapResults = MapResults(),
    val query: String = "",
    val suggestions: List<Neighborhood> = emptyList(),
    val selectedId: String? = null,
    val sheet: ColocSheetState? = null,
    val error: String? = null,
)

internal data class ColocSheetState(
    val id: String,
    val title: String,
    val subtitle: String,
    val membersLabel: String,
    val roomsLabel: String,
    val hasRooms: Boolean,
    val rentLabel: String?,
    val initials: List<String>,
    val photos: List<String?> = emptyList(),
    val namesLabel: String,
    val description: String?,
)

internal fun colocSheetState(detail: ColocDetail) = ColocSheetState(
    id = detail.id,
    title = detail.name,
    subtitle = listOfNotNull(detail.neighborhood, detail.city, detail.distanceMeters?.let(::distanceLabel)).joinToString(" · "),
    membersLabel = membersLabel(detail.membersCount),
    roomsLabel = roomsLabel(detail.roomsAvailable),
    hasRooms = detail.roomsAvailable > 0,
    rentLabel = detail.rentCents?.let { AppText.get(R.string.map_rent, (it / 100.0).roundToInt()) },
    initials = detail.memberNames.take(4).map { it.take(2).uppercase(Locale.FRANCE) },
    photos = detail.memberPhotos.take(4),
    namesLabel = namesLabel(detail.memberNames, detail.membersCount),
    description = detail.description?.takeIf { it.isNotBlank() },
)

internal fun distanceLabel(meters: Double): String =
    if (meters < 1000) AppText.get(R.string.map_distance_m, (meters / 10).roundToInt() * 10)
    else AppText.get(R.string.map_distance_km, String.format(Locale.FRANCE, "%.1f", meters / 1000))

internal fun membersLabel(count: Int) =
    if (count == 1) AppText.get(R.string.map_colocs_one) else AppText.get(R.string.colocs_count, count)

internal fun roomsLabel(count: Int) = when (count) {
    0 -> AppText.get(R.string.map_rooms_full)
    1 -> AppText.get(R.string.map_rooms_one)
    else -> AppText.get(R.string.map_rooms_many, count)
}

internal fun namesLabel(names: List<String>, total: Int): String {
    val shown = names.take(3)
    val others = maxOf(total, names.size) - shown.size
    return when {
        shown.isEmpty() -> ""
        others > 0 -> AppText.get(
            if (others == 1) R.string.names_and_others_one else R.string.names_and_others_many, shown.joinToString(", "), others,
        )
        shown.size == 1 -> shown.single()
        else -> AppText.get(R.string.names_and, shown.dropLast(1).joinToString(", "), shown.last())
    }
}


private const val WORLD_DP = 512.0

internal const val MARKER_SPACING_DP = 110.0

internal fun groupNearby(results: MapResults, zoom: Int): MapResults {
    val degreesPerDp = 360.0 / (WORLD_DP * 2.0.pow(zoom))
    val groups = mutableListOf<MutableList<MapColoc>>()
    results.colocs.forEach { coloc ->
        val group = groups.firstOrNull { screenDistanceDp(it.first().position, coloc.position, degreesPerDp) < MARKER_SPACING_DP }
        if (group != null) group += coloc else groups += mutableListOf(coloc)
    }
    val (alone, crowded) = groups.partition { it.size == 1 }
    return MapResults(
        colocs = alone.flatten(),
        clusters = results.clusters + crowded.map { group ->
            MapCluster(GeoPoint(group.map { it.position.latitude }.average(), group.map { it.position.longitude }.average()), group.size)
        },
    )
}

private fun screenDistanceDp(a: GeoPoint, b: GeoPoint, degreesPerDp: Double): Double {
    val dx = (a.longitude - b.longitude) / degreesPerDp
    val dy = (a.latitude - b.latitude) / (degreesPerDp * cos(Math.toRadians(a.latitude)))
    return hypot(dx, dy)
}

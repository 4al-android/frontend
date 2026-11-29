package fr.coloc.app.ui.map

import fr.coloc.app.data.model.ColocDetail
import fr.coloc.app.data.model.GeoPoint
import fr.coloc.app.data.model.MapFilter
import fr.coloc.app.data.model.MapResults
import fr.coloc.app.data.model.Neighborhood
import fr.coloc.app.data.repository.MapRepository
import java.util.Locale
import kotlin.math.roundToInt

internal data class MapUiState(
    val home: GeoPoint? = null,
    val results: MapResults = MapResults(),
    val filters: Set<MapFilter> = emptySet(),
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
    val namesLabel: String,
    val description: String?,
    val isFavorite: Boolean,
    val joinPending: Boolean,
)

internal fun colocSheetState(detail: ColocDetail) = ColocSheetState(
    id = detail.id,
    title = detail.name,
    subtitle = listOfNotNull(detail.neighborhood, detail.city, detail.distanceMeters?.let(::distanceLabel)).joinToString(" · "),
    membersLabel = membersLabel(detail.membersCount),
    roomsLabel = roomsLabel(detail.roomsAvailable),
    hasRooms = detail.roomsAvailable > 0,
    rentLabel = detail.rentCents?.let { "~ ${(it / 100.0).roundToInt()} € / mois" },
    initials = detail.memberNames.take(4).map { it.take(2).uppercase(Locale.FRANCE) },
    namesLabel = namesLabel(detail.memberNames, detail.membersCount),
    description = detail.description?.takeIf { it.isNotBlank() },
    isFavorite = detail.isFavorite,
    joinPending = detail.joinStatus == "pending",
)

internal fun distanceLabel(meters: Double): String =
    if (meters < 1000) "à ${(meters / 10).roundToInt() * 10} m"
    else "à ${String.format(Locale.FRANCE, "%.1f", meters / 1000)} km"

internal fun membersLabel(count: Int) = if (count == 1) "1 coloc" else "$count colocs"

internal fun roomsLabel(count: Int) = when (count) {
    0 -> "Complet"
    1 -> "1 chambre libre"
    else -> "$count chambres libres"
}

internal fun namesLabel(names: List<String>, total: Int): String {
    val shown = names.take(3)
    val others = maxOf(total, names.size) - shown.size
    return when {
        shown.isEmpty() -> ""
        others > 0 -> "${shown.joinToString(", ")} et $others ${if (others == 1) "autre" else "autres"}"
        shown.size == 1 -> shown.single()
        else -> "${shown.dropLast(1).joinToString(", ")} et ${shown.last()}"
    }
}

internal fun filterLabel(filter: MapFilter) = when (filter) {
    MapFilter.ROOMS_AVAILABLE -> "Chambre dispo"
    MapFilter.SMALL_COLOC -> "${MapRepository.SMALL_COLOC_MIN} – ${MapRepository.SMALL_COLOC_MAX} colocs"
    MapFilter.BUDGET -> "< ${MapRepository.BUDGET_MAX_CENTS / 100} €"
}

package fr.coloc.app.data.repository

import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.remote.api.WidgetsApi

internal suspend fun WidgetsApi.nearbyCard(cid: String): WidgetContent {
    val location = mapDetail(cid)
    val point = location.publicLocation ?: location.location ?: return WidgetContent(note = "Position indisponible.")
    val counts = nearby(point.latitude, point.longitude)
    return WidgetContent(
        value = if (counts.colocationsCount == 1) "1 coloc" else "${counts.colocationsCount} colocs",
        note = if (counts.roomsAvailableCount == 1) "1 chambre libre" else "${counts.roomsAvailableCount} chambres libres",
    )
}

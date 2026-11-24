package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable internal data class WidgetMapDetail(val publicLocation: WidgetPosition? = null, val location: WidgetPosition? = null)
@Serializable internal data class WidgetPosition(val latitude: Double, val longitude: Double)
@Serializable internal data class NearbyWidgetDto(val colocationsCount: Int, val roomsAvailableCount: Int)

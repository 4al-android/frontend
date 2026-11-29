package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GeoPointDto(val latitude: Double, val longitude: Double)

@Serializable
internal data class MapResultDto(
    val clusters: List<MapClusterDto> = emptyList(),
    val items: List<MapItemDto> = emptyList(),
)

@Serializable
internal data class MapClusterDto(val lat: Double, val lng: Double, val count: Int)

@Serializable
internal data class MapItemDto(
    val id: String,
    val name: String,
    val city: String,
    val neighborhood: String? = null,
    val membersCount: Int,
    val roomsAvailable: Int,
    val rentEstimateCents: Int? = null,
    val distanceM: Double? = null,
    val publicLocation: GeoPointDto,
)

@Serializable
internal data class MapDetailDto(
    val id: String,
    val name: String,
    val city: String,
    val neighborhood: String? = null,
    val description: String? = null,
    val membersCount: Int,
    val maxMembers: Int,
    val roomsAvailable: Int,
    val rentEstimateCents: Int? = null,
    val distanceM: Double? = null,
    val publicLocation: GeoPointDto,
    val members: List<PublicMemberDto> = emptyList(),
    val isFavorite: Boolean = false,
    val myJoinRequestStatus: String? = null,
)

@Serializable
internal data class PublicMemberDto(val firstName: String, val avatarUrl: String? = null)

@Serializable
internal data class NeighborhoodHitDto(
    val id: String,
    val name: String,
    val city: String,
    val centroid: GeoPointDto,
)

@Serializable
internal data class JoinRequestInput(val message: String)

@Serializable
internal data class ColocationLocationDto(
    val location: GeoPointDto? = null,
    val publicLocation: GeoPointDto? = null,
)

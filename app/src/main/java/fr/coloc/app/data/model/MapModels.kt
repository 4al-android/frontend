package fr.coloc.app.data.model

data class GeoPoint(val latitude: Double, val longitude: Double)

data class MapArea(val west: Double, val south: Double, val east: Double, val north: Double, val zoom: Int)

enum class MapFilter { ROOMS_AVAILABLE, SMALL_COLOC, BUDGET }

data class MapColoc(
    val id: String,
    val name: String,
    val position: GeoPoint,
    val membersCount: Int,
    val roomsAvailable: Int,
)

data class MapCluster(val position: GeoPoint, val count: Int)

data class MapResults(val colocs: List<MapColoc> = emptyList(), val clusters: List<MapCluster> = emptyList())

data class ColocDetail(
    val id: String,
    val name: String,
    val city: String,
    val neighborhood: String?,
    val description: String?,
    val distanceMeters: Double?,
    val membersCount: Int,
    val roomsAvailable: Int,
    val rentCents: Int?,
    val memberNames: List<String>,
    val isFavorite: Boolean,
    val joinStatus: String?,
)

data class Neighborhood(val name: String, val city: String, val center: GeoPoint)

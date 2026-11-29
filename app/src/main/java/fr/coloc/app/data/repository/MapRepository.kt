package fr.coloc.app.data.repository

import fr.coloc.app.data.model.ColocDetail
import fr.coloc.app.data.model.GeoPoint
import fr.coloc.app.data.model.MapArea
import fr.coloc.app.data.model.MapCluster
import fr.coloc.app.data.model.MapColoc
import fr.coloc.app.data.model.MapFilter
import fr.coloc.app.data.model.MapResults
import fr.coloc.app.data.model.Neighborhood
import fr.coloc.app.data.remote.api.MapApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.GeoPointDto
import fr.coloc.app.data.remote.dto.JoinRequestInput

internal class MapRepository(private val api: MapApi, private val me: MeApi) {

    suspend fun search(area: MapArea, filters: Set<MapFilter>, from: GeoPoint?): Result<MapResults> = apiCall {
        val small = MapFilter.SMALL_COLOC in filters
        val result = api.search(
            bbox = "${area.west},${area.south},${area.east},${area.north}",
            zoom = area.zoom,
            lat = from?.latitude,
            lng = from?.longitude,
            roomsAvailable = true.takeIf { MapFilter.ROOMS_AVAILABLE in filters },
            membersMin = SMALL_COLOC_MIN.takeIf { small },
            membersMax = SMALL_COLOC_MAX.takeIf { small },
            rentMaxCents = BUDGET_MAX_CENTS.takeIf { MapFilter.BUDGET in filters },
        )
        MapResults(
            colocs = result.items.map { MapColoc(it.id, it.name, it.publicLocation.toModel(), it.membersCount, it.roomsAvailable) },
            clusters = result.clusters.map { MapCluster(GeoPoint(it.lat, it.lng), it.count) },
        )
    }

    suspend fun detail(colocationId: String, from: GeoPoint?): Result<ColocDetail> = apiCall {
        val dto = api.detail(colocationId, from?.latitude, from?.longitude)
        ColocDetail(
            id = dto.id,
            name = dto.name,
            city = dto.city,
            neighborhood = dto.neighborhood,
            description = dto.description,
            distanceMeters = dto.distanceM,
            membersCount = dto.membersCount,
            roomsAvailable = dto.roomsAvailable,
            rentCents = dto.rentEstimateCents,
            memberNames = dto.members.map { it.firstName },
            isFavorite = dto.isFavorite,
            joinStatus = dto.myJoinRequestStatus,
        )
    }

    suspend fun setFavorite(colocationId: String, favorite: Boolean): Result<Unit> = apiCall {
        if (favorite) api.addFavorite(colocationId) else api.removeFavorite(colocationId)
    }

    suspend fun requestJoin(colocationId: String, message: String): Result<Unit> = apiCall {
        api.requestJoin(colocationId, JoinRequestInput(message))
        Unit
    }

    suspend fun neighborhoods(query: String): Result<List<Neighborhood>> = apiCall {
        api.neighborhoods(query).map { Neighborhood(it.name, it.city, it.centroid.toModel()) }
    }

    suspend fun myHome(): Result<GeoPoint?> = apiCall {
        val id = me.getMe().colocation?.id ?: return@apiCall null
        api.colocation(id).let { it.location ?: it.publicLocation }?.toModel()
    }

    private fun GeoPointDto.toModel() = GeoPoint(latitude, longitude)

    companion object {
        const val SMALL_COLOC_MIN = 2
        const val SMALL_COLOC_MAX = 4
        const val BUDGET_MAX_CENTS = 70_000
    }
}

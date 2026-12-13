package fr.coloc.app.data.repository

import fr.coloc.app.data.model.ColocDetail
import fr.coloc.app.data.model.GeoPoint
import fr.coloc.app.data.model.MapArea
import fr.coloc.app.data.model.MapCluster
import fr.coloc.app.data.model.MapColoc
import fr.coloc.app.data.model.MapResults
import fr.coloc.app.data.model.Neighborhood
import fr.coloc.app.data.remote.api.MapApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.GeoPointDto

internal class MapRepository(private val api: MapApi, private val me: MeApi) {

    suspend fun search(area: MapArea, from: GeoPoint?): Result<MapResults> = apiCall {
        val result = api.search(
            bbox = "${area.west},${area.south},${area.east},${area.north}",
            zoom = area.zoom,
            lat = from?.latitude,
            lng = from?.longitude,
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
            memberPhotos = dto.members.map { it.avatarUrl?.let(::mediaUrl) },
        )
    }

    suspend fun neighborhoods(query: String): Result<List<Neighborhood>> = apiCall {
        api.neighborhoods(query).map { Neighborhood(it.name, it.city, it.centroid.toModel()) }
    }

    suspend fun myHome(): Result<GeoPoint?> = apiCall {
        val id = me.getMe().colocation?.id ?: return@apiCall null
        api.colocation(id).let { it.location ?: it.publicLocation }?.toModel()
    }

    private fun GeoPointDto.toModel() = GeoPoint(latitude, longitude)
}

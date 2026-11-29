package fr.coloc.app.domain.usecase

import fr.coloc.app.data.model.ColocDetail
import fr.coloc.app.data.model.GeoPoint
import fr.coloc.app.data.model.MapArea
import fr.coloc.app.data.model.MapFilter
import fr.coloc.app.data.model.MapResults
import fr.coloc.app.data.model.Neighborhood
import fr.coloc.app.data.repository.MapRepository

internal class SearchMapUseCase(private val map: MapRepository) {
    suspend operator fun invoke(area: MapArea, filters: Set<MapFilter>, from: GeoPoint?): Result<MapResults> =
        map.search(area, filters, from)
}

internal class LoadColocDetailUseCase(private val map: MapRepository) {
    suspend operator fun invoke(colocationId: String, from: GeoPoint?): Result<ColocDetail> = map.detail(colocationId, from)
}

internal class SetFavoriteUseCase(private val map: MapRepository) {
    suspend operator fun invoke(colocationId: String, favorite: Boolean): Result<Unit> = map.setFavorite(colocationId, favorite)
}

internal class RequestJoinUseCase(private val map: MapRepository) {
    suspend operator fun invoke(colocationId: String, message: String): Result<Unit> = map.requestJoin(colocationId, message)
}

internal class SearchNeighborhoodsUseCase(private val map: MapRepository) {
    suspend operator fun invoke(query: String): Result<List<Neighborhood>> = map.neighborhoods(query)
}

internal class LoadMyHomeUseCase(private val map: MapRepository) {
    suspend operator fun invoke(): Result<GeoPoint?> = map.myHome()
}

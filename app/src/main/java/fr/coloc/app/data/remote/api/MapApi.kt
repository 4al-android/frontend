package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.ColocationLocationDto
import fr.coloc.app.data.remote.dto.MapDetailDto
import fr.coloc.app.data.remote.dto.MapResultDto
import fr.coloc.app.data.remote.dto.NeighborhoodHitDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

internal interface MapApi {
    @GET("map/colocations")
    suspend fun search(
        @Query("bbox") bbox: String,
        @Query("zoom") zoom: Int,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
    ): MapResultDto

    @GET("map/colocations/{cid}")
    suspend fun detail(
        @Path("cid") colocationId: String,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
    ): MapDetailDto

    @GET("map/neighborhoods")
    suspend fun neighborhoods(@Query("q") query: String, @Query("limit") limit: Int = 5): List<NeighborhoodHitDto>

    @GET("colocations/{cid}")
    suspend fun colocation(@Path("cid") colocationId: String): ColocationLocationDto
}

package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.ColocationLocationDto
import fr.coloc.app.data.remote.dto.JoinRequestInput
import fr.coloc.app.data.remote.dto.MapDetailDto
import fr.coloc.app.data.remote.dto.MapResultDto
import fr.coloc.app.data.remote.dto.NeighborhoodHitDto
import kotlinx.serialization.json.JsonObject
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

internal interface MapApi {
    @GET("map/colocations")
    suspend fun search(
        @Query("bbox") bbox: String,
        @Query("zoom") zoom: Int,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("rooms_available") roomsAvailable: Boolean? = null,
        @Query("members_min") membersMin: Int? = null,
        @Query("members_max") membersMax: Int? = null,
        @Query("rent_max_cents") rentMaxCents: Int? = null,
    ): MapResultDto

    @GET("map/colocations/{cid}")
    suspend fun detail(
        @Path("cid") colocationId: String,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
    ): MapDetailDto

    @GET("map/neighborhoods")
    suspend fun neighborhoods(@Query("q") query: String, @Query("limit") limit: Int = 5): List<NeighborhoodHitDto>

    @PUT("me/favorites/{cid}")
    suspend fun addFavorite(@Path("cid") colocationId: String, @Body body: JsonObject = JsonObject(emptyMap()))

    @DELETE("me/favorites/{cid}")
    suspend fun removeFavorite(@Path("cid") colocationId: String)

    @POST("map/colocations/{cid}/join-requests")
    suspend fun requestJoin(@Path("cid") colocationId: String, @Body body: JoinRequestInput): JsonObject

    @GET("colocations/{cid}")
    suspend fun colocation(@Path("cid") colocationId: String): ColocationLocationDto
}

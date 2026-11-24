package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.*
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Path

internal interface WidgetsApi {
    @GET("colocations/{cid}") suspend fun mapDetail(@Path("cid") cid: String): WidgetMapDetail
    @GET("widgets/nearby") suspend fun nearby(@Query("lat") lat: Double, @Query("lng") lng: Double): NearbyWidgetDto
}

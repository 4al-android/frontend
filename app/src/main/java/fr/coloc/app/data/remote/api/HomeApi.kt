package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.FeedPageDto
import fr.coloc.app.data.remote.dto.HomeViewDto
import fr.coloc.app.data.remote.dto.ThanksCountDto
import kotlinx.serialization.json.JsonObject
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

internal interface HomeApi {
    @GET("colocations/{cid}/home")
    suspend fun home(
        @Path("cid") colocationId: String,
        @Query("tz") timezone: String? = null,
    ): HomeViewDto

    @GET("colocations/{cid}/feed")
    suspend fun feed(
        @Path("cid") colocationId: String,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null,
    ): FeedPageDto

    @POST("colocations/{cid}/feed/{id}/reactions")
    suspend fun react(
        @Path("cid") colocationId: String,
        @Path("id") eventId: String,
        @Body body: JsonObject = JsonObject(emptyMap()),
    ): ThanksCountDto

    @DELETE("colocations/{cid}/feed/{id}/reactions")
    suspend fun deleteReaction(
        @Path("cid") colocationId: String,
        @Path("id") eventId: String,
    ): ThanksCountDto
}

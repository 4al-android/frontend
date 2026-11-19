package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.AdjustInputDto
import fr.coloc.app.data.remote.dto.FridgeCreateInputDto
import fr.coloc.app.data.remote.dto.FridgeItemDto
import fr.coloc.app.data.remote.dto.FridgePageDto
import fr.coloc.app.data.remote.dto.FridgePatchInputDto
import fr.coloc.app.data.remote.dto.FridgeSummaryDto
import fr.coloc.app.data.remote.dto.ShoppingItemDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

internal interface FridgeApi {
    @GET("colocations/{cid}/fridge/items")
    suspend fun items(
        @Path("cid") colocationId: String,
        @Query("scope") scope: String? = null,
        @Query("q") query: String? = null,
        @Query("sort") sort: String? = null,
        @Query("limit") limit: Int = 100,
        @Query("cursor") cursor: String? = null,
    ): FridgePageDto

    @GET("colocations/{cid}/fridge/summary")
    suspend fun summary(
        @Path("cid") colocationId: String,
        @Query("scope") scope: String? = null,
    ): FridgeSummaryDto

    @GET("colocations/{cid}/fridge/expiring")
    suspend fun expiring(
        @Path("cid") colocationId: String,
        @Query("days") days: Int? = null,
        @Query("scope") scope: String? = null,
    ): List<FridgeItemDto>

    @POST("colocations/{cid}/fridge/items")
    suspend fun add(
        @Path("cid") colocationId: String,
        @Body body: FridgeCreateInputDto,
    ): FridgeItemDto

    @PATCH("colocations/{cid}/fridge/items/{id}")
    suspend fun patch(
        @Path("cid") colocationId: String,
        @Path("id") id: String,
        @Body body: FridgePatchInputDto,
    ): FridgeItemDto

    @POST("colocations/{cid}/fridge/items/{id}/adjust")
    suspend fun adjust(
        @Path("cid") colocationId: String,
        @Path("id") id: String,
        @Body body: AdjustInputDto,
    ): FridgeItemDto

    @POST("colocations/{cid}/fridge/items/{id}/consume")
    suspend fun consume(
        @Path("cid") colocationId: String,
        @Path("id") id: String,
    ): FridgeItemDto

    @DELETE("colocations/{cid}/fridge/items/{id}")
    suspend fun delete(
        @Path("cid") colocationId: String,
        @Path("id") id: String,
    ): Response<Unit>

    @POST("colocations/{cid}/fridge/items/{id}/restock")
    suspend fun restock(
        @Path("cid") colocationId: String,
        @Path("id") id: String,
    ): ShoppingItemDto
}

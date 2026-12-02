package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.FridgeItemDto
import fr.coloc.app.data.remote.dto.ProductDto
import fr.coloc.app.data.remote.dto.ShoppingCheckoutInput
import fr.coloc.app.data.remote.dto.ShoppingCheckoutResult
import fr.coloc.app.data.remote.dto.ShoppingCreateInput
import fr.coloc.app.data.remote.dto.ShoppingItemDto
import fr.coloc.app.data.remote.dto.ShoppingListDto
import fr.coloc.app.data.remote.dto.ToFridgeInput
import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

internal interface CoursesApi {
    @GET("colocations/{cid}/shopping/items")
    suspend fun list(
        @Path("cid") colocationId: String,
        @Query("limit") limit: Int = 100,
        @Query("cursor") cursor: String? = null,
    ): ShoppingListDto

    @POST("colocations/{cid}/shopping/items")
    suspend fun add(@Path("cid") colocationId: String, @Body body: ShoppingCreateInput): ShoppingItemDto

    @POST("colocations/{cid}/shopping/items/{id}/check")
    suspend fun check(
        @Path("cid") colocationId: String,
        @Path("id") id: String,
        @Body body: JsonObject = JsonObject(emptyMap()),
    ): ShoppingItemDto

    @POST("colocations/{cid}/shopping/items/{id}/uncheck")
    suspend fun uncheck(@Path("cid") colocationId: String, @Path("id") id: String): ShoppingItemDto

    @DELETE("colocations/{cid}/shopping/items/{id}")
    suspend fun delete(@Path("cid") colocationId: String, @Path("id") id: String): Response<Unit>

    @POST("colocations/{cid}/shopping/items/{id}/to-fridge")
    suspend fun toFridge(
        @Path("cid") colocationId: String,
        @Path("id") id: String,
        @Body body: ToFridgeInput = ToFridgeInput(),
    ): FridgeItemDto

    @GET("products/barcode/{ean}")
    suspend fun byBarcode(@Path("ean") ean: String): ProductDto

    @POST("colocations/{cid}/shopping/checkout")
    suspend fun checkout(
        @Path("cid") colocationId: String,
        @Body body: ShoppingCheckoutInput,
    ): ShoppingCheckoutResult
}

package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.*
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Path

internal interface WidgetsApi {
    @GET("colocations/{cid}/widgets/next-task") suspend fun nextTask(@Path("cid") cid: String): NextTaskWidgetDto
    @GET("colocations/{cid}") suspend fun mapDetail(@Path("cid") cid: String): WidgetMapDetail
    @GET("widgets/nearby") suspend fun nearby(@Query("lat") lat: Double, @Query("lng") lng: Double): NearbyWidgetDto
    @GET("colocations/{cid}/widgets/tasks") suspend fun tasks(@Path("cid") cid: String): TasksWidgetDto
    @GET("colocations/{cid}/widgets/presence") suspend fun presence(@Path("cid") cid: String): PresenceWidgetDto
    @GET("colocations/{cid}/widgets/shopping") suspend fun shopping(@Path("cid") cid: String): ShoppingWidgetDto
    @GET("colocations/{cid}/widgets/messages") suspend fun messages(@Path("cid") cid: String): MessagesWidgetDto
    @GET("colocations/{cid}/widgets/fridge") suspend fun fridge(@Path("cid") cid: String): FridgeWidgetDto
    @GET("colocations/{cid}/widgets/expenses") suspend fun expenses(@Path("cid") cid: String): ExpensesWidgetDto
}

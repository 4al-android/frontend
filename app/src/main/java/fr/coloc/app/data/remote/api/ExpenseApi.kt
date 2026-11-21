package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.BalancesResponse
import fr.coloc.app.data.remote.dto.ExpenseListResponse
import fr.coloc.app.data.remote.dto.SettleInput
import fr.coloc.app.data.remote.dto.SummaryResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

internal interface ExpenseApi {
    @GET("colocations/{cid}/balances")
    suspend fun balances(@Path("cid") colocationId: String): BalancesResponse

    @GET("colocations/{cid}/expenses/summary")
    suspend fun summary(@Path("cid") colocationId: String, @Query("month") month: String? = null): SummaryResponse

    @GET("colocations/{cid}/expenses")
    suspend fun expenses(
        @Path("cid") colocationId: String,
        @Query("month") month: String? = null,
        @Query("limit") limit: Int? = null,
    ): ExpenseListResponse

    @POST("colocations/{cid}/settlements")
    suspend fun settle(@Path("cid") colocationId: String, @Body body: SettleInput)
}

package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.BalancesResponse
import retrofit2.http.GET
import retrofit2.http.Path

internal interface ExpenseApi {
    // L'URL de base (.../api/v1/) est déjà dans HttpClient.kt, donc on écrit juste la fin.
    @GET("colocations/{cid}/balances")
    suspend fun balances(@Path("cid") colocationId: String): BalancesResponse
}

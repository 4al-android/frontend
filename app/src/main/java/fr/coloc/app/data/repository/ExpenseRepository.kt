package fr.coloc.app.data.repository

import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.api.ExpenseApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall

/** "from doit amount à to" : le modèle utilisé par l'écran (prénoms, montant en euros). */
internal data class Debt(val from: String, val to: String, val amount: Double)

internal class ExpenseRepository(
    private val api: ExpenseApi,
    private val me: MeApi,
    private val colocations: ColocationApi,
) {
    suspend fun debts(): Result<List<Debt>> = apiCall {
        // 1. Ma coloc (GET /me), 2. les soldes, 3. les prénoms des membres
        val cid = me.getMe().colocation?.id ?: throw ApiException(0, "no_colocation", "Tu n'as pas encore de colocation.")
        val transfers = api.balances(cid).suggestedSettlements
        val names = colocations.members(cid).associate { it.userId to it.firstName }
        transfers.map { Debt(names[it.fromUserId] ?: "?", names[it.toUserId] ?: "?", it.amountCents / 100.0) }
    }
}

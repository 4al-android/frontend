package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

// Schéma du Swagger : GET /colocations/{cid}/balances
// (apiJson convertit camelCase <-> snake_case : fromUserId <-> "from_user_id")
// Les montants sont en CENTIMES (entiers).

@Serializable
internal data class BalancesResponse(val suggestedSettlements: List<TransferDto> = emptyList())

@Serializable
internal data class TransferDto(val fromUserId: String, val toUserId: String, val amountCents: Long)

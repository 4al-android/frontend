package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class BalancesResponse(
    val balances: List<BalanceDto> = emptyList(),
    val suggestedSettlements: List<TransferDto> = emptyList(),
)

@Serializable
internal data class BalanceDto(val userId: String, val balanceCents: Long)

@Serializable
internal data class TransferDto(val fromUserId: String, val toUserId: String, val amountCents: Long)

@Serializable
internal data class SummaryResponse(
    val byMember: List<MemberSummaryDto> = emptyList(),
    val membersCount: Int = 0,
    val month: String = "",
    val myBalanceCents: Long = 0,
    val totalCents: Long = 0,
)

@Serializable
internal data class MemberSummaryDto(
    val userId: String,
    val firstName: String,
    val balanceCents: Long = 0,
    val paidCents: Long = 0,
    val avatarUrl: String? = null,
)

@Serializable
internal data class SettleInput(val amountCents: Long, val auto: Boolean, val fromUserId: String, val toUserId: String)

package fr.coloc.app.data.repository

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.data.remote.api.ExpenseApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.SettleInput
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

internal data class Debt(
    val from: String, val to: String, val amount: Double,
    val fromId: String = "", val toId: String = "",
    val involvesMe: Boolean = false,
    val fromPhoto: String? = null,
    val toPhoto: String? = null,
)

internal data class MemberBalance(
    val id: String,
    val name: String,
    val balance: Double,
    val isMe: Boolean,
    val paid: Double = 0.0,
    val photo: String? = null,
)

internal data class ExpensesData(
    val colocName: String,
    val month: String,
    val membersCount: Int,
    val total: Double,
    val myPaid: Double,
    val myShare: Double,
    val myBalance: Double,
    val members: List<MemberBalance>,
    val debts: List<Debt>,
)

internal class ExpenseRepository(
    private val api: ExpenseApi,
    private val me: MeApi,
) {
    private var cid: String? = null

    suspend fun load(): Result<ExpensesData> = apiCall {
        val profile = me.getMe()
        val id = profile.colocation?.id ?: throw ApiException(0, "no_colocation", AppText.get(R.string.error_no_coloc))
        cid = id

        coroutineScope {
            val summaryCall = async { api.summary(id) }
            val balancesCall = async { api.balances(id) }
            val summary = summaryCall.await()
            val balances = balancesCall.await()

            val myId = profile.user?.id
                ?: summary.byMember.firstOrNull { it.balanceCents == summary.myBalanceCents }?.userId
            val myPaidCents = summary.byMember.firstOrNull { it.userId == myId }?.paidCents ?: 0
            val myShareCents = (myPaidCents - summary.myBalanceCents).coerceAtLeast(0)

            val names = summary.byMember.associate { it.userId to it.firstName }
            val photos = summary.byMember.associate { it.userId to it.avatarUrl?.let(::mediaUrl) }

            ExpensesData(
                colocName = profile.colocation.name,
                month = summary.month,
                membersCount = summary.membersCount,
                total = summary.totalCents / 100.0,
                myPaid = myPaidCents / 100.0,
                myShare = myShareCents / 100.0,
                myBalance = summary.myBalanceCents / 100.0,
                members = summary.byMember
                    .map {
                        MemberBalance(it.userId, it.firstName, it.balanceCents / 100.0, it.userId == myId, it.paidCents / 100.0, photos[it.userId])
                    }
                    .sortedByDescending { it.balance },
                debts = balances.suggestedSettlements.map {
                    Debt(
                        from = names[it.fromUserId] ?: "?",
                        to = names[it.toUserId] ?: "?",
                        amount = it.amountCents / 100.0,
                        fromId = it.fromUserId,
                        toId = it.toUserId,
                        involvesMe = it.fromUserId == myId || it.toUserId == myId,
                        fromPhoto = photos[it.fromUserId],
                        toPhoto = photos[it.toUserId],
                    )
                },
            )
        }
    }

    suspend fun settle(debt: Debt): Result<Unit> = apiCall {
        val id = cid ?: throw ApiException(0, "no_colocation", AppText.get(R.string.error_no_coloc))
        api.settle(id, SettleInput(Math.round(debt.amount * 100), false, debt.fromId, debt.toId))
    }
}
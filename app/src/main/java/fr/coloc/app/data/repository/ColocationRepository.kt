package fr.coloc.app.data.repository

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.Address
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.JoinInput
import fr.coloc.app.data.remote.dto.NewColocationInput
import fr.coloc.app.data.remote.dto.RoomInput
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

internal data class ColocMember(
    val id: String,
    val name: String,
    val room: String,
    val isHome: Boolean,
    val isMe: Boolean,
    val photo: String? = null,
)

internal data class ColocProfileData(
    val name: String,
    val address: String,
    val isPublic: Boolean,
    val inviteCode: String,
    val membersCount: Int,
    val tasksPerWeek: Int,
    val expensesMonthEuros: Int,
    val members: List<ColocMember>,
)

internal class ColocationRepository(
    private val api: ColocationApi,
    private val me: MeApi? = null,
) {
    suspend fun create(name: String, address: Address, maxMembers: Int, isPublic: Boolean): Result<String> =
        apiCall {
            api.create(
                NewColocationInput(
                    name = name,
                    addressLine = address.line,
                    postalCode = address.postalCode,
                    city = address.city,
                    countryCode = COUNTRY_CODE,
                    isPublic = isPublic,
                    maxMembers = maxMembers,
                ),
            )
        }.map { it.colocation.id }

    suspend fun join(code: String): Result<String> =
        apiCall { api.join(code, JoinInput()) }.map { it.colocation.id }

    suspend fun updateRoom(colocationId: String, roomLabel: String): Result<Unit> =
        apiCall { api.updateRoom(colocationId, RoomInput(roomLabel)) }

    suspend fun loadProfile(): Result<ColocProfileData> = apiCall {
        val profile = checkNotNull(me).getMe()
        val cid = profile.colocation?.id ?: throw ApiException(0, "no_colocation", AppText.get(R.string.error_no_coloc))
        val myId = profile.user?.id

        coroutineScope {
            val detailCall = async { api.get(cid) }
            val membersCall = async { api.members(cid) }
            val detail = detailCall.await()
            val members = membersCall.await()

            val cityLine = listOf(detail.postalCode, detail.city).filter { it.isNotBlank() }.joinToString(" ")
            val address = listOf(detail.addressLine, cityLine).filter { it.isNotBlank() }.joinToString(" · ")

            ColocProfileData(
                name = detail.name,
                address = address,
                isPublic = detail.isPublic,
                inviteCode = detail.inviteCode,
                membersCount = (detail.stats.members.takeIf { it > 0 } ?: detail.membersCount).toInt(),
                tasksPerWeek = detail.stats.tasksPerWeek.toInt(),
                expensesMonthEuros = (detail.stats.expensesMonthCents / 100).toInt(),
                members = members.map {
                    ColocMember(
                        id = it.userId,
                        name = it.firstName,
                        room = it.roomLabel.orEmpty(),
                        isHome = it.presence == "home",
                        isMe = it.userId == myId,
                        photo = it.avatarUrl?.let(::mediaUrl),
                    )
                }.sortedByDescending { it.isMe },
            )
        }
    }

    private companion object {
        const val COUNTRY_CODE = "FR"
    }
}

package fr.coloc.app.data.repository

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.local.ColocDatabase
import fr.coloc.app.data.local.ColocationEntity
import fr.coloc.app.data.local.MemberEntity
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
    private val db: ColocDatabase? = null,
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

    suspend fun loadProfile(): Result<ColocProfileData> = try {
        val colocation = checkNotNull(me).activeColocation(db?.colocations())
            ?: throw ApiException(0, "no_colocation", AppText.get(R.string.error_no_coloc))
        val cid = colocation.id
        val (detail, members) = withLocalFallback(local = { local(cid) }) {
            coroutineScope {
                val detailCall = async { apiCall { api.get(cid) }.getOrThrow() }
                val membersCall = async { apiCall { api.members(cid) }.getOrThrow() }
                val dto = detailCall.await()
                val entity = ColocationEntity(
                    id = dto.id,
                    name = dto.name,
                    myUserId = colocation.myUserId,
                    addressLine = dto.addressLine,
                    postalCode = dto.postalCode,
                    city = dto.city,
                    inviteCode = dto.inviteCode,
                    isPublic = dto.isPublic,
                    membersCount = (dto.stats.members.takeIf { it > 0 } ?: dto.membersCount).toInt(),
                    tasksPerWeek = dto.stats.tasksPerWeek.toInt(),
                    expensesMonthCents = dto.stats.expensesMonthCents,
                )
                val memberEntities = membersCall.await().map { it.toEntity(cid) }
                db?.colocations()?.upsert(entity)
                db?.colocations()?.replaceMembers(cid, memberEntities)
                entity to memberEntities
            }
        }
        Result.success(profileData(detail, members))
    } catch (error: ApiException) {
        Result.failure(error)
    }

    private suspend fun local(colocationId: String): Pair<ColocationEntity, List<MemberEntity>>? {
        val dao = db?.colocations() ?: return null
        val colocation = dao.find(colocationId)?.takeIf { it.inviteCode.isNotEmpty() } ?: return null
        return colocation to dao.members(colocationId)
    }

    private fun profileData(detail: ColocationEntity, members: List<MemberEntity>): ColocProfileData {
        val cityLine = listOf(detail.postalCode, detail.city).filter { it.isNotBlank() }.joinToString(" ")
        return ColocProfileData(
            name = detail.name,
            address = listOf(detail.addressLine, cityLine).filter { it.isNotBlank() }.joinToString(" · "),
            isPublic = detail.isPublic,
            inviteCode = detail.inviteCode,
            membersCount = detail.membersCount,
            tasksPerWeek = detail.tasksPerWeek,
            expensesMonthEuros = (detail.expensesMonthCents / 100).toInt(),
            members = members.map {
                ColocMember(
                    id = it.userId,
                    name = it.firstName,
                    room = it.roomLabel.orEmpty(),
                    isHome = it.presence == "home",
                    isMe = it.userId == detail.myUserId,
                    photo = it.avatarUrl?.let(::mediaUrl),
                )
            }.sortedByDescending { it.isMe },
        )
    }

    private companion object {
        const val COUNTRY_CODE = "FR"
    }
}

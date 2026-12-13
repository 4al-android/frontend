package fr.coloc.app.data.repository

import fr.coloc.app.data.local.ColocationDao
import fr.coloc.app.data.local.MemberEntity
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.data.remote.NETWORK_ERROR
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.MemberDto

internal data class ActiveColocation(val id: String, val name: String, val myUserId: String?, val myAvatarUrl: String? = null, val myFirstName: String? = null)

internal fun Throwable.isOffline(): Boolean = this is ApiException && (code == NETWORK_ERROR || status in 500..599)

internal suspend fun <T> withLocalFallback(local: suspend () -> T?, remote: suspend () -> T): T = try {
    remote()
} catch (error: ApiException) {
    if (!error.isOffline()) throw error
    local() ?: throw error
}

internal suspend fun MeApi.activeColocation(dao: ColocationDao?): ActiveColocation? {
    val me = try {
        apiCall { getMe() }.getOrThrow()
    } catch (error: ApiException) {
        if (!error.isOffline()) throw error
        return dao?.active()?.let { ActiveColocation(it.id, it.name, it.myUserId) } ?: throw error
    }
    val colocation = me.colocation
    if (colocation == null) {
        dao?.clear()
        return null
    }
    dao?.saveActive(colocation.id, colocation.name, me.user?.id)
    return ActiveColocation(colocation.id, colocation.name, me.user?.id, me.user?.avatarUrl, me.user?.firstName)
}

internal fun MemberDto.toEntity(colocationId: String) =
    MemberEntity(colocationId, userId, firstName, roomLabel, presence, avatarUrl)

package fr.coloc.app.data.local

import android.content.SharedPreferences
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class Tokens(val access: String, val refresh: String)

internal class TokenStore(private val prefs: SharedPreferences? = null) {
    @Volatile
    var current: Tokens? = prefs?.read()
        private set

    @Volatile
    private var persisted = current != null

    private val activeSession = MutableStateFlow(current?.let {
        prefs?.getString(SESSION, null) ?: prefs?.getString(OFFLINE_SESSION, null) ?: UUID.randomUUID().toString().also { id ->
            prefs?.edit()?.putString(SESSION, id)?.putString(OFFLINE_SESSION, id)?.apply()
        }
    } ?: prefs?.getString(OFFLINE_SESSION, null))
    val session = activeSession.asStateFlow()
    private val offlineOnlyState = MutableStateFlow(false)
    val offlineOnly = offlineOnlyState.asStateFlow()

    val isLoggedIn: Boolean get() = current != null
    val hasOfflineSession: Boolean get() = activeSession.value != null
    val isOfflineOnly: Boolean get() = offlineOnlyState.value

    fun enterOfflineSession() {
        if (hasOfflineSession) offlineOnlyState.value = true
    }

    fun save(tokens: Tokens, persist: Boolean) {
        current = tokens
        persisted = persist
        offlineOnlyState.value = false
        activeSession.value = UUID.randomUUID().toString()
        write()
    }

    fun update(tokens: Tokens) {
        current = tokens
        write()
    }

    fun clear() {
        current = null
        offlineOnlyState.value = false
        activeSession.value = null
        write()
    }

    private fun write() {
        val prefs = prefs ?: return
        val tokens = current.takeIf { persisted }
        val session = activeSession.value
        prefs.edit().apply {
            if (session == null) {
                remove(OFFLINE_SESSION)
            } else {
                putString(OFFLINE_SESSION, session)
            }
            if (tokens == null) {
                remove(SESSION)
                remove(ACCESS)
                remove(REFRESH)
            } else {
                putString(SESSION, session)
                putString(ACCESS, tokens.access)
                putString(REFRESH, tokens.refresh)
            }
        }.apply()
    }

    private companion object {
        const val SESSION = "session_id"
        const val OFFLINE_SESSION = "offline_session_id"
        const val ACCESS = "access_token"
        const val REFRESH = "refresh_token"

        fun SharedPreferences.read(): Tokens? {
            val access = getString(ACCESS, null) ?: return null
            val refresh = getString(REFRESH, null) ?: return null
            return Tokens(access, refresh)
        }
    }
}

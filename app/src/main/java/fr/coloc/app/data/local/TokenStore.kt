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
        prefs?.getString(SESSION, null) ?: UUID.randomUUID().toString().also { id ->
            prefs?.edit()?.putString(SESSION, id)?.apply()
        }
    })
    val session = activeSession.asStateFlow()

    val isLoggedIn: Boolean get() = current != null

    fun save(tokens: Tokens, persist: Boolean) {
        current = tokens
        persisted = persist
        activeSession.value = UUID.randomUUID().toString()
        write()
    }

    fun update(tokens: Tokens) {
        current = tokens
        write()
    }

    fun clear() {
        current = null
        activeSession.value = null
        write()
    }

    private fun write() {
        val prefs = prefs ?: return
        val tokens = current.takeIf { persisted }
        prefs.edit().apply {
            if (tokens == null) {
                remove(SESSION)
                remove(ACCESS)
                remove(REFRESH)
            } else {
                putString(SESSION, activeSession.value)
                putString(ACCESS, tokens.access)
                putString(REFRESH, tokens.refresh)
            }
        }.apply()
    }

    private companion object {
        const val SESSION = "session_id"
        const val ACCESS = "access_token"
        const val REFRESH = "refresh_token"

        fun SharedPreferences.read(): Tokens? {
            val access = getString(ACCESS, null) ?: return null
            val refresh = getString(REFRESH, null) ?: return null
            return Tokens(access, refresh)
        }
    }
}

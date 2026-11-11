package fr.coloc.app.data.local

import android.content.SharedPreferences

internal data class Tokens(val access: String, val refresh: String)

internal class TokenStore(private val prefs: SharedPreferences? = null) {
    @Volatile
    var current: Tokens? = prefs?.read()
        private set

    @Volatile
    private var persisted = current != null

    val isLoggedIn: Boolean get() = current != null

    fun save(tokens: Tokens, persist: Boolean) {
        current = tokens
        persisted = persist
        write()
    }

    fun update(tokens: Tokens) {
        current = tokens
        write()
    }

    fun clear() {
        current = null
        write()
    }

    private fun write() {
        val prefs = prefs ?: return
        val tokens = current.takeIf { persisted }
        prefs.edit().apply {
            if (tokens == null) {
                remove(ACCESS)
                remove(REFRESH)
            } else {
                putString(ACCESS, tokens.access)
                putString(REFRESH, tokens.refresh)
            }
        }.apply()
    }

    private companion object {
        const val ACCESS = "access_token"
        const val REFRESH = "refresh_token"

        fun SharedPreferences.read(): Tokens? {
            val access = getString(ACCESS, null) ?: return null
            val refresh = getString(REFRESH, null) ?: return null
            return Tokens(access, refresh)
        }
    }
}

package fr.coloc.app.data.remote

import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.remote.api.AuthApi
import fr.coloc.app.data.remote.dto.RefreshRequest
import fr.coloc.app.data.remote.dto.toTokens
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

internal class TokenAuthenticator(
    private val tokens: TokenStore,
    private val api: AuthApi,
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.priorResponse != null) return null
        val sent = response.request.header(AUTHORIZATION)?.removePrefix(BEARER) ?: return null
        synchronized(this) {
            val current = tokens.current ?: return null
            if (current.access == sent && !refresh(current.refresh)) return null
            val access = tokens.current?.access ?: return null
            return response.request.withBearer(access)
        }
    }

    private fun refresh(refreshToken: String): Boolean {
        val response = try {
            api.refresh(RefreshRequest(refreshToken)).execute()
        } catch (_: IOException) {
            return false
        }
        val pair = response.body()
        if (pair == null) tokens.clear() else tokens.update(pair.toTokens())
        return pair != null
    }
}

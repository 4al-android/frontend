package fr.coloc.app.data.repository

import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.remote.api.DevicesApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.DeviceInput

/** Rattache l'abonnement push de cet appareil au compte connecté. */
internal class DeviceRepository(
    private val api: DevicesApi,
    private val tokens: TokenStore,
    private val appVersion: String,
) {
    /** Sans session, rien n'est envoyé : la prochaine connexion transmettra l'identifiant. */
    suspend fun register(onesignalId: String): Result<Unit> {
        if (!tokens.isLoggedIn || onesignalId.isBlank()) return Result.success(Unit)
        return apiCall { api.register(DeviceInput(onesignalId, "android", appVersion)) }
    }
}

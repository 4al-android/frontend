package fr.coloc.app.data.repository

import fr.coloc.app.data.model.Address
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.JoinInput
import fr.coloc.app.data.remote.dto.NewColocationInput
import fr.coloc.app.data.remote.dto.RoomInput

internal class ColocationRepository(private val api: ColocationApi) {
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

    private companion object {
        const val COUNTRY_CODE = "FR"
    }
}

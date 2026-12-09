package fr.coloc.app.domain.usecase

import fr.coloc.app.data.model.Address
import fr.coloc.app.data.repository.AuthRepository
import fr.coloc.app.data.repository.ColocationRepository

internal class RegisterAccountUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(firstName: String, lastName: String, email: String, password: String): Result<Unit> =
        auth.register(firstName.trim(), lastName.trim(), email.trim(), password)
}

internal class JoinColocationUseCase(private val colocs: ColocationRepository) {
    suspend operator fun invoke(code: String): Result<String> = colocs.join(code)
}

internal class CreateColocationUseCase(private val colocs: ColocationRepository) {
    suspend operator fun invoke(name: String, address: Address, maxMembers: Int, isPublic: Boolean): Result<String> =
        colocs.create(name.trim(), address, maxMembers, isPublic)
}

internal class SaveProfileUseCase(
    private val colocs: ColocationRepository,
    private val auth: AuthRepository,
) {
    suspend operator fun invoke(
        colocationId: String,
        roomName: String,
        taskAlerts: Boolean,
        messageAlerts: Boolean,
        fridgeAlerts: Boolean,
        photoUri: String? = null,
    ): Result<Unit> {
        if (photoUri != null) auth.uploadAvatar(photoUri).onFailure { return Result.failure(it) }
        val room = roomName.trim()
        if (room.isNotEmpty()) colocs.updateRoom(colocationId, room).onFailure { return Result.failure(it) }
        return auth.updateNotifications(taskAlerts, messageAlerts, fridgeAlerts)
    }
}

package fr.coloc.app.data.repository

import kotlinx.coroutines.delay

internal class AuthRepository {
    suspend fun login(email: String, password: String): Result<Unit> {
        delay(500)
        return Result.success(Unit)
    }
}

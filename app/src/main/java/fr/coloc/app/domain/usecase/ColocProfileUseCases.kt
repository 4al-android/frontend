package fr.coloc.app.domain.usecase

import fr.coloc.app.data.repository.ColocProfileData
import fr.coloc.app.data.repository.ColocationRepository

internal class LoadColocProfileUseCase(private val colocs: ColocationRepository) {
    suspend operator fun invoke(): Result<ColocProfileData> = colocs.loadProfile()
}

package fr.coloc.app.ui.colocprofile

import fr.coloc.app.data.repository.ColocProfileData

internal data class ColocProfileUiState(
    val loading: Boolean = true,
    val data: ColocProfileData? = null,
    val error: String? = null,
)

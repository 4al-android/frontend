package fr.coloc.app.ui.auth.register

internal enum class RegisterStep(val number: Int, val action: String) {
    ACCOUNT(1, "Continuer"),
    COLOC_CHOICE(2, "Continuer"),
    CREATE_COLOC(2, "Créer la coloc"),
    PROFILE(3, "C'est parti !"),
}

internal const val REGISTER_STEP_COUNT = 3

internal data class RegisterUiState(
    val step: RegisterStep = RegisterStep.ACCOUNT,
    val finished: Boolean = false,
)

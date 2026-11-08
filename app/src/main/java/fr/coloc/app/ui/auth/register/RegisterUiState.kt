package fr.coloc.app.ui.auth.register

import fr.coloc.app.ui.auth.login.isEmailValid

internal enum class RegisterStep(val number: Int, val action: String, val onlyFor: ColocChoice? = null) {
    ACCOUNT(1, "Continuer"),
    COLOC_CHOICE(2, "Continuer"),
    JOIN_COLOC(2, "Rejoindre la coloc", ColocChoice.JOIN),
    CREATE_COLOC(2, "Créer la coloc", ColocChoice.CREATE),
    PROFILE(3, "C'est parti !"),
}

internal const val REGISTER_STEP_COUNT = 3

internal enum class ColocChoice { JOIN, CREATE }

internal data class RegisterUiState(
    val step: RegisterStep = RegisterStep.ACCOUNT,
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val password: String = "",
    val acceptTerms: Boolean = false,
    val colocChoice: ColocChoice = ColocChoice.JOIN,
    val colocCode: String = "",
    val colocCodeError: String? = null,
    val colocName: String = "",
    val address: String = "",
    val members: Int = 4,
    val visibleOnMap: Boolean = true,
    val roomName: String = "",
    val taskAlerts: Boolean = true,
    val messageAlerts: Boolean = true,
    val fridgeAlerts: Boolean = false,
    val finished: Boolean = false,
) {
    val steps: List<RegisterStep>
        get() = RegisterStep.entries.filter { it.onlyFor == null || it.onlyFor == colocChoice }

    val emailError: Boolean get() = email.isNotBlank() && !isEmailValid(email)
    val passwordRules: List<Pair<String, Boolean>> get() = passwordRules(password)
    val passwordStrength: Int get() = passwordRules.count { it.second }

    val canContinue: Boolean
        get() = when (step) {
            RegisterStep.ACCOUNT -> firstName.isNotBlank() && lastName.isNotBlank() && isEmailValid(email) &&
                passwordStrength == passwordRules.size && acceptTerms
            RegisterStep.JOIN_COLOC -> colocCode.length == COLOC_CODE_LENGTH && colocCodeError == null
            RegisterStep.CREATE_COLOC -> colocName.isNotBlank() && address.isNotBlank()
            else -> true
        }
}

internal const val COLOC_CODE_LENGTH = 6
internal const val UNKNOWN_COLOC_CODE_ERROR = "Ce code ne correspond à aucune coloc."

internal fun normalizeColocCode(input: String): String =
    input.filter { it.isLetterOrDigit() }.uppercase().take(COLOC_CODE_LENGTH)

internal val COLOC_MEMBERS_RANGE = 2..12

internal fun passwordRules(password: String): List<Pair<String, Boolean>> = listOf(
    "8 caractères" to (password.length >= 8),
    "1 chiffre" to password.any(Char::isDigit),
    "1 symbole" to password.any { !it.isLetterOrDigit() && !it.isWhitespace() },
)

internal fun passwordStrengthLabel(strength: Int): String = when (strength) {
    0, 1 -> "Faible"
    2 -> "Moyen"
    else -> "Solide"
}

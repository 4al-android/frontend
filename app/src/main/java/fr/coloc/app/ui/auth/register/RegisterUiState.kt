package fr.coloc.app.ui.auth.register

import fr.coloc.app.data.model.Address
import fr.coloc.app.ui.auth.login.isEmailValid

internal enum class RegisterStep(
    val number: Int,
    val action: String,
    val loadingLabel: String = "Un instant…",
    val onlyFor: ColocChoice? = null,
) {
    ACCOUNT(1, "Continuer", "Création de ton compte…"),
    COLOC_CHOICE(2, "Continuer"),
    JOIN_COLOC(2, "Rejoindre la coloc", "On rejoint ta coloc…", ColocChoice.JOIN),
    CREATE_COLOC(2, "Créer la coloc", "Création de ta coloc…", ColocChoice.CREATE),
    PROFILE(3, "C'est parti !", "On prépare ton espace…"),
}

internal const val REGISTER_STEP_COUNT = 3

internal enum class ColocChoice { JOIN, CREATE }

internal data class RegisterUiState(
    val step: RegisterStep = RegisterStep.ACCOUNT,
    val account: AccountForm = AccountForm(),
    val colocChoice: ColocChoice = ColocChoice.JOIN,
    val join: JoinColocForm = JoinColocForm(),
    val create: CreateColocForm = CreateColocForm(),
    val profile: ProfileForm = ProfileForm(),
    val loading: Boolean = false,
    val error: String? = null,
    val registered: Boolean = false,
    val colocationId: String? = null,
    val finished: Boolean = false,
) {
    val steps: List<RegisterStep>
        get() = RegisterStep.entries.filter { it.onlyFor == null || it.onlyFor == colocChoice }

    val canGoBack: Boolean
        get() = !loading && when (step) {
            RegisterStep.COLOC_CHOICE -> !registered
            RegisterStep.PROFILE -> colocationId == null
            else -> true
        }

    val canContinue: Boolean
        get() = when (step) {
            RegisterStep.ACCOUNT -> account.isValid
            RegisterStep.JOIN_COLOC -> join.isValid
            RegisterStep.CREATE_COLOC -> create.isValid
            RegisterStep.COLOC_CHOICE, RegisterStep.PROFILE -> true
        }
}

// Step 1

internal data class AccountForm(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val password: String = "",
    val acceptTerms: Boolean = false,
) {
    val emailError: Boolean get() = email.isNotBlank() && !isEmailValid(email)
    val passwordRules: List<Pair<String, Boolean>> get() = passwordRules(password)
    val passwordStrength: Int get() = passwordRules.count { it.second }

    val isValid: Boolean
        get() = firstName.isNotBlank() && lastName.isNotBlank() && isEmailValid(email) &&
            passwordStrength == passwordRules.size && acceptTerms
}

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

// Step 2a

internal data class JoinColocForm(
    val code: String = "",
    val error: String? = null,
) {
    val isValid: Boolean get() = code.length == COLOC_CODE_LENGTH && error == null
}

internal const val COLOC_CODE_LENGTH = 6
internal const val UNKNOWN_COLOC_CODE_ERROR = "Ce code ne correspond à aucune coloc."

internal fun normalizeColocCode(input: String): String =
    input.filter { it.isLetterOrDigit() }.uppercase().take(COLOC_CODE_LENGTH)

// Step 2b

internal data class CreateColocForm(
    val name: String = "",
    val street: String = "",
    val postalCode: String = "",
    val city: String = "",
    val members: Int = 4,
    val visibleOnMap: Boolean = true,
) {
    val address: Address get() = Address(street.trim(), postalCode, city.trim())
    val isValid: Boolean
        get() = name.isNotBlank() && street.isNotBlank() && postalCode.length == POSTAL_CODE_LENGTH && city.isNotBlank()
}

internal val COLOC_MEMBERS_RANGE = 2..12
internal const val POSTAL_CODE_LENGTH = 5

internal fun normalizePostalCode(input: String): String = input.filter(Char::isDigit).take(POSTAL_CODE_LENGTH)

// Step 3

internal data class ProfileForm(
    val roomName: String = "",
    val taskAlerts: Boolean = true,
    val messageAlerts: Boolean = true,
    val fridgeAlerts: Boolean = false,
    val photoUri: String? = null,
)

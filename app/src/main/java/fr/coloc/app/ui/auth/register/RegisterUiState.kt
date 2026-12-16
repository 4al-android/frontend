package fr.coloc.app.ui.auth.register

import androidx.annotation.StringRes
import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.Address
import fr.coloc.app.ui.auth.login.isEmailValid

internal enum class RegisterStep(
    val number: Int,
    @StringRes val action: Int,
    @StringRes val loadingLabel: Int = R.string.register_wait,
    val onlyFor: ColocChoice? = null,
) {
    ACCOUNT(1, R.string.register_continue, R.string.register_loading_account),
    COLOC_CHOICE(2, R.string.register_continue),
    JOIN_COLOC(2, R.string.register_join_action, R.string.register_loading_join, ColocChoice.JOIN),
    CREATE_COLOC(2, R.string.register_create_action, R.string.register_loading_create, ColocChoice.CREATE),
    PROFILE(3, R.string.register_finish_action, R.string.register_loading_profile),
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
    AppText.get(R.string.password_rule_length) to (password.length >= 8),
    AppText.get(R.string.password_rule_digit) to password.any(Char::isDigit),
    AppText.get(R.string.password_rule_symbol) to password.any { !it.isLetterOrDigit() && !it.isWhitespace() },
)

internal fun passwordStrengthLabel(strength: Int): String = when (strength) {
    0, 1 -> AppText.get(R.string.password_weak)
    2 -> AppText.get(R.string.password_medium)
    else -> AppText.get(R.string.password_strong)
}

// Step 2a

internal data class JoinColocForm(
    val code: String = "",
    val error: String? = null,
) {
    val isValid: Boolean
        get() = code.length in COLOC_CODE_RANGE && !code.startsWith('-') && !code.endsWith('-') && error == null
}

internal val COLOC_CODE_RANGE = 4..12
internal val UNKNOWN_COLOC_CODE_ERROR: String get() = AppText.get(R.string.register_unknown_code)

internal fun normalizeColocCode(input: String): String =
    input.uppercase().filter { it in 'A'..'Z' || it in '0'..'9' || it == '-' }.take(COLOC_CODE_RANGE.last)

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

internal val COLOC_MEMBERS_RANGE = 2..6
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

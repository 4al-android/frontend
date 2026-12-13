package fr.coloc.app.ui.auth.login

import fr.coloc.app.AppText
import fr.coloc.app.R

internal data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val stayConnected: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
)

internal fun loginInputError(email: String, password: String): String? = when {
    email.isBlank() || password.isBlank() -> AppText.get(R.string.login_error_missing)
    !isEmailValid(email) -> AppText.get(R.string.login_error_email)
    else -> null
}

private val EMAIL = Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")

internal fun isEmailValid(email: String): Boolean = EMAIL.matches(email.trim())
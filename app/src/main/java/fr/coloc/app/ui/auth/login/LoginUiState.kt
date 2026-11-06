package fr.coloc.app.ui.auth.login

internal data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val stayConnected: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
)

internal fun loginInputError(email: String, password: String): String? = when {
    email.isBlank() || password.isBlank() -> "Saisissez un e-mail et un mot de passe."
    !isEmailValid(email) -> "Adresse e-mail invalide."
    else -> null
}

private val EMAIL = Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")

internal fun isEmailValid(email: String): Boolean = EMAIL.matches(email.trim())
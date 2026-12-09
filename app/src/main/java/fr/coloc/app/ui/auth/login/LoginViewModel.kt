package fr.coloc.app.ui.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.AppText
import fr.coloc.app.ColocApplication
import fr.coloc.app.R
import fr.coloc.app.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class LoginViewModel(private val login: LoginUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()
    fun onEmail(value: String) = _uiState.update { it.copy(email = value, error = null) }
    fun onPassword(value: String) = _uiState.update { it.copy(password = value, error = null) }
    fun onStayConnected(value: Boolean) = _uiState.update { it.copy(stayConnected = value) }

    fun onLogin() {
        val state = _uiState.value
        if (state.loading) return
        loginInputError(state.email, state.password)?.let { error ->
            _uiState.update { it.copy(error = error) }
            return
        }
        _uiState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val result = login(state.email, state.password, state.stayConnected)
            _uiState.update {
                it.copy(
                    loading = false,
                    loggedIn = result.isSuccess,
                    error = result.exceptionOrNull()?.let { e -> e.message ?: AppText.get(R.string.error_connection) },
                )
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { LoginViewModel((this[APPLICATION_KEY] as ColocApplication).loginUseCase) }
        }
    }
}

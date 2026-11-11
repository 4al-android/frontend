package fr.coloc.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ProfileViewModel(private val auth: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun onLogout() {
        if (_uiState.value.loggingOut) return
        _uiState.update { it.copy(loggingOut = true) }
        viewModelScope.launch {
            auth.logout()
            _uiState.update { it.copy(loggingOut = false, loggedOut = true) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { ProfileViewModel((this[APPLICATION_KEY] as ColocApplication).authRepository) }
        }
    }
}

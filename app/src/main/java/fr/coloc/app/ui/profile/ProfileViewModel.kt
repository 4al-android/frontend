package fr.coloc.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.domain.usecase.LoadMyProfileUseCase
import fr.coloc.app.data.model.AppLanguage
import fr.coloc.app.data.model.ThemeMode
import fr.coloc.app.domain.usecase.LogoutUseCase
import fr.coloc.app.domain.usecase.ObserveLanguageUseCase
import fr.coloc.app.domain.usecase.ObserveThemeUseCase
import fr.coloc.app.domain.usecase.SetLanguageUseCase
import fr.coloc.app.domain.usecase.SetThemeUseCase
import fr.coloc.app.domain.usecase.UploadAvatarUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ProfileViewModel(
    private val logout: LogoutUseCase,
    private val loadProfile: LoadMyProfileUseCase,
    private val uploadAvatar: UploadAvatarUseCase,
    observeTheme: ObserveThemeUseCase,
    private val setTheme: SetThemeUseCase,
    observeLanguage: ObserveLanguageUseCase,
    private val setLanguage: SetLanguageUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { observeLanguage().collect { language -> _uiState.update { it.copy(language = language) } } }
        viewModelScope.launch { observeTheme().collect { theme -> _uiState.update { it.copy(theme = theme) } } }
        viewModelScope.launch {
            loadProfile().onSuccess { profile -> _uiState.update { it.copy(profile = profile) } }
        }
    }

    fun onAvatarPicked(uri: String) {
        if (_uiState.value.uploadingAvatar) return
        val previous = _uiState.value.profile.avatarUrl
        _uiState.update { it.copy(profile = it.profile.copy(avatarUrl = uri), uploadingAvatar = true, error = null) }
        viewModelScope.launch {
            uploadAvatar(uri).fold(
                onSuccess = { url -> _uiState.update { it.copy(profile = it.profile.copy(avatarUrl = url), uploadingAvatar = false) } },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(profile = it.profile.copy(avatarUrl = previous), uploadingAvatar = false, error = error.message)
                    }
                },
            )
        }
    }

    fun onTheme(mode: ThemeMode) = setTheme(mode)

    fun onLanguage(language: AppLanguage) = setLanguage(language)

    fun onLogout() {
        if (_uiState.value.loggingOut) return
        _uiState.update { it.copy(loggingOut = true) }
        viewModelScope.launch {
            logout()
            _uiState.update { it.copy(loggingOut = false, loggedOut = true) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                ProfileViewModel(
                    app.logoutUseCase, app.loadMyProfileUseCase, app.uploadAvatarUseCase,
                    app.observeThemeUseCase, app.setThemeUseCase, app.observeLanguageUseCase, app.setLanguageUseCase,
                )
            }
        }
    }
}

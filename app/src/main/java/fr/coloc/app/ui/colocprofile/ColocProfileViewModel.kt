package fr.coloc.app.ui.colocprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.AppText
import fr.coloc.app.ColocApplication
import fr.coloc.app.R
import fr.coloc.app.domain.usecase.LoadColocProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ColocProfileViewModel(
    private val loadProfile: LoadColocProfileUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ColocProfileUiState())
    val uiState: StateFlow<ColocProfileUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            loadProfile().fold(
                onSuccess = { data -> _uiState.update { it.copy(loading = false, data = data) } },
                onFailure = { e ->
                    _uiState.update { it.copy(loading = false, error = e.message ?: AppText.get(R.string.error_generic)) }
                },
            )
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                ColocProfileViewModel(app.loadColocProfileUseCase)
            }
        }
    }
}

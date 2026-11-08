package fr.coloc.app.ui.auth.register

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class RegisterViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNext() = _uiState.update { state ->
        val next = RegisterStep.entries.getOrNull(state.step.ordinal + 1)
        if (next == null) state.copy(finished = true) else state.copy(step = next)
    }
    fun onBack(): Boolean {
        val previous = RegisterStep.entries.getOrNull(_uiState.value.step.ordinal - 1) ?: return false
        _uiState.update { it.copy(step = previous) }
        return true
    }
}

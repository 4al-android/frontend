package fr.coloc.app.ui.auth.register

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class RegisterViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFirstName(value: String) = _uiState.update { it.copy(firstName = value) }
    fun onLastName(value: String) = _uiState.update { it.copy(lastName = value) }
    fun onEmail(value: String) = _uiState.update { it.copy(email = value) }
    fun onPassword(value: String) = _uiState.update { it.copy(password = value) }
    fun onAcceptTerms(value: Boolean) = _uiState.update { it.copy(acceptTerms = value) }
    fun onColocChoice(value: ColocChoice) = _uiState.update { it.copy(colocChoice = value) }
    fun onColocName(value: String) = _uiState.update { it.copy(colocName = value) }
    fun onColocCode(value: String) = _uiState.update {
        it.copy(colocCode = normalizeColocCode(value), colocCodeError = null)
    }
    fun onUnknownColocCode() = _uiState.update { it.copy(colocCodeError = UNKNOWN_COLOC_CODE_ERROR) }
    fun onAddress(value: String) = _uiState.update { it.copy(address = value) }
    fun onMembers(value: Int) = _uiState.update { it.copy(members = value.coerceIn(COLOC_MEMBERS_RANGE)) }
    fun onVisibleOnMap(value: Boolean) = _uiState.update { it.copy(visibleOnMap = value) }
    fun onRoomName(value: String) = _uiState.update { it.copy(roomName = value) }
    fun onTaskAlerts(value: Boolean) = _uiState.update { it.copy(taskAlerts = value) }
    fun onMessageAlerts(value: Boolean) = _uiState.update { it.copy(messageAlerts = value) }
    fun onFridgeAlerts(value: Boolean) = _uiState.update { it.copy(fridgeAlerts = value) }

    fun onNext() = _uiState.update { state ->
        if (!state.canContinue) return@update state
        val next = state.steps.getOrNull(state.steps.indexOf(state.step) + 1)
        if (next == null) state.copy(finished = true) else state.copy(step = next)
    }

    fun onBack(): Boolean {
        val state = _uiState.value
        val previous = state.steps.getOrNull(state.steps.indexOf(state.step) - 1) ?: return false
        _uiState.update { it.copy(step = previous) }
        return true
    }
}

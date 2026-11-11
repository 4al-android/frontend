package fr.coloc.app.ui.auth.register

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class RegisterViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    // Chaque écran renvoie son formulaire modifié ; le ViewModel applique les règles métier au passage.

    fun onAccount(form: AccountForm) = _uiState.update { it.copy(account = form) }

    fun onColocChoice(value: ColocChoice) = _uiState.update { it.copy(colocChoice = value) }

    fun onJoin(form: JoinColocForm) = _uiState.update { state ->
        val code = normalizeColocCode(form.code)
        state.copy(join = form.copy(code = code, error = form.error.takeIf { code == state.join.code }))
    }

    fun onUnknownColocCode() = _uiState.update { it.copy(join = it.join.copy(error = UNKNOWN_COLOC_CODE_ERROR)) }

    fun onCreate(form: CreateColocForm) = _uiState.update {
        it.copy(
            create = form.copy(
                postalCode = normalizePostalCode(form.postalCode),
                members = form.members.coerceIn(COLOC_MEMBERS_RANGE),
            ),
        )
    }

    fun onProfile(form: ProfileForm) = _uiState.update { it.copy(profile = form) }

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

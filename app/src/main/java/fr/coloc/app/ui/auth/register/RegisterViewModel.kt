package fr.coloc.app.ui.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.data.repository.AuthRepository
import fr.coloc.app.data.repository.ColocationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class RegisterViewModel(
    private val auth: AuthRepository,
    private val colocs: ColocationRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onAccount(form: AccountForm) = _uiState.update { it.copy(account = form, error = null) }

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
            error = null,
        )
    }

    fun onProfile(form: ProfileForm) = _uiState.update { it.copy(profile = form) }

    fun onNext() {
        val state = _uiState.value
        if (!state.canContinue || state.loading) return
        when (state.step) {
            RegisterStep.ACCOUNT ->
                if (state.registered) advance() else call { createAccount(state.account) }
            RegisterStep.COLOC_CHOICE -> advance()
            RegisterStep.JOIN_COLOC, RegisterStep.CREATE_COLOC ->
                if (state.colocationId != null) advance() else call { settleColoc(state) }
            RegisterStep.PROFILE -> call { saveProfile(state) }
        }
    }

    fun onBack(): Boolean {
        val state = _uiState.value
        if (!state.canGoBack) return true
        val previous = state.steps.getOrNull(state.steps.indexOf(state.step) - 1) ?: return false
        _uiState.update { it.copy(step = previous, error = null) }
        return true
    }

    private fun call(block: suspend () -> Result<Unit>) {
        _uiState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            block().fold(onSuccess = { advance() }, onFailure = ::fail)
        }
    }

    private fun advance() = _uiState.update { state ->
        val next = state.steps.getOrNull(state.steps.indexOf(state.step) + 1)
        if (next == null) state.copy(loading = false, finished = true)
        else state.copy(loading = false, step = next, error = null)
    }

    private suspend fun createAccount(account: AccountForm): Result<Unit> =
        auth.register(account.firstName.trim(), account.lastName.trim(), account.email.trim(), account.password)
            .onSuccess { _uiState.update { it.copy(registered = true) } }

    private suspend fun settleColoc(state: RegisterUiState): Result<Unit> = when (state.colocChoice) {
        ColocChoice.JOIN -> colocs.join(state.join.code)
        ColocChoice.CREATE -> with(state.create) {
            colocs.create(name.trim(), address, members, visibleOnMap)
        }
    }.map { id -> _uiState.update { it.copy(colocationId = id) } }

    private suspend fun saveProfile(state: RegisterUiState): Result<Unit> {
        val room = state.profile.roomName.trim()
        val colocationId = checkNotNull(state.colocationId)
        if (room.isNotEmpty()) colocs.updateRoom(colocationId, room).onFailure { return Result.failure(it) }
        return with(state.profile) { auth.updateNotifications(taskAlerts, messageAlerts, fridgeAlerts) }
    }

    private fun fail(error: Throwable) {
        val state = _uiState.value
        val unknownCode = state.step == RegisterStep.JOIN_COLOC && (error as? ApiException)?.status == 404
        _uiState.update { it.copy(loading = false, error = if (unknownCode) null else error.message ?: GENERIC_ERROR) }
        if (unknownCode) onUnknownColocCode()
    }

    companion object {
        private const val GENERIC_ERROR = "Une erreur est survenue."
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                RegisterViewModel(app.authRepository, app.colocationRepository)
            }
        }
    }
}

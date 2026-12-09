package fr.coloc.app.ui.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.AppText
import fr.coloc.app.ColocApplication
import fr.coloc.app.R
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.domain.usecase.CreateColocationUseCase
import fr.coloc.app.domain.usecase.JoinColocationUseCase
import fr.coloc.app.domain.usecase.RegisterAccountUseCase
import fr.coloc.app.domain.usecase.SaveProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class RegisterViewModel(
    private val registerAccount: RegisterAccountUseCase,
    private val joinColocation: JoinColocationUseCase,
    private val createColocation: CreateColocationUseCase,
    private val saveProfile: SaveProfileUseCase,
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
            RegisterStep.PROFILE -> call { completeProfile(state) }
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
        registerAccount(account.firstName, account.lastName, account.email, account.password)
            .onSuccess { _uiState.update { it.copy(registered = true) } }

    private suspend fun settleColoc(state: RegisterUiState): Result<Unit> = when (state.colocChoice) {
        ColocChoice.JOIN -> joinColocation(state.join.code)
        ColocChoice.CREATE -> with(state.create) {
            createColocation(name, address, members, visibleOnMap)
        }
    }.map { id -> _uiState.update { it.copy(colocationId = id) } }

    private suspend fun completeProfile(state: RegisterUiState): Result<Unit> = with(state.profile) {
        saveProfile(checkNotNull(state.colocationId), roomName, taskAlerts, messageAlerts, fridgeAlerts, photoUri)
    }

    private fun fail(error: Throwable) {
        val state = _uiState.value
        val unknownCode = state.step == RegisterStep.JOIN_COLOC && (error as? ApiException)?.status == 404
        _uiState.update { it.copy(loading = false, error = if (unknownCode) null else error.message ?: AppText.get(R.string.error_generic)) }
        if (unknownCode) onUnknownColocCode()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                RegisterViewModel(
                    app.registerAccountUseCase,
                    app.joinColocationUseCase,
                    app.createColocationUseCase,
                    app.saveProfileUseCase,
                )
            }
        }
    }
}

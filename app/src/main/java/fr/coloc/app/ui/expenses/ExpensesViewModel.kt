package fr.coloc.app.ui.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.AppText
import fr.coloc.app.ColocApplication
import fr.coloc.app.R
import fr.coloc.app.data.repository.Debt
import fr.coloc.app.domain.usecase.LoadExpensesUseCase
import fr.coloc.app.domain.usecase.SettleDebtUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ExpensesViewModel(
    private val loadExpenses: LoadExpensesUseCase,
    private val settleDebt: SettleDebtUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpensesUiState())

    val uiState: StateFlow<ExpensesUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        _uiState.update { it.copy(loading = true, error = null) }

        viewModelScope.launch {
            loadExpenses().fold(
                onSuccess = { data -> _uiState.update { it.copy(loading = false, settling = false, data = data) } },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(loading = false, settling = false, error = e.message ?: AppText.get(R.string.error_generic))
                    }
                },
            )
        }
    }

    fun settle(debt: Debt) {
        if (_uiState.value.settling) return
        _uiState.update { it.copy(settling = true, error = null) }
        viewModelScope.launch {
            settleDebt(debt).fold(
                onSuccess = { load() },
                onFailure = { e ->
                    _uiState.update { it.copy(settling = false, error = e.message ?: AppText.get(R.string.error_generic)) }
                },
            )
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                ExpensesViewModel(app.loadExpensesUseCase, app.settleDebtUseCase)
            }
        }
    }
}

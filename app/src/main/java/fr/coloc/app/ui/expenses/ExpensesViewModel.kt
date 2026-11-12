package fr.coloc.app.ui.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ExpensesViewModel(private val expenses: ExpenseRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ExpensesUiState())
    val uiState: StateFlow<ExpensesUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        _uiState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            expenses.debts().fold(
                onSuccess = { debts -> _uiState.update { it.copy(loading = false, debts = debts) } },
                onFailure = { e -> _uiState.update { it.copy(loading = false, error = e.message ?: "Une erreur est survenue.") } },
            )
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { ExpensesViewModel((this[APPLICATION_KEY] as ColocApplication).expenseRepository) }
        }
    }
}

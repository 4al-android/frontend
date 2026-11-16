package fr.coloc.app.ui.expenses

import fr.coloc.app.data.repository.Debt

internal data class ExpensesUiState(
    val loading: Boolean = true,
    val debts: List<Debt> = emptyList(),
    val error: String? = null,
)

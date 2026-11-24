package fr.coloc.app.ui.expenses

import fr.coloc.app.data.repository.ExpensesData

internal data class ExpensesUiState(
    val loading: Boolean = true,
    val data: ExpensesData? = null,
    val settling: Boolean = false,
    val error: String? = null,
)

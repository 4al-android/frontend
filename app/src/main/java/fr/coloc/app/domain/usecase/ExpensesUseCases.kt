package fr.coloc.app.domain.usecase

import fr.coloc.app.data.repository.Debt
import fr.coloc.app.data.repository.ExpenseRepository
import fr.coloc.app.data.repository.ExpensesData

internal class LoadExpensesUseCase(private val expenses: ExpenseRepository) {
    suspend operator fun invoke(): Result<ExpensesData> = expenses.load()
}

internal class SettleDebtUseCase(private val expenses: ExpenseRepository) {
    suspend operator fun invoke(debt: Debt): Result<Unit> = expenses.settle(debt)
}

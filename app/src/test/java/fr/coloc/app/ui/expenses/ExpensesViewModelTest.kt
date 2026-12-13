package fr.coloc.app.ui.expenses

import fr.coloc.app.data.repository.Debt
import fr.coloc.app.data.repository.ExpenseRepository
import fr.coloc.app.data.repository.ExpensesData
import fr.coloc.app.domain.usecase.LoadExpensesUseCase
import fr.coloc.app.domain.usecase.SettleDebtUseCase
import fr.coloc.app.testing.MainDispatcherRule
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.wheneverBlocking

class ExpensesViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val data = mock<ExpensesData>()
    private val debt = Debt("Erwan", "Rémy", 5.60, "3", "2", involvesMe = true)
    private val repository = mock<ExpenseRepository> {
        onBlocking { load() } doReturn Result.success(data)
        onBlocking { settle(debt) } doReturn Result.success(Unit)
    }

    private fun viewModel() = ExpensesViewModel(LoadExpensesUseCase(repository), SettleDebtUseCase(repository))

    @Test
    fun `charge les dépenses`() {
        val state = viewModel().uiState.value
        assertSame(data, state.data)
        assertFalse(state.loading)
        assertNull(state.error)
    }

    @Test
    fun `un échec de chargement affiche l'erreur`() {
        wheneverBlocking { repository.load() } doReturn Result.failure(IOException())
        val state = viewModel().uiState.value
        assertEquals("Une erreur est survenue.", state.error)
        assertFalse(state.loading)
    }

    @Test
    fun `rembourser recharge les dépenses`() {
        val vm = viewModel()
        vm.settle(debt)
        verifyBlocking(repository) { settle(debt) }
        verifyBlocking(repository, times(2)) { load() }
        assertFalse(vm.uiState.value.settling)
    }

    @Test
    fun `un remboursement refusé garde les données et affiche l'erreur`() {
        wheneverBlocking { repository.settle(debt) } doReturn Result.failure(IOException("Refusé"))
        val vm = viewModel()
        vm.settle(debt)
        assertEquals("Refusé", vm.uiState.value.error)
        assertFalse(vm.uiState.value.settling)
        assertSame(data, vm.uiState.value.data)
    }
}

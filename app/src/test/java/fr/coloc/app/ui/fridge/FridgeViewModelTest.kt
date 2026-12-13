package fr.coloc.app.ui.fridge

import fr.coloc.app.data.model.Category
import fr.coloc.app.data.model.Product
import fr.coloc.app.data.repository.FridgeRepository
import fr.coloc.app.domain.usecase.AddFridgeProductUseCase
import fr.coloc.app.domain.usecase.ObserveFridgeUseCase
import fr.coloc.app.domain.usecase.RefreshFridgeUseCase
import fr.coloc.app.domain.usecase.SetProductQuantityUseCase
import fr.coloc.app.testing.MainDispatcherRule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verifyBlocking

class FridgeViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val products = MutableStateFlow(
        listOf(
            Product("1", "Yaourts", Category.Fresh, owner = "Léa", expiresIn = 1),
            Product("2", "Riz", Category.Pantry, mine = true, owner = "Rémy"),
            Product("3", "Lait", Category.Fresh),
        ),
    )
    private val repository = mock<FridgeRepository> {
        on { this.products } doReturn products
    }

    private fun viewModel() = FridgeViewModel(
        ObserveFridgeUseCase(repository),
        RefreshFridgeUseCase(repository),
        SetProductQuantityUseCase(repository),
        AddFridgeProductUseCase(repository),
    )

    @Test
    fun `filtre, recherche et tri modifient l'état`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(3, vm.uiState.value.active.size)
        vm.onFilter(Filter.Mine)
        assertEquals(listOf("Riz"), vm.uiState.value.inventory.map { it.name })
        vm.onFilter(Filter.Shared)
        assertEquals(listOf("Lait"), vm.uiState.value.inventory.map { it.name })
        vm.onFilter(Filter.All)
        vm.onToggleSearch()
        assertTrue(vm.uiState.value.controls.searchOpen)
        vm.onQuery("yao")
        assertEquals(listOf("Yaourts"), vm.uiState.value.inventory.map { it.name })
        vm.onToggleSearch()
        assertFalse(vm.uiState.value.controls.searchOpen)
        assertEquals("", vm.uiState.value.controls.query)
        vm.onToggleSort()
        assertTrue(vm.uiState.value.controls.sorted)
        assertEquals(listOf("Lait", "Riz", "Yaourts"), vm.uiState.value.inventory.map { it.name })
        assertEquals(1, vm.uiState.value.alerts)
        verifyBlocking(repository) { load() }
    }

    @Test
    fun `quantité et ajout passent par le dépôt`() {
        val vm = viewModel()
        vm.onQuantity(products.value.first(), 3)
        vm.onAdd("Beurre", mine = true)
        verifyBlocking(repository) { setQuantity("1", 3) }
        verifyBlocking(repository) { add("Beurre", mine = true) }
    }
}

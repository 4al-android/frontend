package fr.coloc.app.ui.courses

import fr.coloc.app.data.repository.CoursesRepository
import fr.coloc.app.data.repository.ExpenseRepository
import fr.coloc.app.domain.usecase.AddCourseArticleUseCase
import fr.coloc.app.domain.usecase.AddScannedArticleUseCase
import fr.coloc.app.domain.usecase.CheckoutCoursesUseCase
import fr.coloc.app.domain.usecase.LoadCoursesUseCase
import fr.coloc.app.domain.usecase.LoadExpensesUseCase
import fr.coloc.app.domain.usecase.ToggleCourseArticleUseCase
import fr.coloc.app.testing.ColocMeApi
import fr.coloc.app.testing.FakeCoursesApi
import fr.coloc.app.testing.FakeExpenseApi
import fr.coloc.app.testing.MainDispatcherRule
import fr.coloc.app.testing.httpError
import fr.coloc.app.data.remote.dto.ProductDto
import fr.coloc.app.testing.shoppingItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CoursesViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val courses = FakeCoursesApi().apply { items += listOf(shoppingItem("a", "Bananes"), shoppingItem("b", "Riz")) }
    private val expenses = FakeExpenseApi()

    private fun viewModel(): CoursesViewModel {
        val coursesRepository = CoursesRepository(courses, ColocMeApi())
        return CoursesViewModel(
            LoadCoursesUseCase(coursesRepository),
            LoadExpensesUseCase(ExpenseRepository(expenses, ColocMeApi())),
            AddCourseArticleUseCase(coursesRepository),
            AddScannedArticleUseCase(coursesRepository),
            ToggleCourseArticleUseCase(coursesRepository),
            CheckoutCoursesUseCase(coursesRepository),
        )
    }

    @Test
    fun `charge la liste et les dépenses communes`() {
        val state = viewModel().uiState.value
        assertTrue(state.loaded)
        assertFalse(state.busy)
        assertEquals(listOf("Bananes", "Riz"), state.articles.map { it.name })
        assertEquals(2, state.toBuyCount)
        assertEquals(119.30, state.expenses!!.total, 0.001)
        assertEquals(67.10, state.expenses!!.members.first { it.name == "Racim" }.paid, 0.001)
        assertTrue(state.expenses!!.members.first { it.name == "Rémy" }.isMe)
    }

    @Test
    fun `l'échec des dépenses n'empêche pas d'afficher la liste`() {
        expenses.failure = httpError(500)
        val state = viewModel().uiState.value
        assertTrue(state.loaded)
        assertNull(state.expenses)
        assertNull(state.error)
        assertEquals(2, state.articles.size)
    }

    @Test
    fun `ajoute un article et coche puis décoche`() {
        val vm = viewModel()
        vm.onAdd("  Café  ")
        assertEquals("Café", vm.uiState.value.articles.last().name)
        assertEquals(3, vm.uiState.value.toBuyCount)

        vm.onToggle(vm.uiState.value.articles.first())
        assertTrue(vm.uiState.value.articles.first().checked)
        assertEquals(2, vm.uiState.value.toBuyCount)

        vm.onToggle(vm.uiState.value.articles.first())
        assertFalse(vm.uiState.value.articles.first().checked)
    }

    @Test
    fun `ajoute le produit scanné`() {
        courses.products["3017620422003"] = ProductDto("p1", "Pâte à tartiner", "piece")
        val vm = viewModel()
        vm.onScanned("3017620422003")
        assertEquals("Pâte à tartiner", vm.uiState.value.articles.last().name)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `code-barres inconnu affiche une erreur sans rien ajouter`() {
        val vm = viewModel()
        vm.onScanned("0000000000000")
        assertEquals(2, vm.uiState.value.articles.size)
        assertTrue(vm.uiState.value.error!!.contains("0000000000000"))
        assertFalse(vm.uiState.value.sessionExpired)
    }

    @Test
    fun `valide les articles cochés en une dépense et recharge les soldes`() {
        val vm = viewModel()
        vm.onToggle(vm.uiState.value.articles.first())
        assertEquals(listOf("a"), vm.uiState.value.toCheckout.map { it.id })

        expenses.members = expenses.members.map { it.copy(paidCents = it.paidCents + 1250) }
        vm.onCheckout(1250, toFridgeIds = listOf("a"))

        val checkout = courses.checkouts.single()
        assertEquals(listOf("a"), checkout.itemIds)
        assertEquals(1250, checkout.totalCents)
        assertEquals(listOf("a"), checkout.toFridgeItemIds)
        assertEquals(listOf("b"), vm.uiState.value.articles.map { it.id })
        assertEquals(144.30, vm.uiState.value.expenses!!.total, 0.001)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `ne valide rien sans article coché ou sans montant`() {
        val vm = viewModel()
        vm.onCheckout(1250, emptyList())
        vm.onToggle(vm.uiState.value.articles.first())
        vm.onCheckout(0, emptyList())
        assertTrue(courses.checkouts.isEmpty())
    }

    @Test
    fun `ignore un nom vide`() {
        val vm = viewModel()
        vm.onAdd("   ")
        assertEquals(2, vm.uiState.value.articles.size)
    }

    @Test
    fun `session expirée signalée sur 401`() {
        courses.failure = httpError(401)
        val state = viewModel().uiState.value
        assertFalse(state.loaded)
        assertTrue(state.sessionExpired)
    }

    @Test
    fun `le tri tourne entre ajout, nom et prix`() {
        val vm = viewModel()
        vm.onCycleSort()
        assertEquals(CoursesSort.NAME, vm.uiState.value.sort)
        vm.onCycleSort()
        vm.onCycleSort()
        assertEquals(CoursesSort.ADDED, vm.uiState.value.sort)
    }
}

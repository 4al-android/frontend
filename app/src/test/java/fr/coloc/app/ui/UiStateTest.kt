package fr.coloc.app.ui

import fr.coloc.app.data.local.demoActivity
import fr.coloc.app.data.local.demoContributions
import fr.coloc.app.data.local.demoProducts
import fr.coloc.app.data.model.Owner
import fr.coloc.app.ui.fridge.Filter
import fr.coloc.app.ui.fridge.FridgeControls
import fr.coloc.app.ui.fridge.fridgeUiState
import fr.coloc.app.ui.home.homeUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class UiStateTest {
    @Test
    fun fridgeSummaryMatchesDemo() {
        val state = fridgeUiState(demoProducts, FridgeControls())
        assertEquals(24, state.active.size)
        assertEquals(3, state.alerts)
        assertEquals(2, state.lowStock)
        assertEquals(listOf(11, 8, 5), state.categoryCounts)
        assertEquals(listOf(1, 2, 3), state.expiring.map { it.expiresIn })
    }

    @Test
    fun fridgeFiltersSearchAndSort() {
        val mine = fridgeUiState(demoProducts, FridgeControls(filter = Filter.Mine))
        assertEquals(listOf("Pommes", "Fromage frais", "Myrtilles"), mine.inventory.map { it.name })
        val shared = fridgeUiState(demoProducts, FridgeControls(filter = Filter.Shared))
        assertTrue(shared.inventory.all { it.owner == null && !it.mine })
        val search = fridgeUiState(demoProducts, FridgeControls(query = " pois "))
        assertEquals(listOf("Pois chiches", "Petits pois"), search.inventory.map { it.name })
        val sorted = fridgeUiState(demoProducts, FridgeControls(sorted = true))
        assertEquals(sorted.inventory.sortedBy { it.name }, sorted.inventory)
        val empty = fridgeUiState(demoProducts.map { it.copy(quantity = 0) }, FridgeControls())
        assertTrue(empty.inventory.isEmpty())
    }

    @Test
    fun homeDerivesTasksAndFridgeAlerts() {
        val state = homeUiState(Owner.Remy, demoContributions, demoActivity, demoProducts, LocalDate.of(2026, 12, 2))
        assertEquals(7, state.tasksDone)
        assertEquals(10, state.tasksTotal)
        assertEquals(0.7f, state.progress)
        assertEquals("Lait demi-écrémé", state.expiring?.name)
        assertEquals("Œufs", state.lowStock?.name)
        assertEquals("MER. 2 DÉCEMBRE", state.dateLabel)
        assertEquals(49, state.weekNumber)
    }
}

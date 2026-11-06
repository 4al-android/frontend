package fr.coloc.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FridgeProductsTest {
    @Test
    fun stockReactsToQuantityChanges() {
        val eggs = demoProducts.first { it.name == "Œufs" }
        assertEquals("2 restants", eggs.amount)
        assertTrue(eggs.lowStock)
        assertFalse(eggs.copy(quantity = 3).lowStock)
        assertFalse(eggs.copy(quantity = 0).active)
        assertFalse(eggs.copy(quantity = 0).lowStock)
    }

    @Test
    fun demoMatchesFridgeSummary() {
        assertEquals(listOf(11, 8, 5), Category.entries.map { category ->
            demoProducts.count { it.category == category }
        })
        assertEquals(3, demoProducts.count { it.expiresIn != null })
        assertEquals(2, demoProducts.count(Product::lowStock))
    }
}

package fr.coloc.app.data

import fr.coloc.app.data.local.demoProducts
import fr.coloc.app.data.model.Category
import fr.coloc.app.data.model.Product
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductTest {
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
    fun initialHandlesEmptyNamesAndEmoji() {
        assertEquals("?", Product("1", "", Category.Fresh).initial)
        assertEquals("L", Product("1", "lait", Category.Fresh).initial)
        assertEquals("🥚", Product("1", "🥚 œufs", Category.Fresh).initial)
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

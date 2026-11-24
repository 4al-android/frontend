package fr.coloc.app.data

import fr.coloc.app.data.local.demoProducts
import fr.coloc.app.data.repository.FridgeRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class FridgeRepositoryTest {
    @Test
    fun updatesQuantityWithoutGoingNegative() = runBlocking {
        val repository = FridgeRepository()
        repository.setQuantity(1, 5)
        assertEquals(5, repository.products.value.first { it.id == "1" }.quantity)
        repository.setQuantity(1, -1)
        assertEquals(0, repository.products.value.first { it.id == "1" }.quantity)
    }

    @Test
    fun addsProductOnTopWithNextId() = runBlocking {
        val repository = FridgeRepository()
        repository.add("Miel")
        val added = repository.products.value.first()
        assertEquals("Miel", added.name)
        assertEquals((demoProducts.size + 1).toString(), added.id)
    }
}

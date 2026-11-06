package fr.coloc.app.data.repository

import fr.coloc.app.data.local.demoProducts
import fr.coloc.app.data.model.Category
import fr.coloc.app.data.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Source unique du contenu du frigo. Les sources Retrofit/Room se brancheront ici. */
internal class FridgeRepository(initial: List<Product> = demoProducts) {
    private val _products = MutableStateFlow(initial)
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    fun setQuantity(id: Int, quantity: Int) = _products.update { products ->
        products.map { if (it.id == id) it.copy(quantity = quantity.coerceAtLeast(0)) else it }
    }

    fun add(name: String) = _products.update { products ->
        val nextId = (products.maxOfOrNull { it.id } ?: 0) + 1
        listOf(Product(nextId, name, Category.Pantry)) + products
    }
}

package fr.coloc.app.domain.usecase

import fr.coloc.app.data.model.Product
import fr.coloc.app.data.repository.FridgeRepository
import kotlinx.coroutines.flow.StateFlow

internal class ObserveFridgeUseCase(private val fridge: FridgeRepository) {
    val products: StateFlow<List<Product>> get() = fridge.products
}

internal class RefreshFridgeUseCase(private val fridge: FridgeRepository) {
    suspend operator fun invoke() {
        try {
            fridge.load()
        } catch (_: Exception) {}
    }
}

internal class SetProductQuantityUseCase(private val fridge: FridgeRepository) {
    suspend operator fun invoke(productId: String, quantity: Int) = fridge.setQuantity(productId, quantity)
}

internal class AddFridgeProductUseCase(private val fridge: FridgeRepository) {
    suspend operator fun invoke(name: String, mine: Boolean = false) = fridge.add(name, mine = mine)
}

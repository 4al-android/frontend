package fr.coloc.app.domain.usecase

import fr.coloc.app.data.model.Activity
import fr.coloc.app.data.model.Badges
import fr.coloc.app.data.model.Contribution
import fr.coloc.app.data.model.Owner
import fr.coloc.app.data.model.Product
import fr.coloc.app.data.repository.ColocRepository
import fr.coloc.app.data.repository.FridgeRepository
import kotlinx.coroutines.flow.StateFlow

internal class ObserveHomeUseCase(
    private val coloc: ColocRepository,
    private val fridge: FridgeRepository,
) {
    val currentUser: Owner get() = coloc.currentUser
    val contributions: StateFlow<List<Contribution>> get() = coloc.contributions
    val activity: StateFlow<Activity> get() = coloc.activity
    val badges: StateFlow<Badges> get() = coloc.badges
    val products: StateFlow<List<Product>> get() = fridge.products
}

internal class RefreshHomeUseCase(
    private val coloc: ColocRepository,
    private val fridge: FridgeRepository,
) {
    suspend operator fun invoke() {
        try {
            coloc.load()
        } catch (_: Exception) {}
        try {
            fridge.load()
        } catch (_: Exception) {}
    }
}

internal class ToggleThanksUseCase(private val coloc: ColocRepository) {
    suspend operator fun invoke() = coloc.toggleThanks()
}

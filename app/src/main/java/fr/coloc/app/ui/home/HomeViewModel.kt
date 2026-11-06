package fr.coloc.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.model.Activity
import fr.coloc.app.data.model.Contribution
import fr.coloc.app.data.model.Owner
import fr.coloc.app.data.model.Product
import fr.coloc.app.data.repository.ColocRepository
import fr.coloc.app.data.repository.FridgeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

internal data class HomeUiState(
    val user: Owner,
    val contributions: List<Contribution>,
    val tasksDone: Int,
    val tasksTotal: Int,
    val expiring: Product?,
    val lowStock: Product?,
    val activity: Activity,
) {
    val progress get() = if (tasksTotal == 0) 0f else tasksDone.toFloat() / tasksTotal
}

internal fun homeUiState(
    user: Owner,
    contributions: List<Contribution>,
    activity: Activity,
    products: List<Product>,
) = HomeUiState(
    user = user,
    contributions = contributions,
    tasksDone = contributions.sumOf { it.done },
    tasksTotal = contributions.sumOf { it.total },
    expiring = products.filter { it.active && it.expiresIn != null }.minByOrNull { it.expiresIn!! },
    lowStock = products.firstOrNull(Product::lowStock),
    activity = activity,
)

internal class HomeViewModel(
    private val coloc: ColocRepository,
    fridge: FridgeRepository,
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> =
        combine(coloc.contributions, coloc.activity, fridge.products) { contributions, activity, products ->
            homeUiState(coloc.currentUser, contributions, activity, products)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            homeUiState(coloc.currentUser, coloc.contributions.value, coloc.activity.value, fridge.products.value),
        )

    fun onThanks() = coloc.toggleThanks()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                HomeViewModel(app.colocRepository, app.fridgeRepository)
            }
        }
    }
}

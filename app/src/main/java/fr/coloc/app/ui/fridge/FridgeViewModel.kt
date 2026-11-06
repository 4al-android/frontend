package fr.coloc.app.ui.fridge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.model.Category
import fr.coloc.app.data.model.Owner
import fr.coloc.app.data.model.Product
import fr.coloc.app.data.repository.FridgeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

internal enum class Filter(val label: String) {
    All("Tout"), Shared("Commun"), Mine("À moi"),
}

internal data class FridgeControls(
    val filter: Filter = Filter.All,
    val searchOpen: Boolean = false,
    val query: String = "",
    val sorted: Boolean = false,
)

internal data class FridgeUiState(
    val controls: FridgeControls,
    val active: List<Product>,
    val expiring: List<Product>,
    val inventory: List<Product>,
    val alerts: Int,
    val lowStock: Int,
    val categoryCounts: List<Int>,
)

internal fun fridgeUiState(products: List<Product>, controls: FridgeControls, currentUser: Owner): FridgeUiState {
    val active = products.filter(Product::active)
    val visible = active.filter { product ->
        product.name.contains(controls.query.trim(), ignoreCase = true) && when (controls.filter) {
            Filter.All -> true
            Filter.Shared -> product.owner == null
            Filter.Mine -> product.owner == currentUser
        }
    }
    return FridgeUiState(
        controls = controls,
        active = active,
        expiring = visible.filter { it.expiresIn != null }.sortedBy { it.expiresIn },
        inventory = if (controls.sorted) visible.sortedBy { it.name } else visible,
        alerts = active.count { it.expiresIn != null },
        lowStock = active.count(Product::lowStock),
        categoryCounts = Category.entries.map { category -> active.count { it.category == category } },
    )
}

internal class FridgeViewModel(
    private val repository: FridgeRepository,
    private val currentUser: Owner,
) : ViewModel() {
    private val controls = MutableStateFlow(FridgeControls())

    val uiState: StateFlow<FridgeUiState> = combine(repository.products, controls) { products, controls ->
        fridgeUiState(products, controls, currentUser)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        fridgeUiState(repository.products.value, controls.value, currentUser),
    )

    fun onFilter(filter: Filter) = controls.update { it.copy(filter = filter) }

    fun onToggleSearch() = controls.update {
        it.copy(searchOpen = !it.searchOpen, query = if (it.searchOpen) "" else it.query)
    }

    fun onQuery(query: String) = controls.update { it.copy(query = query) }

    fun onToggleSort() = controls.update { it.copy(sorted = !it.sorted) }

    fun onQuantity(product: Product, quantity: Int) = repository.setQuantity(product.id, quantity)

    fun onAdd(name: String) = repository.add(name)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                FridgeViewModel(app.fridgeRepository, app.colocRepository.currentUser)
            }
        }
    }
}

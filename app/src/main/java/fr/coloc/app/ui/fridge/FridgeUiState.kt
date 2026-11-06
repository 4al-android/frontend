package fr.coloc.app.ui.fridge

import fr.coloc.app.data.model.Category
import fr.coloc.app.data.model.Owner
import fr.coloc.app.data.model.Product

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

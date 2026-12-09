package fr.coloc.app.ui.fridge

import androidx.annotation.StringRes
import fr.coloc.app.R
import fr.coloc.app.data.model.Category
import fr.coloc.app.data.model.Product

internal enum class Filter(@StringRes val label: Int) {
    All(R.string.fridge_filter_all), Shared(R.string.fridge_filter_shared), Mine(R.string.fridge_filter_mine),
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

internal fun fridgeUiState(products: List<Product>, controls: FridgeControls): FridgeUiState {
    val active = products.filter(Product::active)
    val visible = active.filter { product ->
        product.name.contains(controls.query.trim(), ignoreCase = true) && when (controls.filter) {
            Filter.All -> true
            Filter.Shared -> product.owner == null
            Filter.Mine -> product.mine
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

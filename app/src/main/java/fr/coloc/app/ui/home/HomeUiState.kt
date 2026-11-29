package fr.coloc.app.ui.home

import fr.coloc.app.data.model.Activity
import fr.coloc.app.data.model.Badges
import fr.coloc.app.data.model.Contribution
import fr.coloc.app.data.model.Owner
import fr.coloc.app.data.model.Product

internal data class HomeUiState(
    val user: Owner,
    val contributions: List<Contribution>,
    val tasksDone: Int,
    val tasksTotal: Int,
    val expiring: Product?,
    val lowStock: Product?,
    val activity: Activity,
    val badges: Badges = Badges(),
) {
    val progress get() = if (tasksTotal == 0) 0f else tasksDone.toFloat() / tasksTotal
}

internal fun homeUiState(
    user: Owner,
    contributions: List<Contribution>,
    activity: Activity,
    products: List<Product>,
    badges: Badges = Badges(),
) = HomeUiState(
    user = user,
    contributions = contributions,
    tasksDone = contributions.sumOf { it.done },
    tasksTotal = contributions.sumOf { it.total },
    expiring = products.filter { it.active && it.expiresIn != null }.minByOrNull { it.expiresIn!! },
    lowStock = products.firstOrNull(Product::lowStock),
    activity = activity,
    badges = badges,
)

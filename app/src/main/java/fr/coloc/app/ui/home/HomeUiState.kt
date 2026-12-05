package fr.coloc.app.ui.home

import fr.coloc.app.data.model.Activity
import fr.coloc.app.data.model.Contribution
import fr.coloc.app.data.model.Owner
import fr.coloc.app.data.model.Product
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.IsoFields
import java.util.Locale

internal data class HomeUiState(
    val user: Owner,
    val dateLabel: String,
    val weekNumber: Int,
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
    today: LocalDate,
) = HomeUiState(
    user = user,
    dateLabel = today.format(DateTimeFormatter.ofPattern("EEE d MMMM", Locale.FRENCH)).uppercase(Locale.FRENCH),
    weekNumber = today.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR),
    contributions = contributions,
    tasksDone = contributions.sumOf { it.done },
    tasksTotal = contributions.sumOf { it.total },
    expiring = products.filter { it.active && it.expiresIn != null }.minByOrNull { it.expiresIn!! },
    lowStock = products.firstOrNull(Product::lowStock),
    activity = activity,
)

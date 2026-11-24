package fr.coloc.app.ui.expenses

import java.util.Locale
import kotlin.math.abs

internal fun Double.euros(): String = String.format(Locale.FRANCE, "%.2f €", this)

internal fun Double.signedEuros(): String = (if (this >= 0) "+" else "−") + abs(this).euros()

internal fun initials(name: String) = name.take(2).uppercase(Locale.FRANCE)

private val Months = listOf(
    "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
    "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre",
)

internal fun monthLabel(month: String): String {
    val parts = month.split("-")
    val name = parts.getOrNull(1)?.toIntOrNull()?.let { Months.getOrNull(it - 1) } ?: return month
    return "$name ${parts[0]}"
}

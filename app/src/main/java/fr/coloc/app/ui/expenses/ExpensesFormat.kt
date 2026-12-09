package fr.coloc.app.ui.expenses

import fr.coloc.app.AppText
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

internal fun Double.euros(): String = String.format(Locale.FRANCE, "%.2f €", this)

internal fun Double.signedEuros(): String = (if (this >= 0) "+" else "−") + abs(this).euros()

internal fun initials(name: String) = name.take(2).uppercase(Locale.FRANCE)

internal fun monthLabel(month: String): String {
    val parts = month.split("-")
    val name = parts.getOrNull(1)?.toIntOrNull()?.takeIf { it in 1..12 }
        ?.let { Month.of(it).getDisplayName(TextStyle.FULL_STANDALONE, AppText.locale).replaceFirstChar(Char::titlecase) }
        ?: return month
    return "$name ${parts[0]}"
}

package fr.coloc.app.ui.courses

import androidx.annotation.StringRes
import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.data.repository.ExpensesData
import java.text.Collator

internal enum class CoursesSort(@StringRes val label: Int) {
    ADDED(R.string.shopping_sort_added),
    NAME(R.string.shopping_sort_name),
    PRICE(R.string.shopping_sort_price),
}

internal data class CoursesUiState(
    val articles: List<ShoppingArticle> = emptyList(),
    val expenses: ExpensesData? = null,
    val sort: CoursesSort = CoursesSort.ADDED,
    val busy: Boolean = false,
    val loaded: Boolean = false,
    val error: String? = null,
    val sessionExpired: Boolean = false,
) {
    val toBuyCount: Int get() = articles.count { !it.checked }
    val sortedArticles: List<ShoppingArticle> get() = sortedArticles(articles, sort)
    val toCheckout: List<ShoppingArticle> get() = articles.filter { it.checked }
    val estimatedCheckoutCents: Int get() = toCheckout.sumOf { it.estimatedPriceCents ?: 0 }
}

internal fun sortedArticles(articles: List<ShoppingArticle>, sort: CoursesSort): List<ShoppingArticle> {
    val sorted = when (sort) {
        CoursesSort.ADDED -> articles
        CoursesSort.NAME -> articles.sortedWith(compareBy(Collator.getInstance(AppText.locale)) { it.name })
        CoursesSort.PRICE -> articles.sortedByDescending { it.estimatedPriceCents ?: -1 }
    }
    return sorted.sortedBy { it.checked }
}

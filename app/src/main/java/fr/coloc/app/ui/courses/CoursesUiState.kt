package fr.coloc.app.ui.courses

import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.data.repository.ExpensesData
import java.text.Collator
import java.util.Locale

internal enum class CoursesSort(val label: String) {
    ADDED("Ajout"),
    NAME("Nom"),
    PRICE("Prix"),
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
        CoursesSort.NAME -> articles.sortedWith(compareBy(Collator.getInstance(Locale.FRENCH)) { it.name })
        CoursesSort.PRICE -> articles.sortedByDescending { it.estimatedPriceCents ?: -1 }
    }
    return sorted.sortedBy { it.checked }
}

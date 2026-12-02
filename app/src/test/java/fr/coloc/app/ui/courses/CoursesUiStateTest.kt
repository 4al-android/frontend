package fr.coloc.app.ui.courses

import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.data.repository.Debt
import org.junit.Assert.assertEquals
import org.junit.Test

class CoursesUiStateTest {
    private fun article(id: String, name: String, price: Int?, checked: Boolean = false) =
        ShoppingArticle(id, name, "1 pièce(s)", "Épicerie", "Léa", checked, price)

    private val articles = listOf(
        article("1", "riz", 249),
        article("2", "Bananes", null, checked = true),
        article("3", "Liquide vaisselle", 210),
        article("4", "Éponges", 420),
    )

    @Test
    fun `ordre d'ajout conservé, articles pris en dernier`() {
        assertEquals(listOf("1", "3", "4", "2"), sortedArticles(articles, CoursesSort.ADDED).map { it.id })
    }

    @Test
    fun `tri par nom alphabétique français`() {
        assertEquals(listOf("4", "3", "1", "2"), sortedArticles(articles, CoursesSort.NAME).map { it.id })
    }

    @Test
    fun `tri par prix décroissant, sans prix à la fin`() {
        val unpriced = articles + article("5", "Sel", null)
        assertEquals(listOf("4", "1", "3", "5", "2"), sortedArticles(unpriced, CoursesSort.PRICE).map { it.id })
    }

    @Test
    fun `estime le ticket à partir des articles cochés`() {
        val state = CoursesUiState(articles + article("5", "Café", 380, checked = true))
        assertEquals(listOf("2", "5"), state.toCheckout.map { it.id })
        assertEquals(380, state.estimatedCheckoutCents)
    }

    @Test
    fun `compte les articles à acheter`() {
        assertEquals(3, CoursesUiState(articles).toBuyCount)
    }
}

class ArticleSubtitleTest {
    @Test
    fun `affiche l'auteur et le prix estimé s'il est connu`() {
        val article = ShoppingArticle("1", "Riz", "", "", "Léa", estimatedPriceCents = 249)
        assertEquals("Ajouté par Léa · ~2,49 €", articleSubtitle(article))
        assertEquals("Ajouté par Léa", articleSubtitle(article.copy(estimatedPriceCents = null)))
    }
}

class DebtLabelTest {
    private val debt = Debt("Rémy", "Léa", 2.5, "u2", "u1")

    @Test
    fun `formule le remboursement selon le point de vue`() {
        assertEquals("Rémy te doit 2,50 €", debtLabel(debt, "u1"))
        assertEquals("Tu dois 2,50 € à Léa", debtLabel(debt, "u2"))
        assertEquals("Rémy doit 2,50 € à Léa", debtLabel(debt, "u3"))
    }
}

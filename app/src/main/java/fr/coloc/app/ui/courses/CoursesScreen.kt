package fr.coloc.app.ui.courses

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.Owner
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Caption
import fr.coloc.app.ui.components.Heading
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.components.Section
import fr.coloc.app.ui.theme.colors
import fr.coloc.app.ui.theme.memberColor

private enum class ArticleFilter(val label: String) {
    ALL("Tout"), TO_BUY("À prendre"), IN_BASKET("Dans le panier"),
}

private data class ShoppingArticle(
    val id: Int,
    val name: String,
    val detail: String,
    val category: String,
    val addedBy: Owner?,
)

private val demoArticles = listOf(
    ShoppingArticle(1, "Bananes", "1 grappe", "Fruits et légumes", null),
    ShoppingArticle(2, "Lait demi-écrémé", "2 × 1 L", "Frais", Owner.Remy),
    ShoppingArticle(3, "Tomates", "500 g", "Fruits et légumes", Owner.Erwan),
    ShoppingArticle(4, "Café moulu", "1 paquet", "Épicerie", Owner.Racim),
    ShoppingArticle(5, "Riz basmati", "1 kg", "Épicerie", null),
    ShoppingArticle(6, "Liquide vaisselle", "1 flacon", "Maison", Owner.Lea),
)

@Composable
internal fun ColumnScope.CoursesScreen() {
    var articles by remember { mutableStateOf(demoArticles) }
    var checked by rememberSaveable { mutableStateOf(emptySet<Int>()) }
    var filter by rememberSaveable { mutableStateOf(ArticleFilter.ALL) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var newArticle by rememberSaveable { mutableStateOf("") }

    val visibleArticles = articles.filter { article ->
        when (filter) {
            ArticleFilter.ALL -> true
            ArticleFilter.TO_BUY -> article.id !in checked
            ArticleFilter.IN_BASKET -> article.id in checked
        }
    }

    Heading("Courses", "LISTE DE LA COLOC") {
        RoundIcon(R.drawable.fig_basket_activity, "Liste partagée")
        RoundIcon(R.drawable.fig_add, "Ajouter un article", onClick = { showAddDialog = true })
    }
    CourseSummary(articles.size, checked.size)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ArticleFilter.entries.forEach { option ->
            val selected = filter == option
            Box(
                Modifier.weight(1f).height(38.dp).background(
                    if (selected) colors.accent else colors.raised, CircleShape,
                ).semantics { this.selected = selected }
                    .clickable(role = Role.Tab) { filter = option },
                contentAlignment = Alignment.Center,
            ) {
                Label(
                    when (option) {
                        ArticleFilter.ALL -> "Tout · ${articles.size}"
                        ArticleFilter.TO_BUY -> "À prendre · ${articles.size - checked.size}"
                        ArticleFilter.IN_BASKET -> "Pris · ${checked.size}"
                    },
                    12, 700, if (selected) Color.White else colors.muted,
                )
            }
        }
    }

    val groups = visibleArticles.groupBy { it.category }
    if (groups.isEmpty()) {
        Panel(Modifier.fillMaxWidth(), 22.dp) {
            Column(
                Modifier.fillMaxWidth().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Label(if (filter == ArticleFilter.IN_BASKET) "Le panier est vide" else "Tout est dans le panier", 16, 700)
                Label("Les articles apparaîtront ici.", 13, 600, colors.muted)
            }
        }
    } else {
        groups.forEach { (category, items) ->
            Section(category, "${items.size} article${if (items.size > 1) "s" else ""}")
            Panel(Modifier.fillMaxWidth(), 22.dp) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    items.forEachIndexed { index, article ->
                        if (index > 0) Spacer(Modifier.fillMaxWidth().height(1.dp).background(colors.border))
                        ShoppingArticleRow(
                            article, article.id in checked,
                            onToggle = {
                                checked = if (article.id in checked) checked - article.id else checked + article.id
                            },
                        )
                    }
                }
            }
        }
    }

    Panel(Modifier.fillMaxWidth(), 20.dp) {
        Row(
            Modifier.fillMaxWidth().clickable { showAddDialog = true }.padding(horizontal = 17.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.size(34.dp).background(colors.greenBg, CircleShape), contentAlignment = Alignment.Center) {
                Label("+", 21, 600, colors.accentText)
            }
            Column(Modifier.weight(1f)) {
                Label("Ajouter un article", 14, 700)
                Label("Il sera partagé avec la coloc", 12, 600, colors.muted)
            }
            Label("Ajouter", 13, 700, colors.accentText)
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
                newArticle = ""
            },
            title = { Label("Ajouter aux courses", 20, 800) },
            text = {
                OutlinedTextField(
                    value = newArticle,
                    onValueChange = { newArticle = it },
                    label = { Text("Nom de l’article") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newArticle.isNotBlank(),
                    onClick = {
                        val name = newArticle.trim()
                        articles = articles + ShoppingArticle(
                            (articles.maxOfOrNull { it.id } ?: 0) + 1,
                            name,
                            "À préciser",
                            "Épicerie",
                            Owner.Remy,
                        )
                        newArticle = ""
                        showAddDialog = false
                    },
                ) { Label("Ajouter", 14, 700, colors.accentText) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; newArticle = "" }) {
                    Label("Annuler", 14, 700, colors.muted)
                }
            },
        )
    }
}

@Composable
private fun CourseSummary(total: Int, checked: Int) {
    Panel(Modifier.fillMaxWidth(), 24.dp) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Caption("CETTE SEMAINE")
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Label((total - checked).toString(), 34, 800, line = 42)
                        Label("article${if (total - checked > 1) "s" else ""} à prendre", 14, 600, colors.muted,
                            Modifier.padding(bottom = 4.dp))
                    }
                }
                Box(Modifier.size(48.dp).background(colors.greenBg, CircleShape), contentAlignment = Alignment.Center) {
                    Label("${if (total == 0) 0 else checked * 100 / total}%", 13, 800, colors.accentText)
                }
            }
            Box(Modifier.fillMaxWidth().height(7.dp).background(colors.raised, CircleShape)) {
                if (total > 0) {
                    Box(
                        Modifier.fillMaxWidth((checked.toFloat() / total).coerceIn(0f, 1f))
                            .fillMaxHeight().background(colors.accent, CircleShape),
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Label("${checked} pris", 12, 600, colors.muted)
                Label("${total - checked} restant${if (total - checked > 1) "s" else ""}", 12, 700, colors.accentText)
            }
        }
    }
}

@Composable
private fun ShoppingArticleRow(article: ShoppingArticle, checked: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Box(
            Modifier.size(40.dp).background(if (checked) colors.greenBg else colors.raised, RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Label(article.name.take(1).uppercase(), 17, 800, if (checked) colors.accentText else colors.text)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Label(
                article.name, 14, 700, if (checked) colors.muted else colors.text,
                line = 19,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Label(article.detail, 12, 600, colors.muted)
                Label("·", 12, 700, colors.muted)
                article.addedBy?.let { owner ->
                    Initials(owner.initials, memberColor(owner), 18.dp, 7)
                    Label(owner.label, 11, 600, colors.muted)
                } ?: Label("Commun", 11, 600, colors.muted)
            }
        }
        Box(
            Modifier.size(27.dp).background(if (checked) colors.accent else Color.Transparent, CircleShape)
                .border(1.5.dp, if (checked) colors.accent else colors.border, CircleShape)
                .clickable(role = Role.Checkbox, onClick = onToggle),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) Label("✓", 15, 800, Color.White, line = 18)
        }
    }
}

@PagePreviews
@Composable
private fun CoursesPreview() = PreviewPage { CoursesScreen() }

@Preview(name = "Courses · panier commencé", widthDp = 393, heightDp = 1500)
@Composable
private fun CoursesStartedPreview() = PreviewPage {
    var checked by remember { mutableStateOf(setOf(1, 3)) }
    CourseSummary(demoArticles.size, checked.size)
    Section("Fruits et légumes", "2 articles")
    Panel(Modifier.fillMaxWidth(), 22.dp) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            demoArticles.take(3).forEach { article ->
                ShoppingArticleRow(article, article.id in checked) {
                    checked = if (article.id in checked) checked - article.id else checked + article.id
                }
            }
        }
    }
}

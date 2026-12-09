package fr.coloc.app.ui.courses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ShoppingListCard(
    articles: List<ShoppingArticle>,
    onToggle: (ShoppingArticle) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
) {
    Panel(modifier.fillMaxWidth(), 32.dp) {
        if (articles.isEmpty()) {
            Column(
                Modifier.fillMaxWidth().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Label(stringResource(R.string.shopping_empty), 16, 700)
                Label(stringResource(R.string.shopping_empty_desc), 13, 600, colors.muted)
            }
            return@Panel
        }
        Column(Modifier.padding(horizontal = 24.dp, vertical = 4.dp)) {
            articles.forEachIndexed { index, article ->
                key(article.id) {
                    if (index > 0) Spacer(Modifier.fillMaxWidth().height(1.dp).background(colors.border))
                    ShoppingItemRow(article, { onToggle(article) }, enabled, readOnly)
                }
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun ShoppingListCardPreview() = ColocTheme {
    ShoppingListCard(
        listOf(
            ShoppingArticle("1", "Liquide vaisselle", "", "", "Erwan", estimatedPriceCents = 210),
            ShoppingArticle("2", "Riz basmati 1 kg", "", "", "Léa", estimatedPriceCents = 249),
            ShoppingArticle("3", "Bananes", "", "", "Rémy", estimatedPriceCents = 189),
        ),
        {}, Modifier.padding(16.dp),
    )
}

@ComponentPreviews
@Composable
private fun EmptyShoppingListCardPreview() = ColocTheme {
    ShoppingListCard(emptyList(), {}, Modifier.padding(16.dp))
}

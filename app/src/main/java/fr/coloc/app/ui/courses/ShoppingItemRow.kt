package fr.coloc.app.ui.courses

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.expenses.euros
import fr.coloc.app.ui.expenses.initials
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ShoppingItemRow(article: ShoppingArticle, onToggle: () -> Unit, enabled: Boolean = true, readOnly: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 76.dp)
            .then(
                if (readOnly) Modifier
                else Modifier.toggleable(article.checked, enabled = enabled, role = Role.Checkbox, onValueChange = { onToggle() }),
            )
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (!readOnly) {
            Box(
                Modifier.size(28.dp).background(if (article.checked) colors.accent else Color.Transparent, CircleShape)
                    .border(2.dp, if (article.checked) colors.accent else colors.muted, CircleShape),
                contentAlignment = Alignment.Center,
            ) { if (article.checked) Glyph(R.drawable.fig_check, 16.dp, Color.White) }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Label(article.name, 17, 700, if (article.checked) colors.muted else colors.text)
            Label(articleSubtitle(article), 14, 500, colors.muted)
        }
        Initials(initials(article.addedBy), memberAvatarColor(article.addedBy), 40.dp, 14, article.addedByPhoto)
    }
}

internal fun articleSubtitle(article: ShoppingArticle): String =
    AppText.get(R.string.shopping_added_by, article.addedBy) + (article.estimatedPriceCents?.let { " · ~" + (it / 100.0).euros() } ?: "")

@ComponentPreviews
@Composable
private fun ShoppingItemRowPreview() = ColocTheme {
    Column(Modifier.padding(horizontal = 16.dp)) {
        ShoppingItemRow(ShoppingArticle("1", "Liquide vaisselle", "1 pièce(s)", "Maison", "Erwan", estimatedPriceCents = 210), {})
        ShoppingItemRow(ShoppingArticle("2", "Bananes", "1 pièce(s)", "Fruits", "Rémy", checked = true), {})
    }
}

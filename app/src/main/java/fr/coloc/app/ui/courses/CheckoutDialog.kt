package fr.coloc.app.ui.courses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.ColocSwitch
import fr.coloc.app.ui.components.ColocTextField
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors
import java.math.BigDecimal
import java.util.Locale

@Composable
internal fun CheckoutDialog(
    articles: List<ShoppingArticle>,
    estimatedCents: Int,
    onConfirm: (totalCents: Int, toFridgeIds: List<String>, personal: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    var amount by rememberSaveable { mutableStateOf(if (estimatedCents > 0) formatCents(estimatedCents) else "") }
    var toFridge by remember { mutableStateOf(emptySet<String>()) }
    var personal by rememberSaveable { mutableStateOf(false) }
    val totalCents = parseCents(amount)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Label(stringResource(R.string.checkout_title), 21, 800) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Label(
                    stringResource(if (personal) R.string.checkout_personal else R.string.checkout_shared),
                    14, 500, colors.muted,
                )
                ColocTextField(
                    amount, { amount = it }, R.drawable.fig_euro,
                    isError = amount.isNotEmpty() && totalCents == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Label(stringResource(R.string.fridge_for_me), 15, 700)
                        Label(stringResource(R.string.checkout_for_me_desc), 13, 500, colors.muted)
                    }
                    ColocSwitch(personal, { personal = it })
                }
                Label(stringResource(R.string.checkout_to_fridge), 15, 700)
                articles.forEach { article ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Label(article.name, 15, 600, modifier = Modifier.weight(1f))
                        ColocSwitch(article.id in toFridge, { checked ->
                            toFridge = if (checked) toFridge + article.id else toFridge - article.id
                        })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = totalCents != null, onClick = { totalCents?.let { onConfirm(it, toFridge.toList(), personal) } }) {
                Label(stringResource(R.string.validate), 14, 700, colors.accentText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Label(stringResource(R.string.cancel), 14, 700, colors.muted) }
        },
    )
}

internal fun formatCents(cents: Int): String = String.format(Locale.FRANCE, "%.2f", cents / 100.0)

internal fun parseCents(text: String): Int? {
    val value = text.trim().removeSuffix("€").trim().replace(',', '.').toBigDecimalOrNull() ?: return null
    if (value <= BigDecimal.ZERO || value.scale() > 2) return null
    return value.movePointRight(2).toInt()
}

@ComponentPreviews
@Composable
private fun CheckoutDialogPreview() = ColocTheme {
    CheckoutDialog(
        listOf(
            ShoppingArticle("1", "Liquide vaisselle", "", "", "Erwan", checked = true, estimatedPriceCents = 210),
            ShoppingArticle("2", "Lait demi-écrémé", "", "", "Léa", checked = true, estimatedPriceCents = 198),
        ),
        408, { _, _, _ -> }, {},
    )
}

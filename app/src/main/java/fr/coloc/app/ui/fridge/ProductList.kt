package fr.coloc.app.ui.fridge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.Product
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.expenses.initials
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ProductList(products: List<Product>, accessory: @Composable (Product) -> Unit) {
    Panel(Modifier.fillMaxWidth(), 24.dp) {
        Column(Modifier.padding(horizontal = 17.dp, vertical = 5.dp)) {
            products.forEachIndexed { index, product ->
                if (index > 0) HorizontalDivider(color = colors.border)
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 66.dp).padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val urgency = product.expiresIn?.let { it <= 2 }
                    val background = when (urgency) {
                        true -> colors.warningBg
                        false -> colors.greenBg
                        null -> colors.raised
                    }
                    val tint = when (urgency) {
                        true -> colors.warning
                        false -> colors.third
                        null -> colors.text
                    }
                    Box(
                        Modifier.size(42.dp).background(background, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) { Label(product.initial, 18, 800, tint) }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Label(product.name, 15, 700, line = 20)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Label("${product.amount} ·", 12, 600, if (product.lowStock) colors.third else colors.muted)
                            val owner = product.owner
                            if (owner == null) {
                                Glyph(R.drawable.fig_shared, 12.dp, colors.muted)
                            } else {
                                Initials(initials(owner), colors.third, 16.dp, 7)
                            }
                            Label(if (product.mine) stringResource(R.string.fridge_mine) else owner ?: stringResource(R.string.fridge_shared), 12, 600, colors.muted)
                        }
                    }
                    accessory(product)
                }
            }
        }
    }
}

@Composable
internal fun ExpiryBadge(product: Product) {
    val days = product.expiresIn ?: return
    val urgent = days <= 2
    val tint = if (urgent) colors.warning else colors.third
    Row(
        Modifier.background(if (urgent) colors.warningBg else colors.greenBg, CircleShape)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Glyph(R.drawable.fig_clock, 12.dp, tint)
        Label(if (days == 1) stringResource(R.string.tomorrow) else stringResource(R.string.days_short, days), 11, 700, tint, line = 15)
    }
}

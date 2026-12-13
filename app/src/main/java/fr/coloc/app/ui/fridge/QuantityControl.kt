package fr.coloc.app.ui.fridge

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.Product
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.colors

@Composable
internal fun QuantityControl(product: Product, onQuantity: (Product, Int) -> Unit) {
    Row(
        Modifier.background(colors.raised, CircleShape).padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        QuantityButton(R.drawable.fig_minus, stringResource(R.string.fridge_remove_unit, product.name)) {
            onQuantity(product, product.quantity - 1)
        }
        Box(Modifier.widthIn(min = 16.dp), contentAlignment = Alignment.Center) {
            Label(product.quantity.toString(), 12, 700)
        }
        QuantityButton(R.drawable.fig_increment, stringResource(R.string.fridge_add_unit, product.name)) {
            onQuantity(product, product.quantity + 1)
        }
    }
}

@Composable
private fun QuantityButton(asset: Int, description: String, onClick: () -> Unit) {
    Box(
        Modifier.size(26.dp).clip(CircleShape).background(colors.card)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Glyph(asset, 12.dp, colors.text, description) }
}

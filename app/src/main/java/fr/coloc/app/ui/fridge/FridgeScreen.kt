package fr.coloc.app.ui.fridge

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.coloc.app.R
import fr.coloc.app.data.local.demoProducts
import fr.coloc.app.data.model.Owner
import fr.coloc.app.data.model.Category
import fr.coloc.app.data.model.Product
import fr.coloc.app.ui.components.Caption
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Heading
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.components.Section
import fr.coloc.app.ui.components.Stat
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ColumnScope.FridgeScreen(viewModel: FridgeViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FridgeContent(
        state, viewModel::onFilter, viewModel::onToggleSearch, viewModel::onQuery,
        viewModel::onToggleSort, viewModel::onQuantity,
    )
}

/** Écran sans état : affiche l'UiState et remonte les clics. Utilisé tel quel par les previews. */
@Composable
private fun ColumnScope.FridgeContent(
    state: FridgeUiState,
    onFilter: (Filter) -> Unit,
    onToggleSearch: () -> Unit,
    onQuery: (String) -> Unit,
    onToggleSort: () -> Unit,
    onQuantity: (Product, Int) -> Unit,
) {
    val controls = state.controls
    var showExpiring by rememberSaveable { mutableStateOf(false) }

    Heading("Frigo", "${state.active.size} PRODUITS · ${state.alerts} ALERTES") {
        RoundIcon(R.drawable.fig_search, "Rechercher", onClick = onToggleSearch)
        RoundIcon(R.drawable.fig_scanner, "Scanner un code-barres")
    }
    if (controls.searchOpen) {
        OutlinedTextField(
            controls.query, onQuery,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Rechercher un produit") },
            singleLine = true,
        )
    }
    Panel(Modifier.fillMaxWidth(), 22.dp) {
        Row(Modifier.fillMaxWidth().padding(5.dp)) {
            Filter.entries.forEach { option ->
                val selected = option == controls.filter
                Box(
                    Modifier.weight(1f).height(34.dp).clip(CircleShape)
                        .background(if (selected) colors.accent else Color.Transparent)
                        .semantics { this.selected = selected }
                        .clickable(role = Role.Tab) { onFilter(option) },
                    contentAlignment = Alignment.Center,
                ) { Label(option.label, 12, 700, if (selected) Color.White else colors.muted) }
            }
        }
    }
    FridgeSummary(state)
    if (state.expiring.isNotEmpty()) {
        Section("Expire bientôt", "Tout voir") { showExpiring = true }
        ProductList(state.expiring) { ExpiryBadge(it) }
    }
    Section("Dans le frigo", if (controls.sorted) "Tri par nom" else "Trier", onToggleSort)
    if (state.inventory.isEmpty()) {
        Panel(Modifier.fillMaxWidth()) {
            Label("Aucun produit", 15, modifier = Modifier.padding(16.dp))
        }
    } else {
        ProductList(state.inventory) { product -> QuantityControl(product, onQuantity) }
    }
    if (showExpiring) {
        AlertDialog(
            onDismissRequest = { showExpiring = false },
            title = { Label("Expire bientôt", 21, 800) },
            text = { ProductList(state.expiring) { ExpiryBadge(it) } },
            confirmButton = { TextButton(onClick = { showExpiring = false }) { Text("Fermer") } },
        )
    }
}

@Composable
private fun FridgeSummary(state: FridgeUiState) {
    val counts = state.categoryCounts
    val tints = listOf(colors.accent, colors.second, colors.third)
    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(21.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Stat("PRODUITS", state.active.size.toString())
                Stat("EXPIRENT", state.alerts.toString(), "sous 3 j", colors.warning)
                Stat("À RACHETER", state.lowStock.toString(), color = colors.third)
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Caption("PAR CATÉGORIE")
                Row(
                    Modifier.fillMaxWidth().height(10.dp).background(colors.raised, CircleShape),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    counts.forEachIndexed { index, count ->
                        if (count > 0) {
                            Box(Modifier.weight(count.toFloat()).fillMaxHeight().background(tints[index], CircleShape))
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Category.entries.forEachIndexed { index, category ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(8.dp).background(tints[index], CircleShape))
                            Label("${category.label} ${counts[index]}", 12, 600, colors.muted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductList(products: List<Product>, accessory: @Composable (Product) -> Unit) {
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
                                Initials(owner.initials, colors.third, 16.dp, 7)
                            }
                            Label(owner?.label ?: "Commun", 12, 600, colors.muted)
                        }
                    }
                    accessory(product)
                }
            }
        }
    }
}

@Composable
private fun ExpiryBadge(product: Product) {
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
        Label(if (days == 1) "Demain" else "$days j", 11, 700, tint, line = 15)
    }
}

@Composable
private fun QuantityControl(product: Product, onQuantity: (Product, Int) -> Unit) {
    Row(
        Modifier.background(colors.raised, CircleShape).padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        QuantityButton(R.drawable.fig_minus, "Retirer une unité de ${product.name}") {
            onQuantity(product, product.quantity - 1)
        }
        Box(Modifier.widthIn(min = 16.dp), contentAlignment = Alignment.Center) {
            Label(product.quantity.toString(), 12, 700)
        }
        QuantityButton(R.drawable.fig_increment, "Ajouter une unité de ${product.name}") {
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

@Composable
internal fun AddProductDialog(onDismiss: () -> Unit, onAdd: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Label("Ajouter un produit", 21, 800) },
        text = {
            OutlinedTextField(
                name, { name = it.take(80) }, label = { Text("Nom du produit") }, singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontWeight = FontWeight.Medium),
            )
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = { onAdd(name.trim()) }) { Text("Ajouter") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
    )
}

@PagePreviews
@Composable
private fun FridgePreview() = PreviewPage {
    FridgeContent(fridgeUiState(demoProducts, FridgeControls(), Owner.Remy), {}, {}, {}, {}, { _, _ -> })
}

@Preview(name = "Recherche et filtre « À moi »", widthDp = 393, heightDp = 1000)
@Composable
private fun FridgeSearchPreview() = PreviewPage {
    val controls = FridgeControls(filter = Filter.Mine, searchOpen = true, query = "po", sorted = true)
    FridgeContent(fridgeUiState(demoProducts, controls, Owner.Remy), {}, {}, {}, {}, { _, _ -> })
}

@Preview(name = "Frigo vide", widthDp = 393, heightDp = 900)
@Composable
private fun FridgeEmptyPreview() = PreviewPage {
    FridgeContent(fridgeUiState(emptyList(), FridgeControls(), Owner.Remy), {}, {}, {}, {}, { _, _ -> })
}

@Preview(name = "Ajouter un produit")
@Composable
private fun AddProductDialogPreview() = ColocTheme { AddProductDialog({}, {}) }

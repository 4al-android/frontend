package fr.coloc.app.ui.fridge

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.coloc.app.R
import fr.coloc.app.data.local.demoProducts
import fr.coloc.app.data.model.Product
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Heading
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LocalOfflineReadOnly
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.components.Section
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ColumnScope.FridgeScreen(viewModel: FridgeViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FridgeContent(
        state, viewModel::onFilter, viewModel::onToggleSearch, viewModel::onQuery,
        viewModel::onToggleSort, viewModel::onQuantity,
    )
}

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
    } else if (LocalOfflineReadOnly.current) {
        ProductList(state.inventory) { }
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

@PagePreviews
@Composable
private fun FridgePreview() = PreviewPage {
    FridgeContent(fridgeUiState(demoProducts, FridgeControls()), {}, {}, {}, {}, { _, _ -> })
}

@Preview(name = "Recherche et filtre « À moi »", widthDp = 393, heightDp = 1000)
@Composable
private fun FridgeSearchPreview() = PreviewPage {
    val controls = FridgeControls(filter = Filter.Mine, searchOpen = true, query = "po", sorted = true)
    FridgeContent(fridgeUiState(demoProducts, controls), {}, {}, {}, {}, { _, _ -> })
}

@Preview(name = "Frigo vide", widthDp = 393, heightDp = 900)
@Composable
private fun FridgeEmptyPreview() = PreviewPage {
    FridgeContent(fridgeUiState(emptyList(), FridgeControls()), {}, {}, {}, {}, { _, _ -> })
}

package fr.coloc.app.ui.courses

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Heading
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LoadingIndicator
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.Section

@Composable
internal fun ColumnScope.CoursesScreen(viewModel: CoursesViewModel, onExpenses: () -> Unit, onLogin: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    CoursesContent(
        state = state,
        onAdd = viewModel::onAdd,
        onScan = { scanBarcode(context, viewModel::onScanned) },
        onToggle = viewModel::onToggle,
        onCycleSort = viewModel::onCycleSort,
        onRefresh = viewModel::refresh,
        onExpenses = onExpenses,
        onLogin = onLogin,
    )
}

private fun scanBarcode(context: Context, onScanned: (String) -> Unit) {
    val options = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E)
        .build()
    GmsBarcodeScanning.getClient(context, options).startScan()
        .addOnSuccessListener { barcode -> barcode.rawValue?.let(onScanned) }
}

@Composable
private fun ColumnScope.CoursesContent(
    state: CoursesUiState,
    onAdd: (String) -> Unit,
    onScan: () -> Unit,
    onToggle: (ShoppingArticle) -> Unit,
    onCycleSort: () -> Unit,
    onRefresh: () -> Unit,
    onExpenses: () -> Unit,
    onLogin: () -> Unit,
) {
    Heading("Courses", "LISTE COMMUNE · ${state.toBuyCount} À ACHETER") {}
    state.error?.let { error ->
        Panel(Modifier.fillMaxWidth(), 20.dp) {
            Column(Modifier.padding(16.dp)) {
                Label(error, 14, 600)
                TextButton(enabled = !state.busy, onClick = if (state.sessionExpired) onLogin else onRefresh) {
                    Text(if (state.sessionExpired) "Se reconnecter" else "Réessayer")
                }
            }
        }
    }
    if (!state.loaded) {
        if (state.busy) LoadingIndicator("Chargement de la liste…")
        return
    }
    AddArticleBar(onAdd, onScan, enabled = !state.busy)
    state.expenses?.let { SharedExpensesCard(it, onExpenses) }
    Section("À acheter · ${state.toBuyCount}", "Trier · ${state.sort.label}", onCycleSort)
    ShoppingListCard(state.sortedArticles, onToggle, enabled = !state.busy)
}

private val demoArticles = listOf(
    ShoppingArticle("1", "Liquide vaisselle", "1 pièce(s)", "Maison", "Erwan", estimatedPriceCents = 210),
    ShoppingArticle("2", "Riz basmati 1 kg", "1 paquet(s)", "Épicerie", "Léa", estimatedPriceCents = 249),
    ShoppingArticle("3", "Bananes", "1 pièce(s)", "Fruits et légumes", "Rémy", estimatedPriceCents = 189),
    ShoppingArticle("4", "Café moulu", "1 paquet(s)", "Épicerie", "Racim", estimatedPriceCents = 420),
    ShoppingArticle("5", "Éponges", "1 paquet(s)", "Maison", "Léa"),
    ShoppingArticle("6", "Lait demi-écrémé", "2 l", "Frais", "Erwan", checked = true, estimatedPriceCents = 198),
)

@Composable
private fun ColumnScope.CoursesPreviewContent(state: CoursesUiState) =
    CoursesContent(state, {}, {}, {}, {}, {}, {}, {})

@PagePreviews
@Composable
private fun CoursesPreview() = PreviewPage {
    CoursesPreviewContent(CoursesUiState(demoArticles, demoExpenses, loaded = true))
}

@PagePreviews
@Composable
private fun CoursesEmptyPreview() = PreviewPage {
    CoursesPreviewContent(CoursesUiState(loaded = true))
}

@PagePreviews
@Composable
private fun CoursesErrorPreview() = PreviewPage {
    CoursesPreviewContent(CoursesUiState(error = "Session expirée.", sessionExpired = true))
}

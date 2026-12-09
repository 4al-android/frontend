package fr.coloc.app.ui.courses

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import fr.coloc.app.R
import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Heading
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LoadingIndicator
import fr.coloc.app.ui.components.LocalOfflineReadOnly
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.Section
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ColumnScope.CoursesScreen(viewModel: CoursesViewModel, onExpenses: () -> Unit, onLogin: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleResumeEffect(viewModel) {
        viewModel.refreshExpenses()
        onPauseOrDispose {}
    }
    CoursesContent(
        state = state,
        onAdd = viewModel::onAdd,
        onScan = { scanBarcode(context, viewModel::onScanned) },
        onToggle = viewModel::onToggle,
        onCycleSort = viewModel::onCycleSort,
        onCheckout = viewModel::onCheckout,
        onRefresh = viewModel::refresh,
        onExpenses = onExpenses,
        onLogin = onLogin,
    )
}

@Composable
private fun CenteredLoading(message: String) {
    val density = LocalDensity.current
    val windowHeight = with(density) { LocalWindowInfo.current.containerSize.height.toDp() }
    var top by remember { mutableStateOf(0.dp) }
    LoadingIndicator(
        message,
        Modifier.fillMaxWidth()
            .onGloballyPositioned { top = with(density) { it.positionInWindow().y.toDp() } }
            .height((windowHeight - top * 2).coerceAtLeast(120.dp)),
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
    onCheckout: (Int, List<String>, Boolean) -> Unit,
    onRefresh: () -> Unit,
    onExpenses: () -> Unit,
    onLogin: () -> Unit,
) {
    val readOnly = LocalOfflineReadOnly.current
    var showCheckout by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(readOnly) { if (readOnly) showCheckout = false }

    Heading(stringResource(R.string.shopping_title), stringResource(R.string.shopping_heading, state.toBuyCount)) {}
    state.error?.let { error ->
        Panel(Modifier.fillMaxWidth(), 20.dp) {
            Column(Modifier.padding(16.dp)) {
                Label(error, 14, 600)
                TextButton(enabled = !state.busy, onClick = if (state.sessionExpired) onLogin else onRefresh) {
                    Text(stringResource(if (state.sessionExpired) R.string.reconnect else R.string.retry))
                }
            }
        }
    }
    if (!state.loaded) {
        if (state.busy) CenteredLoading(stringResource(R.string.shopping_loading))
        return
    }
    if (!readOnly) AddArticleBar(onAdd, onScan, enabled = !state.busy)
    state.expenses?.let { SharedExpensesCard(it, onExpenses) }
    Section(stringResource(R.string.shopping_to_buy, state.toBuyCount), stringResource(R.string.sort_with, stringResource(state.sort.label)), onCycleSort)
    ShoppingListCard(state.sortedArticles, onToggle, enabled = !state.busy && !readOnly, readOnly = readOnly)
    if (readOnly || state.toCheckout.isEmpty()) return
    val shape = RoundedCornerShape(28.dp)
    Box(
        Modifier.fillMaxWidth().height(56.dp).clip(shape).background(colors.accent)
            .clickable(enabled = !state.busy, role = Role.Button) { showCheckout = true },
        contentAlignment = Alignment.Center,
    ) { Label(stringResource(R.string.shopping_checkout, state.toCheckout.size), 16, 700, Color.White) }
    if (showCheckout) {
        CheckoutDialog(
            state.toCheckout, state.estimatedCheckoutCents,
            onConfirm = { total, toFridge, personal ->
                onCheckout(total, toFridge, personal)
                showCheckout = false
            },
            onDismiss = { showCheckout = false },
        )
    }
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
    CoursesContent(state, {}, {}, {}, {}, { _, _, _ -> }, {}, {}, {})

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

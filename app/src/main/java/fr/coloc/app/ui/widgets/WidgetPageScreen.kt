package fr.coloc.app.ui.widgets

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage

@Composable
internal fun WidgetPageScreen(model: WidgetPageViewModel = viewModel(factory = WidgetPageViewModel.factory(WidgetKind.NEARBY))) {
    val state by model.uiState.collectAsStateWithLifecycle()
    NearbyContent(state)
}

@Composable
private fun NearbyContent(state: WidgetPageUiState) {
    Text("Colocs proches", style = MaterialTheme.typography.headlineMedium)
    if (state.summary.isNotEmpty()) Text(state.summary)
    Text(state.detail)
}

@PagePreviews
@Composable
private fun NearbyPreview() = PreviewPage {
    NearbyContent(WidgetPageUiState("3 colocs", "1 chambre libre"))
}

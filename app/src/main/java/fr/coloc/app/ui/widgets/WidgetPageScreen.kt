package fr.coloc.app.ui.widgets

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.data.local.widgetSample
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage

@Composable
internal fun WidgetPageScreen(kind: WidgetKind, model: WidgetPageViewModel = viewModel(key = kind.name, factory = WidgetPageViewModel.factory(kind))) {
    val state by model.uiState.collectAsStateWithLifecycle()
    WidgetPageContent(state)
}

@Composable
internal fun WidgetPageContent(state: WidgetPageUiState) {
    Text(state.title, style = MaterialTheme.typography.headlineMedium)
    state.rows.forEach { Text(it) }
}

@PagePreviews
@Composable
private fun TasksPreview() = PreviewPage {
    WidgetPageContent(widgetPageUiState(WidgetKind.TASKS, widgetSample(WidgetKind.TASKS)))
}

@PagePreviews
@Composable
private fun EmptyPreview() = PreviewPage {
    WidgetPageContent(WidgetPageUiState("Prochaine tâche", listOf("Aucune tâche prévue.")))
}

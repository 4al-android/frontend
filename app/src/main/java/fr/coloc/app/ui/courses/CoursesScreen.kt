package fr.coloc.app.ui.courses

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Heading

@Composable
internal fun ColumnScope.CoursesScreen(viewModel: CoursesViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CoursesContent(state)
}

@Composable
private fun ColumnScope.CoursesContent(state: CoursesUiState) {
    Heading("Courses", "LISTE COMMUNE") {}
}

@PagePreviews
@Composable
private fun CoursesPreview() = PreviewPage {
    CoursesContent(CoursesUiState())
}

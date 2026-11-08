package fr.coloc.app.ui.auth.register.step

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Label

@Composable
internal fun JoinColocStep(modifier: Modifier = Modifier) {
    Column(modifier) {
        Label("Rejoins ta coloc", 34, 800, line = 42, tracking = -0.8)
    }
}

@PagePreviews
@Composable
private fun JoinColocStepPreview() = PreviewPage { JoinColocStep() }

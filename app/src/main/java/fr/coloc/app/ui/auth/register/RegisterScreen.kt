package fr.coloc.app.ui.auth.register

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Label

@Composable
internal fun RegisterScreen(modifier: Modifier = Modifier) {
    Column(modifier) {
        Label("Crée ton compte", 34, 800, line = 42, tracking = -0.8)
    }
}

@PagePreviews
@Composable
private fun RegisterPreview() = PreviewPage { RegisterScreen(Modifier.fillMaxSize()) }

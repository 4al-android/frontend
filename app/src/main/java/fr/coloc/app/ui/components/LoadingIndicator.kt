package fr.coloc.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.theme.colors

@Composable
internal fun LoadingIndicator(message: String, modifier: Modifier = Modifier) {
    Column(
        modifier,
        verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(44.dp),
            color = colors.accent,
            trackColor = colors.border,
            strokeWidth = 4.dp,
        )
        Label(message, 16, 600, colors.muted)
    }
}

@PagePreviews
@Composable
private fun LoadingIndicatorPreview() = PreviewPage {
    LoadingIndicator("Création de ton compte…", Modifier.fillMaxSize())
}

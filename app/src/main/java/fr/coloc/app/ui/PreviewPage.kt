package fr.coloc.app.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

/** Page entière (hauteur dépliée, sans scroll) en thème clair et sombre. */
@Preview(name = "Clair", widthDp = 393, heightDp = 1600)
@Preview(name = "Sombre", widthDp = 393, heightDp = 1600, uiMode = Configuration.UI_MODE_NIGHT_YES)
internal annotation class PagePreviews

/** Composant isolé en thème clair et sombre, sur le fond de l'app. */
@Preview(name = "Clair", widthDp = 393, showBackground = true, backgroundColor = 0xFFF4F6F2)
@Preview(name = "Sombre", widthDp = 393, showBackground = true, backgroundColor = 0xFF0C1712, uiMode = Configuration.UI_MODE_NIGHT_YES)
internal annotation class ComponentPreviews

/** Reproduit la mise en page de ColocApp autour d'un écran, pour les previews. */
@Composable
internal fun PreviewPage(content: @Composable ColumnScope.() -> Unit) {
    ColocTheme {
        Column(
            Modifier.fillMaxSize().background(colors.background).padding(start = 24.dp, end = 24.dp, top = 56.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
            content = content,
        )
    }
}

package fr.coloc.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.theme.colors

internal val LocalOfflineReadOnly = compositionLocalOf { false }

@Composable
internal fun OfflineReadOnlyBanner(modifier: Modifier = Modifier) {
    Row(
        modifier.clip(CircleShape).background(colors.warningBg).padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Label("Mode hors connexion · lecture seule", 12, 700, colors.warning)
    }
}

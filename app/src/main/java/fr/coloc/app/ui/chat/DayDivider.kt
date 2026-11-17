package fr.coloc.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

/** Pastille centrée qui sépare les messages par jour (« AUJOURD'HUI »). */
@Composable
internal fun DayDivider(label: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Label(
            label.uppercase(), 11, 700, colors.muted,
            Modifier.background(colors.card, CircleShape).padding(horizontal = 14.dp, vertical = 6.dp),
            tracking = 0.8,
        )
    }
}

@ComponentPreviews
@Composable
private fun DayDividerPreview() = ColocTheme {
    DayDivider("Aujourd'hui", Modifier.padding(16.dp))
}

package fr.coloc.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

/** En-tête : retour, avatar de la coloc, nom et sous-titre (membres · « Léa écrit… »). */
@Composable
internal fun ChatHeader(
    title: String,
    subtitle: String,
    typing: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        RoundIcon(R.drawable.fig_arrow_back, "Retour", onBack)
        Box(
            Modifier.padding(start = 12.dp).size(46.dp).background(colors.accent, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Glyph(R.drawable.fig_home, 22.dp, Color.White) }
        Column(Modifier.padding(start = 12.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Label(title, 18, 800, line = 24, tracking = -0.2)
            Row {
                Label(subtitle, 13, 600, colors.muted)
                if (typing != null) Label(" · $typing", 13, 700, colors.accentText)
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun ChatHeaderPreview() = ColocTheme {
    ChatHeader("Coloc Voltaire", "4 membres", "Racim écrit…", {}, Modifier.padding(16.dp))
}

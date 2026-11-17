package fr.coloc.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label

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
        Box(
            Modifier.size(44.dp).clip(CircleShape).clickable(role = Role.Button, onClickLabel = "Retour", onClick = onBack),
            contentAlignment = Alignment.Center,
        ) { Glyph(R.drawable.fig_arrow_back, 24.dp, colors.text, "Retour") }
        Box(
            Modifier.padding(start = 8.dp).size(52.dp).background(colors.accent, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Glyph(R.drawable.fig_home, 24.dp, Color.White) }
        Column(Modifier.padding(start = 14.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Label(title, 20, 800, line = 26, tracking = -0.3)
            Row {
                Label(subtitle, 14, 600, colors.muted)
                if (typing != null) Label(if (subtitle.isEmpty()) typing else " · $typing", 14, 700, colors.accentText)
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun ChatHeaderPreview() = ColocTheme {
    ChatHeader("Coloc Voltaire", "4 membres", "Racim écrit…", {}, Modifier.padding(16.dp))
}

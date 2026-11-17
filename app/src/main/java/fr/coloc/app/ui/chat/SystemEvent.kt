package fr.coloc.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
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
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

/** Message système (sans expéditeur) : pastille centrée, ex. « Racim a validé « Aspirateur salon » ». */
@Composable
internal fun SystemEvent(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(
            Modifier.border(1.dp, colors.border, CircleShape).background(colors.background, CircleShape)
                .padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(28.dp).background(colors.accent, CircleShape), contentAlignment = Alignment.Center) {
                Glyph(R.drawable.fig_check, 16.dp, Color.White)
            }
            Label(text, 14, 600, colors.muted, Modifier.padding(horizontal = 10.dp).weight(1f, fill = false))
            Glyph(R.drawable.fig_heart, 18.dp, colors.warning)
        }
    }
}

@ComponentPreviews
@Composable
private fun SystemEventPreview() = ColocTheme {
    SystemEvent("Racim a validé « Aspirateur salon »", Modifier.padding(16.dp))
}

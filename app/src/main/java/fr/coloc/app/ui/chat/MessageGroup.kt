package fr.coloc.app.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

private val AvatarSpace = 52.dp

/**
 * Messages consécutifs d'une même personne : prénom au-dessus, avatar à côté de la dernière bulle,
 * heure en dessous (avec ✓ quand un coloc a lu ses propres messages).
 */
@Composable
internal fun MessageGroup(
    mine: Boolean,
    time: String,
    modifier: Modifier = Modifier,
    senderName: String? = null,
    initials: String? = null,
    read: Boolean = false,
    bubbles: @Composable ColumnScope.() -> Unit,
) {
    val align = if (mine) Alignment.End else Alignment.Start
    val indent = Modifier.padding(start = if (mine) 0.dp else AvatarSpace)
    Column(modifier.fillMaxWidth(), horizontalAlignment = align, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (!mine && senderName != null) Label(senderName, 13, 700, colors.accentText, indent)
        Row(verticalAlignment = Alignment.Bottom) {
            if (!mine) {
                Initials(initials.orEmpty(), colors.third, 40.dp, 14)
                Column(Modifier.padding(start = AvatarSpace - 40.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = bubbles)
            } else {
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp), content = bubbles)
            }
        }
        Row(indent, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Label(time, 12, 700, colors.muted, tracking = 0.4)
            if (mine && read) Glyph(R.drawable.fig_check, 16.dp, colors.accentText, "Lu")
        }
    }
}

@ComponentPreviews
@Composable
private fun MessageGroupPreview() = ColocTheme {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        MessageGroup(mine = false, time = "09:12", senderName = "Léa", initials = "LM") {
            MessageBubble("Quelqu'un a vu mes clés ?", mine = false)
            MessageBubble("Je crois que je les ai laissées dans la cuisine", mine = false)
        }
        MessageGroup(mine = true, time = "18:07", read = true) {
            MessageBubble("Ok je prends tout !", mine = true)
            MessageBubble("Je mets le lait direct au frigo", mine = true)
        }
    }
}

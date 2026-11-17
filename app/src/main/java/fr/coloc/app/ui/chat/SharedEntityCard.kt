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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

/** Aperçu d'une entité partagée dans un message (ex. la liste de courses). */
@Composable
internal fun SharedEntityCard(
    title: String,
    summary: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier.fillMaxWidth().clip(shape).background(colors.raised, shape)
            .clickable(enabled = onClick != null, role = Role.Button) { onClick?.invoke() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(36.dp).background(colors.selected, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) { Glyph(R.drawable.fig_basket, 18.dp, colors.accentText) }
        Column(Modifier.padding(start = 10.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Label(title, 14, 800)
            if (summary != null) Label(summary, 12, 600, colors.muted)
        }
        Glyph(R.drawable.fig_chevron_right, 16.dp, colors.muted)
    }
}

@ComponentPreviews
@Composable
private fun SharedEntityCardPreview() = ColocTheme {
    SharedEntityCard("Liste de courses", "5 articles · ~13,64 €", Modifier.padding(16.dp))
}

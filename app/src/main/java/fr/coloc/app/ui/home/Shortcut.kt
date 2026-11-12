package fr.coloc.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.colors

@Composable
internal fun Shortcut(text: String, icon: Int, primary: Boolean = false, onClick: (() -> Unit)? = null) {
    val foreground = if (primary) Color.White else colors.text
    Row(
        Modifier.height(if (primary) 45.dp else 47.dp).clip(CircleShape)
            .clickable(enabled = onClick != null, role = Role.Button) { onClick?.invoke() }
            .background(if (primary) colors.accent else colors.raised, CircleShape)
            .border(1.dp, if (primary) Color.Transparent else colors.border, CircleShape)
            .padding(horizontal = if (primary) 18.dp else 17.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Glyph(icon, 18.dp, foreground)
        Label(text, 14, 700, foreground)
    }
}

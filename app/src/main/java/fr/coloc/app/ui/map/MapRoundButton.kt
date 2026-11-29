package fr.coloc.app.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.theme.colors

@Composable
internal fun MapRoundButton(
    asset: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    background: Color = colors.card,
    tint: Color = colors.text,
    elevated: Boolean = true,
    enabled: Boolean = true,
) {
    Box(
        modifier.size(size)
            .shadow(if (elevated) 6.dp else 0.dp, CircleShape)
            .clip(CircleShape)
            .background(background)
            .border(1.dp, colors.border, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = description, onClick = onClick)
            .alpha(if (enabled) 1f else 0.5f),
        contentAlignment = Alignment.Center,
    ) { Glyph(asset, 22.dp, tint, description) }
}

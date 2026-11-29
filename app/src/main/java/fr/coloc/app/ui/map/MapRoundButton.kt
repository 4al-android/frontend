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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.theme.colors

@Composable
internal fun MapRoundButton(asset: Int, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.size(54.dp).shadow(6.dp, CircleShape).clip(CircleShape)
            .background(colors.card).border(1.dp, colors.border, CircleShape)
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Glyph(asset, 22.dp, colors.text, description) }
}

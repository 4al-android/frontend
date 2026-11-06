package fr.coloc.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel

@Composable
internal fun AlertTile(
    title: String, subtitle: String, asset: Int, tint: Color, background: Color, modifier: Modifier, onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Panel(modifier.clip(shape).clickable(role = Role.Button, onClick = onClick), 22.dp) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier.size(34.dp).background(background, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) { Glyph(asset, 18.dp, tint) }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Label(title, 14, 700, line = 19)
                Label(subtitle, 12, 600, tint, line = 16)
            }
        }
    }
}

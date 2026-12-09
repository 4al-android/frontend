package fr.coloc.app.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.theme.colors

@Composable
internal fun Glyph(asset: Int, size: Dp, tint: Color? = null, description: String? = null) {
    Image(
        painterResource(asset), description, Modifier.size(size),
        colorFilter = tint?.let(ColorFilter::tint),
    )
}

@Composable
internal fun RoundIcon(asset: Int, name: String, onClick: (() -> Unit)? = null, badgeCount: Int = 0) {
    Box(
        Modifier.size(46.dp).clip(CircleShape).background(colors.raised)
            .border(1.dp, colors.border, CircleShape)
            .clickable(enabled = onClick != null, role = Role.Button) { onClick?.invoke() },
        contentAlignment = Alignment.Center,
    ) {
        Glyph(asset, 20.dp, colors.text, name)
        if (badgeCount > 0) {
            Box(
                Modifier.align(Alignment.TopEnd).offset(x = (-1).dp, y = (-1).dp)
                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                    .background(colors.warning, CircleShape)
                    .border(1.dp, colors.card, CircleShape)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Label(if (badgeCount > 99) "99+" else badgeCount.toString(), 10, 700, Color.White)
            }
        }
    }
}

@Composable
internal fun Initials(text: String, color: Color, size: Dp, font: Int) {
    Box(Modifier.size(size).background(color, CircleShape), contentAlignment = Alignment.Center) {
        Label(text, font, 700, Color.White)
    }
}

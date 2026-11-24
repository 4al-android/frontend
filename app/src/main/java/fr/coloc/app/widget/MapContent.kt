package fr.coloc.app.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.appwidget.cornerRadius
import androidx.glance.color.ColorProvider
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import fr.coloc.app.ui.theme.Dark
import fr.coloc.app.ui.theme.Light

internal val ink = ColorProvider(Light.text, Dark.text)
internal val muted = ColorProvider(Light.muted, Dark.muted)
internal val accent = ColorProvider(Light.accentText, Dark.accentText)
internal val surface = ColorProvider(Light.card, Dark.card)
internal val primary = ColorProvider(Light.accent, Dark.accent)
internal val sage = ColorProvider(Light.second, Dark.second)
internal val green = ColorProvider(Light.third, Dark.third)
internal val white = ColorProvider(Color.White)

@Composable
internal fun Label(text: String, size: Int, color: ColorProvider = ink, bold: Boolean = false,
                   modifier: GlanceModifier = GlanceModifier, lines: Int = 1, crossed: Boolean = false) {
    Text(text, modifier, style = TextStyle(color = color, fontSize = size.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
        textDecoration = if (crossed) TextDecoration.LineThrough else null), maxLines = lines)
}

@Composable
internal fun Glyph(resource: Int, size: Int, color: ColorProvider = accent) {
    Image(ImageProvider(resource), null, GlanceModifier.size(size.dp), colorFilter = ColorFilter.tint(color))
}

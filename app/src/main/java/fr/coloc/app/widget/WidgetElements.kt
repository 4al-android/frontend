package fr.coloc.app.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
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
internal val orange = ColorProvider(Light.warning, Dark.warning)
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

@Composable
internal fun Badge(text: String, background: ColorProvider = primary, foreground: ColorProvider = white, icon: Int? = null) {
    Row(GlanceModifier.background(background).cornerRadius(32.dp).padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Glyph(icon, 12, foreground)
            Spacer(GlanceModifier.width(4.dp))
        }
        Label(text, 11, foreground, true)
    }
}

@Composable
internal fun Avatar(initials: String, background: ColorProvider) {
    Box(GlanceModifier.size(28.dp).background(background).cornerRadius(14.dp), contentAlignment = Alignment.Center) {
        Label(initials, 11, white, true)
    }
}

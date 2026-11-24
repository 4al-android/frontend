package fr.coloc.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import fr.coloc.app.R
import fr.coloc.app.data.model.Owner

internal class ColocColors(
    val background: Color,
    val card: Color,
    val raised: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val accentText: Color,
    val second: Color,
    val third: Color,
    val warning: Color,
    val warningBg: Color,
    val greenBg: Color,
    val selected: Color,
)

internal val Light = ColocColors(
    Color(0xFFF4F6F2), Color.White, Color(0xFFE9EEE8), Color(0xFFD7DFD6),
    Color(0xFF12201A), Color(0xFF5C6E65), Color(0xFF1F5C42), Color(0xFF1F5C42),
    Color(0xFF6E9A7F), Color(0xFF3F7F6B), Color(0xFFC4643F), Color(0xFFF5E6E0),
    Color(0xFFE0EBE7), Color(0xFFB5C8BD),
)

internal val Dark = ColocColors(
    Color(0xFF0C1712), Color(0xFF13221B), Color(0xFF1B2E25), Color(0xFF263D32),
    Color(0xFFEAF1ED), Color(0xFF93A99E), Color(0xFF2E7D57), Color(0xFF78C6A5),
    Color(0xFF6F9580), Color(0xFF4F9479), Color(0xFFD9784F), Color(0xFF333024),
    Color(0xFF20382E), Color(0xFF1E3C2E),
)

private val LocalColocColors = staticCompositionLocalOf { Light }
internal val colors: ColocColors
    @Composable get() = LocalColocColors.current

internal val Manrope = FontFamily(
    listOf(500, 600, 700, 800).map {
        Font(R.font.manrope, weight = FontWeight(it), variationSettings = FontVariation.Settings(FontVariation.weight(it)))
    },
)

@Composable
internal fun ColocTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val palette = if (dark) Dark else Light
    val scheme = if (dark) darkColorScheme() else lightColorScheme()
    MaterialTheme(
        colorScheme = scheme.copy(
            primary = palette.accentText,
            surface = palette.card,
            onSurface = palette.text,
            background = palette.background,
        ),
    ) {
        CompositionLocalProvider(LocalColocColors provides palette, content = content)
    }
}

/** Couleur associée à chaque colocataire (avatars, barres de tâches). */
@Composable
internal fun memberColor(member: Owner) = when (member) {
    Owner.Remy -> colors.accent
    Owner.Racim -> colors.second
    else -> colors.third
}

package fr.coloc.app.ui.theme

import android.content.res.Configuration
import androidx.compose.ui.graphics.Color

internal data class WidgetMapColors(val base: Color, val building: Color, val river: Color, val street: Color) {
    companion object {
        private val light = WidgetMapColors(Color(0xFFE7ECE4), Color(0xFFD8DFD5), Color(0xFFC3D7D6), Color.White)
        private val dark = WidgetMapColors(Color(0xFF0F1C16), Color(0xFF13231B), Color(0xFF12262A), Color(0xFF22362C))

        fun forConfiguration(config: Configuration): WidgetMapColors =
            if (config.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES) dark else light
    }
}

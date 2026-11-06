package fr.coloc.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.coloc.app.ui.theme.Manrope
import fr.coloc.app.ui.theme.colors

@Composable
internal fun Label(
    text: String,
    size: Int,
    weight: Int = 600,
    color: Color = colors.text,
    modifier: Modifier = Modifier,
    line: Int = (size * 1.37).toInt(),
    tracking: Double = 0.0,
) {
    Text(
        text,
        modifier = modifier,
        style = TextStyle(
            color = color, fontFamily = Manrope, fontWeight = FontWeight(weight),
            fontSize = size.sp, lineHeight = line.sp, letterSpacing = tracking.sp,
        ),
    )
}

@Composable
internal fun Caption(text: String) = Label(text, 11, 700, colors.muted, line = 15, tracking = 0.45)

@Composable
internal fun Stat(label: String, value: String, suffix: String = "", color: Color = colors.text) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Caption(label)
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Label(value, 22, 800, color, Modifier.alignByBaseline(), line = 30, tracking = -0.44)
            if (suffix.isNotEmpty()) Label(suffix, 12, 600, colors.muted, Modifier.alignByBaseline())
        }
    }
}

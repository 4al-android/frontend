package fr.coloc.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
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
internal fun Glyph(asset: Int, size: Dp, tint: Color? = null, description: String? = null) {
    Image(
        painterResource(asset), description, Modifier.size(size),
        colorFilter = tint?.let(ColorFilter::tint),
    )
}

@Composable
internal fun Panel(
    modifier: Modifier = Modifier,
    radius: Dp = 28.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Column(modifier.background(colors.card, shape).border(1.dp, colors.border, shape), content = content)
}

@Composable
internal fun Heading(title: String, eyebrow: String, actions: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Caption(eyebrow)
            Label(title, 30, 800, line = 41, tracking = -0.6)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), content = actions)
    }
}

@Composable
internal fun Section(title: String, action: String, onClick: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Label(title, 21, 800, modifier = Modifier.weight(1f), line = 29, tracking = -0.42)
        Label(
            action, 13, 700, colors.accentText,
            Modifier.clickable(enabled = onClick != null, role = Role.Button) { onClick?.invoke() }
                .padding(vertical = 5.dp),
        )
    }
}

@Composable
internal fun RoundIcon(asset: Int, name: String, onClick: (() -> Unit)? = null, badge: Boolean = false) {
    Box(
        Modifier.size(46.dp).clip(CircleShape).background(colors.raised)
            .border(1.dp, colors.border, CircleShape)
            .clickable(enabled = onClick != null, role = Role.Button) { onClick?.invoke() },
        contentAlignment = Alignment.Center,
    ) {
        Glyph(asset, 20.dp, colors.text, name)
        if (badge) {
            Box(
                Modifier.align(Alignment.TopEnd).offset(x = (-1).dp, y = (-1).dp)
                    .size(18.dp).background(colors.warning, CircleShape).border(1.dp, colors.card, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Label("3", 10, 700, Color.White) }
        }
    }
}

@Composable
internal fun Initials(text: String, color: Color, size: Dp, font: Int) {
    Box(Modifier.size(size).background(color, CircleShape), contentAlignment = Alignment.Center) {
        Label(text, font, 700, Color.White)
    }
}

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

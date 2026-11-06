package fr.coloc.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.theme.colors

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


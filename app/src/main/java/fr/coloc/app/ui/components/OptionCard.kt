package fr.coloc.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.theme.colors

@Composable
fun OptionCard(
    icon: Int,
    title: String,
    subtitle: String? = null,
    trailing: @Composable RowScope.() -> Unit,
) {
    Panel(radius = 18.dp) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Glyph(icon, 20.dp, colors.text)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Label(title, 15, 700)
                if (subtitle != null) Label(subtitle, 12, 500, colors.muted)
            }
            trailing()
        }
    }
}
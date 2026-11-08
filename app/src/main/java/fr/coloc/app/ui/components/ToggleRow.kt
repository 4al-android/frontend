package fr.coloc.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ToggleRow(
    icon: Int,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(36.dp).background(colors.raised, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) { Glyph(icon, 18.dp, colors.text) }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Label(title, 15, 700)
            Label(subtitle, 12, 500, colors.muted)
        }
        ColocSwitch(checked, onCheckedChange = null)
    }
}

@Preview
@Composable
private fun ToggleRowPreview() = PreviewPage {
    Panel(radius = 18.dp) {
        ToggleRow(R.drawable.fig_tasks, "Tâches attribuées", "Rotation, rappels de la veille", true, {})
        ToggleRow(R.drawable.fig_fridge, "Alertes frigo", "Produits qui expirent bientôt", false, {})
    }
}

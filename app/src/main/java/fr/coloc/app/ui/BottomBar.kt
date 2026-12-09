package fr.coloc.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.navigation.Destination
import fr.coloc.app.navigation.HomeTab
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LocalOfflineReadOnly
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

@Composable
internal fun BottomBar(currentRoute: String?, onSelect: (HomeTab) -> Unit, onAdd: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(37.dp)
    Row(
        modifier.fillMaxWidth().height(74.dp).shadow(14.dp, shape).background(colors.raised, shape)
            .border(1.dp, colors.border, shape).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        NavItem(HomeTab.HOME.label, R.drawable.fig_home, currentRoute == HomeTab.HOME.route,
            Modifier.weight(1f, fill = false).width(62.dp)) { onSelect(HomeTab.HOME) }
        NavItem(HomeTab.FRIGO.label, R.drawable.fig_fridge, currentRoute == HomeTab.FRIGO.route,
            Modifier.weight(1f, fill = false).width(62.dp)) { onSelect(HomeTab.FRIGO) }
        if (!LocalOfflineReadOnly.current) {
            Box(
                Modifier.size(58.dp).clip(RoundedCornerShape(20.dp)).background(colors.accent)
                    .clickable(role = Role.Button, onClick = onAdd),
                contentAlignment = Alignment.Center,
            ) { Glyph(R.drawable.fig_add, 26.dp, Color.White, stringResource(R.string.fridge_add_product)) }
        }
        NavItem(
            HomeTab.COURSES.label,
            R.drawable.fig_basket,
            currentRoute == HomeTab.COURSES.route,
            Modifier.weight(1f, fill = false).width(62.dp),
        ) { onSelect(HomeTab.COURSES) }
        NavItem(
            HomeTab.TASKS.label,
            R.drawable.fig_tasks,
            currentRoute == HomeTab.TASKS.route,
            Modifier.weight(1f, fill = false).width(62.dp),
        ) { onSelect(HomeTab.TASKS) }
    }
}

@Composable
private fun NavItem(label: Int, icon: Int, active: Boolean, modifier: Modifier, onClick: (() -> Unit)? = null) {
    Column(
        modifier.height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .semantics { selected = active }
            .clickable(enabled = onClick != null, role = Role.Tab) { onClick?.invoke() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Box(
            Modifier.widthIn(max = 52.dp)
                .fillMaxWidth()
                .height(28.dp)
                .background(if (active) colors.selected else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Glyph(icon, 20.dp, if (active) colors.accentText else colors.muted) }
        Label(stringResource(label), 10, if (active) 700 else 600, if (active) colors.text else colors.muted)
    }
}

@Preview(name = "Bottom Bar", widthDp = 393)
@Composable
private fun BottomBarPreview() {
    ColocTheme {
        BottomBar(
            Destination.FRIGO,
            onSelect = {},
            onAdd = {},
            Modifier.padding(16.dp)
        )
    }
}

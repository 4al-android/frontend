package fr.coloc.app.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.MapFilter
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

@Composable
internal fun MapFilterChips(active: Set<MapFilter>, onToggle: (MapFilter) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.horizontalScroll(rememberScrollState()).padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MapFilter.entries.forEach { filter ->
            val on = filter in active
            val foreground = if (on) Color.White else colors.text
            Row(
                Modifier.height(42.dp).shadow(3.dp, CircleShape).clip(CircleShape)
                    .background(if (on) colors.accent else colors.card)
                    .border(1.dp, if (on) colors.accent else colors.border, CircleShape)
                    .semantics { selected = on }
                    .clickable(role = Role.Checkbox) { onToggle(filter) }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (filter == MapFilter.ROOMS_AVAILABLE) Glyph(R.drawable.fig_bed, 18.dp, foreground)
                Label(filterLabel(filter), 15, 700, foreground)
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun MapFilterChipsPreview() = ColocTheme {
    MapFilterChips(setOf(MapFilter.ROOMS_AVAILABLE), {}, Modifier.padding(12.dp))
}

package fr.coloc.app.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ColocMarker(members: Int, name: String, selected: Boolean, onClick: () -> Unit) {
    val halo = colors.second
    Box(Modifier.size(if (selected) 150.dp else 110.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(halo.copy(alpha = 0.14f))
            drawCircle(
                halo.copy(alpha = 0.8f),
                radius = size.minDimension / 2 - 1.dp.toPx(),
                style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (selected) Box(Modifier.size(1.dp, 36.dp))
            Row(
                Modifier.clip(CircleShape)
                    .clickable(role = Role.Button, onClickLabel = name, onClick = onClick)
                    .background(if (selected) colors.accent else colors.second, CircleShape)
                    .border(3.dp, colors.card, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Glyph(R.drawable.fig_members, 16.dp, colors.card)
                Label(members.toString(), 15, 800, colors.card)
            }
            if (selected) {
                Label(
                    name, 13, 700,
                    modifier = Modifier.background(colors.card, RoundedCornerShape(10.dp))
                        .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Composable
internal fun ClusterMarker(count: Int, onClick: () -> Unit) {
    Box(
        Modifier.size(52.dp).clip(CircleShape)
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.colocs_count, count), onClick = onClick)
            .background(colors.accent.copy(alpha = 0.9f), CircleShape)
            .border(3.dp, colors.card, CircleShape),
        contentAlignment = Alignment.Center,
    ) { Label(count.toString(), 16, 800, colors.card) }
}

@Composable
internal fun HomeMarker() {
    Box(
        Modifier.size(48.dp).background(colors.card, CircleShape).border(3.dp, colors.accent, CircleShape),
        contentAlignment = Alignment.Center,
    ) { Glyph(R.drawable.fig_home, 22.dp, colors.accentText, stringResource(R.string.home_my_coloc)) }
}

@Preview
@Composable
private fun MarkersPreview() = ColocTheme {
    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        ColocMarker(4, "Coloc Voltaire", selected = false) {}
        ColocMarker(5, "Coloc des Lilas", selected = true) {}
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ClusterMarker(12) {}
            HomeMarker()
        }
    }
}

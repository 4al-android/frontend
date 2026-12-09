package fr.coloc.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.Contribution
import fr.coloc.app.ui.components.Caption
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.theme.colors
import fr.coloc.app.ui.theme.memberColor
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
internal fun WeeklyTasks(state: HomeUiState) {
    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(21.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Caption(stringResource(R.string.home_week_tasks, state.weekNumber))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Label(state.tasksDone.toString(), 46, 800, modifier = Modifier.alignByBaseline(), line = 62, tracking = -0.92)
                        Label(stringResource(R.string.home_tasks_done, state.tasksTotal), 14, 600, colors.muted, Modifier.alignByBaseline())
                    }
                }
                Box(
                    Modifier.background(colors.accent, CircleShape).padding(horizontal = 11.dp, vertical = 6.dp),
                ) { Label("${(state.progress * 100).roundToInt()} %", 13, 700, Color.White, line = 18) }
            }
            Box(Modifier.fillMaxWidth().height(8.dp).background(colors.raised, CircleShape)) {
                Box(Modifier.fillMaxWidth(state.progress).fillMaxHeight().background(colors.accent, CircleShape))
            }
            if (state.contributions.isNotEmpty()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    state.contributions.forEachIndexed { index, item -> ContributionBar(item, index) }
                }
            }
        }
    }
}

@Composable
private fun ContributionBar(contribution: Contribution, index: Int) {
    val palette = listOf(colors.accent, colors.second, colors.third)
    val color = contribution.member?.let { memberColor(it) } ?: palette[abs(index) % palette.size]
    val ratio = if (contribution.total <= 0) 0f else (contribution.done.toFloat() / contribution.total).coerceIn(0f, 1f)
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val shape = RoundedCornerShape(14.dp)
        Box(Modifier.size(56.dp).background(colors.raised, shape), contentAlignment = Alignment.BottomCenter) {
            Box(Modifier.fillMaxWidth().fillMaxHeight(ratio).background(color, shape))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Initials(contribution.initials, color, 28.dp, 11, contribution.photo)
            Label("${contribution.done}/${contribution.total}", 11, 700, tracking = 0.55)
        }
    }
}

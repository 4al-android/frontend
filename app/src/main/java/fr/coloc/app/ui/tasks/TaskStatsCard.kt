package fr.coloc.app.ui.tasks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.TaskItem
import fr.coloc.app.data.model.TaskWeekStats
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.theme.colors

@Composable
internal fun TaskStatsCard(
    stats: TaskWeekStats,
    nextTask: TaskItem?,
    showAllHighlight: Boolean,
) {
    val myProgress = if (stats.myTotal == 0) 0f else (stats.myDone.toFloat() / stats.myTotal).coerceIn(0f, 1f)
    val allProgress = if (stats.allTotal == 0) 0f else (stats.allDone.toFloat() / stats.allTotal).coerceIn(0f, 1f)
    val mainPercent = if (showAllHighlight) stats.allPercent else stats.myPercent
    val mainCaption = stringResource(if (showAllHighlight) R.string.task_stats_coloc else R.string.task_stats_mine)

    Panel(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                val trackColor = colors.raised
                val outerColor = colors.accent
                val innerColor = colors.second
                Canvas(Modifier.fillMaxSize()) {
                    val outerStroke = 11.dp.toPx()
                    val innerStroke = 9.dp.toPx()
                    val gap = 6.dp.toPx()

                    val outerInset = outerStroke / 2f
                    val outerSize = Size(size.width - outerStroke, size.height - outerStroke)
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(outerInset, outerInset),
                        size = outerSize,
                        style = Stroke(width = outerStroke, cap = StrokeCap.Round),
                    )
                    if (myProgress > 0f) {
                        drawArc(
                            color = outerColor,
                            startAngle = -90f,
                            sweepAngle = 360f * myProgress,
                            useCenter = false,
                            topLeft = Offset(outerInset, outerInset),
                            size = outerSize,
                            style = Stroke(width = outerStroke, cap = StrokeCap.Round),
                        )
                    }

                    val innerInset = outerStroke + gap + innerStroke / 2f
                    val innerDiameter = size.width - innerInset * 2f
                    if (innerDiameter > 0f) {
                        val innerSize = Size(innerDiameter, innerDiameter)
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(innerInset, innerInset),
                            size = innerSize,
                            style = Stroke(width = innerStroke, cap = StrokeCap.Round),
                        )
                        if (allProgress > 0f) {
                            drawArc(
                                color = innerColor,
                                startAngle = -90f,
                                sweepAngle = 360f * allProgress,
                                useCenter = false,
                                topLeft = Offset(innerInset, innerInset),
                                size = innerSize,
                                style = Stroke(width = innerStroke, cap = StrokeCap.Round),
                            )
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Label("$mainPercent%", 22, 800, colors.text, line = 26, tracking = -0.5)
                    Label(mainCaption, 11, 600, colors.muted, line = 14)
                }
            }

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StatLine(colors.accent, stringResource(R.string.task_stats_my_tasks), "${stats.myDone} / ${stats.myTotal}")
                StatLine(colors.second, stringResource(R.string.task_stats_all), "${stats.allDone} / ${stats.allTotal}")
                val nextText = nextTask?.let {
                    stringResource(R.string.task_next, it.title.lowercase(), it.dueLabel.lowercase())
                } ?: stringResource(R.string.task_none_planned)
                Label(nextText, 12, 700, colors.accentText, line = 16)
            }
        }
    }
}

@Composable
private fun StatLine(dotColor: Color, label: String, value: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.padding(top = 5.dp).size(8.dp).background(dotColor, CircleShape))
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Label(label, 12, 600, colors.muted, line = 16)
            Label(value, 16, 800, colors.text, line = 20)
        }
    }
}

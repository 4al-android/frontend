package fr.coloc.app.ui.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.TaskItem
import fr.coloc.app.data.model.TaskStatus
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.theme.colors

@Composable
internal fun TaskItemCard(
    task: TaskItem,
    index: Int,
    showAssignee: Boolean,
    busy: Boolean,
    onComplete: (() -> Unit)? = null,
    onUndo: (() -> Unit)? = null,
) {
    val badgeColor = when {
        task.status == TaskStatus.DONE -> colors.selected
        task.status == TaskStatus.OVERDUE -> colors.warning
        else -> when (index % 3) {
            0 -> colors.warning
            1 -> colors.third
            else -> colors.second
        }
    }
    val subtitleParts = buildList {
        if (task.dueLabel.isNotBlank()) add(task.dueLabel)
        task.recurrenceLabel?.takeIf { it.isNotBlank() }?.let { add(it.lowercase()) }
            ?: task.estimatedMinutes?.let { add(AppText.get(R.string.minutes_short, it)) }
        if (showAssignee && task.assigneeName.isNotBlank()) add(task.assigneeName)
    }

    Panel(Modifier.fillMaxWidth(), radius = 22.dp) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier.size(44.dp).background(badgeColor, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (task.status == TaskStatus.DONE) {
                    Glyph(R.drawable.fig_check, 18.dp, colors.accentText)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Label(
                    task.title,
                    15,
                    800,
                    if (task.status == TaskStatus.DONE) colors.muted else colors.text,
                    line = 20,
                )
                if (subtitleParts.isNotEmpty()) {
                    Label(subtitleParts.joinToString(" · "), 12, 600, colors.muted, line = 16)
                }
            }
            when {
                onComplete != null -> {
                    val primary = index == 0
                    Row(
                        Modifier.clip(CircleShape)
                            .background(if (primary) colors.accent else colors.raised)
                            .clickable(enabled = !busy, role = Role.Button, onClick = onComplete)
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (primary) {
                            Glyph(R.drawable.fig_check, 14.dp, Color.White)
                        }
                        Label(
                            stringResource(R.string.validate),
                            13,
                            700,
                            if (primary) Color.White else colors.text,
                            line = 16,
                        )
                    }
                }
                onUndo != null && task.canUndo -> {
                    Box(
                        Modifier.clip(CircleShape)
                            .background(colors.raised)
                            .clickable(enabled = !busy, role = Role.Button, onClick = onUndo)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Label(stringResource(R.string.cancel), 12, 700, colors.accentText, line = 16)
                    }
                }
            }
        }
    }
}

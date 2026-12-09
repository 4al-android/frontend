package fr.coloc.app.ui.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.TaskMember
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.colors
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

@Composable
internal fun CreateTaskDialog(
    members: List<TaskMember>,
    defaultAssigneeId: String?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onCreate: (title: String, assignedTo: String, dueAtIso: String, estimatedMinutes: Int?) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var selectedAssignee by rememberSaveable {
        mutableStateOf(defaultAssigneeId ?: members.firstOrNull()?.id.orEmpty())
    }
    var dayOffset by rememberSaveable { mutableIntStateOf(0) }
    var durationText by rememberSaveable { mutableStateOf("") }

    if (selectedAssignee.isBlank() && members.isNotEmpty()) {
        selectedAssignee = members.first().id
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.task_new)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.task_field_title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (members.isNotEmpty()) {
                    Label(stringResource(R.string.task_assigned_to), 12, 700, colors.muted)
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        members.forEach { member ->
                            val selected = member.id == selectedAssignee
                            Box(
                                Modifier.clip(CircleShape)
                                    .background(if (selected) colors.accent else colors.raised)
                                    .clickable(role = Role.RadioButton) { selectedAssignee = member.id }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                            ) {
                                Label(member.firstName, 12, 700, if (selected) Color.White else colors.text)
                            }
                        }
                    }
                }
                Label(stringResource(R.string.task_due), 12, 700, colors.muted)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(0 to stringResource(R.string.task_due_tonight), 1 to stringResource(R.string.tomorrow), 2 to stringResource(R.string.task_due_in_2_days)).forEach { (offset, label) ->
                        val selected = dayOffset == offset
                        Box(
                            Modifier.clip(CircleShape)
                                .background(if (selected) colors.accent else colors.raised)
                                .clickable(role = Role.RadioButton) { dayOffset = offset }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            Label(label, 12, 700, if (selected) Color.White else colors.text)
                        }
                    }
                }
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { value -> durationText = value.filter { it.isDigit() }.take(4) },
                    label = { Text(stringResource(R.string.task_duration)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy && title.isNotBlank() && selectedAssignee.isNotBlank(),
                onClick = {
                    val dueAt = LocalDate.now(ZoneOffset.UTC)
                        .plusDays(dayOffset.toLong())
                        .atTime(LocalTime.of(20, 0))
                        .atOffset(ZoneOffset.UTC)
                        .toInstant()
                        .toString()
                    val minutes = durationText.toIntOrNull()?.takeIf { it in 1..1440 }
                    onCreate(title, selectedAssignee, dueAt, minutes)
                },
            ) {
                Text(stringResource(R.string.add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

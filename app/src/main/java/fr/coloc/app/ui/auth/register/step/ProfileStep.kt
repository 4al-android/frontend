package fr.coloc.app.ui.auth.register.step

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.auth.register.AccountForm
import fr.coloc.app.ui.auth.register.ProfileForm
import fr.coloc.app.ui.components.AvatarPicker
import fr.coloc.app.ui.components.ColocTextField
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.ToggleRow
import fr.coloc.app.ui.components.initialsOf
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ProfileStep(
    account: AccountForm,
    form: ProfileForm,
    onChange: (ProfileForm) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        AvatarPicker(
            initialsOf(account.firstName, account.lastName), form.photoUri, { onChange(form.copy(photoUri = it)) },
            Modifier.align(Alignment.CenterHorizontally),
        )

        Spacer(Modifier.height(24.dp))
        Label(stringResource(R.string.register_profile_title, account.firstName.trim()), 30, 800, line = 38, tracking = -0.6)
        Spacer(Modifier.height(10.dp))
        Label(stringResource(R.string.register_profile_subtitle), 16, 500, colors.muted)

        Spacer(Modifier.height(24.dp))
        Label(stringResource(R.string.register_profile_room), 14, 700)
        Spacer(Modifier.height(8.dp))
        ColocTextField(
            value = form.roomName,
            onValueChange = { onChange(form.copy(roomName = it)) },
            icon = R.drawable.fig_bed,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            placeholder = stringResource(R.string.register_profile_room_placeholder),
        )

        Spacer(Modifier.height(18.dp))
        Panel(Modifier.fillMaxWidth(), radius = 18.dp) {
            ToggleRow(
                R.drawable.fig_tasks, stringResource(R.string.alert_tasks), stringResource(R.string.alert_tasks_desc),
                form.taskAlerts, { onChange(form.copy(taskAlerts = it)) },
            )
            HorizontalDivider(color = colors.border)
            ToggleRow(
                R.drawable.fig_message, stringResource(R.string.alert_messages), stringResource(R.string.alert_messages_desc),
                form.messageAlerts, { onChange(form.copy(messageAlerts = it)) },
            )
            HorizontalDivider(color = colors.border)
            ToggleRow(
                R.drawable.fig_fridge, stringResource(R.string.alert_fridge), stringResource(R.string.alert_fridge_desc),
                form.fridgeAlerts, { onChange(form.copy(fridgeAlerts = it)) },
            )
        }
    }
}

@PagePreviews
@Composable
private fun ProfileStepPreview() = PreviewPage {
    ProfileStep(AccountForm(firstName = "Rémy", lastName = "Thibaut"), ProfileForm(roomName = "Chambre 1"), {})
}

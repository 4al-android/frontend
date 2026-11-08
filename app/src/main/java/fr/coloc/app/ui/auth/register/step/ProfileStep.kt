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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.auth.register.RegisterUiState
import fr.coloc.app.ui.components.AvatarPicker
import fr.coloc.app.ui.components.ColocTextField
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.ToggleRow
import fr.coloc.app.ui.components.initialsOf
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ProfileStep(
    state: RegisterUiState,
    onAddPhoto: () -> Unit,
    onRoomName: (String) -> Unit,
    onTaskAlerts: (Boolean) -> Unit,
    onMessageAlerts: (Boolean) -> Unit,
    onFridgeAlerts: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        AvatarPicker(
            initialsOf(state.firstName, state.lastName), onAddPhoto,
            Modifier.align(Alignment.CenterHorizontally),
        )

        Spacer(Modifier.height(24.dp))
        Label("Dernière étape, ${state.firstName.trim()}", 30, 800, line = 38, tracking = -0.6)
        Spacer(Modifier.height(10.dp))
        Label("Aide tes colocs à te reconnaître et choisis tes alertes.", 16, 500, colors.muted)

        Spacer(Modifier.height(24.dp))
        Label("Ta chambre (facultatif)", 14, 700)
        Spacer(Modifier.height(8.dp))
        ColocTextField(
            value = state.roomName,
            onValueChange = onRoomName,
            icon = R.drawable.fig_bed,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            placeholder = "Chambre 1",
        )

        Spacer(Modifier.height(18.dp))
        Panel(Modifier.fillMaxWidth(), radius = 18.dp) {
            ToggleRow(
                R.drawable.fig_tasks, "Tâches attribuées", "Rotation, rappels de la veille",
                state.taskAlerts, onTaskAlerts,
            )
            HorizontalDivider(color = colors.border)
            ToggleRow(
                R.drawable.fig_message, "Messages de la coloc", "Discussion de groupe",
                state.messageAlerts, onMessageAlerts,
            )
            HorizontalDivider(color = colors.border)
            ToggleRow(
                R.drawable.fig_fridge, "Alertes frigo", "Produits qui expirent bientôt",
                state.fridgeAlerts, onFridgeAlerts,
            )
        }
    }
}

@PagePreviews
@Composable
private fun ProfileStepPreview() = PreviewPage {
    ProfileStep(
        RegisterUiState(firstName = "Rémy", lastName = "Thibaut", roomName = "Chambre 1"),
        {}, {}, {}, {}, {},
    )
}

package fr.coloc.app.ui.auth.register.step

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.auth.register.RegisterUiState
import fr.coloc.app.ui.components.ColocTextField
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.MembersStepper
import fr.coloc.app.ui.components.OptionCard
import fr.coloc.app.ui.theme.colors

@Composable
internal fun CreateColocStep(
    state: RegisterUiState,
    onColocName: (String) -> Unit,
    onAddress: (String) -> Unit,
    onMembers: (Int) -> Unit,
    onVisibleOnMap: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Label("Crée ta coloc", 34, 800, line = 42, tracking = -0.8)

        Spacer(Modifier.height(28.dp))
        Label("Nom de la coloc", 14, 700)
        Spacer(Modifier.height(8.dp))
        ColocTextField(
            value = state.colocName,
            onValueChange = onColocName,
            icon = R.drawable.fig_home,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            placeholder = "Ma super coloc",
        )

        Spacer(Modifier.height(18.dp))
        Label("Adresse", 14, 700)
        Spacer(Modifier.height(8.dp))
        ColocTextField(
            value = state.address,
            onValueChange = onAddress,
            icon = R.drawable.fig_pin,
            placeholder = "12 rue Saint-Maur, Paris",
        )

        Spacer(Modifier.height(18.dp))
        OptionCard(R.drawable.fig_members, "Nombre de colocs") {
            MembersStepper(state.members, onMembers)
        }
        Spacer(Modifier.height(12.dp))
        OptionCard(R.drawable.fig_map, "Visible sur la carte", "Seul le quartier est affiché") {
            Switch(
                checked = state.visibleOnMap,
                onCheckedChange = onVisibleOnMap,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = colors.accent,
                    uncheckedThumbColor = colors.muted,
                    uncheckedTrackColor = colors.raised,
                    uncheckedBorderColor = colors.border,
                ),
            )
        }
    }
}

@PagePreviews
@Composable
private fun CreateColocStepPreview() = PreviewPage {
    CreateColocStep(
        RegisterUiState(colocName = "Coloc Voltaire", address = "12 rue Saint-Maur, Paris"),
        {}, {}, {}, {},
    )
}

@PagePreviews
@Composable
private fun CreateColocStepEmptyPreview() = PreviewPage {
    CreateColocStep(RegisterUiState(), {}, {}, {}, {})
}

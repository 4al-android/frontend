package fr.coloc.app.ui.auth.register.step

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.auth.register.RegisterUiState
import fr.coloc.app.ui.auth.register.passwordStrengthLabel
import fr.coloc.app.ui.components.ColocTextField
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.PasswordOutlinedTextField
import fr.coloc.app.ui.theme.colors

@Composable
internal fun AccountStep(
    state: RegisterUiState,
    onFirstName: (String) -> Unit,
    onLastName: (String) -> Unit,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onAcceptTerms: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Label("Crée ton compte", 34, 800, line = 42, tracking = -0.8)
        Spacer(Modifier.height(10.dp))
        Label("Quelques infos pour que tes colocs te reconnaissent.", 16, 500, colors.muted)

        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NameField("Prénom", state.firstName, onFirstName, Modifier.weight(1f))
            NameField("Nom", state.lastName, onLastName, Modifier.weight(1f))
        }

        Spacer(Modifier.height(18.dp))
        Label("Adresse e-mail", 14, 700)
        Spacer(Modifier.height(8.dp))
        ColocTextField(
            value = state.email,
            onValueChange = onEmail,
            icon = R.drawable.fig_mail,
            isError = state.emailError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            placeholder = "prenom.nom@mail.fr",
        )

        Spacer(Modifier.height(18.dp))
        Label("Mot de passe", 14, 700)
        Spacer(Modifier.height(8.dp))
        PasswordOutlinedTextField(state.password, onPassword, placeholder = "Ton mot de passe")
        if (state.password.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            PasswordStrength(state.passwordStrength, state.passwordRules)
        }

        Spacer(Modifier.height(18.dp))
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Checkbox) { onAcceptTerms(!state.acceptTerms) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = state.acceptTerms,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = colors.accent, uncheckedColor = colors.border, checkmarkColor = Color.White,
                ),
            )
            Label(
                "J'accepte les conditions d'utilisation et la politique de confidentialité.",
                14, 500, colors.muted, Modifier.padding(start = 10.dp),
            )
        }
    }
}

@Composable
private fun NameField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier) {
    Column(modifier) {
        Label(label, 14, 700)
        Spacer(Modifier.height(8.dp))
        ColocTextField(
            value = value,
            onValueChange = onValueChange,
            icon = R.drawable.fig_user,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            placeholder = label,
        )
    }
}

@Composable
private fun PasswordStrength(strength: Int, rules: List<Pair<String, Boolean>>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        rules.indices.forEach { i ->
            Spacer(
                Modifier.weight(1f).height(4.dp)
                    .background(if (i < strength) colors.accent else colors.border, CircleShape),
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Label(passwordStrengthLabel(strength), 13, 700, colors.accentText)
        rules.forEach { (rule, ok) ->
            Label(if (ok) "✓ $rule" else "+ $rule", 13, 600, if (ok) colors.accentText else colors.muted)
        }
    }
}

@PagePreviews
@Composable
private fun AccountStepPreview() = PreviewPage {
    AccountStep(
        RegisterUiState(firstName = "Rémy", lastName = "THIBAUT", email = "remy.thibaut@mail.fr", password = "secret123", acceptTerms = true),
        {}, {},{}, {}, {},
    )
}

@PagePreviews
@Composable
private fun AccountStepEmptyPreview() = PreviewPage {
    AccountStep(RegisterUiState(), {}, {}, {}, {}, {})
}

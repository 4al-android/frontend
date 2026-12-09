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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.auth.register.AccountForm
import fr.coloc.app.ui.auth.register.passwordStrengthLabel
import fr.coloc.app.ui.components.ColocTextField
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.PasswordOutlinedTextField
import fr.coloc.app.ui.theme.colors

@Composable
internal fun AccountStep(
    form: AccountForm,
    onChange: (AccountForm) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Label(stringResource(R.string.register_account_title), 34, 800, line = 42, tracking = -0.8)
        Spacer(Modifier.height(10.dp))
        Label(stringResource(R.string.register_account_subtitle), 16, 500, colors.muted)

        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NameField(stringResource(R.string.field_first_name), form.firstName, { onChange(form.copy(firstName = it)) }, Modifier.weight(1f))
            NameField(stringResource(R.string.field_last_name), form.lastName, { onChange(form.copy(lastName = it)) }, Modifier.weight(1f))
        }

        Spacer(Modifier.height(18.dp))
        Label(stringResource(R.string.field_email), 14, 700)
        Spacer(Modifier.height(8.dp))
        ColocTextField(
            value = form.email,
            onValueChange = { onChange(form.copy(email = it)) },
            icon = R.drawable.fig_mail,
            isError = form.emailError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            placeholder = stringResource(R.string.field_email_placeholder),
        )

        Spacer(Modifier.height(18.dp))
        Label(stringResource(R.string.field_password), 14, 700)
        Spacer(Modifier.height(8.dp))
        PasswordOutlinedTextField(
            form.password, { onChange(form.copy(password = it)) }, placeholder = stringResource(R.string.register_password_placeholder),
        )
        if (form.password.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            PasswordStrength(form.passwordStrength, form.passwordRules)
        }

        Spacer(Modifier.height(18.dp))
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Checkbox) {
                onChange(form.copy(acceptTerms = !form.acceptTerms))
            },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = form.acceptTerms,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = colors.accent, uncheckedColor = colors.border, checkmarkColor = Color.White,
                ),
            )
            Label(
                stringResource(R.string.register_terms),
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
        AccountForm("Rémy", "THIBAUT", "remy.thibaut@mail.fr", "secret123", acceptTerms = true),
        {},
    )
}

@PagePreviews
@Composable
private fun AccountStepEmptyPreview() = PreviewPage {
    AccountStep(AccountForm(), {})
}

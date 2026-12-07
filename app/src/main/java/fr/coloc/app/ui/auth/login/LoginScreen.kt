package fr.coloc.app.ui.auth.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.R
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.ColocTextField
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.PasswordOutlinedTextField
import fr.coloc.app.ui.theme.colors

@Composable
internal fun LoginScreen(
    onLoggedIn: () -> Unit,
    onForgotPassword: () -> Unit,
    onRegister: () -> Unit,
    modifier: Modifier = Modifier,
    offlineAccessAvailable: Boolean = false,
    onOfflineAccess: () -> Unit = {},
    viewModel: LoginViewModel = viewModel(factory = LoginViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.loggedIn) { if (state.loggedIn) onLoggedIn() }
    LoginContent(
        state, viewModel::onEmail, viewModel::onPassword, viewModel::onStayConnected,
        viewModel::onLogin, onForgotPassword, onRegister,
        modifier = modifier,
        offlineAccessAvailable = offlineAccessAvailable,
        onOfflineAccess = onOfflineAccess,
    )
}

@Composable
private fun LoginContent(
    state: LoginUiState,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onStayConnected: (Boolean) -> Unit,
    onLogin: () -> Unit,
    onForgotPassword: () -> Unit,
    onRegister: () -> Unit,
    modifier: Modifier = Modifier,
    offlineAccessAvailable: Boolean = false,
    onOfflineAccess: () -> Unit = {},
) {
    Column(modifier) {
        Spacer(Modifier.height(36.dp))
        Label("Content de vous revoir !", 34, 800, line = 42, tracking = -0.8)
        Spacer(Modifier.height(10.dp))
        Label("Connectez-vous pour retrouver votre coloc.", 16, 500, colors.muted)

        Spacer(Modifier.height(28.dp))
        Label("Adresse e-mail", 14, 700)
        Spacer(Modifier.height(8.dp))
        ColocTextField(
            value = state.email,
            onValueChange = onEmail,
            icon = R.drawable.fig_mail,
            isError = state.error != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            placeholder = "prenom.nom@mail.fr",
        )

        Spacer(Modifier.height(18.dp))
        Label("Mot de passe", 14, 700)
        Spacer(Modifier.height(8.dp))
        PasswordOutlinedTextField(
            state.password, onPassword, isError = state.error != null, placeholder = "Votre mot de passe",
        )

        AnimatedVisibility(visible = state.error != null) {
            Label(state.error.orEmpty(), 14, 600, colors.warning, Modifier.padding(top = 10.dp))
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.weight(1f).clickable(role = Role.Checkbox) { onStayConnected(!state.stayConnected) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = state.stayConnected,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                        checkedColor = colors.accent, uncheckedColor = colors.border, checkmarkColor = Color.White,
                    ),
                )
                Label("Rester connecté", 15, 600, modifier = Modifier.padding(start = 10.dp))
            }
            Label(
                "Mot de passe oublié ?", 15, 700, colors.accentText,
                Modifier.clickable(role = Role.Button, onClick = onForgotPassword).padding(vertical = 6.dp),
            )
        }

        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onLogin,
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                contentColor = Color.White,
                disabledContainerColor = colors.accent.copy(alpha = 0.6f),
                disabledContentColor = Color.White,
            ),
        ) { Label(if (state.loading) "Connexion…" else "Se connecter", 17, 700, Color.White) }

        if (offlineAccessAvailable) {
            TextButton(onClick = onOfflineAccess, modifier = Modifier.fillMaxWidth()) {
                Label("Accéder aux données enregistrées", 14, 700, colors.accentText)
            }
        }

        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Label("Pas encore de compte ? ", 15, 500, colors.muted)
            Label(
                "Créer un compte", 15, 700, colors.accentText,
                Modifier.clickable(role = Role.Button, onClick = onRegister),
            )
        }
    }
}

@PagePreviews
@Composable
private fun LoginPreview() = PreviewPage {
    LoginContent(
        LoginUiState(email = "remy.thibaut@mail.fr", password = "secret1234", stayConnected = true),
        {}, {}, {}, {}, {}, {}, Modifier.fillMaxSize(),
    )
}

@PagePreviews
@Composable
private fun LoginErrorPreview() = PreviewPage {
    LoginContent(
        LoginUiState(email = "remy", error = loginInputError("remy", "")), {}, {}, {}, {}, {}, {},
        Modifier.fillMaxSize(),
    )
}

@PagePreviews
@Composable
private fun LoginLoadingPreview() = PreviewPage {
    LoginContent(
        LoginUiState(email = "remy@coloc.fr", password = "secret", loading = true), {}, {}, {}, {}, {}, {},
        Modifier.fillMaxSize(),
    )
}

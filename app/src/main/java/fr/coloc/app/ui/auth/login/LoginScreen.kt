package fr.coloc.app.ui.auth.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.PasswordOutlinedTextField

@Composable
internal fun LoginScreen(
    onLoggedIn: () -> Unit,
    onForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = LoginViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.loggedIn) { if (state.loggedIn) onLoggedIn() }
    LoginContent(
        state, viewModel::onEmail, viewModel::onPassword, viewModel::onStayConnected,
        viewModel::onLogin, onForgotPassword, modifier,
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
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text("Content de vous revoir !")
        Text("Connectez-vous pour retrouver votre coloc.")

        OutlinedTextField(
            value = state.email,
            onValueChange = onEmail,
            label = { Text("E-mail") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            isError = state.error != null,
        )
        PasswordOutlinedTextField(
            value = state.password,
            onValueChange = onPassword,
            modifier = Modifier.fillMaxWidth(),
            isError = state.error != null,
        )
        Text(
            "Mot de passe oublié ?",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.End).clickable(role = Role.Button, onClick = onForgotPassword),
        )
        AnimatedVisibility(visible = state.error != null) {
            Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = state.stayConnected, onCheckedChange = onStayConnected)
            Text("Rester connecté")
        }

        Button(
            onClick = onLogin,
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.loading) "Connexion…" else "Se connecter")
        }

        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Pas encore de compte ?")
            Text("Créer un compte")
        }
    }
}

@PagePreviews
@Composable
private fun LoginPreview() = PreviewPage {
    LoginContent(LoginUiState(), {}, {}, {}, {}, {}, Modifier.fillMaxSize())
}

@PagePreviews
@Composable
private fun LoginErrorPreview() = PreviewPage {
    LoginContent(
        LoginUiState(email = "remy", error = loginInputError("remy", "")), {}, {}, {}, {}, {}, Modifier.fillMaxSize(),
    )
}

@PagePreviews
@Composable
private fun LoginLoadingPreview() = PreviewPage {
    LoginContent(
        LoginUiState(email = "remy@coloc.fr", password = "secret", loading = true), {}, {}, {}, {}, {},
        Modifier.fillMaxSize(),
    )
}

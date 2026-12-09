package fr.coloc.app.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.R
import fr.coloc.app.data.model.ThemeMode
import fr.coloc.app.data.model.UserProfile
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LocalOfflineReadOnly
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ProfileScreen(
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    onWidgets: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.loggedOut) { if (state.loggedOut) onLoggedOut() }
    ProfileContent(state, onBack, viewModel::onLogout, viewModel::onAvatarPicked, viewModel::onTheme, onWidgets, modifier)
}

@Composable
private fun ProfileContent(
    state: ProfileUiState,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onAvatarPicked: (String) -> Unit,
    onTheme: (ThemeMode) -> Unit,
    onWidgets: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val readOnly = LocalOfflineReadOnly.current
    Column(modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(R.drawable.fig_arrow_back, "Retour", onBack)
            Label("Profil", 24, 800, modifier = Modifier.padding(start = 14.dp))
        }
        ProfileIdentity(state, onAvatarPicked, editable = !readOnly)
        ProfileSettings(state.theme, onTheme, onWidgets.takeUnless { readOnly })
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onLogout,
            enabled = !state.loggingOut,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.warning,
                contentColor = Color.White,
                disabledContainerColor = colors.warning.copy(alpha = 0.6f),
                disabledContentColor = Color.White,
            ),
        ) { Label(if (state.loggingOut) "Déconnexion…" else "Se déconnecter", 17, 700, Color.White) }
    }
}

private val demoProfile = ProfileUiState(UserProfile("Rémy", "Thibaut", "remy@coloc.fr"))

@PagePreviews
@Composable
private fun ProfilePreview() = PreviewPage {
    ProfileContent(demoProfile, {}, {}, {}, {}, {}, Modifier.fillMaxSize())
}

@PagePreviews
@Composable
private fun ProfileUploadingPreview() = PreviewPage {
    ProfileContent(demoProfile.copy(uploadingAvatar = true), {}, {}, {}, {}, {}, Modifier.fillMaxSize())
}

@PagePreviews
@Composable
private fun ProfileLoggingOutPreview() = PreviewPage {
    ProfileContent(demoProfile.copy(loggingOut = true), {}, {}, {}, {}, {}, Modifier.fillMaxSize())
}

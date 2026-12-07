package fr.coloc.app.ui.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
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
    ProfileContent(state, onBack, viewModel::onLogout, modifier, onWidgets)
}

@Composable
private fun ProfileContent(
    state: ProfileUiState,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    onWidgets: () -> Unit = {},
) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(R.drawable.fig_arrow_back, "Retour", onBack)
            Label("Profil", 24, 800, modifier = Modifier.padding(start = 14.dp))
        }
        if (!LocalOfflineReadOnly.current) {
            Button(onClick = onWidgets) { Label("Widgets", 16, 700) }
        }
        Spacer(Modifier.weight(1f))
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

@PagePreviews
@Composable
private fun ProfilePreview() = PreviewPage {
    ProfileContent(ProfileUiState(), {}, {}, Modifier.fillMaxSize())
}

@PagePreviews
@Composable
private fun ProfileLoggingOutPreview() = PreviewPage {
    ProfileContent(ProfileUiState(loggingOut = true), {}, {}, Modifier.fillMaxSize())
}

package fr.coloc.app.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.UserProfile
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.AvatarPicker
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.initialsOf
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ProfileIdentity(
    state: ProfileUiState,
    onAvatarPicked: (String) -> Unit,
    editable: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AvatarPicker(
            initials = initialsOf(state.profile.firstName, state.profile.lastName),
            photo = state.profile.avatarUrl,
            onPick = onAvatarPicked,
            loading = state.uploadingAvatar,
            enabled = editable,
            label = stringResource(if (state.uploadingAvatar) R.string.avatar_uploading else R.string.avatar_change),
        )
        if (state.fullName.isNotEmpty()) Label(state.fullName, 22, 800, modifier = Modifier.padding(top = 8.dp))
        if (state.profile.email.isNotEmpty()) Label(state.profile.email, 14, 500, colors.muted)
        state.error?.let { Label(it, 13, 600, colors.warning) }
    }
}

@ComponentPreviews
@Composable
private fun ProfileIdentityPreview() = PreviewPage {
    ProfileIdentity(
        ProfileUiState(UserProfile("Rémy", "Thibaut", "remy@coloc.fr")),
        onAvatarPicked = {},
        editable = true,
    )
}

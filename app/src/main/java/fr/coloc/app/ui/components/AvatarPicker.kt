package fr.coloc.app.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import fr.coloc.app.R
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.theme.colors

@Composable
internal fun AvatarPicker(
    initials: String,
    photo: String?,
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(if (photo == null) R.string.avatar_add else R.string.avatar_change),
    loading: Boolean = false,
    enabled: Boolean = true,
) {
    val launcher = rememberLauncherForActivityResult(PickVisualMedia()) { uri -> uri?.let { onPick(it.toString()) } }
    Column(
        modifier.clickable(enabled = enabled && !loading, role = Role.Button) {
            launcher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box {
            Avatar(initials, photo, 96.dp, 30)
            if (loading) {
                Box(
                    Modifier.matchParentSize().clip(CircleShape).background(Color.Black.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator(Modifier.size(28.dp), color = Color.White, strokeWidth = 3.dp) }
            }
            if (enabled) {
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp).size(34.dp)
                        .background(colors.accent, CircleShape).border(3.dp, colors.background, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Glyph(R.drawable.fig_photo, 16.dp, Color.White) }
            }
        }
        if (enabled) Label(label, 14, 700, colors.accentText)
    }
}

@Composable
internal fun Avatar(initials: String, photo: String?, size: Dp, font: Int, modifier: Modifier = Modifier) {
    Box(modifier.size(size)) {
        Initials(initials.ifBlank { "?" }, colors.accent, size, font)
        if (photo != null) {
            AsyncImage(
                model = photo,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize().clip(CircleShape),
            )
        }
    }
}

internal fun initialsOf(firstName: String, lastName: String): String =
    listOf(firstName, lastName).mapNotNull { it.trim().firstOrNull()?.uppercaseChar() }.joinToString("")

@ComponentPreviews
@Composable
private fun AvatarPickerPreview() = PreviewPage {
    Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
        AvatarPicker("RT", null, {})
        AvatarPicker("RT", null, {}, label = "Envoi…", loading = true)
    }
}

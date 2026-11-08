package fr.coloc.app.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.theme.colors

@Composable
internal fun AvatarPicker(initials: String, onAddPhoto: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.clickable(role = Role.Button, onClick = onAddPhoto),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box {
            Initials(initials.ifBlank { "?" }, colors.accent, 88.dp, 28)
            Box(
                Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp).size(32.dp)
                    .background(colors.accent, CircleShape).border(3.dp, colors.background, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Glyph(R.drawable.fig_photo, 16.dp, colors.card) }
        }
        Label("Ajouter une photo", 14, 700, colors.accentText)
    }
}

internal fun initialsOf(firstName: String, lastName: String): String =
    listOf(firstName, lastName).mapNotNull { it.trim().firstOrNull()?.uppercaseChar() }.joinToString("")

@Preview
@Composable
private fun AvatarPickerPreview() = PreviewPage { AvatarPicker("RT", {}) }

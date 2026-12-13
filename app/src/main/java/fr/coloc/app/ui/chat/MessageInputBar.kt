package fr.coloc.app.ui.chat

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.coloc.app.R
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.Manrope
import fr.coloc.app.ui.theme.colors

@Composable
internal fun MessageInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    sending: Boolean = false,
) {
    val canSend = value.isNotBlank() && !sending
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            textStyle = TextStyle(color = colors.text, fontFamily = Manrope, fontWeight = FontWeight.Medium, fontSize = 16.sp),
            cursorBrush = SolidColor(colors.accentText),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            maxLines = 4,
            decorationBox = { field ->
                Box(
                    Modifier.heightIn(min = 56.dp).border(1.dp, colors.border, RoundedCornerShape(28.dp))
                        .background(colors.card, RoundedCornerShape(28.dp)).padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty()) Label(stringResource(R.string.chat_placeholder), 16, 500, colors.muted)
                    field()
                }
            },
        )
        val background by animateColorAsState(if (canSend) colors.accent else colors.raised, label = "sendBackground")
        val icon by animateColorAsState(if (canSend) Color.White else colors.muted, label = "sendIcon")
        Box(
            Modifier.size(56.dp).clip(CircleShape).background(background)
                .clickable(enabled = canSend, role = Role.Button, onClickLabel = stringResource(R.string.chat_send), onClick = onSend),
            contentAlignment = Alignment.Center,
        ) { Glyph(R.drawable.fig_send, 22.dp, icon, stringResource(R.string.chat_send)) }
    }
}

@ComponentPreviews
@Composable
private fun MessageInputBarPreview() = ColocTheme {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MessageInputBar("", {}, {})
        MessageInputBar("Je passe au Carrefour ce soir", {}, {})
    }
}

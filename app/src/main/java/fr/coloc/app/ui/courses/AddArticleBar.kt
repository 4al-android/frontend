package fr.coloc.app.ui.courses

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
internal fun AddArticleBar(
    onAdd: (String) -> Unit,
    onScan: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var name by rememberSaveable { mutableStateOf("") }
    val submit = {
        if (enabled && name.isNotBlank()) {
            onAdd(name.trim())
            name = ""
        }
    }
    val shape = RoundedCornerShape(28.dp)
    Row(
        modifier.fillMaxWidth().height(80.dp).background(colors.card, shape).border(1.dp, colors.border, shape)
            .padding(start = 12.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).clickable(enabled, role = Role.Button, onClick = submit),
            contentAlignment = Alignment.Center,
        ) { Glyph(R.drawable.fig_add, 22.dp, colors.accentText, stringResource(R.string.shopping_add_article)) }
        Box(Modifier.weight(1f)) {
            if (name.isEmpty()) Label(stringResource(R.string.shopping_add_placeholder), 17, 500, colors.muted)
            BasicTextField(
                name, { name = it }, Modifier.fillMaxWidth(),
                enabled = enabled,
                singleLine = true,
                textStyle = TextStyle(color = colors.text, fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
                cursorBrush = SolidColor(colors.accentText),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
            )
        }
        Box(
            Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(colors.raised)
                .clickable(enabled, role = Role.Button, onClick = onScan),
            contentAlignment = Alignment.Center,
        ) { Glyph(R.drawable.fig_scanner, 24.dp, colors.text, stringResource(R.string.shopping_scan)) }
    }
}

@ComponentPreviews
@Composable
private fun AddArticleBarPreview() = ColocTheme {
    AddArticleBar({}, {}, Modifier.padding(16.dp))
}

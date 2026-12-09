package fr.coloc.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

@Composable
internal fun PasswordOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    placeholder: String? = null,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    ColocTextField(
        value = value,
        onValueChange = onValueChange,
        icon = R.drawable.fig_lock,
        modifier = modifier,
        isError = isError,
        placeholder = placeholder,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Glyph(
                    if (visible) R.drawable.fig_eye_off else R.drawable.fig_eye, 22.dp, colors.muted,
                    stringResource(if (visible) R.string.password_hide else R.string.password_show),
                )
            }
        },
    )
}

@Preview
@Composable
private fun PasswordOutlinedTextFieldPreview() = ColocTheme {
    Column(Modifier.padding(16.dp)) {
        PasswordOutlinedTextField("secret123", {})
        PasswordOutlinedTextField("", {}, isError = true)
    }
}

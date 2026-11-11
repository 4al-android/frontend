package fr.coloc.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.coloc.app.R
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.Manrope
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ColocTextField(
    value: String,
    onValueChange: (String) -> Unit,
    icon: Int?,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
    placeholder: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        singleLine = true,
        placeholder = placeholder?.let { text -> { Label(text, 16, 500, colors.muted) } },
        isError = isError,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        textStyle = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
        leadingIcon = icon?.let { { Glyph(it, 20.dp, colors.muted) } },
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.text,
            unfocusedTextColor = colors.text,
            focusedContainerColor = colors.card,
            unfocusedContainerColor = colors.card,
            errorContainerColor = colors.card,
            focusedBorderColor = colors.accentText,
            unfocusedBorderColor = colors.border,
            errorBorderColor = colors.warning,
            cursorColor = colors.accentText,
        ),
    )
}

@Preview(name = "Champ Coloc")
@Composable
private fun ColocTextFieldPreview() = ColocTheme {
    Column(Modifier.padding(16.dp)) {
        ColocTextField("remy.thibaut@mail.fr", {}, R.drawable.fig_mail)
        ColocTextField("", {}, R.drawable.fig_mail, placeholder = "prenom.nom@mail.fr")
        ColocTextField("", {}, R.drawable.fig_mail, isError = true)
    }
}

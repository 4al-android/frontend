package fr.coloc.app.ui.auth.register.step

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.auth.register.COLOC_CODE_RANGE
import fr.coloc.app.ui.auth.register.JoinColocForm
import fr.coloc.app.ui.auth.register.UNKNOWN_COLOC_CODE_ERROR
import fr.coloc.app.ui.components.ColocTextField
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.colors

@Composable
internal fun JoinColocStep(
    form: JoinColocForm,
    onChange: (JoinColocForm) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Label(stringResource(R.string.register_join_title), 34, 800, line = 42, tracking = -0.8)
        Spacer(Modifier.height(10.dp))
        Label(stringResource(R.string.register_join_subtitle), 16, 500, colors.muted)

        Spacer(Modifier.height(28.dp))
        Label(stringResource(R.string.register_join_code), 14, 700)
        Spacer(Modifier.height(8.dp))
        ColocTextField(
            value = form.code,
            onValueChange = { onChange(form.copy(code = it)) },
            icon = R.drawable.fig_members,
            isError = form.error != null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                keyboardType = KeyboardType.Ascii,
                autoCorrectEnabled = false,
            ),
            placeholder = "VLT-4827",
        )
        Spacer(Modifier.height(8.dp))
        val error = form.error
        if (error != null) {
            Label(error, 14, 600, colors.warning)
        } else {
            Label(
                stringResource(R.string.register_join_hint, form.code.length, COLOC_CODE_RANGE.last),
                13, 500, colors.muted,
            )
        }
    }
}

@PagePreviews
@Composable
private fun JoinColocStepPreview() = PreviewPage { JoinColocStep(JoinColocForm(code = "VLT-4827"), {}) }

@PagePreviews
@Composable
private fun JoinColocStepErrorPreview() = PreviewPage {
    JoinColocStep(JoinColocForm(code = "ZZZ-9999", error = UNKNOWN_COLOC_CODE_ERROR), {})
}

@PagePreviews
@Composable
private fun JoinColocStepEmptyPreview() = PreviewPage { JoinColocStep(JoinColocForm(), {}) }

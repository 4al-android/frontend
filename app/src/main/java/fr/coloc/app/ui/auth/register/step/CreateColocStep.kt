package fr.coloc.app.ui.auth.register.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import fr.coloc.app.ui.auth.register.CreateColocForm
import fr.coloc.app.ui.components.ColocSwitch
import fr.coloc.app.ui.components.ColocTextField
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.MembersStepper
import fr.coloc.app.ui.components.OptionCard

@Composable
internal fun CreateColocStep(
    form: CreateColocForm,
    onChange: (CreateColocForm) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Label(stringResource(R.string.register_create_title), 34, 800, line = 42, tracking = -0.8)

        Spacer(Modifier.height(28.dp))
        Label(stringResource(R.string.register_create_name), 14, 700)
        Spacer(Modifier.height(8.dp))
        ColocTextField(
            value = form.name,
            onValueChange = { onChange(form.copy(name = it)) },
            icon = R.drawable.fig_home,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            placeholder = stringResource(R.string.register_create_name_placeholder),
        )

        Spacer(Modifier.height(18.dp))
        Label(stringResource(R.string.register_create_address), 14, 700)
        Spacer(Modifier.height(8.dp))
        ColocTextField(
            value = form.street,
            onValueChange = { onChange(form.copy(street = it)) },
            icon = R.drawable.fig_pin,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            placeholder = stringResource(R.string.register_create_street_placeholder),
        )

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ColocTextField(
                value = form.postalCode,
                onValueChange = { onChange(form.copy(postalCode = it)) },
                icon = null,
                modifier = Modifier.weight(0.42f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder = "75011",
            )
            ColocTextField(
                value = form.city,
                onValueChange = { onChange(form.copy(city = it)) },
                icon = null,
                modifier = Modifier.weight(0.58f),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                placeholder = stringResource(R.string.register_create_city_placeholder),
            )
        }

        Spacer(Modifier.height(18.dp))
        OptionCard(R.drawable.fig_members, stringResource(R.string.register_create_members)) {
            MembersStepper(form.members) { onChange(form.copy(members = it)) }
        }
        Spacer(Modifier.height(12.dp))
        OptionCard(R.drawable.fig_map, stringResource(R.string.register_create_visible), stringResource(R.string.register_create_visible_desc)) {
            ColocSwitch(form.visibleOnMap, { onChange(form.copy(visibleOnMap = it)) })
        }
    }
}

@PagePreviews
@Composable
private fun CreateColocStepPreview() = PreviewPage {
    CreateColocStep(CreateColocForm(name = "Coloc Voltaire", street = "12 rue Saint-Maur", postalCode = "75011", city = "Paris"), {})
}

@PagePreviews
@Composable
private fun CreateColocStepEmptyPreview() = PreviewPage {
    CreateColocStep(CreateColocForm(), {})
}

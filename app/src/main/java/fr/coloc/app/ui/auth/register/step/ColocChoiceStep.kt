package fr.coloc.app.ui.auth.register.step

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.auth.register.ColocChoice
import fr.coloc.app.ui.components.ChoiceCard
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ColocChoiceStep(
    choice: ColocChoice,
    onChoice: (ColocChoice) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Label(stringResource(R.string.register_choice_title), 34, 800, line = 42, tracking = -0.8)
        Spacer(Modifier.height(10.dp))
        Label(stringResource(R.string.register_choice_subtitle), 16, 500, colors.muted)

        Spacer(Modifier.height(28.dp))
        ChoiceCard(
            icon = R.drawable.fig_members,
            title = stringResource(R.string.register_choice_join),
            description = stringResource(R.string.register_choice_join_desc),
            badge = stringResource(R.string.register_choice_join_badge),
            selected = choice == ColocChoice.JOIN,
            onClick = { onChoice(ColocChoice.JOIN) },
        )
        Spacer(Modifier.height(14.dp))
        ChoiceCard(
            icon = R.drawable.fig_home,
            title = stringResource(R.string.register_choice_create),
            description = stringResource(R.string.register_choice_create_desc),
            badge = null,
            selected = choice == ColocChoice.CREATE,
            onClick = { onChoice(ColocChoice.CREATE) },
        )

        Spacer(Modifier.height(28.dp))
        Row(
            Modifier.fillMaxWidth().background(colors.raised, RoundedCornerShape(16.dp)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Glyph(R.drawable.fig_pin, 16.dp, colors.muted)
            Label(
                stringResource(R.string.register_choice_later),
                13, 500, colors.muted, Modifier.padding(start = 10.dp),
            )
        }
    }
}

@PagePreviews
@Composable
private fun ColocChoiceStepPreview() = PreviewPage { ColocChoiceStep(ColocChoice.JOIN, {}) }

@PagePreviews
@Composable
private fun ColocChoiceStepCreatePreview() = PreviewPage { ColocChoiceStep(ColocChoice.CREATE, {}) }

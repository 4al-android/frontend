package fr.coloc.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.auth.register.COLOC_MEMBERS_RANGE
import fr.coloc.app.ui.theme.colors

@Composable
fun MembersStepper(members: Int, onMembers: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StepperButton(
            R.drawable.fig_minus, stringResource(R.string.members_remove), colors.raised, colors.text,
            enabled = members > COLOC_MEMBERS_RANGE.first,
        ) { onMembers(members - 1) }
        Box(Modifier.widthIn(min = 18.dp), contentAlignment = Alignment.Center) { Label("$members", 16, 700) }
        StepperButton(
            R.drawable.fig_increment, stringResource(R.string.members_add), colors.accent, Color.White,
            enabled = members < COLOC_MEMBERS_RANGE.last,
        ) { onMembers(members + 1) }
    }
}
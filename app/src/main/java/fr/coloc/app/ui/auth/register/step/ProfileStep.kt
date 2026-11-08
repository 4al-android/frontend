package fr.coloc.app.ui.auth.register.step

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ProfileStep(modifier: Modifier = Modifier) {
    Column(modifier) {
        Label("Dernière étape", 34, 800, line = 42, tracking = -0.8)
        Spacer(Modifier.height(10.dp))
        Label("Aide tes colocs à te reconnaître et choisis tes alertes.", 16, 500, colors.muted)
    }
}

@Preview
@Composable
fun ProfileStepPreview(){
    ProfileStep()
}
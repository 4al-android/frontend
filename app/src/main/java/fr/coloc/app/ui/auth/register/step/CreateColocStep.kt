package fr.coloc.app.ui.auth.register.step

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import fr.coloc.app.ui.components.Label

@Composable
internal fun CreateColocStep(modifier: Modifier = Modifier) {
    Column(modifier) {
        Label("Crée ta coloc", 34, 800, line = 42, tracking = -0.8)
    }
}

@Preview
@Composable
fun CreateColocStepPreview(){
    CreateColocStep()
}
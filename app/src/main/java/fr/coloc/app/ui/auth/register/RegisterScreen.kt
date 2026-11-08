package fr.coloc.app.ui.auth.register

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.R
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.auth.register.step.AccountStep
import fr.coloc.app.ui.auth.register.step.ColocChoiceStep
import fr.coloc.app.ui.auth.register.step.CreateColocStep
import fr.coloc.app.ui.auth.register.step.JoinColocStep
import fr.coloc.app.ui.auth.register.step.ProfileStep
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.theme.colors

@Composable
internal fun RegisterScreen(
    onExit: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.finished) { if (state.finished) onFinished() }
    val onBack = { if (!viewModel.onBack()) onExit() }
    BackHandler(onBack = onBack)
    RegisterContent(
        state, viewModel::onNext, onBack,
        viewModel::onFirstName, viewModel::onLastName, viewModel::onEmail, viewModel::onPassword, viewModel::onAcceptTerms,
        viewModel::onColocChoice, viewModel::onColocCode,
        viewModel::onColocName, viewModel::onAddress, viewModel::onMembers,
        viewModel::onVisibleOnMap,
        viewModel::onRoomName, viewModel::onTaskAlerts, viewModel::onMessageAlerts, viewModel::onFridgeAlerts,
        modifier,
    )
}

@Composable
private fun RegisterContent(
    state: RegisterUiState,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onFirstName: (String) -> Unit,
    onLastName: (String) -> Unit,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onAcceptTerms: (Boolean) -> Unit,
    onColocChoice: (ColocChoice) -> Unit,
    onColocCode: (String) -> Unit,
    onColocName: (String) -> Unit,
    onAddress: (String) -> Unit,
    onMembers: (Int) -> Unit,
    onVisibleOnMap: (Boolean) -> Unit,
    onRoomName: (String) -> Unit,
    onTaskAlerts: (Boolean) -> Unit,
    onMessageAlerts: (Boolean) -> Unit,
    onFridgeAlerts: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        StepHeader(state.step.number, onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 28.dp)) {
            when (state.step) {
                RegisterStep.ACCOUNT -> AccountStep(state, onFirstName, onLastName, onEmail, onPassword, onAcceptTerms)
                RegisterStep.COLOC_CHOICE -> ColocChoiceStep(state.colocChoice, onColocChoice)
                RegisterStep.JOIN_COLOC -> JoinColocStep(state, onColocCode)
                RegisterStep.CREATE_COLOC -> CreateColocStep(
                    state, onColocName, onAddress, onMembers, onVisibleOnMap,
                )
                // ponytail: « Ajouter une photo » ne fait rien tant qu'on n'a pas de sélecteur d'image.
                RegisterStep.PROFILE -> ProfileStep(
                    state, onAddPhoto = {}, onRoomName, onTaskAlerts, onMessageAlerts, onFridgeAlerts,
                )
            }
        }
        Button(
            onClick = onNext,
            enabled = state.canContinue,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                contentColor = Color.White,
                disabledContainerColor = colors.accent.copy(alpha = 0.6f),
                disabledContentColor = Color.White,
            ),
        ) { Label(state.step.action, 17, 700, Color.White) }
    }
}

@Composable
private fun StepHeader(number: Int, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RoundIcon(R.drawable.fig_arrow_back, "Retour", onBack)
        Column(Modifier.padding(start = 14.dp).weight(1f)) {
            Label("ÉTAPE $number SUR $REGISTER_STEP_COUNT", 12, 700, colors.muted, tracking = 0.8)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(REGISTER_STEP_COUNT) { i ->
                    Spacer(
                        Modifier.weight(1f).height(4.dp)
                            .background(if (i < number) colors.accent else colors.border, CircleShape),
                    )
                }
            }
        }
    }
}

@PagePreviews
@Composable
private fun RegisterPreview() = PreviewPage {
    RegisterContent(RegisterUiState(), {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, Modifier.fillMaxSize())
}

@PagePreviews
@Composable
private fun RegisterProfilePreview() = PreviewPage {
    RegisterContent(RegisterUiState(step = RegisterStep.PROFILE), {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, Modifier.fillMaxSize())
}

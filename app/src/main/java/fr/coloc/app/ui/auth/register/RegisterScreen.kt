package fr.coloc.app.ui.auth.register

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.R
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.auth.register.step.AccountStep
import fr.coloc.app.ui.auth.register.step.ColocChoiceStep
import fr.coloc.app.ui.auth.register.step.CreateColocStep
import fr.coloc.app.ui.auth.register.step.JoinColocStep
import fr.coloc.app.ui.auth.register.step.ProfileStep
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LoadingIndicator
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.theme.colors

@Composable
internal fun RegisterScreen(
    onExit: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = RegisterViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.finished) { if (state.finished) onFinished() }
    val onBack = { if (!viewModel.onBack()) onExit() }
    BackHandler(onBack = onBack)
    RegisterContent(
        state, viewModel::onNext, onBack,
        viewModel::onAccount, viewModel::onColocChoice, viewModel::onJoin, viewModel::onCreate, viewModel::onProfile,
        modifier,
    )
}

@Composable
private fun RegisterContent(
    state: RegisterUiState,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onAccount: (AccountForm) -> Unit,
    onColocChoice: (ColocChoice) -> Unit,
    onJoin: (JoinColocForm) -> Unit,
    onCreate: (CreateColocForm) -> Unit,
    onProfile: (ProfileForm) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        StepHeader(state.step.number, onBack.takeIf { state.canGoBack })
        Crossfade(state.loading, Modifier.weight(1f), label = "register-loading") { loading ->
            if (loading) {
                LoadingIndicator(stringResource(state.step.loadingLabel), Modifier.fillMaxSize())
            } else {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 28.dp)) {
                    when (state.step) {
                        RegisterStep.ACCOUNT -> AccountStep(state.account, onAccount)
                        RegisterStep.COLOC_CHOICE -> ColocChoiceStep(state.colocChoice, onColocChoice)
                        RegisterStep.JOIN_COLOC -> JoinColocStep(state.join, onJoin)
                        RegisterStep.CREATE_COLOC -> CreateColocStep(state.create, onCreate)
                        RegisterStep.PROFILE -> ProfileStep(state.account, state.profile, onProfile)
                    }
                }
            }
        }
        AnimatedVisibility(visible = state.error != null) {
            Label(state.error.orEmpty(), 14, 600, colors.warning, Modifier.padding(bottom = 12.dp))
        }
        Button(
            onClick = onNext,
            enabled = state.canContinue && !state.loading,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                contentColor = Color.White,
                disabledContainerColor = colors.accent.copy(alpha = 0.6f),
                disabledContentColor = Color.White,
            ),
        ) { Label(stringResource(if (state.loading) R.string.register_wait else state.step.action), 17, 700, Color.White) }
    }
}

@Composable
private fun StepHeader(number: Int, onBack: (() -> Unit)?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) RoundIcon(R.drawable.fig_arrow_back, stringResource(R.string.back), onBack)
        Column(Modifier.padding(start = if (onBack != null) 14.dp else 0.dp).weight(1f)) {
            Label(stringResource(R.string.register_step_of, number, REGISTER_STEP_COUNT), 12, 700, colors.muted, tracking = 0.8)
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
    RegisterContent(RegisterUiState(), {}, {}, {}, {}, {}, {}, {}, Modifier.fillMaxSize())
}

@PagePreviews
@Composable
private fun RegisterProfilePreview() = PreviewPage {
    RegisterContent(RegisterUiState(step = RegisterStep.PROFILE), {}, {}, {}, {}, {}, {}, {}, Modifier.fillMaxSize())
}

@PagePreviews
@Composable
private fun RegisterErrorPreview() = PreviewPage {
    RegisterContent(
        RegisterUiState(step = RegisterStep.PROFILE, error = "Cette adresse e-mail est déjà utilisée."),
        {}, {}, {}, {}, {}, {}, {}, Modifier.fillMaxSize(),
    )
}

@PagePreviews
@Composable
private fun RegisterLoadingPreview() = PreviewPage {
    RegisterContent(RegisterUiState(loading = true), {}, {}, {}, {}, {}, {}, {}, Modifier.fillMaxSize())
}

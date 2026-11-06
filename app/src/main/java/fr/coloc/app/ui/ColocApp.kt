package fr.coloc.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.ui.fridge.AddProductDialog
import fr.coloc.app.ui.fridge.FridgeScreen
import fr.coloc.app.ui.fridge.FridgeViewModel
import fr.coloc.app.ui.home.HomeScreen
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ColocApp() {
    val fridgeViewModel: FridgeViewModel = viewModel(factory = FridgeViewModel.Factory)
    var fridge by rememberSaveable { mutableStateOf(false) }
    var addProduct by rememberSaveable { mutableStateOf(false) }
    val screens = rememberSaveableStateHolder()
    val homeScroll = rememberScrollState()
    val fridgeScroll = rememberScrollState()
    BackHandler(fridge) { fridge = false }
    ColocTheme {
        val topInset = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }
        val bottomInset = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }
        Box(Modifier.fillMaxSize().background(colors.background)) {
            Column(
                Modifier.fillMaxSize().verticalScroll(if (fridge) fridgeScroll else homeScroll)
                    .padding(start = 24.dp, end = 24.dp, top = maxOf(56.dp, topInset + 16.dp), bottom = bottomInset + 110.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                screens.SaveableStateProvider(fridge) {
                    if (fridge) {
                        FridgeScreen(fridgeViewModel)
                    } else {
                        HomeScreen(onFridge = { fridge = true })
                    }
                }
            }
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(220.dp)
                    .background(Brush.verticalGradient(listOf(colors.background.copy(alpha = 0f), colors.background))),
            )
            BottomBar(fridge, { fridge = it }, { addProduct = true }, Modifier
                .align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = bottomInset + 8.dp))
        }
        if (addProduct) {
            AddProductDialog(
                onDismiss = { addProduct = false },
                onAdd = { name ->
                    fridgeViewModel.onAdd(name)
                    fridge = true
                    addProduct = false
                },
            )
        }
    }
}

package fr.coloc.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.saveable.listSaver
import fr.coloc.app.R
import fr.coloc.app.data.local.demoProducts
import fr.coloc.app.data.model.Category
import fr.coloc.app.data.model.Product
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.fridge.AddProductDialog
import fr.coloc.app.ui.fridge.FridgeScreen
import fr.coloc.app.ui.home.HomeScreen
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

private val FridgeProductsSaver = listSaver<List<Product>, Any>(
    save = { products ->
        products.flatMap { listOf(it.id, it.name, it.quantity) }
    },
    restore = { saved ->
        saved.chunked(3).map { (id, name, quantity) ->
            val product = demoProducts.firstOrNull { it.id == id }
                ?: Product(id as Int, name as String, Category.Pantry)
            product.copy(quantity = quantity as Int)
        }
    },
)

@Composable
internal fun ColocApp() {
    var fridge by rememberSaveable { mutableStateOf(false) }
    var addProduct by rememberSaveable { mutableStateOf(false) }
    var products by rememberSaveable(stateSaver = FridgeProductsSaver) { mutableStateOf(demoProducts) }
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
                        FridgeScreen(products) { product, quantity ->
                            products = products.map { if (it.id == product.id) it.copy(quantity = quantity) else it }
                        }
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
                    val nextId = (products.maxOfOrNull { it.id } ?: 0) + 1
                    products = listOf(Product(nextId, name, Category.Pantry)) + products
                    fridge = true
                    addProduct = false
                },
            )
        }
    }
}

@Composable
private fun BottomBar(fridge: Boolean, onScreen: (Boolean) -> Unit, onAdd: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(37.dp)
    Row(
        modifier.fillMaxWidth().height(74.dp).shadow(14.dp, shape).background(colors.raised, shape)
            .border(1.dp, colors.border, shape).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        NavItem("Accueil", R.drawable.fig_home, !fridge, Modifier.weight(1f, fill = false).width(62.dp)) { onScreen(false) }
        NavItem("Frigo", R.drawable.fig_fridge, fridge, Modifier.weight(1f, fill = false).width(62.dp)) { onScreen(true) }
        Box(
            Modifier.size(58.dp).clip(RoundedCornerShape(20.dp)).background(colors.accent)
                .clickable(role = Role.Button, onClick = onAdd),
            contentAlignment = Alignment.Center,
        ) { Glyph(R.drawable.fig_add, 26.dp, Color.White, "Ajouter un produit") }
        NavItem("Courses", R.drawable.fig_basket, false, Modifier.weight(1f, fill = false).width(62.dp))
        NavItem("Tâches", R.drawable.fig_tasks, false, Modifier.weight(1f, fill = false).width(62.dp))
    }
}

@Composable
private fun NavItem(label: String, icon: Int, active: Boolean, modifier: Modifier, onClick: (() -> Unit)? = null) {
    Column(
        modifier.height(52.dp).clip(RoundedCornerShape(16.dp))
            .semantics { selected = active }
            .clickable(enabled = onClick != null, role = Role.Tab) { onClick?.invoke() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Box(
            Modifier.widthIn(max = 52.dp).fillMaxWidth().height(28.dp)
                .background(if (active) colors.selected else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Glyph(icon, 20.dp, if (active) colors.accentText else colors.muted) }
        Label(label, 10, if (active) 700 else 600, if (active) colors.text else colors.muted)
    }
}

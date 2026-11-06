package fr.coloc.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(0, 0),
            navigationBarStyle = SystemBarStyle.auto(0, 0),
        )
        setContent { ColocApp() }
    }
}

internal class ColocColors(
    val background: Color,
    val card: Color,
    val raised: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val accentText: Color,
    val second: Color,
    val third: Color,
    val warning: Color,
    val warningBg: Color,
    val greenBg: Color,
    val selected: Color,
)

private val Light = ColocColors(
    Color(0xFFF4F6F2), Color.White, Color(0xFFE9EEE8), Color(0xFFD7DFD6),
    Color(0xFF12201A), Color(0xFF5C6E65), Color(0xFF1F5C42), Color(0xFF1F5C42),
    Color(0xFF6E9A7F), Color(0xFF3F7F6B), Color(0xFFC4643F), Color(0xFFF5E6E0),
    Color(0xFFE0EBE7), Color(0xFFB5C8BD),
)

private val Dark = ColocColors(
    Color(0xFF0C1712), Color(0xFF13221B), Color(0xFF1B2E25), Color(0xFF263D32),
    Color(0xFFEAF1ED), Color(0xFF93A99E), Color(0xFF2E7D57), Color(0xFF78C6A5),
    Color(0xFF6F9580), Color(0xFF4F9479), Color(0xFFD9784F), Color(0xFF333024),
    Color(0xFF20382E), Color(0xFF1E3C2E),
)

private val LocalColocColors = staticCompositionLocalOf { Light }
internal val colors: ColocColors
    @Composable get() = LocalColocColors.current

private val Manrope = FontFamily(
    listOf(500, 600, 700, 800).map {
        Font(R.font.manrope, weight = FontWeight(it), variationSettings = FontVariation.Settings(FontVariation.weight(it)))
    },
)

@Composable
private fun ColocApp() {
    val dark = isSystemInDarkTheme()
    val palette = if (dark) Dark else Light
    val scheme = if (dark) darkColorScheme() else lightColorScheme()
    var fridge by rememberSaveable { mutableStateOf(false) }
    var addProduct by rememberSaveable { mutableStateOf(false) }
    var products by rememberSaveable(stateSaver = FridgeProductsSaver) { mutableStateOf(demoProducts) }
    val screens = rememberSaveableStateHolder()
    val homeScroll = rememberScrollState()
    val fridgeScroll = rememberScrollState()
    BackHandler(fridge) { fridge = false }
    MaterialTheme(
        colorScheme = scheme.copy(
            primary = palette.accentText,
            surface = palette.card,
            onSurface = palette.text,
            background = palette.background,
        ),
    ) {
        CompositionLocalProvider(LocalColocColors provides palette) {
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

@Composable
internal fun Label(
    text: String,
    size: Int,
    weight: Int = 600,
    color: Color = colors.text,
    modifier: Modifier = Modifier,
    line: Int = (size * 1.37).toInt(),
    tracking: Double = 0.0,
) {
    Text(
        text,
        modifier = modifier,
        style = TextStyle(
            color = color, fontFamily = Manrope, fontWeight = FontWeight(weight),
            fontSize = size.sp, lineHeight = line.sp, letterSpacing = tracking.sp,
        ),
    )
}

@Composable
internal fun Caption(text: String) = Label(text, 11, 700, colors.muted, line = 15, tracking = 0.45)

@Composable
internal fun Glyph(asset: Int, size: Dp, tint: Color? = null, description: String? = null) {
    Image(
        painterResource(asset), description, Modifier.size(size),
        colorFilter = tint?.let(ColorFilter::tint),
    )
}

@Composable
internal fun Panel(
    modifier: Modifier = Modifier,
    radius: Dp = 28.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Column(modifier.background(colors.card, shape).border(1.dp, colors.border, shape), content = content)
}

@Composable
internal fun Heading(title: String, eyebrow: String, actions: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Caption(eyebrow)
            Label(title, 30, 800, line = 41, tracking = -0.6)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), content = actions)
    }
}

@Composable
internal fun Section(title: String, action: String, onClick: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Label(title, 21, 800, modifier = Modifier.weight(1f), line = 29, tracking = -0.42)
        Label(
            action, 13, 700, colors.accentText,
            Modifier.clickable(enabled = onClick != null, role = Role.Button) { onClick?.invoke() }
                .padding(vertical = 5.dp),
        )
    }
}

@Composable
internal fun RoundIcon(asset: Int, name: String, onClick: (() -> Unit)? = null, badge: Boolean = false) {
    Box(
        Modifier.size(46.dp).clip(CircleShape).background(colors.raised)
            .border(1.dp, colors.border, CircleShape)
            .clickable(enabled = onClick != null, role = Role.Button) { onClick?.invoke() },
        contentAlignment = Alignment.Center,
    ) {
        Glyph(asset, 20.dp, colors.text, name)
        if (badge) {
            Box(
                Modifier.align(Alignment.TopEnd).offset(x = (-1).dp, y = (-1).dp)
                    .size(18.dp).background(colors.warning, CircleShape).border(1.dp, colors.card, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Label("3", 10, 700, Color.White) }
        }
    }
}

@Composable
internal fun Initials(text: String, color: Color, size: Dp, font: Int) {
    Box(Modifier.size(size).background(color, CircleShape), contentAlignment = Alignment.Center) {
        Label(text, font, 700, Color.White)
    }
}

@Composable
internal fun Stat(label: String, value: String, suffix: String = "", color: Color = colors.text) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Caption(label)
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Label(value, 22, 800, color, Modifier.alignByBaseline(), line = 30, tracking = -0.44)
            if (suffix.isNotEmpty()) Label(suffix, 12, 600, colors.muted, Modifier.alignByBaseline())
        }
    }
}

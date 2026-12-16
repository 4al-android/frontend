package fr.coloc.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.onesignal.OneSignal
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import fr.coloc.app.ui.BottomBar
import fr.coloc.app.ui.components.LocalOfflineReadOnly
import fr.coloc.app.ui.components.OfflineReadOnlyBanner
import fr.coloc.app.ui.auth.login.LoginScreen
import fr.coloc.app.ui.auth.register.RegisterScreen
import fr.coloc.app.ui.chat.ChatScreen
import fr.coloc.app.ui.colocprofile.ColocProfileScreen
import fr.coloc.app.ui.courses.CoursesScreen
import fr.coloc.app.ui.courses.CoursesViewModel
import fr.coloc.app.ui.expenses.ExpensesScreen
import fr.coloc.app.ui.fridge.AddProductDialog
import fr.coloc.app.ui.fridge.FridgeScreen
import fr.coloc.app.ui.fridge.FridgeViewModel
import fr.coloc.app.ui.home.HomeScreen
import fr.coloc.app.ui.map.MapScreen
import fr.coloc.app.ui.notifications.NotificationsScreen
import fr.coloc.app.ui.profile.ProfileScreen
import fr.coloc.app.ui.tasks.TasksScreen
import fr.coloc.app.ui.tasks.TasksViewModel
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ColocApp(
    loggedIn: Boolean,
    requestedPage: String? = null,
    offline: Boolean = false,
    offlineAccessAvailable: Boolean = false,
    onEnterOffline: () -> Unit = {},
    onWidgets: () -> Unit = {},
    onPageOpened: () -> Unit = {},
) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val fridgeViewModel: FridgeViewModel? =
        if (currentRoute == null || currentRoute == Destination.LOGIN || currentRoute == Destination.REGISTER) null
        else viewModel(factory = FridgeViewModel.Factory)
    var addProduct by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(offline) { if (offline) addProduct = false }
    // Après connexion ou inscription : demande système des notifications (Android 13+).
    // Une fois acceptée, OneSignal crée l'abonnement et ColocApplication l'enregistre côté serveur.
    val askNotifications: () -> Unit = {
        scope.launch {
            if (OneSignal.Notifications.canRequestPermission) OneSignal.Notifications.requestPermission(false)
        }
    }
    val selectTab: (HomeTab) -> Unit = { tab ->
        if (tab == HomeTab.HOME) navController.popBackStack(Destination.HOME, inclusive = false)
        else navController.navigate(tab.route) {
            popUpTo(Destination.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openDestination: (String) -> Unit = { route ->
        val tab = HomeTab.entries.find { it.route == route }
        if (tab != null) {
            selectTab(tab)
        } else {
            navController.navigate(route) { launchSingleTop = true }
        }
    }

    LaunchedEffect(requestedPage, currentRoute) {
        if (requestedPage == null || currentRoute == null || currentRoute in listOf(Destination.LOGIN, Destination.REGISTER)) return@LaunchedEffect
        val target = if (requestedPage == Destination.NEXT_TASK) Destination.TASKS else requestedPage
        if (target in setOf(
                Destination.HOME,
                Destination.TASKS,
                Destination.COLOC_PROFILE,
                Destination.COURSE,
                Destination.FRIGO,
                Destination.CHAT,
                Destination.EXPENSES,
                Destination.NOTIFICATIONS,
                Destination.MAP,
                Destination.PROFILE,
            )
        ) {
            navController.navigate(target) { launchSingleTop = true }
        }
        onPageOpened()
    }

    ColocTheme {
        CompositionLocalProvider(LocalOfflineReadOnly provides offline) {
        val topInset = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }
        val bottomInset = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }
        val page: @Composable (@Composable ColumnScope.() -> Unit) -> Unit = { content ->
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, top = maxOf(56.dp, topInset + 16.dp), bottom = bottomInset + 110.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
                content = content,
            )
        }
        val authPage = Modifier.fillMaxSize().padding(
            start = 24.dp, end = 24.dp, top = maxOf(56.dp, topInset + 16.dp), bottom = bottomInset + 24.dp,
        )
        Box(Modifier.fillMaxSize().background(colors.background)) {
            NavHost(navController, startDestination = if (loggedIn) Destination.HOME else Destination.LOGIN) {
                composable(Destination.LOGIN) {
                    LoginScreen(
                        onLoggedIn = {
                            askNotifications()
                            navController.navigate(Destination.HOME) {
                                popUpTo(Destination.LOGIN) { inclusive = true }
                            }
                        },
                        onRegister = { navController.navigate(Destination.REGISTER) },
                        modifier = authPage,
                        offlineAccessAvailable = offlineAccessAvailable,
                        onOfflineAccess = {
                            onEnterOffline()
                            navController.navigate(Destination.HOME) {
                                popUpTo(Destination.LOGIN) { inclusive = true }
                            }
                        },
                    )
                }
                composable(Destination.REGISTER) {
                    RegisterScreen(
                        onExit = { navController.popBackStack() },
                        onFinished = {
                            askNotifications()
                            navController.navigate(Destination.HOME) {
                                popUpTo(Destination.LOGIN) { inclusive = true }
                            }
                        },
                        modifier = authPage,
                    )
                }
                composable(Destination.HOME) {
                    page {
                        HomeScreen(
                            onColocProfile = { navController.navigate(Destination.COLOC_PROFILE) },
                            onExpenses = { navController.navigate(Destination.EXPENSES) },
                            onProfile = { navController.navigate(Destination.PROFILE) },
                            onNotifications = { navController.navigate(Destination.NOTIFICATIONS) },
                            onChat = { navController.navigate(Destination.CHAT) },
                            onMap = { navController.navigate(Destination.MAP) },
                        )
                    }
                }
                composable(Destination.COLOC_PROFILE) {
                    ColocProfileScreen(onBack = { navController.popBackStack() }, modifier = authPage)
                }
                composable(Destination.TASKS) {
                    val tasksViewModel: TasksViewModel = viewModel(factory = TasksViewModel.Factory)
                    page {
                        TasksScreen(tasksViewModel) {
                            navController.navigate(Destination.LOGIN) {
                                popUpTo(Destination.HOME) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                }
                composable(Destination.PROFILE) {
                    ProfileScreen(
                        onWidgets = onWidgets,
                        onBack = { navController.popBackStack() },
                        onLoggedOut = {
                            navController.navigate(Destination.LOGIN) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        },
                        modifier = authPage,
                    )
                }
                composable(Destination.EXPENSES) {
                    ExpensesScreen(onBack = { navController.popBackStack() }, modifier = authPage)
                }
                composable(Destination.CHAT) {
                    ChatScreen(onBack = { navController.popBackStack() })
                }
                composable(Destination.MAP) {
                    MapScreen(onBack = { navController.popBackStack() })
                }
                composable(Destination.FRIGO) { page { fridgeViewModel?.let { FridgeScreen(it) } } }
                composable(Destination.NOTIFICATIONS) {
                    page {
                        NotificationsScreen(
                            onBack = { navController.popBackStack() },
                            onOpenDestination = openDestination,
                        )
                    }
                }
                composable(Destination.COURSE) {
                    val coursesViewModel: CoursesViewModel = viewModel(factory = CoursesViewModel.Factory)
                    page {
                        CoursesScreen(
                            coursesViewModel,
                            onExpenses = { navController.navigate(Destination.EXPENSES) },
                            onLogin = {
                                navController.navigate(Destination.LOGIN) {
                                    popUpTo(Destination.HOME) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                }
            }
            if (HomeTab.entries.any { it.route == currentRoute }) {
                Box(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(220.dp)
                        .background(Brush.verticalGradient(listOf(colors.background.copy(alpha = 0f), colors.background))),
                )
                BottomBar(currentRoute, selectTab, { addProduct = true }, Modifier
                    .align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = bottomInset + 8.dp))
            }
            if (offline && currentRoute != Destination.LOGIN && currentRoute != Destination.REGISTER) {
                OfflineReadOnlyBanner(Modifier.align(Alignment.TopCenter).padding(top = topInset + 6.dp))
            }
        }
        if (addProduct && !offline) {
            AddProductDialog(
                onDismiss = { addProduct = false },
                onAdd = { name, mine ->
                    fridgeViewModel?.onAdd(name, mine)
                    selectTab(HomeTab.FRIGO)
                    addProduct = false
                },
            )
        }
        }
    }
}

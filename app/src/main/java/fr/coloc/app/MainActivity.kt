package fr.coloc.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.coloc.app.navigation.ColocApp
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.widgets.WidgetPicker
import fr.coloc.app.widget.WidgetRefreshService

class MainActivity : AppCompatActivity() {
    private var requestedPage by mutableStateOf<String?>(null)
    private var showPicker by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(0, 0),
            navigationBarStyle = SystemBarStyle.auto(0, 0),
        )
        val colocApplication = application as ColocApplication
        val hasSavedSession = colocApplication.isLoggedInUseCase()
        val startsOffline = !hasSavedSession &&
            !colocApplication.networkAvailability.hasNetwork.value && colocApplication.hasOfflineSession
        if (startsOffline) colocApplication.enterOfflineSession()
        val loggedIn = hasSavedSession || startsOffline
        handleIntent(intent)
        setContent {
            val isOnline by colocApplication.networkAvailability.isOnline.collectAsStateWithLifecycle()
            val offlineOnly by colocApplication.offlineOnlySession.collectAsStateWithLifecycle()
            val pendingNotificationPage by colocApplication.pendingNotificationPage.collectAsStateWithLifecycle()
            val offline = !isOnline || offlineOnly
            LaunchedEffect(offline) {
                if (offline) WidgetRefreshService.refreshInstalled(colocApplication)
            }
            ColocApp(
                loggedIn = loggedIn,
                requestedPage = requestedPage ?: pendingNotificationPage,
                offline = offline,
                offlineAccessAvailable = colocApplication.hasOfflineSession,
                onEnterOffline = colocApplication::enterOfflineSession,
                onWidgets = { showPicker = true },
                onPageOpened = {
                    if (requestedPage != null) requestedPage = null
                    else colocApplication.consumePendingNotificationPage()
                },
            )
            if (showPicker) ColocTheme {
                WidgetPicker(onDismiss = { showPicker = false })
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) (application as ColocApplication).refreshWidgets()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        requestedPage = intent.getStringExtra("open_page") ?: requestedPage
        intent.removeExtra("open_page")
        if (BuildConfig.DEBUG && intent.hasExtra("widget_sample_data")) {
            WidgetRefreshService.setSampleData(this, intent.getBooleanExtra("widget_sample_data", false))
            intent.removeExtra("widget_sample_data")
        }
        if (intent.getBooleanExtra("pin_home_widget", false)) {
            showPicker = true
            intent.removeExtra("pin_home_widget")
        }
    }
}

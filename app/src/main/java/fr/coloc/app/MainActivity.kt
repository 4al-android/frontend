package fr.coloc.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import fr.coloc.app.navigation.ColocApp
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.widgets.WidgetPicker
import fr.coloc.app.widget.WidgetRefreshService

class MainActivity : ComponentActivity() {
    private var requestedPage by mutableStateOf<String?>(null)
    private var showPicker by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(0, 0),
            navigationBarStyle = SystemBarStyle.auto(0, 0),
        )
        val loggedIn = (application as ColocApplication).authRepository.isLoggedIn
        handleIntent(intent)
        setContent {
            ColocApp(loggedIn, requestedPage, onWidgets = { showPicker = true }) { requestedPage = null }
            if (showPicker) ColocTheme {
                WidgetPicker(onDismiss = { showPicker = false })
            }
        }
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

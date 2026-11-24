package fr.coloc.app

import android.app.ActivityManager
import android.content.Intent
import android.os.Bundle
import android.appwidget.AppWidgetManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import fr.coloc.app.navigation.ColocApp
import android.app.AlertDialog
import fr.coloc.app.widget.WidgetRefreshService

class MainActivity : ComponentActivity() {
    private val requestedPage = androidx.compose.runtime.mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(0, 0),
            navigationBarStyle = SystemBarStyle.auto(0, 0),
        )
        val loggedIn = (application as ColocApplication).authRepository.isLoggedIn
        readPage(intent)
        setContent { ColocApp(loggedIn, requestedPage.value) { requestedPage.value = null } }
        getSystemService(ActivityManager::class.java).appTasks.filter {
            it.taskInfo?.let { info -> info.id != taskId && info.baseIntent.component == componentName } == true
        }.forEach { it.finishAndRemoveTask() }
        handleWidgetPin(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readPage(intent)
        handleWidgetPin(intent)
    }

    private fun handleWidgetPin(intent: Intent) {
        if (BuildConfig.DEBUG && intent.hasExtra("widget_sample_data")) {
            WidgetRefreshService.setSampleData(this, intent.getBooleanExtra("widget_sample_data", false))
            intent.removeExtra("widget_sample_data")
        }
        if (intent.getBooleanExtra(EXTRA_PIN_WIDGET, false)) {
            intent.removeExtra(EXTRA_PIN_WIDGET)
            if (AppWidgetManager.getInstance(this).isRequestPinAppWidgetSupported) {
                val manager = AppWidgetManager.getInstance(this)
                val widgets = manager.installedProviders.filter {
                    it.provider.packageName == packageName
                }.sortedBy { it.loadLabel(packageManager) }
                AlertDialog.Builder(this)
                    .setTitle("Choisir un widget")
                    .setItems(widgets.map { it.loadLabel(packageManager) }.toTypedArray()) { _, index ->
                        manager.requestPinAppWidget(widgets[index].provider, null, null)
                    }
                    .show()
            }
        }
    }

    companion object {
        const val EXTRA_PIN_WIDGET = "pin_home_widget"
    }
    private fun readPage(intent: android.content.Intent) {
        intent.getStringExtra("open_page")?.let { requestedPage.value = it }
        intent.removeExtra("open_page")
    }
}

package fr.coloc.app.ui.widgets

import android.appwidget.AppWidgetManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import fr.coloc.app.BuildConfig
import fr.coloc.app.widget.WidgetRefreshService

@Composable
internal fun WidgetPicker(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val manager = remember(context) { AppWidgetManager.getInstance(context) }
    val providers = remember(context) {
        manager.installedProviders.filter { it.provider.packageName == context.packageName }
            .sortedBy { it.loadLabel(context.packageManager) }
    }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Widgets") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            if (BuildConfig.DEBUG) {
                val demo by WidgetRefreshService.observeSamples(context).collectAsState()
                TextButton(onClick = { WidgetRefreshService.setSampleData(context, !demo) }) {
                    Text(if (demo) "Utiliser les données de la coloc" else "Utiliser les données de test")
                }
            }
            if (manager.isRequestPinAppWidgetSupported) {
                providers.forEach { info ->
                    TextButton(modifier = Modifier.fillMaxWidth(), onClick = {
                        if (manager.requestPinAppWidget(info.provider, null, null)) onDismiss()
                    }) { Text(info.loadLabel(context.packageManager)) }
                }
            } else Text("Ajoute les widgets depuis l’écran d’accueil de ton téléphone.")
        }
    }, confirmButton = { TextButton(onClick = onDismiss) { Text("Fermer") } })
}

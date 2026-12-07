package fr.coloc.app.ui.widgets

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import fr.coloc.app.BuildConfig
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors
import fr.coloc.app.widget.WidgetRefreshService
import fr.coloc.app.widget.widgetKindForReceiver

internal data class WidgetPickerItem(
    val kind: WidgetKind,
    val label: String,
    val provider: ComponentName? = null,
)

@Composable
internal fun WidgetPicker(onDismiss: () -> Unit, readOnly: Boolean = false) {
    val context = LocalContext.current
    val manager = remember(context) { AppWidgetManager.getInstance(context) }
    val items = remember(context) {
        manager.installedProviders
            .filter { it.provider.packageName == context.packageName }
            .mapNotNull { info ->
                widgetKindForReceiver(info.provider.className)?.let { kind ->
                    WidgetPickerItem(kind, info.loadLabel(context.packageManager), info.provider)
                }
            }
            .sortedBy { it.label }
    }
    val demo by if (BuildConfig.DEBUG) {
        WidgetRefreshService.observeSamples(context).collectAsState()
    } else {
        remember { androidx.compose.runtime.mutableStateOf(false) }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        WidgetPickerContent(
            items = items,
            canPin = !readOnly && manager.isRequestPinAppWidgetSupported,
            readOnly = readOnly,
            showSampleToggle = BuildConfig.DEBUG && !readOnly,
            useSamples = demo,
            onToggleSamples = { WidgetRefreshService.setSampleData(context, !demo) },
            onPin = { item ->
                val provider = item.provider ?: return@WidgetPickerContent
                if (manager.requestPinAppWidget(provider, null, null)) onDismiss()
            },
            onDismiss = onDismiss,
        )
    }
}

@Composable
internal fun WidgetPickerContent(
    items: List<WidgetPickerItem>,
    canPin: Boolean,
    readOnly: Boolean = false,
    showSampleToggle: Boolean,
    useSamples: Boolean,
    onToggleSamples: () -> Unit,
    onPin: (WidgetPickerItem) -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(0.92f).heightIn(max = 680.dp),
        shape = RoundedCornerShape(28.dp),
        color = colors.background,
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Label("Widgets", 21, 800)
                TextButton(onClick = onDismiss) { Text("Fermer") }
            }
            Column(
                modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (showSampleToggle) {
                    TextButton(onClick = onToggleSamples) {
                        Text(if (useSamples) "Utiliser les données de la coloc" else "Utiliser les données de test")
                    }
                }
                if (readOnly) {
                    Label("Les widgets restent consultables hors connexion.", 13, 500, colors.muted)
                } else if (!canPin) {
                    Label(
                        "Ajoute les widgets depuis l’écran d’accueil de ton téléphone.",
                        13,
                        500,
                        colors.muted,
                    )
                }
                items.forEach { item ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Label(item.label, 15, 700)
                            if (canPin) {
                                TextButton(onClick = { onPin(item) }) { Text("Ajouter") }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (canPin) Modifier.clickable { onPin(item) } else Modifier),
                            contentAlignment = Alignment.Center,
                        ) {
                            WidgetPreview(item.kind, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun WidgetPickerPreview() = ColocTheme {
    WidgetPickerContent(
        items = listOf(
            WidgetPickerItem(WidgetKind.TASKS, "Tâches restantes"),
            WidgetPickerItem(WidgetKind.SHOPPING, "Liste de courses"),
        ),
        canPin = true,
        showSampleToggle = false,
        useSamples = false,
        onToggleSamples = {},
        onPin = {},
        onDismiss = {},
    )
}

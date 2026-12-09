package fr.coloc.app.ui.widgets

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import fr.coloc.app.BuildConfig
import fr.coloc.app.R
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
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
        modifier = Modifier.fillMaxWidth(0.92f).heightIn(max = 720.dp),
        shape = RoundedCornerShape(28.dp),
        color = colors.background,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Label(stringResource(R.string.widgets_title), 24, 800, tracking = -0.5)
                    Label(stringResource(R.string.widgets_subtitle), 14, 500, colors.muted)
                }
                Label(
                    stringResource(R.string.close), 14, 700, colors.accentText,
                    Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onDismiss)
                        .background(colors.raised).padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
            val hint = when {
                readOnly -> stringResource(R.string.widgets_offline)
                !canPin -> stringResource(R.string.widgets_no_pin)
                else -> null
            }
            if (hint != null) {
                Label(
                    hint, 13, 600, colors.accentText,
                    Modifier.fillMaxWidth().background(colors.greenBg, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
            if (showSampleToggle) {
                Label(
                    stringResource(if (useSamples) R.string.widgets_samples_on else R.string.widgets_samples_off),
                    12, 700, colors.muted,
                    Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onToggleSamples)
                        .border(1.dp, colors.border, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items.forEach { item -> WidgetPickerCard(item, canPin, onPin) }
            }
        }
    }
}

@Composable
private fun WidgetPickerCard(item: WidgetPickerItem, canPin: Boolean, onPin: (WidgetPickerItem) -> Unit) {
    val wide = item.kind.previewSize().width > 200.dp
    Panel(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .then(if (canPin) Modifier.clickable(role = Role.Button) { onPin(item) } else Modifier),
        radius = 24.dp,
    ) {
        Box(
            Modifier.fillMaxWidth().padding(8.dp).background(colors.raised, RoundedCornerShape(18.dp)).padding(14.dp),
            contentAlignment = Alignment.Center,
        ) { WidgetPreview(item.kind, Modifier.fillMaxWidth()) }
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 4.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Label(item.label, 16, 700)
                Label(stringResource(if (wide) R.string.widgets_large else R.string.widgets_small), 12, 600, colors.muted)
            }
            if (canPin) {
                Row(
                    Modifier.clip(CircleShape).background(colors.accent).clickable(role = Role.Button) { onPin(item) }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Glyph(R.drawable.fig_add, 14.dp, Color.White)
                    Label(stringResource(R.string.add), 14, 700, Color.White)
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

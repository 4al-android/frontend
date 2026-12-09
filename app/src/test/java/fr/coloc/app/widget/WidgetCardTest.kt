package fr.coloc.app.widget

import android.content.Context
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.testing.unit.runGlanceAppWidgetUnitTest
import androidx.glance.testing.unit.hasText
import androidx.test.core.app.ApplicationProvider
import fr.coloc.app.data.local.widgetSample
import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.model.WidgetKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "fr")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetCardTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val sizes = listOf(DpSize(150.dp, 120.dp), DpSize(320.dp, 180.dp))

    @Test
    fun `chaque widget s'affiche en petit et en grand avec les données d'exemple`() {
        WidgetKind.entries.forEach { kind ->
            sizes.forEach { size ->
                runGlanceAppWidgetUnitTest {
                    setAppWidgetSize(size)
                    setContext(context)
                    provideComposable { WidgetCard(kind, widgetSample(kind), GlanceModifier) }
                    onAllNodes(hasText("")).assertAll(hasText(""))
                }
            }
        }
    }

    @Test
    fun `un widget vide affiche sa note`() {
        WidgetKind.entries.forEach { kind ->
            runGlanceAppWidgetUnitTest {
                setAppWidgetSize(sizes.last())
                setContext(context)
                provideComposable { WidgetCard(kind, WidgetContent(note = "Connecte-toi dans Coloc."), GlanceModifier) }
                onNode(hasText("Connecte-toi dans Coloc.")).assertExists()
            }
        }
    }

    @Test
    fun `les colocs présents sont séparés par « et »`() = runGlanceAppWidgetUnitTest {
        setAppWidgetSize(sizes.last())
        setContext(context)
        provideComposable { WidgetCard(WidgetKind.PRESENCE, widgetSample(WidgetKind.PRESENCE), GlanceModifier) }
        onNode(hasText("Rémy et Racim")).assertExists()
    }

    @Test
    fun `les récepteurs sont reliés à leur type de widget`() {
        assertEquals(WidgetKind.TASKS, widgetKindForReceiver(TasksWidget::class.java.name))
        assertEquals(WidgetKind.NEXT, widgetKindForReceiver(NextTaskWidget::class.java.name))
        assertEquals(WidgetKind.PRESENCE, widgetKindForReceiver(PresenceWidget::class.java.name))
        assertEquals(WidgetKind.SHOPPING, widgetKindForReceiver(ShoppingWidget::class.java.name))
        assertEquals(WidgetKind.CHAT, widgetKindForReceiver(MessagesWidget::class.java.name))
        assertEquals(WidgetKind.FRIDGE, widgetKindForReceiver(FridgeWidget::class.java.name))
        assertEquals(WidgetKind.EXPENSES, widgetKindForReceiver(ExpensesWidget::class.java.name))
        assertNull(widgetKindForReceiver("inconnu"))
    }

    @Test
    fun `les données d'exemple s'activent et coupent la planification`() {
        assertFalse(WidgetRefreshService.samplesEnabled(context))
        WidgetRefreshService.setSampleData(context, true)
        assertTrue(WidgetRefreshService.observeSamples(context).value)
        WidgetRefreshService.schedule(context, TasksWidget::class.java)
        WidgetRefreshService.setSampleData(context, false)
        WidgetRefreshService.schedule(context, TasksWidget::class.java)
        WidgetRefreshService.schedule(context, FridgeWidget::class.java, userInitiated = true)
        WidgetRefreshService.refreshInstalled(context)
        assertFalse(WidgetRefreshService.observeSamples(context).value)
    }
}

package fr.coloc.app.ui.widgets

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.widget.ExpensesWidget
import fr.coloc.app.widget.FridgeWidget
import fr.coloc.app.widget.MessagesWidget
import fr.coloc.app.widget.NextTaskWidget
import fr.coloc.app.widget.PresenceWidget
import fr.coloc.app.widget.ShoppingWidget
import fr.coloc.app.widget.TasksWidget
import fr.coloc.app.widget.widgetKindForReceiver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetPreviewTest {
    @Test fun receiverClassMapsToExpectedWidgetKind() {
        assertEquals(WidgetKind.TASKS, widgetKindForReceiver(TasksWidget::class.java.name))
        assertEquals(WidgetKind.NEXT, widgetKindForReceiver(NextTaskWidget::class.java.name))
        assertEquals(WidgetKind.PRESENCE, widgetKindForReceiver(PresenceWidget::class.java.name))
        assertEquals(WidgetKind.SHOPPING, widgetKindForReceiver(ShoppingWidget::class.java.name))
        assertEquals(WidgetKind.CHAT, widgetKindForReceiver(MessagesWidget::class.java.name))
        assertEquals(WidgetKind.FRIDGE, widgetKindForReceiver(FridgeWidget::class.java.name))
        assertEquals(WidgetKind.EXPENSES, widgetKindForReceiver(ExpensesWidget::class.java.name))
        assertNull(widgetKindForReceiver("fr.coloc.app.widget.UnknownWidget"))
    }

    @Test fun previewSizeMatchesWidgetGridFormat() {
        assertEquals(DpSize(170.dp, 170.dp), WidgetKind.TASKS.previewSize())
        assertEquals(DpSize(170.dp, 170.dp), WidgetKind.NEXT.previewSize())
        assertEquals(DpSize(170.dp, 170.dp), WidgetKind.PRESENCE.previewSize())
        assertEquals(DpSize(170.dp, 170.dp), WidgetKind.EXPENSES.previewSize())
        assertEquals(DpSize(364.dp, 170.dp), WidgetKind.SHOPPING.previewSize())
        assertEquals(DpSize(364.dp, 170.dp), WidgetKind.CHAT.previewSize())
        assertEquals(DpSize(364.dp, 170.dp), WidgetKind.FRIDGE.previewSize())
    }
}

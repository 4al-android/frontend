package fr.coloc.app.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.os.Build
import android.util.SizeF
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextView
import androidx.annotation.RequiresApi
import fr.coloc.app.R
import kotlin.math.min

internal fun fitWidget(context: Context, layout: Int, content: RemoteViews, manager: AppWidgetManager, id: Int): RemoteViews {
    if (Build.VERSION.SDK_INT < 31) return content
    val options = manager.getAppWidgetOptions(id)
    @Suppress("DEPRECATION")
    val sizes = options.getParcelableArrayList<SizeF>(AppWidgetManager.OPTION_APPWIDGET_SIZES)
        .orEmpty().filter { it.width > 0 && it.height > 0 }.distinct().take(16)
    if (sizes.isEmpty()) return content
    val parent = FrameLayout(context)
    val template = LayoutInflater.from(context).inflate(layout, parent, false) as FrameLayout
    return RemoteViews(sizes.associateWith { scaledWidget(context, template, content, it) })
}

@RequiresApi(31)
private fun scaledWidget(context: Context, template: FrameLayout, content: RemoteViews, size: SizeF): RemoteViews {
    val density = context.resources.displayMetrics.density
    val scale = min(size.width * density / template.layoutParams.width, size.height * density / template.layoutParams.height)
    val views = RemoteViews(content)
    val unit = TypedValue.COMPLEX_UNIT_DIP
    fun dp(px: Int) = px * scale / density
    val width = dp(template.layoutParams.width)
    val height = dp(template.layoutParams.height)
    views.setViewLayoutWidth(R.id.widget_content, width, unit)
    views.setViewLayoutHeight(R.id.widget_content, height, unit)
    views.setViewLayoutMargin(R.id.widget_content, RemoteViews.MARGIN_LEFT, (size.width - width) / 2, unit)
    views.setViewLayoutMargin(R.id.widget_content, RemoteViews.MARGIN_TOP, (size.height - height) / 2, unit)
    for (index in 0 until template.childCount) {
        val child = template.getChildAt(index)
        val params = child.layoutParams as FrameLayout.LayoutParams
        if (child.id == View.NO_ID) continue
        views.setViewLayoutWidth(child.id, dp(params.width), unit)
        views.setViewLayoutHeight(child.id, dp(params.height), unit)
        views.setViewLayoutMargin(child.id, RemoteViews.MARGIN_START, dp(params.marginStart), unit)
        views.setViewLayoutMargin(child.id, RemoteViews.MARGIN_TOP, dp(params.topMargin), unit)
        if (child is TextView) views.setTextViewTextSize(child.id, TypedValue.COMPLEX_UNIT_PX, child.textSize * scale)
    }
    return RemoteViews(context.packageName, R.layout.widget_host).apply { addView(R.id.widget_canvas, views) }
}

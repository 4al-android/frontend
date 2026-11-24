package fr.coloc.app.widget

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import java.io.IOException

internal class WidgetRefreshService : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val running = mutableMapOf<Int, Job>()
    private val queue = Mutex()

    override fun onStartJob(params: JobParameters): Boolean {
        val widget = widgets.getOrNull(params.jobId - FIRST_ID) ?: return false
        if (samplesEnabled(this)) return false
        running[params.jobId] = scope.launch {
            val retry = try {
                queue.withLock {
                    if (samplesEnabled(this@WidgetRefreshService)) return@withLock false
                    val limits = getSharedPreferences("widget_refresh", MODE_PRIVATE)
                    val remaining = limits.getLong("retry_after", 0) - System.currentTimeMillis()
                    if (remaining > 60_000) return@withLock true
                    if (remaining > 0) delay(remaining)
                    if (samplesEnabled(this@WidgetRefreshService)) return@withLock false
                    try {
                        widget.refresh(this@WidgetRefreshService)
                    } catch (error: HttpException) {
                        if (error.code() == 429) {
                            val header = error.response()?.headers()?.get("Retry-After")
                            val now = System.currentTimeMillis()
                            val deadline = header?.toLongOrNull()?.coerceIn(1, 86400)?.let { now + it * 1000 }
                                ?: header?.let { runCatching {
                                    java.time.ZonedDateTime.parse(it, java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME)
                                        .toInstant().toEpochMilli()
                                }.getOrNull() }
                                ?: (now + 60_000)
                            limits.edit().putLong("retry_after", deadline).apply()
                        }
                        throw error
                    }
                    false
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                val status = (error as? HttpException)?.code()
                Log.w("ColocWidget", "${widget.javaClass.simpleName}: ${status ?: error.javaClass.simpleName}")
                error is IOException || status == 429 || status in 500..599
            }
            running.remove(params.jobId)
            jobFinished(params, retry)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        running.remove(params.jobId)?.cancel()
        return true
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val FIRST_ID = 42800
        private val widgets = listOf(TasksWidget(), NextTaskWidget(), PresenceWidget(), ShoppingWidget(),
            MessagesWidget(), FridgeWidget(), ExpensesWidget(), NearbyWidget())

        private val samples = listOf(
                WidgetContent("3 à faire", "Sortir les poubelles · ce soir\nArroser les plantes · demain"),
                WidgetContent("Ce soir", "Sortir les poubelles à 20 h"),
                WidgetContent("2 présents", "Rémy et Léa à la maison\nRacim et Erwan absents"),
                WidgetContent("5 à acheter", "○  Liquide vaisselle\n○  Riz basmati\n○  Bananes\n○  Café moulu\n○  Sacs poubelle\n✓  Lait"),
                WidgetContent("2 non lus", "Erwan · Il reste du café ?\nLéa · Je prends le pain en rentrant."),
                WidgetContent("12 produits", "Lait demi-écrémé · demain\nYaourts nature · 2 j\nPoulet · 3 j"),
                WidgetContent("186,40 €", "Novembre\nTon solde · +5,60 €"),
                WidgetContent("3 colocs", "1 chambre libre à proximité"),
            )

        internal fun samplesEnabled(context: Context) = fr.coloc.app.BuildConfig.DEBUG &&
            context.getSharedPreferences("widget_refresh", Context.MODE_PRIVATE).getBoolean("sample_data", false)

        internal fun setSampleData(context: Context, enabled: Boolean) {
            context.getSharedPreferences("widget_refresh", Context.MODE_PRIVATE).edit().putBoolean("sample_data", enabled).apply()
            val manager = android.appwidget.AppWidgetManager.getInstance(context)
            widgets.forEachIndexed { index, widget ->
                val ids = manager.getAppWidgetIds(ComponentName(context, widget.javaClass))
                if (ids.isNotEmpty()) {
                    if (enabled) widget.publish(context, manager, ids, samples[index])
                    else {
                        manager.updateAppWidget(ids, android.widget.RemoteViews(context.packageName, fr.coloc.app.R.layout.widget_loading))
                        schedule(context, widget.javaClass, userInitiated = true)
                    }
                }
            }
        }

        fun schedule(context: Context, provider: Class<out CollectionWidget>, userInitiated: Boolean = false) {
            val index = widgets.indexOfFirst { it.javaClass == provider }
            if (index < 0) return
            if (samplesEnabled(context)) {
                val manager = android.appwidget.AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(ComponentName(context, provider))
                widgets[index].publish(context, manager, ids, samples[index])
                return
            }
            val id = FIRST_ID + index
            val scheduler = context.getSystemService(JobScheduler::class.java)
            if (!userInitiated && scheduler.getPendingJob(id) != null) return
            val builder = JobInfo.Builder(id, ComponentName(context, WidgetRefreshService::class.java))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setBackoffCriteria(10_000, JobInfo.BACKOFF_POLICY_EXPONENTIAL)
            if (userInitiated && android.os.Build.VERSION.SDK_INT >= 31) {
                if (scheduler.schedule(builder.setExpedited(true).build()) == JobScheduler.RESULT_SUCCESS) return
                builder.setExpedited(false)
            }
            scheduler.schedule(builder.build())
        }
    }
}

package fr.coloc.app.widget

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.glance.appwidget.GlanceAppWidgetManager
import fr.coloc.app.BuildConfig
import fr.coloc.app.ColocApplication
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import retrofit2.HttpException

internal class WidgetRefreshService : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val running = mutableMapOf<Int, Job>()
    private val queue = Semaphore(2)

    override fun onStartJob(params: JobParameters): Boolean {
        val widget = widgets.getOrNull(params.jobId - FIRST_ID) ?: return false
        if (samplesEnabled(this)) return false
        running[params.jobId] = scope.launch {
            val retry = try {
                queue.withPermit {
                    if (samplesEnabled(this@WidgetRefreshService)) return@withPermit false
                    val limits = getSharedPreferences("widget_refresh", MODE_PRIVATE)
                    val remaining = limits.getLong("retry_after", 0) - System.currentTimeMillis()
                    if (remaining > 60_000) return@withPermit true
                    if (remaining > 0) delay(remaining)
                    if (samplesEnabled(this@WidgetRefreshService)) return@withPermit false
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
            MessagesWidget(), FridgeWidget(), ExpensesWidget())

        private val sampleChanges = kotlinx.coroutines.flow.MutableStateFlow(false)

        fun observeSamples(context: Context): kotlinx.coroutines.flow.StateFlow<Boolean> {
            sampleChanges.value = samplesEnabled(context)
            return sampleChanges
        }

        internal fun samplesEnabled(context: Context) = fr.coloc.app.BuildConfig.DEBUG &&
            context.getSharedPreferences("widget_refresh", Context.MODE_PRIVATE).getBoolean("sample_data", false)

        internal fun setSampleData(context: Context, enabled: Boolean) {
            context.getSharedPreferences("widget_refresh", Context.MODE_PRIVATE).edit().putBoolean("sample_data", enabled).apply()
            sampleChanges.value = samplesEnabled(context)
            refreshInstalled(context)
        }

        fun refreshInstalled(context: Context) {
            val manager = android.appwidget.AppWidgetManager.getInstance(context)
            widgets.forEach { widget ->
                val provider = ComponentName(context, widget.javaClass)
                val ids = manager.getAppWidgetIds(provider)
                if (ids.isNotEmpty()) {
                    context.sendBroadcast(android.content.Intent(android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                        .setComponent(provider).putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_IDS, ids))
                }
            }
        }

        suspend fun refreshNow(context: Context) {
            if (samplesEnabled(context)) return
            val retryAfter = context.getSharedPreferences("widget_refresh", Context.MODE_PRIVATE).getLong("retry_after", 0)
            if (retryAfter > System.currentTimeMillis()) return refreshInstalled(context)
            coroutineScope {
                widgets.forEach { widget ->
                    launch {
                        try {
                            widget.refresh(context)
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Exception) {
                            Log.w("ColocWidget", "${widget.javaClass.simpleName}: ${error.javaClass.simpleName}")
                            schedule(context, widget.javaClass)
                        }
                    }
                }
            }
        }

        fun schedule(context: Context, provider: Class<out CollectionWidget>, userInitiated: Boolean = false) {
            val index = widgets.indexOfFirst { it.javaClass == provider }
            if (index < 0) return
            if (samplesEnabled(context)) return
            val id = FIRST_ID + index
            val scheduler = context.getSystemService(JobScheduler::class.java)
            val app = context.applicationContext as? ColocApplication
            val offline = app != null && (!app.networkAvailability.isOnline.value || app.offlineOnlySession.value)
            if (scheduler.getPendingJob(id) != null) {
                if (!offline || userInitiated) return
                scheduler.cancel(id)
            }
            val builder = JobInfo.Builder(id, ComponentName(context, WidgetRefreshService::class.java))
                .setRequiredNetworkType(if (offline) JobInfo.NETWORK_TYPE_NONE else JobInfo.NETWORK_TYPE_ANY)
                .setBackoffCriteria(10_000, JobInfo.BACKOFF_POLICY_EXPONENTIAL)
            if (userInitiated && android.os.Build.VERSION.SDK_INT >= 31) {
                if (scheduler.schedule(builder.setExpedited(true).build()) == JobScheduler.RESULT_SUCCESS) return
                builder.setExpedited(false)
            }
            scheduler.schedule(builder.build())
        }

        /** Enregistre les aperçus des widgets dans le sélecteur système (Android 15+). */
        suspend fun registerPreviews(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
            val prefs = context.getSharedPreferences("widget_refresh", Context.MODE_PRIVATE)
            if (prefs.getInt("previews_version", -1) == BuildConfig.VERSION_CODE) return
            val manager = GlanceAppWidgetManager(context)
            val allSucceeded = widgets.all { widget ->
                runCatching {
                    manager.setWidgetPreviews(widget::class) == GlanceAppWidgetManager.SET_WIDGET_PREVIEWS_RESULT_SUCCESS
                }.getOrDefault(false)
            }
            if (allSucceeded) {
                prefs.edit().putInt("previews_version", BuildConfig.VERSION_CODE).apply()
            }
        }
    }
}

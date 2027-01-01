// The home screen widget, and the job that keeps it fresh.
package io.github.agicict.outfit

import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.widget.RemoteViews
import kotlin.concurrent.thread

private const val PERIODIC = 1
private const val ONCE = 2
private const val EVERY = 30 * 60_000L

object Refresh {
    /** Fetches the forecast. Blocks, so call it off the main thread. */
    fun load(context: Context): Boolean {
        val store = Store(context)
        if (store.follow) Place.update(context, foreground = false)
        val key = store.key
        return try {
            val now = System.currentTimeMillis()
            val forecast = Weather.get(Weather.forecastUrl(store.lat, store.lon))
            check(Weather.hours(forecast, now).second.isNotEmpty()) { "the forecast has no hours" }
            // Fine dust comes from a 2nd service. If it fails, the last values stay
            var air = if (store.here == key) store.air else null
            try {
                val fresh = Weather.get(Weather.airUrl(store.lat, store.lon))
                Weather.air(fresh, now)
                air = fresh
            } catch (e: Exception) {
                Log.w("Outfit", "air quality: $e")
            }
            store.keep(key, forecast, air, now)
            true
        } catch (e: Exception) {
            Log.w("Outfit", "forecast: $e")
            false
        }
    }

    fun stale(context: Context): Boolean {
        val store = Store(context)
        return store.here != store.key || System.currentTimeMillis() - store.loaded > EVERY - 5 * 60_000
    }

    fun ids(context: Context): IntArray =
        AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, OutfitWidget::class.java))

    fun draw(context: Context, ids: IntArray = ids(context)) {
        if (ids.isEmpty()) return
        val manager = AppWidgetManager.getInstance(context)
        val look = Render.current(context)
        val sheet = Render.sheet(context, look)
        val portrait = context.resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        for (id in ids) {
            val options = manager.getAppWidgetOptions(id)
            fun size(key: String) = options.getInt(key, 0).takeIf { it > 0 }?.toFloat() ?: 170f
            val width = size(if (portrait) AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH else AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH)
            val height = size(if (portrait) AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT else AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
            val views = RemoteViews(context.packageName, R.layout.widget)
            views.setImageViewBitmap(R.id.picture, Render.picture(context, sheet, width, height))
            views.setContentDescription(R.id.picture, Render.spoken(context, look))
            views.setOnClickPendingIntent(android.R.id.background, open)
            manager.updateAppWidget(id, views)
        }
    }

    private fun job(context: Context, id: Int) =
        JobInfo.Builder(id, ComponentName(context, RefreshJob::class.java)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)

    fun schedule(context: Context) {
        context.getSystemService(JobScheduler::class.java).schedule(job(context, PERIODIC).setPeriodic(EVERY).setPersisted(true).build())
    }

    fun soon(context: Context) {
        context.getSystemService(JobScheduler::class.java).schedule(job(context, ONCE).build())
    }

    fun cancel(context: Context) {
        context.getSystemService(JobScheduler::class.java).cancelAll()
    }
}

class OutfitWidget : AppWidgetProvider() {
    private fun later(work: () -> Unit) {
        val pending = goAsync()
        thread {
            try {
                work()
            } catch (e: Exception) {
                Log.w("Outfit", "widget: $e")
            } finally {
                pending?.finish()
            }
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        Refresh.schedule(context)
        if (Refresh.stale(context)) Refresh.soon(context)
        later { Refresh.draw(context, ids) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        later { Refresh.draw(context, intArrayOf(id)) }
    }

    override fun onDisabled(context: Context) = Refresh.cancel(context)
}

class RefreshJob : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        thread {
            var ok = false
            try {
                ok = Refresh.load(this)
                // Drawn also after a failure: the hours move on
                Refresh.draw(this)
            } catch (e: Exception) {
                Log.w("Outfit", "job: $e")
            }
            jobFinished(params, !ok && params.jobId == ONCE)
        }
        return true
    }

    override fun onStopJob(params: JobParameters) = true
}

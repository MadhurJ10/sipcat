package app.sipcat.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import app.sipcat.R
import app.sipcat.data.Mood
import app.sipcat.data.MoodLogic
import app.sipcat.data.Prefs
import app.sipcat.reminders.DrankReceiver
import java.time.LocalTime

class SipCatWidget : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { updateWidget(context, appWidgetManager, it) }
    }

    companion object {
        private const val REQUEST_DRANK = 200

        fun refreshAll(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val component = ComponentName(appContext, SipCatWidget::class.java)
            manager.getAppWidgetIds(component).forEach { updateWidget(appContext, manager, it) }
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = Prefs(context)
            val settings = prefs.loadSettings()
            val count = prefs.getCount()
            val now = LocalTime.now()
            val mood = MoodLogic.moodFor(
                now = now,
                wake = LocalTime.of(settings.wakeMin / 60, settings.wakeMin % 60),
                sleep = LocalTime.of(settings.sleepMin / 60, settings.sleepMin % 60),
                count = count,
                goal = settings.goal,
                justDrankUntil = null
            )
            val catRes = when (mood) {
                Mood.HAPPY -> R.drawable.cat_happy
                Mood.SLEEPY -> R.drawable.cat_sleepy
                Mood.CHEER -> R.drawable.cat_cheer
                Mood.THIRSTY -> R.drawable.cat_thirsty
            }
            val catBitmap = requireNotNull(ContextCompat.getDrawable(context, catRes))
                .toBitmap(width = 144, height = 144)

            val views = RemoteViews(context.packageName, R.layout.widget_sipcat).apply {
                setImageViewBitmap(R.id.widget_cat, catBitmap)
                setTextViewText(R.id.widget_count, "$count / ${settings.goal} glasses")
                setContentDescription(R.id.widget_cat, "SipCat mascot")
                setOnClickPendingIntent(
                    R.id.widget_drink_button,
                    PendingIntent.getBroadcast(
                        context,
                        REQUEST_DRANK,
                        Intent(context, DrankReceiver::class.java),
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )
                )
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

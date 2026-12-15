package app.sipcat.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import app.sipcat.data.Prefs
import app.sipcat.data.Settings
import java.time.ZonedDateTime

object Scheduler {

    const val EXTRA_IS_SNOOZE = "is_snooze"
    private const val REQ_MAIN = 2001
    private const val REQ_SNOOZE = 2002

    fun scheduleNext(context: Context) {
        val prefs = Prefs(context)
        val settings = prefs.loadSettings()
        if (!settings.onboarded) return

        val now = ZonedDateTime.now()
        val next = computeNextTrigger(now, settings, prefs.getCount(now.toLocalDate()))
        setAlarm(context, next.toInstant().toEpochMilli(), mainPendingIntent(context))
    }

    fun scheduleSnooze(context: Context, snoozeMin: Int) {
        val delayMs = snoozeMin.coerceAtLeast(1) * 60_000L
        val triggerAtMs = System.currentTimeMillis() + delayMs
        setAlarm(context, triggerAtMs, snoozePendingIntent(context))
    }

    fun cancelAll(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        am.cancel(mainPendingIntent(context))
        am.cancel(snoozePendingIntent(context))
    }

    fun rescheduleAll(context: Context) {
        cancelAll(context)
        scheduleNext(context)
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return am.canScheduleExactAlarms()
    }

    fun nextReminderTime(context: Context): ZonedDateTime? {
        val prefs = Prefs(context)
        val settings = prefs.loadSettings()
        if (!settings.onboarded) return null
        val now = ZonedDateTime.now()
        return computeNextTrigger(now, settings, prefs.getCount(now.toLocalDate()))
    }

    private fun computeNextTrigger(now: ZonedDateTime, settings: Settings, todayCount: Int): ZonedDateTime {
        return if (settings.stopAtGoal && todayCount >= settings.goal) {
            ReminderTimes.nextDayFirstReminder(now, settings)
        } else {
            ReminderTimes.nextReminder(now, settings)
        }
    }

    private fun setAlarm(context: Context, triggerAtMs: Long, pendingIntent: PendingIntent) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        if (canScheduleExactAlarms(context)) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
        }
    }

    private fun mainPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_IS_SNOOZE, false)
        }
        return PendingIntent.getBroadcast(
            context,
            REQ_MAIN,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun snoozePendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_IS_SNOOZE, true)
        }
        return PendingIntent.getBroadcast(
            context,
            REQ_SNOOZE,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }
}

package app.sipcat.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.sipcat.data.Mood
import app.sipcat.data.MoodLogic
import app.sipcat.data.Prefs
import app.sipcat.messages.MessageRepo
import java.time.LocalTime
import java.time.ZonedDateTime

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val isSnooze = intent.getBooleanExtra(Scheduler.EXTRA_IS_SNOOZE, false)
        val prefs = Prefs(context)
        val settings = prefs.loadSettings()
        if (!settings.onboarded) return

        val now = ZonedDateTime.now()
        val count = prefs.getCount(now.toLocalDate())
        val goalMet = count >= settings.goal

        if (!(settings.stopAtGoal && goalMet)) {
            val wake = LocalTime.of(settings.wakeMin / 60, settings.wakeMin % 60)
            val sleep = LocalTime.of(settings.sleepMin / 60, settings.sleepMin % 60)
            val mood = MoodLogic.moodFor(
                now = now.toLocalTime(),
                wake = wake,
                sleep = sleep,
                count = count,
                goal = settings.goal,
                justDrankUntil = null
            )
            val body = MessageRepo(context, prefs).nextReminderBody(
                isFirstOfDay = ReminderTimes.isFirstOfDay(now, settings),
                isLastOfDay = ReminderTimes.isLastOfDay(now, settings),
                isBehind = mood == Mood.THIRSTY,
                name = settings.name
            )
            Notifier.showReminder(context, body, mood, settings)
        }

        if (!isSnooze) {
            Scheduler.scheduleNext(context)
        }
    }
}

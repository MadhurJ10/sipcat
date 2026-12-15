package app.sipcat.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import app.sipcat.data.Prefs
import app.sipcat.messages.MessageRepo

class SnoozeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = Prefs(context)
        val settings = prefs.loadSettings()
        Notifier.cancelReminder(context)
        Scheduler.scheduleSnooze(context, settings.snoozeMin)

        val msg = MessageRepo(context, prefs).pick("snooze", settings.name)
        if (msg.isNotEmpty()) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }
}

package app.sipcat.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import app.sipcat.data.Prefs
import app.sipcat.messages.MessageRepo
import app.sipcat.widget.SipCatWidget

class DrankReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = Prefs(context)
        val settings = prefs.loadSettings()
        val newCount = prefs.incrementToday(settings.goal)
        Notifier.cancelReminder(context)
        SipCatWidget.refreshAll(context)

        if (settings.stopAtGoal && newCount >= settings.goal) {
            Scheduler.scheduleNext(context)
        }

        val msg = MessageRepo(context, prefs).pick("drank", settings.name)
        if (msg.isNotEmpty()) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }
}

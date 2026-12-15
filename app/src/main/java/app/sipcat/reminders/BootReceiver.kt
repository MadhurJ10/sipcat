package app.sipcat.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.sipcat.data.Prefs

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action in SUPPORTED_ACTIONS) {
            if (Prefs(context).loadSettings().onboarded) {
                Scheduler.scheduleNext(context)
            }
        }
    }

    companion object {
        private val SUPPORTED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED
        )
    }
}

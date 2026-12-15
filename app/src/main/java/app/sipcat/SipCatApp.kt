package app.sipcat

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import app.sipcat.data.Prefs
import app.sipcat.reminders.Notifier

class SipCatApp : Application() {
    override fun onCreate() {
        super.onCreate()
        createReminderChannel()
        Prefs(this).pruneOldEntries()
    }

    private fun createReminderChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                Notifier.CHANNEL_ID,
                "Water reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Cute reminders to drink water"
                enableVibration(true)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }
}

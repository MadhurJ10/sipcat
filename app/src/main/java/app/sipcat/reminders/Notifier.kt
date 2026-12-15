package app.sipcat.reminders

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import app.sipcat.MainActivity
import app.sipcat.R
import app.sipcat.data.Mood
import app.sipcat.data.Settings

object Notifier {

    const val CHANNEL_ID = "reminders"
    const val NOTIFICATION_ID = 1001
    private const val TIMEOUT_MS = 30L * 60L * 1000L

    private const val REQ_OPEN_APP = 100
    private const val REQ_DRANK = 101
    private const val REQ_SNOOZE = 102

    fun showReminder(
        context: Context,
        body: String,
        mood: Mood,
        settings: Settings,
        title: String = "Sip time! 💧"
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            REQ_OPEN_APP,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val drankPending = PendingIntent.getBroadcast(
            context,
            REQ_DRANK,
            Intent(context, DrankReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val snoozePending = PendingIntent.getBroadcast(
            context,
            REQ_SNOOZE,
            Intent(context, SnoozeReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val catRes = when (mood) {
            Mood.HAPPY -> R.drawable.cat_happy
            Mood.SLEEPY -> R.drawable.cat_sleepy
            Mood.CHEER -> R.drawable.cat_cheer
            Mood.THIRSTY -> R.drawable.cat_thirsty
        }
        val largeBitmap = ContextCompat.getDrawable(context, catRes)?.toBitmap(96, 96)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_drop)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setTimeoutAfter(TIMEOUT_MS)
            .setContentIntent(openPending)
            .addAction(0, "Drank it 💧", drankPending)
            .addAction(0, "Snooze ${settings.snoozeMin} min", snoozePending)

        if (largeBitmap != null) {
            builder.setLargeIcon(largeBitmap)
        }
        if (settings.vibrate) {
            builder.setDefaults(NotificationCompat.DEFAULT_ALL)
        } else {
            builder.setDefaults(NotificationCompat.DEFAULT_SOUND)
            builder.setVibrate(longArrayOf(0L))
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.notify(NOTIFICATION_ID, builder.build())
    }

    fun cancelReminder(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.cancel(NOTIFICATION_ID)
    }
}

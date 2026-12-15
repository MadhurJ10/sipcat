package app.sipcat.ui.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.sipcat.data.Mood
import app.sipcat.data.Prefs
import app.sipcat.messages.MessageRepo
import app.sipcat.reminders.Notifier
import app.sipcat.reminders.Scheduler

private data class PermissionStatuses(
    val notificationsGranted: Boolean,
    val exactAlarmsAllowed: Boolean,
    val ignoringBatteryOptimizations: Boolean
)

@Composable
fun PermissionsScreen(
    onDone: () -> Unit,
    doneButtonLabel: String = "Continue to Home"
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var statuses by remember { mutableStateOf(readStatuses(context)) }
    var testSentText by remember { mutableStateOf<String?>(null) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        statuses = readStatuses(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                statuses = readStatuses(context)
                if (statuses.exactAlarmsAllowed && Prefs(context).loadSettings().onboarded) {
                    Scheduler.scheduleNext(context)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Keep reminders alive 🔔",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Let's make sure your phone doesn't silence my water reminders.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            StatusCard(
                title = "Notifications",
                description = "Needed so SipCat can show your water reminders.",
                isReady = statuses.notificationsGranted,
                buttonText = if (statuses.notificationsGranted) "Allowed" else "Allow notifications",
                onAction = {
                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            StatusCard(
                title = "Exact alarms",
                description = "Lets reminders ring right on time.",
                isReady = statuses.exactAlarmsAllowed,
                buttonText = if (statuses.exactAlarmsAllowed) "Allowed" else "Allow exact alarms",
                onAction = {
                    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    runCatching { context.startActivity(intent) }
                }
            )
        }

        StatusCard(
            title = "Battery",
            description = "Allow SipCat to run without battery restrictions.",
            isReady = statuses.ignoringBatteryOptimizations,
            buttonText = if (statuses.ignoringBatteryOptimizations) "Unrestricted" else "Allow unrestricted",
            onAction = {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
                val started = runCatching { context.startActivity(intent) }.isSuccess
                if (!started) {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                    }
                }
            }
        )

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Vivo & aggressive phones 💡",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Some phones stop reminders from ringing. Please: " +
                        "(a) open Settings → Battery → Background power consumption (or High background power consumption) and allow SipCat; " +
                        "(b) turn on Auto-start / Autostart for SipCat; " +
                        "(c) in the recent apps screen, lock SipCat so it isn't cleared.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        runCatching { context.startActivity(intent) }
                    },
                    shape = CircleShape
                ) {
                    Text("Open app settings")
                }
            }
        }

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Test notification", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Send a reminder right now to see how it looks.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = {
                        val prefs = Prefs(context)
                        val settings = prefs.loadSettings()
                        val msg = MessageRepo(context, prefs).pick("reminder", settings.name)
                        Notifier.showReminder(context, msg, Mood.HAPPY, settings)
                        testSentText = "Test reminder sent!"
                    },
                    shape = CircleShape
                ) {
                    Text("Send test reminder")
                }
                testSentText?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Button(
            onClick = onDone,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(doneButtonLabel)
        }
    }
}

@Composable
private fun StatusCard(
    title: String,
    description: String,
    isReady: Boolean,
    buttonText: String,
    onAction: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (isReady) "✅ Ready" else "⚠️ Needed",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isReady) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onAction,
                enabled = !isReady,
                shape = CircleShape
            ) {
                Text(buttonText)
            }
        }
    }
}

private fun readStatuses(context: Context): PermissionStatuses {
    val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
    val exactAlarms = Scheduler.canScheduleExactAlarms(context)
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    val ignoringBattery = pm?.isIgnoringBatteryOptimizations(context.packageName) ?: true
    return PermissionStatuses(
        notificationsGranted = notifGranted,
        exactAlarmsAllowed = exactAlarms,
        ignoringBatteryOptimizations = ignoringBattery
    )
}

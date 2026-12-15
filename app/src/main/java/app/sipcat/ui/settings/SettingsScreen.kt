package app.sipcat.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.sipcat.data.Mood
import app.sipcat.data.Prefs
import app.sipcat.data.ReminderMode
import app.sipcat.data.Settings
import app.sipcat.messages.MessageRepo
import app.sipcat.reminders.Notifier
import app.sipcat.reminders.Scheduler
import app.sipcat.ui.components.SipCatTimePickerDialog
import app.sipcat.ui.components.formatMinutesOfDay
import app.sipcat.widget.SipCatWidget

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: Settings,
    onSettingsChanged: (Settings) -> Unit,
    onResetTodayCount: () -> Unit,
    onOpenPermissions: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }

    var nameInput by remember(settings.name) {
        mutableStateOf(if (settings.name == "friend") "" else settings.name)
    }
    var showWakePicker by remember { mutableStateOf(false) }
    var showSleepPicker by remember { mutableStateOf(false) }
    var showAddCustomPicker by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var testNotice by remember { mutableStateOf<String?>(null) }

    fun updateSettings(newSettings: Settings, reschedule: Boolean) {
        prefs.saveSettings(newSettings)
        onSettingsChanged(newSettings)
        SipCatWidget.refreshAll(context)
        if (reschedule) {
            Scheduler.rescheduleAll(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Settings ⚙️",
            style = MaterialTheme.typography.headlineMedium
        )

        // Name
        SettingsCard {
            Text("Your name", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = nameInput,
                onValueChange = { value ->
                    nameInput = value
                    val clean = value.trim().ifEmpty { "friend" }
                    updateSettings(settings.copy(name = clean), reschedule = false)
                },
                placeholder = { Text("friend") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Schedule
        SettingsCard {
            Text("Day & goal", style = MaterialTheme.typography.titleMedium)
            SettingsRowClickable(
                label = "Wake-up time",
                value = formatMinutesOfDay(settings.wakeMin),
                onClick = { showWakePicker = true }
            )
            SettingsRowClickable(
                label = "Sleep time",
                value = formatMinutesOfDay(settings.sleepMin),
                onClick = { showSleepPicker = true }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily goal", style = MaterialTheme.typography.bodyLarge)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (settings.goal > 4) {
                                updateSettings(
                                    settings.copy(goal = settings.goal - 1),
                                    reschedule = settings.stopAtGoal
                                )
                            }
                        },
                        enabled = settings.goal > 4,
                        shape = CircleShape
                    ) { Text("−") }
                    Text("${settings.goal}", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(
                        onClick = {
                            if (settings.goal < 16) {
                                updateSettings(
                                    settings.copy(goal = settings.goal + 1),
                                    reschedule = settings.stopAtGoal
                                )
                            }
                        },
                        enabled = settings.goal < 16,
                        shape = CircleShape
                    ) { Text("+") }
                }
            }
        }

        // Reminders
        SettingsCard {
            Text("Reminders", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = settings.mode == ReminderMode.EVERY,
                    onClick = { updateSettings(settings.copy(mode = ReminderMode.EVERY), reschedule = true) },
                    label = { Text("Every X min") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = settings.mode == ReminderMode.CUSTOM,
                    onClick = { updateSettings(settings.copy(mode = ReminderMode.CUSTOM), reschedule = true) },
                    label = { Text("Custom times") },
                    modifier = Modifier.weight(1f)
                )
            }

            if (settings.mode == ReminderMode.EVERY) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(30, 45, 60, 90, 120).forEach { mins ->
                        FilterChip(
                            selected = settings.everyMin == mins,
                            onClick = { updateSettings(settings.copy(everyMin = mins), reschedule = true) },
                            label = { Text("$mins min") }
                        )
                    }
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    settings.customTimes.forEach { mins ->
                        InputChip(
                            selected = true,
                            onClick = {
                                if (settings.customTimes.size > 1) {
                                    updateSettings(
                                        settings.copy(customTimes = settings.customTimes - mins),
                                        reschedule = true
                                    )
                                }
                            },
                            label = { Text("${formatMinutesOfDay(mins)} ×") }
                        )
                    }
                }
                TextButton(onClick = { showAddCustomPicker = true }) {
                    Text("+ Add time")
                }
            }

            Text("Snooze length", style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 15).forEach { mins ->
                    FilterChip(
                        selected = settings.snoozeMin == mins,
                        onClick = { updateSettings(settings.copy(snoozeMin = mins), reschedule = false) },
                        label = { Text("$mins min") }
                    )
                }
            }
        }

        // Toggles
        SettingsCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text("Stop reminders at goal", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Pause today's reminders once you hit your goal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.stopAtGoal,
                    onCheckedChange = { checked ->
                        updateSettings(settings.copy(stopAtGoal = checked), reschedule = true)
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Vibrate on reminders", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = settings.vibrate,
                    onCheckedChange = { checked ->
                        updateSettings(settings.copy(vibrate = checked), reschedule = false)
                    }
                )
            }
        }

        // Actions
        SettingsCard {
            OutlinedButton(
                onClick = onOpenPermissions,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Permissions & battery help")
            }

            OutlinedButton(
                onClick = {
                    val msg = MessageRepo(context, prefs).pick("reminder", settings.name)
                    Notifier.showReminder(context, msg, Mood.HAPPY, settings)
                    testNotice = "Test reminder sent!"
                },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Send test reminder")
            }

            testNotice?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            OutlinedButton(
                onClick = { showResetConfirm = true },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset today's count")
            }
        }
    }

    if (showWakePicker) {
        SipCatTimePickerDialog(
            initialMinutes = settings.wakeMin,
            onDismiss = { showWakePicker = false },
            onConfirm = { picked ->
                updateSettings(settings.copy(wakeMin = picked), reschedule = true)
                showWakePicker = false
            }
        )
    }
    if (showSleepPicker) {
        SipCatTimePickerDialog(
            initialMinutes = settings.sleepMin,
            onDismiss = { showSleepPicker = false },
            onConfirm = { picked ->
                updateSettings(settings.copy(sleepMin = picked), reschedule = true)
                showSleepPicker = false
            }
        )
    }
    if (showAddCustomPicker) {
        SipCatTimePickerDialog(
            initialMinutes = 12 * 60,
            onDismiss = { showAddCustomPicker = false },
            onConfirm = { picked ->
                val updated = (settings.customTimes + picked).distinct().sorted()
                updateSettings(settings.copy(customTimes = updated), reschedule = true)
                showAddCustomPicker = false
            }
        )
    }
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset today's count?") },
            text = { Text("This sets today's water count back to 0.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        prefs.setCount(count = 0, goal = settings.goal)
                        onResetTodayCount()
                        SipCatWidget.refreshAll(context)
                        if (settings.stopAtGoal) {
                            Scheduler.rescheduleAll(context)
                        }
                        showResetConfirm = false
                    }
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsRowClickable(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

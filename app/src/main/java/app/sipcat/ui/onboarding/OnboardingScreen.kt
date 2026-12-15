package app.sipcat.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.sipcat.data.Mood
import app.sipcat.data.ReminderMode
import app.sipcat.data.Settings
import app.sipcat.ui.components.CatImage
import app.sipcat.ui.components.SipCatTimePickerDialog
import app.sipcat.ui.components.formatMinutesOfDay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialSettings: Settings = Settings(),
    onFinish: (Settings) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var wakeMin by remember { mutableIntStateOf(initialSettings.wakeMin) }
    var sleepMin by remember { mutableIntStateOf(initialSettings.sleepMin) }
    var goal by remember { mutableIntStateOf(initialSettings.goal) }
    var mode by remember { mutableStateOf(initialSettings.mode) }
    var everyMin by remember { mutableIntStateOf(initialSettings.everyMin) }
    var customTimes by remember { mutableStateOf(initialSettings.customTimes) }

    var showWakePicker by remember { mutableStateOf(false) }
    var showSleepPicker by remember { mutableStateOf(false) }
    var showAddCustomPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Step dots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(4) { index ->
                val active = index == step
                Box(
                    modifier = Modifier
                        .padding(horizontal = 5.dp)
                        .size(if (active) 12.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                        )
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (step) {
                0 -> {
                    CatImage(mood = Mood.HAPPY, modifier = Modifier.size(160.dp))
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Hi! I'm your water buddy 🐱",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "What should I call you?",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(20.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your name (optional)") },
                        placeholder = { Text("friend") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                1 -> {
                    CatImage(mood = Mood.SLEEPY, modifier = Modifier.size(130.dp))
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "When are you awake? ☀️",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "I won't bother you while you sleep.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    TimeCard(
                        label = "Wake-up time",
                        timeText = formatMinutesOfDay(wakeMin),
                        onClick = { showWakePicker = true }
                    )
                    Spacer(Modifier.height(12.dp))
                    TimeCard(
                        label = "Sleep time",
                        timeText = formatMinutesOfDay(sleepMin),
                        onClick = { showSleepPicker = true }
                    )
                }

                2 -> {
                    CatImage(mood = Mood.CHEER, modifier = Modifier.size(130.dp))
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Daily water goal 💧",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "One glass = one tap. Simple and cozy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            OutlinedButton(
                                onClick = { if (goal > 4) goal-- },
                                enabled = goal > 4,
                                shape = CircleShape
                            ) {
                                Text("−", style = MaterialTheme.typography.titleLarge)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$goal",
                                    style = MaterialTheme.typography.displayMedium
                                )
                                Text(
                                    text = "glasses",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = { if (goal < 16) goal++ },
                                enabled = goal < 16,
                                shape = CircleShape
                            ) {
                                Text("+", style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }

                3 -> {
                    CatImage(mood = Mood.HAPPY, modifier = Modifier.size(120.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "How often to remind? 🔔",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilterChip(
                            selected = mode == ReminderMode.EVERY,
                            onClick = { mode = ReminderMode.EVERY },
                            label = { Text("Every X min") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = mode == ReminderMode.CUSTOM,
                            onClick = { mode = ReminderMode.CUSTOM },
                            label = { Text("Custom times") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    if (mode == ReminderMode.EVERY) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(30, 45, 60, 90, 120).forEach { mins ->
                                FilterChip(
                                    selected = everyMin == mins,
                                    onClick = { everyMin = mins },
                                    label = { Text("$mins min") }
                                )
                            }
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            customTimes.forEach { mins ->
                                InputChip(
                                    selected = true,
                                    onClick = {
                                        if (customTimes.size > 1) {
                                            customTimes = customTimes - mins
                                        }
                                    },
                                    label = { Text("${formatMinutesOfDay(mins)} ×") }
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        TextButton(onClick = { showAddCustomPicker = true }) {
                            Text("+ Add time")
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step-- },
                    shape = CircleShape
                ) {
                    Text("Back")
                }
            } else {
                Spacer(Modifier.size(1.dp))
            }

            Button(
                onClick = {
                    if (step < 3) {
                        step++
                    } else {
                        val finalSettings = initialSettings.copy(
                            onboarded = true,
                            name = name.trim().ifEmpty { "friend" },
                            wakeMin = wakeMin,
                            sleepMin = sleepMin,
                            goal = goal,
                            mode = mode,
                            everyMin = everyMin,
                            customTimes = customTimes.distinct().sorted()
                        )
                        onFinish(finalSettings)
                    }
                },
                shape = CircleShape
            ) {
                Text(if (step < 3) "Next" else "Let's go! 💧")
            }
        }
    }

    if (showWakePicker) {
        SipCatTimePickerDialog(
            initialMinutes = wakeMin,
            onDismiss = { showWakePicker = false },
            onConfirm = { wakeMin = it; showWakePicker = false }
        )
    }
    if (showSleepPicker) {
        SipCatTimePickerDialog(
            initialMinutes = sleepMin,
            onDismiss = { showSleepPicker = false },
            onConfirm = { sleepMin = it; showSleepPicker = false }
        )
    }
    if (showAddCustomPicker) {
        SipCatTimePickerDialog(
            initialMinutes = 12 * 60,
            onDismiss = { showAddCustomPicker = false },
            onConfirm = { picked ->
                customTimes = (customTimes + picked).distinct().sorted()
                showAddCustomPicker = false
            }
        )
    }
}

@Composable
private fun TimeCard(
    label: String,
    timeText: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            Text(
                timeText,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

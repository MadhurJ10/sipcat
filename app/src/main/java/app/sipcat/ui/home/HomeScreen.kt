package app.sipcat.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.sipcat.data.MoodLogic
import app.sipcat.data.Prefs
import app.sipcat.data.Settings
import app.sipcat.data.Streaks
import app.sipcat.messages.MessageRepo
import app.sipcat.reminders.Scheduler
import app.sipcat.ui.components.CatImage
import app.sipcat.widget.SipCatWidget
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.random.Random

@Composable
fun HomeScreen(
    settings: Settings,
    count: Int,
    onCountChanged: (Int) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val prefs = remember { Prefs(context) }
    val messageRepo = remember { MessageRepo(context, prefs) }

    var justDrankUntil by remember { mutableStateOf<Instant?>(null) }
    var moodTick by remember { mutableIntStateOf(0) }
    var showUndo by remember { mutableStateOf(false) }
    var undoToken by remember { mutableIntStateOf(0) }

    val greeting = remember(settings.name) {
        val hour = LocalTime.now().hour
        if (hour in 5..11) {
            messageRepo.pick("morning", settings.name)
        } else {
            "Hi ${settings.name} 💗"
        }
    }

    var bubbleText by remember { mutableStateOf<String?>(null) }
    var loveNoteCardText by remember { mutableStateOf<String?>(null) }
    var showConfetti by remember { mutableStateOf(false) }
    val catScale = remember { Animatable(1f) }

    LaunchedEffect(justDrankUntil) {
        if (justDrankUntil != null) {
            delay(2050)
            justDrankUntil = null
            moodTick++
        }
    }

    LaunchedEffect(undoToken) {
        if (showUndo) {
            delay(5000)
            showUndo = false
        }
    }

    val nowTime = LocalTime.now()
    val wakeTime = LocalTime.of(settings.wakeMin / 60, settings.wakeMin % 60)
    val sleepTime = LocalTime.of(settings.sleepMin / 60, settings.sleepMin % 60)
    val mood = remember(count, settings, justDrankUntil, moodTick) {
        MoodLogic.moodFor(
            now = nowTime,
            wake = wakeTime,
            sleep = sleepTime,
            count = count,
            goal = settings.goal,
            justDrankUntil = justDrankUntil
        )
    }

    val streak = remember(count) {
        Streaks.currentStreak(LocalDate.now(), prefs.loadGoalHitMap())
    }
    val nextReminderText = remember(count, settings) {
        val next = Scheduler.nextReminderTime(context)
        if (next == null) {
            "No reminders scheduled"
        } else {
            val formatted = next.toLocalTime().format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
            if (next.toLocalDate() == LocalDate.now()) {
                "Next sip at $formatted"
            } else {
                "Tomorrow at $formatted"
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        Text(
            text = greeting,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )

        CatImage(
            mood = mood,
            modifier = Modifier
                .size(160.dp)
                .scale(catScale.value)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClickLabel = "Pet the cat for a cute message"
                ) {
                    scope.launch {
                        catScale.snapTo(1f)
                        catScale.animateTo(1.12f, animationSpec = tween(110))
                        catScale.animateTo(1f, animationSpec = tween(140))
                    }
                    bubbleText = if (Random.nextFloat() < 0.10f) {
                        messageRepo.pickLoveNoteOrFallback("tap_cat", settings.name)
                    } else {
                        messageRepo.pick("tap_cat", settings.name)
                    }
                }
        )

        AnimatedVisibility(visible = bubbleText != null) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = bubbleText.orEmpty(),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                )
            }
        }

        WaterGlass(count = count, goal = settings.goal)

        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                val newCount = prefs.incrementToday(settings.goal)
                onCountChanged(newCount)
                SipCatWidget.refreshAll(context)
                justDrankUntil = Instant.now().plusSeconds(2)
                showUndo = true
                undoToken++

                val today = LocalDate.now()
                if (newCount >= settings.goal && !prefs.isGoalCelebrated(today)) {
                    prefs.markGoalCelebrated(today)
                    showConfetti = true
                    bubbleText = messageRepo.pick("goal_reached", settings.name)
                    loveNoteCardText = messageRepo.pickLoveNoteOrNull(settings.name)
                } else {
                    bubbleText = messageRepo.pick("drank", settings.name)
                }

                if (settings.stopAtGoal && newCount >= settings.goal) {
                    Scheduler.scheduleNext(context)
                }
            },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("I drank water 💧", style = MaterialTheme.typography.titleMedium)
        }

        AnimatedVisibility(visible = loveNoteCardText != null) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "💌 A little note for you",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = loveNoteCardText.orEmpty(),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        AnimatedVisibility(visible = showUndo) {
            TextButton(
                onClick = {
                    val newCount = prefs.decrementToday(settings.goal)
                    onCountChanged(newCount)
                    SipCatWidget.refreshAll(context)
                    showUndo = false
                    justDrankUntil = null
                    if (settings.stopAtGoal && newCount < settings.goal) {
                        Scheduler.scheduleNext(context)
                    }
                }
            ) {
                Text("Undo last tap", style = MaterialTheme.typography.labelLarge)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoCard(
                title = "Next reminder",
                value = nextReminderText,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            InfoCard(
                title = "Streak",
                value = "🔥 $streak day${if (streak == 1) "" else "s"}",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
        Spacer(Modifier.height(4.dp))
        }
        if (showConfetti) {
            ConfettiBurst(onFinished = { showConfetti = false })
        }
    }
}

@Composable
private fun InfoCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

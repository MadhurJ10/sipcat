package app.sipcat.ui.week

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.sipcat.data.Mood
import app.sipcat.data.Prefs
import app.sipcat.data.Settings
import app.sipcat.data.Streaks
import app.sipcat.messages.MessageRepo
import app.sipcat.ui.components.CatImage
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun WeekScreen(
    settings: Settings,
    todayCount: Int
) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    val today = LocalDate.now()

    val countsMap = remember(todayCount) { prefs.loadCountsMap() }
    val goalHitMap = remember(todayCount) { prefs.loadGoalHitMap() }
    val days = remember(countsMap, goalHitMap) {
        Streaks.last7Days(today, countsMap, goalHitMap)
    }
    val currentStreak = remember(goalHitMap) { Streaks.currentStreak(today, goalHitMap) }
    val bestStreak = remember(goalHitMap) { Streaks.bestStreak(goalHitMap) }
    val daysHitCount = days.count { it.goalHit }
    val summaryMsg = remember(settings.name) {
        MessageRepo(context, prefs).pick("drank", settings.name)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CatImage(mood = Mood.HAPPY, modifier = Modifier.size(120.dp))

        Text(
            text = summaryMsg,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "This week: $daysHitCount of 7 days 🎉",
                    style = MaterialTheme.typography.titleLarge
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    days.forEach { day ->
                        val ratio = if (settings.goal > 0) {
                            (day.count.toFloat() / settings.goal.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = if (day.goalHit) "💗" else " ",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "${day.count}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .height(100.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                if (ratio > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(ratio)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (day.goalHit) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.secondary
                                            )
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (day.date == today) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (days.all { it.count == 0 }) {
            Text(
                text = "Log your first glass today to start filling your week! 💧",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StreakCard(
                label = "Current streak",
                value = "🔥 $currentStreak day${if (currentStreak == 1) "" else "s"}",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            StreakCard(
                label = "Best streak",
                value = "🏆 $bestStreak day${if (bestStreak == 1) "" else "s"}",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun StreakCard(
    label: String,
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
                text = label,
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

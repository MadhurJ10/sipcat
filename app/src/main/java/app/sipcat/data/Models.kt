package app.sipcat.data

import java.time.LocalDate

enum class ReminderMode {
    EVERY,
    CUSTOM
}

enum class Mood {
    HAPPY,
    SLEEPY,
    CHEER,
    THIRSTY
}

data class Settings(
    val onboarded: Boolean = false,
    val name: String = "friend",
    val wakeMin: Int = 8 * 60,
    val sleepMin: Int = 23 * 60,
    val goal: Int = 8,
    val mode: ReminderMode = ReminderMode.EVERY,
    val everyMin: Int = 90,
    val customTimes: List<Int> = listOf(9 * 60, 13 * 60, 17 * 60, 21 * 60),
    val snoozeMin: Int = 10,
    val stopAtGoal: Boolean = true,
    val vibrate: Boolean = true
)

data class DayProgress(
    val date: LocalDate,
    val count: Int,
    val goalHit: Boolean
)

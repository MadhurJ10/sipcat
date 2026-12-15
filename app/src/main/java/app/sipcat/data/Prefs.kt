package app.sipcat.data

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate

class Prefs(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): Settings {
        val modeName = prefs.getString(KEY_MODE, ReminderMode.EVERY.name) ?: ReminderMode.EVERY.name
        val mode = runCatching { ReminderMode.valueOf(modeName) }.getOrDefault(ReminderMode.EVERY)
        val rawCustom = prefs.getString(KEY_CUSTOM_TIMES, null)
        val customTimes = if (rawCustom.isNullOrBlank()) {
            Settings().customTimes
        } else {
            rawCustom.split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .filter { it in 0 until 24 * 60 }
                .distinct()
                .sorted()
        }
        val rawName = prefs.getString(KEY_NAME, "friend")?.trim().orEmpty()
        return Settings(
            onboarded = prefs.getBoolean(KEY_ONBOARDED, false),
            name = rawName.ifEmpty { "friend" },
            wakeMin = prefs.getInt(KEY_WAKE_MIN, 8 * 60).coerceIn(0, 24 * 60 - 1),
            sleepMin = prefs.getInt(KEY_SLEEP_MIN, 23 * 60).coerceIn(0, 24 * 60 - 1),
            goal = prefs.getInt(KEY_GOAL, 8).coerceIn(4, 16),
            mode = mode,
            everyMin = prefs.getInt(KEY_EVERY_MIN, 90),
            customTimes = customTimes,
            snoozeMin = prefs.getInt(KEY_SNOOZE_MIN, 10),
            stopAtGoal = prefs.getBoolean(KEY_STOP_AT_GOAL, true),
            vibrate = prefs.getBoolean(KEY_VIBRATE, true)
        )
    }

    fun saveSettings(settings: Settings) {
        val cleanName = settings.name.trim().ifEmpty { "friend" }
        val cleanCustom = settings.customTimes
            .filter { it in 0 until 24 * 60 }
            .distinct()
            .sorted()
            .joinToString(",")
        prefs.edit()
            .putBoolean(KEY_ONBOARDED, settings.onboarded)
            .putString(KEY_NAME, cleanName)
            .putInt(KEY_WAKE_MIN, settings.wakeMin.coerceIn(0, 24 * 60 - 1))
            .putInt(KEY_SLEEP_MIN, settings.sleepMin.coerceIn(0, 24 * 60 - 1))
            .putInt(KEY_GOAL, settings.goal.coerceIn(4, 16))
            .putString(KEY_MODE, settings.mode.name)
            .putInt(KEY_EVERY_MIN, settings.everyMin)
            .putString(KEY_CUSTOM_TIMES, cleanCustom)
            .putInt(KEY_SNOOZE_MIN, settings.snoozeMin)
            .putBoolean(KEY_STOP_AT_GOAL, settings.stopAtGoal)
            .putBoolean(KEY_VIBRATE, settings.vibrate)
            .apply()
    }

    fun getCount(date: LocalDate = LocalDate.now()): Int {
        return prefs.getInt("$PREFIX_COUNT$date", 0).coerceAtLeast(0)
    }

    fun setCount(date: LocalDate = LocalDate.now(), count: Int, goal: Int): Int {
        val safeCount = count.coerceAtLeast(0)
        prefs.edit()
            .putInt("$PREFIX_COUNT$date", safeCount)
            .putBoolean("$PREFIX_GOAL_HIT$date", safeCount >= goal)
            .apply()
        return safeCount
    }

    fun incrementToday(goal: Int, today: LocalDate = LocalDate.now()): Int {
        return setCount(today, getCount(today) + 1, goal)
    }

    fun decrementToday(goal: Int, today: LocalDate = LocalDate.now()): Int {
        return setCount(today, (getCount(today) - 1).coerceAtLeast(0), goal)
    }

    fun isGoalHit(date: LocalDate = LocalDate.now()): Boolean {
        return prefs.getBoolean("$PREFIX_GOAL_HIT$date", false)
    }

    fun isGoalCelebrated(date: LocalDate = LocalDate.now()): Boolean {
        return prefs.getBoolean("$PREFIX_CELEBRATED$date", false)
    }

    fun markGoalCelebrated(date: LocalDate = LocalDate.now()) {
        prefs.edit().putBoolean("$PREFIX_CELEBRATED$date", true).apply()
    }

    fun loadGoalHitMap(): Map<LocalDate, Boolean> {
        val result = mutableMapOf<LocalDate, Boolean>()
        for ((key, value) in prefs.all) {
            if (key.startsWith(PREFIX_GOAL_HIT) && value is Boolean) {
                parseDateSuffix(key, PREFIX_GOAL_HIT)?.let { result[it] = value }
            }
        }
        return result
    }

    fun loadCountsMap(): Map<LocalDate, Int> {
        val result = mutableMapOf<LocalDate, Int>()
        for ((key, value) in prefs.all) {
            if (key.startsWith(PREFIX_COUNT) && value is Int) {
                parseDateSuffix(key, PREFIX_COUNT)?.let { result[it] = value.coerceAtLeast(0) }
            }
        }
        return result
    }

    fun getLastMsgIndex(category: String): Int {
        return prefs.getInt("$PREFIX_LAST_MSG$category", -1)
    }

    fun setLastMsgIndex(category: String, index: Int) {
        prefs.edit().putInt("$PREFIX_LAST_MSG$category", index).apply()
    }

    fun incrementReminderCounter(): Int {
        val next = prefs.getInt(KEY_REMINDER_COUNTER, 0) + 1
        prefs.edit().putInt(KEY_REMINDER_COUNTER, next).apply()
        return next
    }

    fun pruneOldEntries(today: LocalDate = LocalDate.now(), keepDays: Long = 120L) {
        val cutoff = today.minusDays(keepDays)
        val editor = prefs.edit()
        var changed = false
        for (key in prefs.all.keys) {
            val date = when {
                key.startsWith(PREFIX_COUNT) -> parseDateSuffix(key, PREFIX_COUNT)
                key.startsWith(PREFIX_GOAL_HIT) -> parseDateSuffix(key, PREFIX_GOAL_HIT)
                key.startsWith(PREFIX_CELEBRATED) -> parseDateSuffix(key, PREFIX_CELEBRATED)
                else -> null
            }
            if (date != null && date.isBefore(cutoff)) {
                editor.remove(key)
                changed = true
            }
        }
        if (changed) editor.apply()
    }

    private fun parseDateSuffix(key: String, prefix: String): LocalDate? {
        return runCatching { LocalDate.parse(key.removePrefix(prefix)) }.getOrNull()
    }

    companion object {
        const val PREFS_NAME = "sipcat_prefs"

        private const val KEY_ONBOARDED = "onboarded"
        private const val KEY_NAME = "name"
        private const val KEY_WAKE_MIN = "wake_min"
        private const val KEY_SLEEP_MIN = "sleep_min"
        private const val KEY_GOAL = "goal"
        private const val KEY_MODE = "mode"
        private const val KEY_EVERY_MIN = "every_min"
        private const val KEY_CUSTOM_TIMES = "custom_times"
        private const val KEY_SNOOZE_MIN = "snooze_min"
        private const val KEY_STOP_AT_GOAL = "stop_at_goal"
        private const val KEY_VIBRATE = "vibrate"
        private const val KEY_REMINDER_COUNTER = "reminder_counter"

        private const val PREFIX_COUNT = "count_"
        private const val PREFIX_GOAL_HIT = "goal_hit_"
        private const val PREFIX_CELEBRATED = "goal_celebrated_"
        private const val PREFIX_LAST_MSG = "last_msg_"
    }
}

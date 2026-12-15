package app.sipcat.data

import java.time.LocalDate

object Streaks {

    fun currentStreak(today: LocalDate, goalHitByDate: Map<LocalDate, Boolean>): Int {
        var cursor = if (goalHitByDate[today] == true) today else today.minusDays(1)
        var streak = 0
        while (goalHitByDate[cursor] == true) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun bestStreak(goalHitByDate: Map<LocalDate, Boolean>): Int {
        val hitDates = goalHitByDate
            .filterValues { it }
            .keys
            .sorted()
        if (hitDates.isEmpty()) return 0

        var best = 1
        var current = 1
        for (i in 1 until hitDates.size) {
            if (hitDates[i] == hitDates[i - 1].plusDays(1)) {
                current++
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }

    fun last7Days(
        today: LocalDate,
        countsByDate: Map<LocalDate, Int>,
        goalHitByDate: Map<LocalDate, Boolean>
    ): List<DayProgress> {
        return (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            DayProgress(
                date = date,
                count = countsByDate[date] ?: 0,
                goalHit = goalHitByDate[date] ?: false
            )
        }
    }
}

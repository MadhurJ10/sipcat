package app.sipcat.data

import java.time.Duration
import java.time.Instant
import java.time.LocalTime

object MoodLogic {

    fun moodFor(
        now: LocalTime,
        wake: LocalTime,
        sleep: LocalTime,
        count: Int,
        goal: Int,
        justDrankUntil: Instant?,
        currentInstant: Instant = Instant.now()
    ): Mood {
        if (justDrankUntil != null && currentInstant.isBefore(justDrankUntil)) {
            return Mood.CHEER
        }
        if (count >= goal) {
            return Mood.CHEER
        }
        if (isSleepTime(now, wake, sleep)) {
            return Mood.SLEEPY
        }

        val totalActive = totalActiveMinutes(wake, sleep)
        if (totalActive <= 0) {
            return Mood.HAPPY
        }
        val elapsedActive = elapsedActiveMinutes(now, wake, sleep)
        val expected = goal.toDouble() * (elapsedActive.toDouble() / totalActive.toDouble())
        if (count.toDouble() <= expected - 2.0) {
            return Mood.THIRSTY
        }
        return Mood.HAPPY
    }

    fun isSleepTime(now: LocalTime, wake: LocalTime, sleep: LocalTime): Boolean {
        return if (wake <= sleep) {
            now.isBefore(wake) || now.isAfter(sleep)
        } else {
            // Midnight-crossing window: active is [wake..23:59] U [00:00..sleep]
            now.isAfter(sleep) && now.isBefore(wake)
        }
    }

    private fun totalActiveMinutes(wake: LocalTime, sleep: LocalTime): Long {
        val diff = Duration.between(wake, sleep).toMinutes()
        return if (diff >= 0) diff else diff + 24 * 60
    }

    private fun elapsedActiveMinutes(now: LocalTime, wake: LocalTime, sleep: LocalTime): Long {
        val diff = Duration.between(wake, now).toMinutes()
        return if (wake <= sleep) {
            diff.coerceAtLeast(0L)
        } else {
            if (!now.isBefore(wake)) diff else diff + 24 * 60
        }
    }
}

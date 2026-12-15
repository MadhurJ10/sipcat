package app.sipcat

import app.sipcat.data.Mood
import app.sipcat.data.MoodLogic
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalTime

class MoodTest {

    private val wake = LocalTime.of(8, 0)
    private val sleep = LocalTime.of(23, 0)
    private val nowInstant = Instant.parse("2026-12-15T12:00:00Z")

    @Test
    fun `justDrankUntil in future overrides everything to CHEER`() {
        val mood = MoodLogic.moodFor(
            now = LocalTime.of(2, 0),
            wake = wake,
            sleep = sleep,
            count = 0,
            goal = 8,
            justDrankUntil = nowInstant.plusSeconds(2),
            currentInstant = nowInstant
        )
        assertEquals(Mood.CHEER, mood)
    }

    @Test
    fun `count at or above goal returns CHEER`() {
        val mood = MoodLogic.moodFor(
            now = LocalTime.of(14, 0),
            wake = wake,
            sleep = sleep,
            count = 8,
            goal = 8,
            justDrankUntil = null,
            currentInstant = nowInstant
        )
        assertEquals(Mood.CHEER, mood)
    }

    @Test
    fun `before wake or after sleep returns SLEEPY`() {
        assertEquals(
            Mood.SLEEPY,
            MoodLogic.moodFor(LocalTime.of(7, 30), wake, sleep, 0, 8, null, nowInstant)
        )
        assertEquals(
            Mood.SLEEPY,
            MoodLogic.moodFor(LocalTime.of(23, 30), wake, sleep, 5, 8, null, nowInstant)
        )
    }

    @Test
    fun `behind expected by 2 or more returns THIRSTY`() {
        // 8:00 to 23:00 is 15h. At 15:30 (7.5h = 50%), expected = 4.0. Count 2 <= 4 - 2 -> THIRSTY
        assertEquals(
            Mood.THIRSTY,
            MoodLogic.moodFor(LocalTime.of(15, 30), wake, sleep, 2, 8, null, nowInstant)
        )
    }

    @Test
    fun `on track returns HAPPY`() {
        // At 15:30, expected = 4.0. Count 3 > 2 -> HAPPY
        assertEquals(
            Mood.HAPPY,
            MoodLogic.moodFor(LocalTime.of(15, 30), wake, sleep, 3, 8, null, nowInstant)
        )
    }

    @Test
    fun `midnight crossing window works for sleepy vs happy`() {
        val nightWake = LocalTime.of(12, 0)
        val nightSleep = LocalTime.of(2, 0)
        assertEquals(
            Mood.HAPPY,
            MoodLogic.moodFor(LocalTime.of(1, 0), nightWake, nightSleep, 7, 8, null, nowInstant)
        )
        assertEquals(
            Mood.SLEEPY,
            MoodLogic.moodFor(LocalTime.of(3, 0), nightWake, nightSleep, 5, 8, null, nowInstant)
        )
    }
}

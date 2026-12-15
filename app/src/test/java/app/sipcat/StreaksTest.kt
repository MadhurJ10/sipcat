package app.sipcat

import app.sipcat.data.Streaks
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StreaksTest {

    private val today = LocalDate.of(2026, 12, 15)

    @Test
    fun `empty history gives zero streak`() {
        assertEquals(0, Streaks.currentStreak(today, emptyMap()))
        assertEquals(0, Streaks.bestStreak(emptyMap()))
    }

    @Test
    fun `today met counts today and consecutive previous days`() {
        val hits = mapOf(
            today to true,
            today.minusDays(1) to true,
            today.minusDays(2) to true,
            today.minusDays(4) to true
        )
        assertEquals(3, Streaks.currentStreak(today, hits))
        assertEquals(3, Streaks.bestStreak(hits))
    }

    @Test
    fun `today not met still counts streak ending yesterday`() {
        val hits = mapOf(
            today to false,
            today.minusDays(1) to true,
            today.minusDays(2) to true,
            today.minusDays(3) to false,
            today.minusDays(4) to true
        )
        assertEquals(2, Streaks.currentStreak(today, hits))
        assertEquals(2, Streaks.bestStreak(hits))
    }

    @Test
    fun `gap resets current streak but best streak preserves older longer run`() {
        val hits = mapOf(
            today to true,
            today.minusDays(1) to false,
            today.minusDays(3) to true,
            today.minusDays(4) to true,
            today.minusDays(5) to true,
            today.minusDays(6) to true
        )
        assertEquals(1, Streaks.currentStreak(today, hits))
        assertEquals(4, Streaks.bestStreak(hits))
    }

    @Test
    fun `last7Days returns 7 days ending today in chronological order`() {
        val counts = mapOf(
            today.minusDays(6) to 4,
            today to 8
        )
        val hits = mapOf(today to true)
        val week = Streaks.last7Days(today, counts, hits)
        assertEquals(7, week.size)
        assertEquals(today.minusDays(6), week.first().date)
        assertEquals(4, week.first().count)
        assertEquals(false, week.first().goalHit)
        assertEquals(today, week.last().date)
        assertEquals(8, week.last().count)
        assertEquals(true, week.last().goalHit)
    }
}

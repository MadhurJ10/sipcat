package app.sipcat

import app.sipcat.data.ReminderMode
import app.sipcat.data.Settings
import app.sipcat.reminders.ReminderTimes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderTimesTest {

    private val utc = ZoneId.of("UTC")

    @Test
    fun `every-X picks next slot today`() {
        val settings = Settings(
            wakeMin = 8 * 60,
            sleepMin = 23 * 60,
            mode = ReminderMode.EVERY,
            everyMin = 90
        )
        val after = ZonedDateTime.of(LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), utc)
        val next = ReminderTimes.nextReminder(after, settings, utc)
        assertEquals(ZonedDateTime.of(LocalDate.of(2026, 12, 15), LocalTime.of(9, 30), utc), next)
    }

    @Test
    fun `every-X after sleep rolls over to tomorrow wake`() {
        val settings = Settings(
            wakeMin = 8 * 60,
            sleepMin = 23 * 60,
            mode = ReminderMode.EVERY,
            everyMin = 90
        )
        val after = ZonedDateTime.of(LocalDate.of(2026, 12, 15), LocalTime.of(23, 15), utc)
        val next = ReminderTimes.nextReminder(after, settings, utc)
        assertEquals(ZonedDateTime.of(LocalDate.of(2026, 12, 16), LocalTime.of(8, 0), utc), next)
        assertTrue(ReminderTimes.isFirstOfDay(next, settings))
    }

    @Test
    fun `custom times picks next today and rolls over tomorrow`() {
        val settings = Settings(
            mode = ReminderMode.CUSTOM,
            customTimes = listOf(10 * 60, 14 * 60 + 30, 20 * 60)
        )
        val morning = ZonedDateTime.of(LocalDate.of(2026, 12, 15), LocalTime.of(10, 0), utc)
        val next1 = ReminderTimes.nextReminder(morning, settings, utc)
        assertEquals(LocalTime.of(14, 30), next1.toLocalTime())
        assertFalse(ReminderTimes.isFirstOfDay(next1, settings))
        assertFalse(ReminderTimes.isLastOfDay(next1, settings))

        val night = ZonedDateTime.of(LocalDate.of(2026, 12, 15), LocalTime.of(21, 0), utc)
        val next2 = ReminderTimes.nextReminder(night, settings, utc)
        assertEquals(LocalDate.of(2026, 12, 16), next2.toLocalDate())
        assertEquals(LocalTime.of(10, 0), next2.toLocalTime())
        assertTrue(ReminderTimes.isFirstOfDay(next2, settings))
    }

    @Test
    fun `midnight crossing window continues after midnight until sleep`() {
        val settings = Settings(
            wakeMin = 12 * 60, // 12:00
            sleepMin = 2 * 60, // 02:00 next day
            mode = ReminderMode.EVERY,
            everyMin = 120
        )
        val at1am = ZonedDateTime.of(LocalDate.of(2026, 12, 16), LocalTime.of(1, 0), utc)
        val next = ReminderTimes.nextReminder(at1am, settings, utc)
        assertEquals(LocalDate.of(2026, 12, 16), next.toLocalDate())
        assertEquals(LocalTime.of(2, 0), next.toLocalTime())
        assertTrue(ReminderTimes.isLastOfDay(next, settings))

        val afterSleep = ZonedDateTime.of(LocalDate.of(2026, 12, 16), LocalTime.of(2, 5), utc)
        val nextWake = ReminderTimes.nextReminder(afterSleep, settings, utc)
        assertEquals(LocalDate.of(2026, 12, 16), nextWake.toLocalDate())
        assertEquals(LocalTime.of(12, 0), nextWake.toLocalTime())
    }

    @Test
    fun `DST spring forward day advances by exact elapsed minutes`() {
        val ny = ZoneId.of("America/New_York")
        val settings = Settings(
            wakeMin = 1 * 60,
            sleepMin = 5 * 60,
            mode = ReminderMode.EVERY,
            everyMin = 90
        )
        // 2026-03-08 is US DST spring forward (02:00 -> 03:00)
        val at1am = ZonedDateTime.of(LocalDate.of(2026, 3, 8), LocalTime.of(1, 0), ny)
        val next = ReminderTimes.nextReminder(at1am, settings, ny)
        assertEquals(LocalTime.of(3, 30), next.toLocalTime())
    }
}

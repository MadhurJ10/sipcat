package app.sipcat.reminders

import app.sipcat.data.ReminderMode
import app.sipcat.data.Settings
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

object ReminderTimes {

    fun nextReminder(after: ZonedDateTime, settings: Settings): ZonedDateTime {
        return nextReminder(after, settings, after.zone)
    }

    fun nextDayFirstReminder(after: ZonedDateTime, settings: Settings): ZonedDateTime {
        val zone = after.zone
        val today = after.toLocalDate()
        return when (settings.mode) {
            ReminderMode.EVERY -> {
                val wakeDate = activeWakeDate(after, settings) ?: today
                slotsForWakeDate(wakeDate.plusDays(1), settings, zone).first()
            }
            ReminderMode.CUSTOM -> {
                val firstMin = effectiveCustomTimes(settings).first()
                ZonedDateTime.of(today.plusDays(1), minuteToLocalTime(firstMin), zone)
            }
        }
    }

    fun isFirstOfDay(slot: ZonedDateTime, settings: Settings): Boolean {
        return when (settings.mode) {
            ReminderMode.EVERY -> {
                val wakeDate = findWakeDateForSlot(slot, settings) ?: slot.toLocalDate()
                val slots = slotsForWakeDate(wakeDate, settings, slot.zone)
                slots.firstOrNull()?.toInstant() == slot.toInstant()
            }
            ReminderMode.CUSTOM -> {
                val times = effectiveCustomTimes(settings)
                val slotMin = slot.hour * 60 + slot.minute
                times.firstOrNull() == slotMin
            }
        }
    }

    fun isLastOfDay(slot: ZonedDateTime, settings: Settings): Boolean {
        return when (settings.mode) {
            ReminderMode.EVERY -> {
                val wakeDate = findWakeDateForSlot(slot, settings) ?: slot.toLocalDate()
                val slots = slotsForWakeDate(wakeDate, settings, slot.zone)
                slots.lastOrNull()?.toInstant() == slot.toInstant()
            }
            ReminderMode.CUSTOM -> {
                val times = effectiveCustomTimes(settings)
                val slotMin = slot.hour * 60 + slot.minute
                times.lastOrNull() == slotMin
            }
        }
    }

    fun slotsForWakeDate(wakeDate: LocalDate, settings: Settings, zone: java.time.ZoneId = java.time.ZoneId.systemDefault()): List<ZonedDateTime> {
        val wakeTime = ZonedDateTime.of(wakeDate, minuteToLocalTime(settings.wakeMin), zone)
        val sleepDate = if (settings.sleepMin <= settings.wakeMin) wakeDate.plusDays(1) else wakeDate
        val sleepTime = ZonedDateTime.of(sleepDate, minuteToLocalTime(settings.sleepMin), zone)
        val step = settings.everyMin.coerceAtLeast(1).toLong()

        val result = mutableListOf<ZonedDateTime>()
        var cursor = wakeTime
        while (!cursor.isAfter(sleepTime)) {
            result.add(cursor)
            cursor = cursor.plusMinutes(step)
        }
        return result
    }

    fun nextReminder(after: ZonedDateTime, settings: Settings, zoneOverride: java.time.ZoneId): ZonedDateTime {
        val zonedAfter = after.withZoneSameInstant(zoneOverride)
        val today = zonedAfter.toLocalDate()
        return when (settings.mode) {
            ReminderMode.EVERY -> {
                val candidates = listOf(today.minusDays(1), today, today.plusDays(1))
                    .flatMap { slotsForWakeDate(it, settings, zoneOverride) }
                candidates.first { it.isAfter(zonedAfter) }
            }
            ReminderMode.CUSTOM -> {
                val times = effectiveCustomTimes(settings)
                val candidates = listOf(today, today.plusDays(1)).flatMap { date ->
                    times.map { min -> ZonedDateTime.of(date, minuteToLocalTime(min), zoneOverride) }
                }
                candidates.first { it.isAfter(zonedAfter) }
            }
        }
    }

    private fun activeWakeDate(now: ZonedDateTime, settings: Settings): LocalDate? {
        val today = now.toLocalDate()
        for (candidateDate in listOf(today.minusDays(1), today)) {
            val wakeTime = ZonedDateTime.of(candidateDate, minuteToLocalTime(settings.wakeMin), now.zone)
            val sleepDate = if (settings.sleepMin <= settings.wakeMin) candidateDate.plusDays(1) else candidateDate
            val sleepTime = ZonedDateTime.of(sleepDate, minuteToLocalTime(settings.sleepMin), now.zone)
            if (!now.isBefore(wakeTime) && !now.isAfter(sleepTime)) {
                return candidateDate
            }
        }
        return null
    }

    private fun findWakeDateForSlot(slot: ZonedDateTime, settings: Settings): LocalDate? {
        val today = slot.toLocalDate()
        for (candidateDate in listOf(today.minusDays(1), today)) {
            val slots = slotsForWakeDate(candidateDate, settings, slot.zone)
            if (slots.any { it.toInstant() == slot.toInstant() }) {
                return candidateDate
            }
        }
        return null
    }

    private fun effectiveCustomTimes(settings: Settings): List<Int> {
        val clean = settings.customTimes
            .filter { it in 0 until 24 * 60 }
            .distinct()
            .sorted()
        return clean.ifEmpty { listOf(settings.wakeMin.coerceIn(0, 24 * 60 - 1)) }
    }

    private fun minuteToLocalTime(min: Int): LocalTime {
        val clamped = min.coerceIn(0, 24 * 60 - 1)
        return LocalTime.of(clamped / 60, clamped % 60)
    }
}

package com.bruce.alp.reminder

import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters

enum class ReminderType(val offset: Duration) {
    /** Berbunyi 1 jam sebelum sesi mulai. */
    BEFORE_WORKOUT(Duration.ofHours(-1)),

    /** Berbunyi tepat saat sesi mulai. */
    AT_START(Duration.ZERO),

    /** Dicek 3 jam setelah sesi mulai. */
    MISSED_WORKOUT(Duration.ofHours(3)),
}

data class ReminderTime(
    val sessionStart: ZonedDateTime,
    val triggerAt: ZonedDateTime,
)

/** Perhitungan waktu murni (tanpa Android) supaya mudah dites. */
object ReminderTimes {

    fun next(
        day: DayOfWeek,
        time: LocalTime,
        type: ReminderType,
        now: ZonedDateTime,
    ): ReminderTime {
        // Mulai dari minggu lalu: cek bolos untuk sesi kemarin malam bisa jatuh hari ini.
        var date = now.toLocalDate()
            .minusWeeks(1)
            .with(TemporalAdjusters.nextOrSame(day))
        while (true) {
            val start = ZonedDateTime.of(date, time, now.zone)
            val trigger = start.plus(type.offset)
            if (trigger.isAfter(now)) return ReminderTime(start, trigger)
            date = date.plusWeeks(1)
        }
    }
}

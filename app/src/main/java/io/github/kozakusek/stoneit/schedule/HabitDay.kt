package io.github.kozakusek.stoneit.schedule

import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime

/**
 * The day a moment belongs to, by the time on the person's own clock.
 * With [dayEnd] at 03:00, half past one at night still belongs to the day before.
 */
fun habitDay(at: OffsetDateTime, dayEnd: LocalTime): LocalDate {
    require(dayEnd < LocalTime.NOON) { "A day ends at midnight or in the morning" }
    val date = at.toLocalDate()
    return if (at.toLocalTime() < dayEnd) date.minusDays(1) else date
}

/** The day it is now. The [clock] carries the time zone. */
fun habitToday(clock: Clock, dayEnd: LocalTime): LocalDate = habitDay(OffsetDateTime.now(clock), dayEnd)

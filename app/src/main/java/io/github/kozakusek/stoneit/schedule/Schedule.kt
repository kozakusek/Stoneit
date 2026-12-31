package io.github.kozakusek.stoneit.schedule

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit.DAYS
import java.time.temporal.ChronoUnit.MONTHS
import java.time.temporal.TemporalAdjusters.previousOrSame

/** A rule and the days it applies to. [end] is the last day, or null while it is in use. */
data class Schedule(val rule: Rule, val start: LocalDate, val end: LocalDate? = null) {
    fun appliesOn(date: LocalDate): Boolean = date >= start && (end == null || date <= end)
}

/**
 * Whether [date] is a day for this habit. Goals and limits per day, week or month are open every day.
 * [done] holds the days of all recordings and only matters for [Rule.AfterLast].
 */
fun Schedule.isPlannedOn(date: LocalDate, done: Collection<LocalDate> = emptyList()): Boolean {
    if (!appliesOn(date)) return false
    return when (rule) {
        is Rule.AtLeast, is Rule.AtMost -> true
        is Rule.SetTimes -> date.dayOfWeek in rule.days
        is Rule.AfterLast -> {
            val last = done.filter { it < date }.maxOrNull()
            last == null || date >= last.plusDays(rule.days.toLong())
        }
        is Rule.Every -> rule.isPlannedOn(date, start)
        is Rule.MonthDates -> {
            val length = date.lengthOfMonth()
            rule.dates.any { minOf(it, length) == date.dayOfMonth } || (rule.lastDay && date.dayOfMonth == length)
        }
        is Rule.MonthWeekday -> date.dayOfWeek == rule.day && when (rule.week) {
            WeekInMonth.LAST -> date.dayOfMonth + 7 > date.lengthOfMonth()
            else -> (date.dayOfMonth - 1) / 7 == rule.week.ordinal
        }
        is Rule.OnOff -> DAYS.between(start, date) % (rule.on + rule.off) < rule.on
        is Rule.TwoWeeks -> {
            val weeks = DAYS.between(start.startOfWeek(rule.weekStart), date) / 7
            date.dayOfWeek in if (weeks % 2 == 0L) rule.weekA else rule.weekB
        }
    }
}

private fun Rule.Every.isPlannedOn(date: LocalDate, start: LocalDate): Boolean = when (unit) {
    StepUnit.DAYS -> DAYS.between(start, date) % amount == 0L
    StepUnit.WEEKS -> DAYS.between(start, date) % (amount * 7L) == 0L
    StepUnit.MONTHS -> {
        // Always added to the start date, so the 31st comes back after a short month.
        val months = MONTHS.between(YearMonth.from(start), YearMonth.from(date))
        months % amount == 0L && date == start.plusMonths(months)
    }
}

internal fun LocalDate.startOfWeek(weekStart: DayOfWeek): LocalDate = with(previousOrSame(weekStart))

package io.github.kozakusek.stoneit.schedule

import java.time.DayOfWeek
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** Which days each rule plans. 28 December 2026 is a Monday. */
class RuleTest {
    private val monday = date("2026-12-28")

    @Test
    fun `set times are planned on the chosen days only`() {
        val weekdays = DayOfWeek.entries.toSet() - setOf(DayOfWeek.SATURDAY, SUNDAY)
        val schedule = Schedule(Rule.SetTimes(setOf(LocalTime.of(8, 0), LocalTime.of(20, 0)), weekdays), monday)
        assertEquals(
            listOf("2026-12-28", "2026-12-29", "2026-12-30", "2026-12-31", "2027-01-01", "2027-01-04"),
            schedule.planned("2026-12-28", "2027-01-04"),
        )
    }

    @Test
    fun `every few days counts from the start date`() {
        val schedule = Schedule(Rule.Every(3, StepUnit.DAYS), monday)
        assertEquals(listOf("2026-12-28", "2026-12-31", "2027-01-03"), schedule.planned("2026-12-20", "2027-01-05"))
    }

    @Test
    fun `every two weeks keeps the weekday`() {
        val schedule = Schedule(Rule.Every(2, StepUnit.WEEKS), monday)
        assertEquals(listOf("2026-12-28", "2027-01-11", "2027-01-25"), schedule.planned("2026-12-28", "2027-02-01"))
    }

    @Test
    fun `every month from the 31st uses the last day of short months and comes back`() {
        val schedule = Schedule(Rule.Every(1, StepUnit.MONTHS), date("2027-01-31"))
        assertEquals(
            listOf("2027-01-31", "2027-02-28", "2027-03-31", "2027-04-30", "2027-05-31"),
            schedule.planned("2027-01-01", "2027-05-31"),
        )
    }

    @Test
    fun `every three months skips the months between`() {
        val schedule = Schedule(Rule.Every(3, StepUnit.MONTHS), date("2026-11-30"))
        assertEquals(listOf("2026-11-30", "2027-02-28", "2027-05-30"), schedule.planned("2026-11-01", "2027-06-30"))
    }

    @Test
    fun `dates in the month include the last day`() {
        val schedule = Schedule(Rule.MonthDates(setOf(1, 15), lastDay = true), date("2027-02-01"))
        assertEquals(
            listOf("2027-02-01", "2027-02-15", "2027-02-28", "2027-03-01", "2027-03-15", "2027-03-31"),
            schedule.planned("2027-02-01", "2027-03-31"),
        )
    }

    @Test
    fun `a date that does not exist moves to the last day`() {
        val schedule = Schedule(Rule.MonthDates(setOf(31)), date("2028-02-01"))
        assertEquals(listOf("2028-02-29", "2028-03-31", "2028-04-30"), schedule.planned("2028-02-01", "2028-04-30"))
    }

    @Test
    fun `two dates that land on the same day plan it once`() {
        val schedule = Schedule(Rule.MonthDates(setOf(30, 31), lastDay = true), date("2027-04-01"))
        assertEquals(listOf("2027-04-30"), schedule.planned("2027-04-01", "2027-04-30"))
        assertEquals(1, progress(schedule, "2027-04-30").target)
    }

    @Test
    fun `second Tuesday and last Friday`() {
        val second = Schedule(Rule.MonthWeekday(WeekInMonth.SECOND, TUESDAY), date("2026-12-01"))
        assertEquals(listOf("2026-12-08", "2027-01-12", "2027-02-09"), second.planned("2026-12-01", "2027-02-28"))
        val last = Schedule(Rule.MonthWeekday(WeekInMonth.LAST, FRIDAY), date("2026-12-01"))
        assertEquals(listOf("2026-12-25", "2027-01-29", "2027-02-26"), last.planned("2026-12-01", "2027-02-28"))
    }

    @Test
    fun `five days on then two off`() {
        val schedule = Schedule(Rule.OnOff(5, 2), date("2026-12-30"))
        assertEquals(
            listOf("2026-12-30", "2026-12-31", "2027-01-01", "2027-01-02", "2027-01-03", "2027-01-06"),
            schedule.planned("2026-12-30", "2027-01-06"),
        )
    }

    @Test
    fun `two-week pattern starts with week A even when it starts midweek`() {
        val rule = Rule.TwoWeeks(setOf(MONDAY, THURSDAY), setOf(TUESDAY), weekStart = MONDAY)
        val schedule = Schedule(rule, date("2026-12-30"))
        assertEquals(
            listOf("2026-12-31", "2027-01-05", "2027-01-11", "2027-01-14", "2027-01-19"),
            schedule.planned("2026-12-28", "2027-01-24"),
        )
    }

    @Test
    fun `two-week pattern can have weeks that start on Sunday`() {
        val rule = Rule.TwoWeeks(setOf(SUNDAY), setOf(MONDAY), weekStart = SUNDAY)
        val schedule = Schedule(rule, date("2026-12-27"))
        assertEquals(listOf("2026-12-27", "2027-01-04", "2027-01-10"), schedule.planned("2026-12-27", "2027-01-10"))
    }

    @Test
    fun `nothing is planned before the start or after the end`() {
        val schedule = Schedule(Rule.Every(1, StepUnit.DAYS), monday, end = date("2026-12-29"))
        assertEquals(listOf("2026-12-28", "2026-12-29"), schedule.planned("2026-12-20", "2027-01-05"))
    }

    @Test
    fun `after the last time is due from the start until recorded`() {
        val schedule = Schedule(Rule.AfterLast(5), monday)
        assertFalse(schedule.isPlannedOn(date("2026-12-27")))
        assertTrue(schedule.isPlannedOn(date("2026-12-28")))
        assertTrue(schedule.isPlannedOn(date("2027-01-20")))
    }

    @Test
    fun `after the last time waits the chosen days and then stays due`() {
        val schedule = Schedule(Rule.AfterLast(5), monday)
        val done = listOf(date("2026-12-30"))
        assertTrue("the day it was done", schedule.isPlannedOn(date("2026-12-30"), done))
        assertFalse(schedule.isPlannedOn(date("2027-01-03"), done))
        assertTrue(schedule.isPlannedOn(date("2027-01-04"), done))
        assertTrue(schedule.isPlannedOn(date("2027-01-09"), done))
    }

    @Test
    fun `after the last time remembers what was done under an earlier schedule`() {
        val schedule = Schedule(Rule.AfterLast(5), monday)
        assertFalse(schedule.isPlannedOn(monday, listOf(date("2026-12-26"))))
    }

    @Test
    fun `rules that cannot work are refused`() {
        listOf<() -> Rule>(
            { Rule.SetTimes(emptySet(), setOf(MONDAY)) },
            { Rule.SetTimes(setOf(LocalTime.NOON), emptySet()) },
            { Rule.AtLeast(0, Period.DAY) },
            { Rule.AtMost(-1, Period.DAY) },
            { Rule.AfterLast(0) },
            { Rule.Every(0, StepUnit.DAYS) },
            { Rule.MonthDates(emptySet()) },
            { Rule.MonthDates(setOf(32)) },
            { Rule.OnOff(0, 2) },
            { Rule.TwoWeeks(emptySet(), emptySet(), MONDAY) },
        ).forEach { make -> assertThrows(IllegalArgumentException::class.java) { make() } }
    }

    private fun progress(schedule: Schedule, day: String) =
        checkNotNull(progressOn(date(day), listOf(schedule), emptyList(), MONDAY))

    private fun Schedule.planned(from: String, to: String): List<String> =
        generateSequence(date(from)) { it.plusDays(1) }.takeWhile { it <= date(to) }
            .filter { isPlannedOn(it) }.map(LocalDate::toString).toList()
}

internal fun date(text: String): LocalDate = LocalDate.parse(text)

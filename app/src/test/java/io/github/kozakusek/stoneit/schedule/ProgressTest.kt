package io.github.kozakusek.stoneit.schedule

import java.time.DayOfWeek
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.TUESDAY
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressTest {
    private val monday = date("2026-12-28")
    private val wednesday = date("2026-12-30")

    private fun on(day: LocalDate, rule: Rule, vararg done: String, weekStart: DayOfWeek = MONDAY) =
        checkNotNull(progressOn(day, listOf(Schedule(rule, date("2026-01-01"))), done.map(::date), weekStart))

    @Test
    fun `counts a day`() {
        val progress = on(wednesday, Rule.AtLeast(6, Period.DAY), "2026-12-29", "2026-12-30", "2026-12-30")
        assertEquals(2, progress.done)
        assertEquals(6, progress.target)
        assertFalse(progress.isMet)
        assertTrue(progress.isDue)
    }

    @Test
    fun `counts a week from its first day to its last`() {
        val days = arrayOf("2026-12-27", "2026-12-28", "2027-01-03", "2027-01-04")
        val progress = on(wednesday, Rule.AtLeast(2, Period.WEEK), *days)
        assertEquals(date("2026-12-28"), progress.from)
        assertEquals(date("2027-01-03"), progress.to)
        assertEquals(2, progress.done)
        assertTrue(progress.isMet)
        assertFalse(progress.isDue)
    }

    @Test
    fun `a week can start on Sunday`() {
        val days = arrayOf("2026-12-27", "2026-12-28", "2027-01-03")
        val progress = on(wednesday, Rule.AtLeast(3, Period.WEEK), *days, weekStart = SUNDAY)
        assertEquals(date("2026-12-27"), progress.from)
        assertEquals(2, progress.done)
    }

    @Test
    fun `counts a month`() {
        val days = arrayOf("2026-11-30", "2026-12-01", "2026-12-31", "2027-01-01")
        assertEquals(2, on(wednesday, Rule.AtLeast(4, Period.MONTH), *days).done)
    }

    @Test
    fun `a limit is kept up to and including its number`() {
        val rule = Rule.AtMost(2, Period.DAY)
        assertTrue(on(wednesday, rule).isMet)
        assertTrue(on(wednesday, rule, "2026-12-30", "2026-12-30").isMet)
        val over = on(wednesday, rule, "2026-12-30", "2026-12-30", "2026-12-30")
        assertFalse(over.isMet)
        assertEquals(3, over.done)
        assertFalse("a limit is never something left to do", over.isDue)
    }

    @Test
    fun `set times ask for one recording each`() {
        val rule = Rule.SetTimes(setOf(LocalTime.of(8, 0), LocalTime.of(20, 0)), setOf(MONDAY))
        assertEquals(2, on(monday, rule, "2026-12-28").target)
        assertTrue(on(monday, rule, "2026-12-28").isDue)
        assertFalse(on(monday, rule, "2026-12-28", "2026-12-28").isDue)
    }

    @Test
    fun `a day with nothing planned still counts what was recorded`() {
        val rule = Rule.SetTimes(setOf(LocalTime.of(8, 0)), setOf(TUESDAY))
        val progress = on(monday, rule, "2026-12-28")
        assertEquals(0, progress.target)
        assertEquals(1, progress.done)
        assertFalse(progress.isDue)
    }

    @Test
    fun `recording on another day does not move planned dates`() {
        val schedules = listOf(Schedule(Rule.Every(2, StepUnit.WEEKS), monday))
        val done = listOf(date("2027-01-08"))
        assertTrue(checkNotNull(progressOn(date("2027-01-11"), schedules, done, MONDAY)).isDue)
    }

    @Test
    fun `there is no progress before a habit starts`() {
        assertNull(progressOn(wednesday, listOf(Schedule(Rule.AtLeast(1, Period.DAY), date("2027-01-01"))), emptyList(), MONDAY))
    }

    @Test
    fun `only full and finished weeks are judged`() {
        val schedules = listOf(Schedule(Rule.AtLeast(1, Period.WEEK), date("2026-12-09")))
        val results = finishedPeriods(schedules, listOf(date("2026-12-10"), date("2026-12-22")), wednesday, MONDAY)
        assertEquals(listOf("2026-12-14" to false, "2026-12-21" to true), results.summary())
    }

    @Test
    fun `a rule changed in the middle of a week judges that week and leaves earlier ones alone`() {
        val schedules = listOf(
            Schedule(Rule.AtLeast(1, Period.WEEK), date("2026-12-07"), end = date("2026-12-15")),
            Schedule(Rule.AtLeast(3, Period.WEEK), date("2026-12-16")),
        )
        val done = listOf("2026-12-08", "2026-12-14", "2026-12-17").map(::date)
        val results = finishedPeriods(schedules, done, date("2026-12-21"), MONDAY)
        assertEquals(listOf("2026-12-07" to true, "2026-12-14" to false), results.summary())
        assertEquals(listOf(1, 3), results.map { it.target })
        assertEquals("the days before the change count too", 2, results.last().done)
    }

    @Test
    fun `changing from days to weeks keeps the finished days`() {
        val schedules = listOf(
            Schedule(Rule.AtLeast(1, Period.DAY), date("2026-12-14"), end = date("2026-12-15")),
            Schedule(Rule.AtLeast(2, Period.WEEK), date("2026-12-16")),
        )
        val done = listOf("2026-12-14", "2026-12-18").map(::date)
        val results = finishedPeriods(schedules, done, date("2026-12-21"), MONDAY)
        assertEquals(listOf("2026-12-14" to true, "2026-12-15" to false, "2026-12-14" to true), results.summary())
    }

    @Test
    fun `days with nothing planned are not judged`() {
        val schedules = listOf(Schedule(Rule.OnOff(1, 1), monday))
        val results = finishedPeriods(schedules, listOf(monday), date("2027-01-02"), MONDAY)
        assertEquals(listOf("2026-12-28" to true, "2026-12-30" to false, "2027-01-01" to false), results.summary())
    }

    @Test
    fun `waiting after the last time has no days to judge`() {
        assertEquals(emptyList<Progress>(), finishedPeriods(listOf(Schedule(Rule.AfterLast(5), monday)), emptyList(), date("2027-02-01"), MONDAY))
    }

    private fun List<Progress>.summary() = map { it.from.toString() to it.isMet }
}

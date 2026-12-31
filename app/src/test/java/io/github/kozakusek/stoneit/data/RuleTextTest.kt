package io.github.kozakusek.stoneit.data

import io.github.kozakusek.stoneit.schedule.Period
import io.github.kozakusek.stoneit.schedule.Rule
import io.github.kozakusek.stoneit.schedule.StepUnit
import io.github.kozakusek.stoneit.schedule.WeekInMonth
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** These texts are in people's databases. Changing one needs a database upgrade. */
class RuleTextTest {
    private val stored = mapOf(
        Rule.SetTimes(setOf(LocalTime.of(20, 0), LocalTime.of(8, 0)), setOf(TUESDAY, MONDAY)) to "set_times 08:00,20:00 1,2",
        Rule.AtLeast(3, Period.WEEK) to "at_least 3 week",
        Rule.AtMost(0, Period.DAY) to "at_most 0 day",
        Rule.AfterLast(5) to "after_last 5",
        Rule.Every(2, StepUnit.WEEKS) to "every 2 weeks",
        Rule.MonthDates(setOf(15, 1), lastDay = true) to "month_dates 1,15 last",
        Rule.MonthDates(setOf(31)) to "month_dates 31 -",
        Rule.MonthDates(emptySet(), lastDay = true) to "month_dates - last",
        Rule.MonthWeekday(WeekInMonth.SECOND, TUESDAY) to "month_weekday second 2",
        Rule.OnOff(5, 2) to "on_off 5 2",
        Rule.TwoWeeks(setOf(THURSDAY, MONDAY), emptySet(), SUNDAY) to "two_weeks 1,4 - 7",
    )

    @Test
    fun `every rule is written in its stored form`() = stored.forEach { (rule, text) -> assertEquals(text, rule.toText()) }

    @Test
    fun `every rule reads back the same`() = stored.forEach { (rule, text) -> assertEquals(rule, ruleFromText(text)) }

    @Test
    fun `an unknown rule is an error, not a guess`() {
        assertThrows(IllegalArgumentException::class.java) { ruleFromText("sometimes 3") }
    }
}

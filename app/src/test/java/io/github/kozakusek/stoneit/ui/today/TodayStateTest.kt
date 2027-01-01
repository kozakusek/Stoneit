package io.github.kozakusek.stoneit.ui.today

import io.github.kozakusek.stoneit.data.Entry
import io.github.kozakusek.stoneit.data.EntrySource
import io.github.kozakusek.stoneit.data.DoneDay
import io.github.kozakusek.stoneit.data.Group
import io.github.kozakusek.stoneit.data.Habit
import io.github.kozakusek.stoneit.data.HabitKind
import io.github.kozakusek.stoneit.data.HabitSchedule
import io.github.kozakusek.stoneit.data.HabitState
import io.github.kozakusek.stoneit.schedule.Period
import io.github.kozakusek.stoneit.schedule.Rule
import io.github.kozakusek.stoneit.schedule.isLimit
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayStateTest {
    private val wednesday = LocalDate.parse("2026-12-30")
    private val start = LocalDate.parse("2026-12-01")
    private val groups = mutableListOf<Group>()
    private val habits = mutableListOf<Habit>()
    private val schedules = mutableListOf<HabitSchedule>()
    private val done = mutableListOf<DoneDay>()
    private val entries = mutableListOf<Entry>()

    private fun habit(
        rule: Rule,
        name: String = "Habit",
        cue: String? = null,
        group: Long? = null,
        state: HabitState = HabitState.ACTIVE,
        from: LocalDate = start,
    ): Long {
        val id = habits.size + 1L
        val kind = if (rule.isLimit) HabitKind.LIMIT else HabitKind.GOAL
        habits += Habit(id, name, "glass", group, kind, cue, habits.size, state, Instant.EPOCH)
        schedules += HabitSchedule(id, id, rule, from, null)
        return id
    }

    private fun record(habit: Long, times: Int = 1, day: LocalDate = wednesday) =
        repeat(times) { done += DoneDay(habit, day) }

    private fun state() = todayState(wednesday, groups, habits, schedules, done, entries, DayOfWeek.MONDAY)

    private fun row(rule: Rule, times: Int, cue: String? = null): HabitRow {
        val id = habit(rule, cue = cue)
        record(id, times)
        return state().groups.flatMap { it.rows }.last()
    }

    private fun status(rule: Rule, times: Int, cue: String? = null) = row(rule, times, cue).status

    // Row texts

    @Test
    fun `a goal shows how many of how many, then that it is met`() {
        val water = Rule.AtLeast(6, Period.DAY)
        assertEquals(RowStatus.Counted(0, 6, Period.DAY), status(water, 0))
        assertEquals(RowStatus.Counted(4, 6, Period.DAY), status(water, 4))
        assertEquals(RowStatus.GoalMet(6, Period.DAY), status(water, 6))
        assertEquals(RowStatus.GoalMet(7, Period.DAY), status(water, 7))
    }

    @Test
    fun `a weekly goal counts the days before today`() {
        val walk = habit(Rule.AtLeast(3, Period.WEEK))
        record(walk, day = wednesday.minusDays(1))
        record(walk, day = wednesday.minusDays(3)) // Sunday, the week before.
        record(walk)
        assertEquals(RowStatus.Counted(2, 3, Period.WEEK), state().groups.single().rows.single().status)
    }

    @Test
    fun `set times show the next one, in order of the day`() {
        val vitamins = Rule.SetTimes(setOf(LocalTime.of(20, 0), LocalTime.of(8, 0)), DayOfWeek.entries.toSet())
        assertEquals(RowStatus.NextAt(LocalTime.of(8, 0)), status(vitamins, 0))
        assertEquals(RowStatus.NextAt(LocalTime.of(20, 0)), status(vitamins, 1))
        assertEquals(RowStatus.AllTimesDone(2), status(vitamins, 2))
        assertEquals(RowStatus.GoalMet(3, Period.DAY), status(vitamins, 3))
    }

    @Test
    fun `one set time is simply done`() {
        val pill = Rule.SetTimes(setOf(LocalTime.of(8, 0)), DayOfWeek.entries.toSet())
        assertEquals(RowStatus.DoneToday, status(pill, 1))
    }

    @Test
    fun `once a day shows its cue until it is done`() {
        val stretch = Rule.AtLeast(1, Period.DAY)
        assertEquals(RowStatus.RightAfter("waking"), status(stretch, 0, cue = "waking"))
        assertEquals(RowStatus.Counted(0, 1, Period.DAY), status(stretch, 0))
        assertEquals(RowStatus.DoneToday, status(stretch, 1, cue = "waking"))
        assertEquals(RowStatus.GoalMet(2, Period.DAY), status(stretch, 2, cue = "waking"))
    }

    @Test
    fun `a cue does not hide the count of a larger goal`() {
        assertEquals(RowStatus.Counted(0, 6, Period.DAY), status(Rule.AtLeast(6, Period.DAY), 0, cue = "breakfast"))
        assertEquals(RowStatus.Counted(0, 1, Period.WEEK), status(Rule.AtLeast(1, Period.WEEK), 0, cue = "work"))
    }

    @Test
    fun `a limit shows the number, also when it is passed`() {
        val coffee = Rule.AtMost(3, Period.DAY)
        assertEquals(RowStatus.WithinLimit(0, 3, Period.DAY), status(coffee, 0))
        assertEquals(RowStatus.WithinLimit(3, 3, Period.DAY), status(coffee, 3))
        assertEquals(RowStatus.LimitIs(4, 3, Period.DAY), status(coffee, 4))
        assertEquals(RowStatus.LimitIs(0, 0, Period.DAY), status(Rule.AtMost(0, Period.DAY), 0))
    }

    @Test
    fun `a day with nothing planned says so and still counts what is recorded`() {
        val mondays = Rule.SetTimes(setOf(LocalTime.NOON), setOf(DayOfWeek.MONDAY))
        assertEquals(RowStatus.NothingPlanned, status(mondays, 0))
        assertEquals(RowStatus.Unplanned(2), status(mondays, 2))
    }

    @Test
    fun `a habit that starts later has nothing planned`() {
        habit(Rule.AtLeast(1, Period.DAY), from = wednesday.plusDays(1))
        assertEquals(RowStatus.NothingPlanned, state().groups.single().rows.single().status)
    }

    // Stones and blocks

    @Test
    fun `there is one mark for each time, filled when done`() {
        assertEquals(listOf(true, true, false), row(Rule.AtLeast(3, Period.DAY), 2).marks)
        assertEquals(listOf(true, true, true), row(Rule.AtMost(3, Period.DAY), 5).marks)
        assertEquals(emptyList<Boolean>(), row(Rule.AtMost(0, Period.DAY), 0).marks)
    }

    @Test
    fun `a large number gets one mark, filled when it is reached`() {
        assertEquals(listOf(false), row(Rule.AtLeast(30, Period.MONTH), 29).marks)
        assertEquals(listOf(true), row(Rule.AtLeast(30, Period.MONTH), 30).marks)
    }

    @Test
    fun `only a goal can be met`() {
        assertTrue(row(Rule.AtLeast(1, Period.DAY), 1).isGoalMet)
        assertFalse(row(Rule.AtLeast(2, Period.DAY), 1).isGoalMet)
        assertFalse(row(Rule.AtMost(3, Period.DAY), 1).isGoalMet)
        assertFalse(row(Rule.SetTimes(setOf(LocalTime.NOON), setOf(DayOfWeek.MONDAY)), 1).isGoalMet)
    }

    // Order

    @Test
    fun `rows keep their order within groups, and habits without a group come first`() {
        groups += listOf(Group(1, "Morning", 0), Group(2, "Body", 1), Group(3, "Empty", 2))
        val rule = Rule.AtLeast(1, Period.DAY)
        habit(rule, "Water", group = 2)
        record(habit(rule, "Vitamins", group = 1))
        habit(rule, "Read")
        habit(rule, "Stretch", group = 1)
        habit(rule, "Old", group = 1, state = HabitState.ARCHIVED)
        assertEquals(
            listOf(null to listOf("Read"), "Morning" to listOf("Vitamins", "Stretch"), "Body" to listOf("Water")),
            state().groups.map { group -> group.name to group.rows.map { it.name } },
        )
    }

    // "3 of 5 recorded"

    private fun count() = state().let { it.recorded to it.counted }

    @Test
    fun `goals are counted once each, however often they are recorded`() {
        record(habit(Rule.AtLeast(6, Period.DAY)), times = 4)
        habit(Rule.AtLeast(1, Period.DAY))
        assertEquals(1 to 2, count())
    }

    @Test
    fun `limits are not counted`() {
        habit(Rule.AtLeast(1, Period.DAY))
        record(habit(Rule.AtMost(3, Period.DAY)))
        assertEquals(0 to 1, count())
    }

    @Test
    fun `habits with nothing planned today are not counted`() {
        habit(Rule.AtLeast(1, Period.DAY))
        record(habit(Rule.SetTimes(setOf(LocalTime.NOON), setOf(DayOfWeek.MONDAY))))
        assertEquals(0 to 1, count())
    }

    @Test
    fun `a weekly goal counts until it is met, and on the day it is recorded`() {
        val walk = habit(Rule.AtLeast(2, Period.WEEK))
        record(walk, day = wednesday.minusDays(1))
        assertEquals(0 to 1, count())
        record(walk)
        assertEquals(1 to 1, count())
        done.clear()
        record(walk, times = 2, day = wednesday.minusDays(1))
        assertEquals(0 to 0, count())
    }

    // The pile

    @Test
    fun `the pile has a stone for each goal, up to five`() {
        assertEquals(Pile(stones = 0, placed = 0), pileOf(recorded = 0, counted = 0))
        assertEquals(Pile(stones = 4, placed = 3), pileOf(recorded = 3, counted = 4))
        assertEquals(Pile(stones = 5, placed = 5), pileOf(recorded = 5, counted = 5))
    }

    @Test
    fun `a longer list fills five stones in proportion`() {
        assertEquals(Pile(5, 0), pileOf(0, 10))
        assertEquals(Pile(5, 1), pileOf(1, 10)) // The first recording always shows.
        assertEquals(Pile(5, 2), pileOf(5, 10))
        assertEquals(Pile(5, 4), pileOf(9, 10)) // Full only when everything is recorded.
        assertEquals(Pile(5, 5), pileOf(10, 10))
    }

    // "Recorded today"

    @Test
    fun `entries carry the habit's name and the time as it was lived`() {
        val water = habit(Rule.AtLeast(6, Period.DAY), "Water")
        val at = Instant.parse("2026-12-30T12:20:00Z")
        entries += Entry(7, water, at, 3600, wednesday, "Big glass", EntrySource.APP, at, at, null)
        entries += Entry(8, water, at, 3600, wednesday, null, EntrySource.APP, at, at, removedAt = at)
        val (kept, removed) = state().entries
        assertEquals("Water", kept.name)
        assertEquals("13:20", kept.at.toLocalTime().toString())
        assertEquals("Big glass", kept.note)
        assertFalse(kept.isRemoved)
        assertTrue(removed.isRemoved)
    }
}

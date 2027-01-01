package io.github.kozakusek.stoneit.data

import androidx.room3.Room
import androidx.test.platform.app.InstrumentationRegistry
import io.github.kozakusek.stoneit.schedule.Period
import io.github.kozakusek.stoneit.schedule.Rule
import io.github.kozakusek.stoneit.schedule.StepUnit
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class HabitStoreTest {
    private val database = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext,
        StoneitDatabase::class.java,
    ).build()
    private var now = "2026-12-30T12:00:00Z"
    private var zone = "Europe/Warsaw"
    private var dayEnd = LocalTime.MIDNIGHT
    private val store = HabitStore(database, { Clock.fixed(Instant.parse(now), ZoneId.of(zone)) }, { dayEnd })
    private val daily = Rule.AtLeast(1, Period.DAY)

    @After
    fun close() = database.close()

    private suspend fun entry(id: Long) = checkNotNull(database.entries().find(id))
    private suspend fun doneDays(habit: Long) = database.entries().doneDays(habit).first().map(LocalDate::toString)
    private suspend fun schedules(habit: Long) =
        database.habits().schedulesOf(habit).map { Triple(it.rule, it.startDate.toString(), it.endDate?.toString()) }

    @Test
    fun savesHabitsInTheOrderTheyWereAdded() = runBlocking {
        val body = store.addGroup("Body")
        store.addHabit("Water", "glass", Rule.AtLeast(6, Period.DAY), groupId = body, cue = "breakfast")
        store.addHabit("Coffee", "cup", Rule.AtMost(3, Period.DAY))
        val habits = database.habits().habits().first()
        assertEquals(listOf("Water", "Coffee"), habits.map { it.name })
        assertEquals(listOf(HabitKind.GOAL, HabitKind.LIMIT), habits.map { it.kind })
        assertEquals(listOf(body, null), habits.map { it.groupId })
        assertEquals("breakfast", habits.first().cue)
        assertEquals(Instant.parse(now), habits.first().createdAt)
    }

    @Test
    fun keepsTheTimeAsItWasLived() = runBlocking {
        val habit = store.addHabit("Walk", "boot", daily)
        now = "2026-12-30T13:20:00Z"
        val id = store.record(habit, EntrySource.APP)
        zone = "Asia/Tokyo"
        assertEquals("2026-12-30T14:20+01:00", entry(id).at.toString())
    }

    @Test
    fun changingWhenTheDayEndsLeavesOldEntriesAlone() = runBlocking {
        val habit = store.addHabit("Read", "book", daily)
        now = "2026-12-31T00:30:00Z"
        dayEnd = LocalTime.of(3, 0)
        store.record(habit, EntrySource.APP)
        dayEnd = LocalTime.MIDNIGHT
        store.record(habit, EntrySource.WIDGET)
        assertEquals(listOf("2026-12-30", "2026-12-31"), doneDays(habit))
    }

    @Test
    fun movingAnEntryWorksOutItsDayAgain() = runBlocking {
        val habit = store.addHabit("Read", "book", daily)
        val id = store.record(habit, EntrySource.APP)
        store.moveEntry(id, OffsetDateTime.parse("2026-12-29T23:50+01:00"))
        assertEquals(listOf("2026-12-29"), doneDays(habit))
        assertEquals("2026-12-29T23:50+01:00", entry(id).at.toString())
    }

    @Test
    fun aNoteCanBeAddedAndCleared() = runBlocking {
        val id = store.record(store.addHabit("Walk", "boot", daily), EntrySource.APP)
        store.setNote(id, " Along the river ")
        assertEquals("Along the river", entry(id).note)
        store.setNote(id, "  ")
        assertNull(entry(id).note)
    }

    @Test
    fun aRemovedEntryStopsCountingAndCanBePutBack() = runBlocking {
        val habit = store.addHabit("Walk", "boot", daily)
        val id = store.record(habit, EntrySource.APP)
        store.removeEntry(id)
        assertEquals(emptyList<String>(), doneDays(habit))
        assertEquals(1, database.entries().onDay(LocalDate.parse("2026-12-30")).first().size)
        store.putBackEntry(id)
        assertEquals(listOf("2026-12-30"), doneDays(habit))
    }

    @Test
    fun removedEntriesAreDeletedForGoodAfterThirtyDays() = runBlocking {
        val habit = store.addHabit("Walk", "boot", daily)
        val kept = store.record(habit, EntrySource.APP)
        val removed = store.record(habit, EntrySource.APP)
        store.removeEntry(removed)
        now = "2027-01-29T11:59:00Z"
        store.removeEntry(removed) // Removing again must not start the 30 days over.
        assertEquals(0, store.deleteOldRemovedEntries())
        now = "2027-01-29T12:00:00Z"
        assertEquals(1, store.deleteOldRemovedEntries())
        assertNull(database.entries().find(removed))
        assertNotNull(database.entries().find(kept))
    }

    @Test
    fun aChangedRuleAppliesFromToday() = runBlocking {
        val habit = store.addHabit("Coffee", "cup", daily)
        now = "2027-01-06T12:00:00Z"
        val limit = Rule.AtMost(3, Period.DAY)
        store.changeRule(habit, limit)
        assertEquals(
            listOf(Triple(daily, "2026-12-30", "2027-01-05"), Triple(limit, "2027-01-06", null)),
            schedules(habit),
        )
        assertEquals(HabitKind.LIMIT, database.habits().habits().first().single().kind)
    }

    @Test
    fun severalChangesInOneDayLeaveOneSchedule() = runBlocking {
        val habit = store.addHabit("Walk", "boot", daily)
        store.changeRule(habit, Rule.AtLeast(2, Period.WEEK))
        store.changeRule(habit, Rule.AtLeast(3, Period.WEEK))
        assertEquals(listOf(Triple(Rule.AtLeast(3, Period.WEEK), "2026-12-30", null)), schedules(habit))
    }

    @Test
    fun changingBackOnTheSameDayKeepsTheOldDates() = runBlocking {
        val everyTwoWeeks = Rule.Every(2, StepUnit.WEEKS)
        val habit = store.addHabit("Plants", "leaf", everyTwoWeeks)
        now = "2027-01-06T12:00:00Z"
        store.changeRule(habit, daily)
        store.changeRule(habit, everyTwoWeeks)
        assertEquals(listOf(Triple(everyTwoWeeks, "2026-12-30", null)), schedules(habit))
    }

    @Test
    fun todayReadsRecentDaysAndTheLastOneBefore() = runBlocking {
        val walk = store.addHabit("Walk", "boot", daily)
        val plants = store.addHabit("Plants", "leaf", daily)
        suspend fun recordAt(habit: Long, at: String) {
            now = at
            store.record(habit, EntrySource.APP)
        }
        recordAt(plants, "2026-10-01T12:00:00Z")
        recordAt(plants, "2026-10-09T12:00:00Z")
        recordAt(walk, "2026-12-29T12:00:00Z")
        recordAt(walk, "2026-12-30T12:00:00Z")
        recordAt(walk, "2026-12-30T13:00:00Z")
        store.removeEntry(store.record(walk, EntrySource.APP))
        assertEquals(
            listOf(
                DoneDay(walk, LocalDate.parse("2026-12-29")),
                DoneDay(walk, LocalDate.parse("2026-12-30")),
                DoneDay(walk, LocalDate.parse("2026-12-30")),
                DoneDay(plants, LocalDate.parse("2026-10-09")),
            ),
            database.entries().doneSince(LocalDate.parse("2026-12-01")).first()
                .sortedWith(compareBy({ it.habitId }, { it.habitDay })),
        )
    }
}

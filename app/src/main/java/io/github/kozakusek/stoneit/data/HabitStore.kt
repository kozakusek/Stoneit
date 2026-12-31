package io.github.kozakusek.stoneit.data

import io.github.kozakusek.stoneit.schedule.Rule
import io.github.kozakusek.stoneit.schedule.habitDay
import io.github.kozakusek.stoneit.schedule.habitToday
import java.time.Clock
import java.time.Duration
import java.time.LocalTime
import java.time.OffsetDateTime

/**
 * Every change to habits and entries goes through here, so the app, the widget and notifications behave the same.
 * [clock] is asked each time, because the time zone can change while the app is open.
 */
class HabitStore(
    private val database: StoneitDatabase,
    private val clock: () -> Clock,
    private val dayEnd: suspend () -> LocalTime,
) {
    private val habits get() = database.habits()
    private val entries get() = database.entries()

    suspend fun addGroup(name: String): Long = habits.addGroup(name)

    suspend fun addHabit(name: String, icon: String, rule: Rule, groupId: Long? = null, cue: String? = null): Long {
        val clock = clock()
        val habit = Habit(
            name = name,
            icon = icon,
            groupId = groupId,
            kind = HabitKind.GOAL, // Set from the rule when it is saved.
            cue = cue,
            position = 0, // Goes last when it is saved.
            state = HabitState.ACTIVE,
            createdAt = clock.instant(),
        )
        return habits.addHabit(habit, rule, habitToday(clock, dayEnd()))
    }

    suspend fun changeRule(habitId: Long, rule: Rule) =
        habits.changeRule(habitId, rule, habitToday(clock(), dayEnd()))

    suspend fun setState(habitId: Long, state: HabitState) = habits.setState(habitId, state)

    /** Saves an entry with the time it is now. */
    suspend fun record(habitId: Long, source: EntrySource): Long {
        val at = OffsetDateTime.now(clock())
        val now = at.toInstant()
        return entries.insert(
            Entry(
                habitId = habitId,
                instant = now,
                offsetSeconds = at.offset.totalSeconds,
                habitDay = habitDay(at, dayEnd()),
                note = null,
                source = source,
                createdAt = now,
                changedAt = now,
                removedAt = null,
            ),
        )
    }

    /** Works out the day again from the new time. */
    suspend fun moveEntry(id: Long, at: OffsetDateTime) =
        entries.move(id, at.toInstant(), at.offset.totalSeconds, habitDay(at, dayEnd()), clock().instant())

    suspend fun setNote(id: Long, note: String) =
        entries.setNote(id, note.trim().ifEmpty { null }, clock().instant())

    /** The entry stops counting, and can be put back for 30 days. */
    suspend fun removeEntry(id: Long) = entries.remove(id, clock().instant())

    suspend fun putBackEntry(id: Long) = entries.putBack(id)

    /** Deletes for good what was removed 30 days ago or earlier. Returns how many entries. */
    suspend fun deleteOldRemovedEntries(): Int = entries.deleteRemoved(clock().instant() - KEEP_REMOVED)

    private companion object {
        val KEEP_REMOVED: Duration = Duration.ofDays(30)
    }
}

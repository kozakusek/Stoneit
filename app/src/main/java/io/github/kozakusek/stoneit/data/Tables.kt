package io.github.kozakusek.stoneit.data

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import io.github.kozakusek.stoneit.schedule.Rule
import io.github.kozakusek.stoneit.schedule.Schedule
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset

// Only events are stored. Counts, goals and charts are worked out from them.

enum class HabitKind { GOAL, LIMIT }

enum class HabitState { ACTIVE, TRYING_ALONE, ON_ITS_OWN, ARCHIVED }

enum class EntrySource { APP, WIDGET, NOTIFICATION }

@Entity(tableName = "habit_group")
data class Group(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val position: Int,
)

@Entity(
    tableName = "habit",
    foreignKeys = [
        ForeignKey(Group::class, ["id"], ["groupId"], onDelete = ForeignKey.SET_NULL),
    ],
    indices = [Index("groupId")],
)
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String,
    val groupId: Long?,
    val kind: HabitKind,
    /** What it comes right after, such as "breakfast". */
    val cue: String?,
    val position: Int,
    val state: HabitState,
    val createdAt: Instant,
)

@Entity(
    tableName = "schedule",
    foreignKeys = [
        ForeignKey(Habit::class, ["id"], ["habitId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("habitId")],
)
data class HabitSchedule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val rule: Rule,
    val startDate: LocalDate,
    /** The last day it applied, or null while it is in use. */
    val endDate: LocalDate?,
) {
    fun toSchedule() = Schedule(rule, startDate, endDate)
}

@Entity(
    tableName = "entry",
    foreignKeys = [
        ForeignKey(Habit::class, ["id"], ["habitId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("habitId", "habitDay"), Index("removedAt")],
)
data class Entry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val instant: Instant,
    /** Kept so that 14:20 in Warsaw still reads 14:20 in Tokyo. */
    val offsetSeconds: Int,
    /** Stored, so changing when the day ends does not move old entries. */
    val habitDay: LocalDate,
    val note: String?,
    val source: EntrySource,
    val createdAt: Instant,
    val changedAt: Instant,
    val removedAt: Instant?,
) {
    /** The time as it was where the person was. */
    val at: OffsetDateTime get() = instant.atOffset(ZoneOffset.ofTotalSeconds(offsetSeconds))
}

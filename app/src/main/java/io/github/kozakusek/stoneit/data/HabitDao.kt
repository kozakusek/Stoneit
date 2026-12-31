package io.github.kozakusek.stoneit.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import io.github.kozakusek.stoneit.schedule.Rule
import io.github.kozakusek.stoneit.schedule.isLimit
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habit_group ORDER BY position")
    fun groups(): Flow<List<Group>>

    @Query("SELECT * FROM habit ORDER BY position")
    fun habits(): Flow<List<Habit>>

    @Query("SELECT * FROM schedule ORDER BY habitId, startDate")
    fun schedules(): Flow<List<HabitSchedule>>

    @Query("SELECT * FROM schedule WHERE habitId = :habitId ORDER BY startDate")
    suspend fun schedulesOf(habitId: Long): List<HabitSchedule>

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM habit_group")
    suspend fun nextGroupPosition(): Int

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM habit")
    suspend fun nextHabitPosition(): Int

    @Insert
    suspend fun insert(group: Group): Long

    @Insert
    suspend fun insert(habit: Habit): Long

    @Insert
    suspend fun insert(schedule: HabitSchedule): Long

    @Update
    suspend fun update(schedule: HabitSchedule)

    @Delete
    suspend fun delete(schedule: HabitSchedule)

    @Query("UPDATE habit SET kind = :kind WHERE id = :habitId")
    suspend fun setKind(habitId: Long, kind: HabitKind)

    @Query("UPDATE habit SET state = :state WHERE id = :habitId")
    suspend fun setState(habitId: Long, state: HabitState)

    /** New groups and habits go last, so nothing already on the screen moves. */
    @Transaction
    suspend fun addGroup(name: String): Long = insert(Group(name = name, position = nextGroupPosition()))

    @Transaction
    suspend fun addHabit(habit: Habit, rule: Rule, today: LocalDate): Long {
        val id = insert(habit.copy(kind = rule.kind, position = nextHabitPosition()))
        insert(HabitSchedule(habitId = id, rule = rule, startDate = today, endDate = null))
        return id
    }

    /** The new rule applies from [today]. The old one is kept for the days before it. */
    @Transaction
    suspend fun changeRule(habitId: Long, rule: Rule, today: LocalDate) {
        val schedules = schedulesOf(habitId)
        val current = schedules.last()
        if (current.rule == rule) return
        val previous = schedules.dropLast(1).lastOrNull()
        when {
            current.startDate < today -> {
                update(current.copy(endDate = today.minusDays(1)))
                insert(HabitSchedule(habitId = habitId, rule = rule, startDate = today, endDate = null))
            }
            // Changed and changed back on the same day: carry on as if nothing happened.
            previous?.rule == rule && previous.endDate == current.startDate.minusDays(1) -> {
                delete(current)
                update(previous.copy(endDate = null))
            }
            else -> update(current.copy(rule = rule))
        }
        setKind(habitId, rule.kind)
    }
}

private val Rule.kind get() = if (isLimit) HabitKind.LIMIT else HabitKind.GOAL

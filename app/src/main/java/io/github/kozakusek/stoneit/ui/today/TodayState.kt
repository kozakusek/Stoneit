package io.github.kozakusek.stoneit.ui.today

import io.github.kozakusek.stoneit.data.DoneDay
import io.github.kozakusek.stoneit.data.Entry
import io.github.kozakusek.stoneit.data.Group
import io.github.kozakusek.stoneit.data.Habit
import io.github.kozakusek.stoneit.data.HabitKind
import io.github.kozakusek.stoneit.data.HabitSchedule
import io.github.kozakusek.stoneit.data.HabitState
import io.github.kozakusek.stoneit.schedule.Period
import io.github.kozakusek.stoneit.schedule.Progress
import io.github.kozakusek.stoneit.schedule.Rule
import io.github.kozakusek.stoneit.schedule.period
import io.github.kozakusek.stoneit.schedule.progressOn
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime

// Everything Today shows, worked out from the stored entries. Plain Kotlin, so it can be tested without a phone.

data class TodayState(
    val date: LocalDate,
    val groups: List<RowGroup>,
    /** Goals recorded today, out of [counted]. */
    val recorded: Int,
    /** Goals with something planned today. Limits are never counted. */
    val counted: Int,
    /** Includes removed entries, in order of time. */
    val entries: List<RecordedEntry>,
)

/** [name] is null for habits without a group. */
data class RowGroup(val name: String?, val rows: List<HabitRow>)

data class HabitRow(
    val id: Long,
    val name: String,
    val icon: String,
    val isLimit: Boolean,
    val done: Int,
    /** 0 when nothing is planned today, or for a limit of zero. */
    val target: Int,
    val status: RowStatus,
) {
    val isGoalMet: Boolean get() = !isLimit && target > 0 && done >= target

    /** One stone or block for each time, filled when done. A number too large to draw gets a single one. */
    val marks: List<Boolean>
        get() = when {
            target > MAX_MARKS -> listOf(done >= target)
            target > 0 -> List(target) { it < done }
            else -> List(done.coerceAtMost(MAX_MARKS)) { true }
        }

    /** The mark that the latest recording filled. May point past the last one, when more was recorded. */
    val newestMark: Int get() = if (target > MAX_MARKS) done - target else done - 1

    private companion object {
        const val MAX_MARKS = 12
    }
}

/** The line under a habit's name. */
sealed interface RowStatus {
    data class NextAt(val time: LocalTime) : RowStatus
    data class RightAfter(val cue: String) : RowStatus
    data class Counted(val done: Int, val target: Int, val per: Period) : RowStatus
    data object DoneToday : RowStatus
    data class AllTimesDone(val times: Int) : RowStatus
    data class GoalMet(val done: Int, val per: Period) : RowStatus
    data class WithinLimit(val done: Int, val limit: Int, val per: Period) : RowStatus
    data class LimitIs(val done: Int, val limit: Int, val per: Period) : RowStatus
    data object NothingPlanned : RowStatus
    data class Unplanned(val done: Int) : RowStatus
}

data class RecordedEntry(
    val id: Long,
    val name: String,
    val at: OffsetDateTime,
    val note: String?,
    val isRemoved: Boolean,
)

fun todayState(
    date: LocalDate,
    groups: List<Group>,
    habits: List<Habit>,
    schedules: List<HabitSchedule>,
    done: List<DoneDay>,
    entries: List<Entry>,
    weekStart: DayOfWeek,
): TodayState {
    val schedulesOf = schedules.groupBy({ it.habitId }, { it.toSchedule() })
    val daysOf = done.groupBy({ it.habitId }, { it.habitDay })
    var recorded = 0
    var counted = 0
    val rowsOf = habits.filter { it.state == HabitState.ACTIVE }.groupBy({ it.groupId }) { habit ->
        val days = daysOf[habit.id].orEmpty()
        val itsSchedules = schedulesOf[habit.id].orEmpty()
        val rule = itsSchedules.find { it.appliesOn(date) }?.rule
        val progress = progressOn(date, itsSchedules, days, weekStart)
            ?: Progress(date, date, days.count { it == date }, target = 0, isLimit = habit.kind == HabitKind.LIMIT)
        val isRecorded = date in days
        // A weekly goal met on an earlier day has nothing left to ask for today.
        if (!progress.isLimit && progress.target > 0 && (progress.isDue || isRecorded)) {
            counted++
            if (isRecorded) recorded++
        }
        HabitRow(
            id = habit.id,
            name = habit.name,
            icon = habit.icon,
            isLimit = progress.isLimit,
            done = progress.done,
            target = progress.target,
            status = rowStatus(rule, progress, habit.cue),
        )
    }
    val names = habits.associate { it.id to it.name }
    return TodayState(
        date = date,
        groups = listOfNotNull(rowsOf[null]?.let { RowGroup(null, it) }) +
            groups.mapNotNull { group -> rowsOf[group.id]?.let { RowGroup(group.name, it) } },
        recorded = recorded,
        counted = counted,
        entries = entries.map {
            RecordedEntry(it.id, names[it.habitId].orEmpty(), it.at, it.note, isRemoved = it.removedAt != null)
        },
    )
}

private fun rowStatus(rule: Rule?, progress: Progress, cue: String?): RowStatus {
    val done = progress.done
    val target = progress.target
    val per = rule?.period ?: Period.DAY
    return when {
        rule is Rule.AtMost ->
            if (target > 0 && done <= target) {
                RowStatus.WithinLimit(done, target, per)
            } else {
                RowStatus.LimitIs(done, target, per)
            }
        target == 0 -> if (done == 0) RowStatus.NothingPlanned else RowStatus.Unplanned(done)
        done > target -> RowStatus.GoalMet(done, per)
        done == target -> when {
            per == Period.DAY && target == 1 -> RowStatus.DoneToday
            rule is Rule.SetTimes -> RowStatus.AllTimesDone(target)
            else -> RowStatus.GoalMet(done, per)
        }
        rule is Rule.SetTimes -> RowStatus.NextAt(rule.times.sorted()[done])
        cue != null && per == Period.DAY && target == 1 -> RowStatus.RightAfter(cue)
        else -> RowStatus.Counted(done, target, per)
    }
}

/** The pile at the top of Today: [placed] of its [stones] are filled. */
data class Pile(val stones: Int, val placed: Int)

fun pileOf(recorded: Int, counted: Int): Pile = when {
    counted <= MAX_STONES -> Pile(counted, recorded)
    recorded == 0 -> Pile(MAX_STONES, 0)
    else -> Pile(MAX_STONES, (recorded * MAX_STONES / counted).coerceAtLeast(1))
}

const val MAX_STONES = 5

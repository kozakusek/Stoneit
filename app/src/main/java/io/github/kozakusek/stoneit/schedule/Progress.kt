package io.github.kozakusek.stoneit.schedule

import java.time.DayOfWeek
import java.time.LocalDate
import java.util.TreeMap

/**
 * What was recorded from [from] to [to], both included, against what was planned.
 * [target] is 0 when nothing was planned, or for a limit of zero.
 */
data class Progress(
    val from: LocalDate,
    val to: LocalDate,
    val done: Int,
    val target: Int,
    val isLimit: Boolean,
) {
    /** A goal is met from its number up, a limit up to its number. */
    val isMet: Boolean get() = if (isLimit) done <= target else done >= target

    /** Something is still left to do. Never true for a limit. */
    val isDue: Boolean get() = !isLimit && done < target
}

/**
 * Progress in the day, week or month that contains [date], under the rule that applies on [date].
 * [done] holds the day of every recording that was not removed, once per recording.
 * Null when no schedule applies.
 */
fun progressOn(
    date: LocalDate,
    schedules: List<Schedule>,
    done: Collection<LocalDate>,
    weekStart: DayOfWeek,
): Progress? {
    val schedule = schedules.find { it.appliesOn(date) } ?: return null
    return schedule.progress(date, done, countByDay(done), weekStart)
}

/**
 * Every finished day, week or month that can be judged, oldest first within each schedule.
 *
 * A period belongs to the schedule that applied on its last day, so a changed rule judges the week it was
 * changed in and earlier weeks keep theirs. Periods that began before the habit did are left out, and so are
 * days with nothing planned. [Rule.AfterLast] has no fixed days, so there is nothing to judge.
 */
fun finishedPeriods(
    schedules: List<Schedule>,
    done: Collection<LocalDate>,
    today: LocalDate,
    weekStart: DayOfWeek,
): List<Progress> {
    val habitStart = schedules.minOfOrNull { it.start } ?: return emptyList()
    val counts = countByDay(done)
    return schedules.sortedBy { it.start }.filter { it.rule !is Rule.AfterLast }.flatMap { schedule ->
        val per = schedule.rule.period
        val lastDay = minOf(schedule.end ?: today.minusDays(1), today.minusDays(1))
        generateSequence(schedule.start.startOf(per, weekStart)) { it.endOf(per, weekStart).plusDays(1) }
            .takeWhile { it.endOf(per, weekStart) <= lastDay }
            .filter { it >= habitStart }
            .map { schedule.progress(it.endOf(per, weekStart), done, counts, weekStart) }
            .filter { it.isLimit || it.target > 0 }
            .toList()
    }
}

private fun Schedule.progress(
    date: LocalDate,
    done: Collection<LocalDate>,
    counts: TreeMap<LocalDate, Int>,
    weekStart: DayOfWeek,
): Progress {
    val from = date.startOf(rule.period, weekStart)
    val to = date.endOf(rule.period, weekStart)
    return Progress(
        from = from,
        to = to,
        done = counts.subMap(from, true, to, true).values.sum(),
        target = if (isPlannedOn(date, done)) rule.target else 0,
        isLimit = rule.isLimit,
    )
}

val Rule.isLimit: Boolean get() = this is Rule.AtMost

/** The stretch of time in which recordings are counted together. */
private val Rule.period: Period
    get() = when (this) {
        is Rule.AtLeast -> per
        is Rule.AtMost -> per
        else -> Period.DAY
    }

private val Rule.target: Int
    get() = when (this) {
        is Rule.SetTimes -> times.size
        is Rule.AtLeast -> amount
        is Rule.AtMost -> amount
        else -> 1
    }

private fun countByDay(done: Collection<LocalDate>): TreeMap<LocalDate, Int> =
    done.groupingBy { it }.eachCountTo(TreeMap())

private fun LocalDate.startOf(period: Period, weekStart: DayOfWeek): LocalDate = when (period) {
    Period.DAY -> this
    Period.WEEK -> startOfWeek(weekStart)
    Period.MONTH -> withDayOfMonth(1)
}

private fun LocalDate.endOf(period: Period, weekStart: DayOfWeek): LocalDate = when (period) {
    Period.DAY -> this
    Period.WEEK -> startOfWeek(weekStart).plusDays(6)
    Period.MONTH -> withDayOfMonth(lengthOfMonth())
}

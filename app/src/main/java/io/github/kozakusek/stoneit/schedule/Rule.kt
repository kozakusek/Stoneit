package io.github.kozakusek.stoneit.schedule

import java.time.DayOfWeek
import java.time.LocalTime

// This package is plain Kotlin: no Android imports, and the clock and time zone are always passed in.

enum class Period { DAY, WEEK, MONTH }

enum class StepUnit { DAYS, WEEKS, MONTHS }

enum class WeekInMonth { FIRST, SECOND, THIRD, FOURTH, LAST }

/** How often a habit is meant to happen. */
sealed interface Rule {
    /** One recording for each time, on the chosen days. */
    data class SetTimes(val times: Set<LocalTime>, val days: Set<DayOfWeek>) : Rule {
        init {
            require(times.isNotEmpty()) { "At least one time is needed" }
            require(days.isNotEmpty()) { "At least one day is needed" }
        }
    }

    data class AtLeast(val amount: Int, val per: Period) : Rule {
        init {
            require(amount >= 1) { "A goal is at least 1" }
        }
    }

    /** A limit. Zero is allowed, for stopping completely. */
    data class AtMost(val amount: Int, val per: Period) : Rule {
        init {
            require(amount >= 0) { "A limit cannot be below 0" }
        }
    }

    /** Due this many days after the last recording, and from then on until it is recorded. */
    data class AfterLast(val days: Int) : Rule {
        init {
            require(days >= 1) { "At least 1 day to wait" }
        }
    }

    /** Counted from the start date. */
    data class Every(val amount: Int, val unit: StepUnit) : Rule {
        init {
            require(amount >= 1) { "Every 1 or more" }
        }
    }

    /** A date a month does not have moves to its last day. */
    data class MonthDates(val dates: Set<Int>, val lastDay: Boolean = false) : Rule {
        init {
            require(dates.isNotEmpty() || lastDay) { "At least one date is needed" }
            require(dates.all { it in 1..31 }) { "Dates are 1 to 31" }
        }
    }

    data class MonthWeekday(val week: WeekInMonth, val day: DayOfWeek) : Rule

    /** Starts with the days on, from the start date. */
    data class OnOff(val on: Int, val off: Int) : Rule {
        init {
            require(on >= 1 && off >= 1) { "At least 1 day on and 1 day off" }
        }
    }

    /**
     * Week A is the calendar week that contains the start date.
     * [weekStart] is kept with the rule, so changing that setting later does not move the pattern.
     */
    data class TwoWeeks(val weekA: Set<DayOfWeek>, val weekB: Set<DayOfWeek>, val weekStart: DayOfWeek) : Rule {
        init {
            require(weekA.isNotEmpty() || weekB.isNotEmpty()) { "At least one day is needed" }
        }
    }
}

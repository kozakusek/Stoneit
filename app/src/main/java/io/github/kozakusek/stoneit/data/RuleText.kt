package io.github.kozakusek.stoneit.data

import io.github.kozakusek.stoneit.schedule.Period
import io.github.kozakusek.stoneit.schedule.Rule
import io.github.kozakusek.stoneit.schedule.StepUnit
import io.github.kozakusek.stoneit.schedule.WeekInMonth
import java.time.DayOfWeek
import java.time.LocalTime

// Rules are stored as short texts such as "at_least 3 week". Days are 1 for Monday to 7 for Sunday,
// and "-" stands for nothing. These texts are in people's databases, so changing one needs an upgrade.

private const val NONE = "-"

fun Rule.toText(): String = when (this) {
    is Rule.SetTimes -> "set_times ${times.sorted().joinToString(",")} ${days.toText()}"
    is Rule.AtLeast -> "at_least $amount ${per.toText()}"
    is Rule.AtMost -> "at_most $amount ${per.toText()}"
    is Rule.AfterLast -> "after_last $days"
    is Rule.Every -> "every $amount ${unit.toText()}"
    is Rule.MonthDates -> "month_dates ${dates.sorted().joinToString(",").ifEmpty { NONE }} ${if (lastDay) "last" else NONE}"
    is Rule.MonthWeekday -> "month_weekday ${week.toText()} ${day.value}"
    is Rule.OnOff -> "on_off $on $off"
    is Rule.TwoWeeks -> "two_weeks ${weekA.toText()} ${weekB.toText()} ${weekStart.value}"
}

fun ruleFromText(text: String): Rule {
    val parts = text.split(" ")
    return when (parts[0]) {
        "set_times" -> Rule.SetTimes(parts[1].list().map(LocalTime::parse).toSet(), parts[2].days())
        "at_least" -> Rule.AtLeast(parts[1].toInt(), parts[2].toEnum<Period>())
        "at_most" -> Rule.AtMost(parts[1].toInt(), parts[2].toEnum<Period>())
        "after_last" -> Rule.AfterLast(parts[1].toInt())
        "every" -> Rule.Every(parts[1].toInt(), parts[2].toEnum<StepUnit>())
        "month_dates" -> Rule.MonthDates(parts[1].list().map(String::toInt).toSet(), lastDay = parts[2] == "last")
        "month_weekday" -> Rule.MonthWeekday(parts[1].toEnum<WeekInMonth>(), DayOfWeek.of(parts[2].toInt()))
        "on_off" -> Rule.OnOff(parts[1].toInt(), parts[2].toInt())
        "two_weeks" -> Rule.TwoWeeks(parts[1].days(), parts[2].days(), DayOfWeek.of(parts[3].toInt()))
        else -> throw IllegalArgumentException("Unknown rule: $text")
    }
}

private fun Enum<*>.toText() = name.lowercase()

private inline fun <reified T : Enum<T>> String.toEnum(): T = enumValueOf(uppercase())

private fun Set<DayOfWeek>.toText() = sorted().joinToString(",") { it.value.toString() }.ifEmpty { NONE }

private fun String.days() = list().map { DayOfWeek.of(it.toInt()) }.toSet()

private fun String.list() = if (this == NONE) emptyList() else split(",")

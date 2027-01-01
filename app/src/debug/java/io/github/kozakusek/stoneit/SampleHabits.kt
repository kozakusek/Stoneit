package io.github.kozakusek.stoneit

import io.github.kozakusek.stoneit.data.HabitStore
import io.github.kozakusek.stoneit.data.StoneitDatabase
import io.github.kozakusek.stoneit.schedule.Period
import io.github.kozakusek.stoneit.schedule.Rule
import java.time.DayOfWeek
import java.time.LocalTime
import kotlinx.coroutines.flow.first

/** Gives debug builds something to record while there is no screen for adding habits. */
suspend fun addSampleHabits(database: StoneitDatabase, store: HabitStore) {
    if (database.habits().habits().first().isNotEmpty()) return
    val morning = store.addGroup("Morning")
    val body = store.addGroup("Body")
    val lessOf = store.addGroup("Less of")
    val eightAndEight = Rule.SetTimes(setOf(LocalTime.of(8, 0), LocalTime.of(20, 0)), DayOfWeek.entries.toSet())
    store.addHabit("Vitamins", "pill", eightAndEight, morning)
    store.addHabit("Stretch", "stretch", Rule.AtLeast(1, Period.DAY), morning, cue = "waking")
    store.addHabit("Water", "glass", Rule.AtLeast(6, Period.DAY), body)
    store.addHabit("Walk", "boot", Rule.AtLeast(3, Period.WEEK), body)
    store.addHabit("Coffee", "cup", Rule.AtMost(3, Period.DAY), lessOf)
}

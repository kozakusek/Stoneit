package io.github.kozakusek.stoneit

import io.github.kozakusek.stoneit.data.HabitStore
import io.github.kozakusek.stoneit.data.StoneitDatabase

/** The released app starts empty. */
@Suppress("UNUSED_PARAMETER", "RedundantSuspendModifier")
suspend fun addSampleHabits(database: StoneitDatabase, store: HabitStore) = Unit

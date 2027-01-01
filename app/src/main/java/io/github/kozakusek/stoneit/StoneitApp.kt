package io.github.kozakusek.stoneit

import android.app.Application
import io.github.kozakusek.stoneit.data.HabitStore
import io.github.kozakusek.stoneit.data.StoneitDatabase
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Holds the one database and store that every part of the app shares. */
class StoneitApp : Application() {
    val database by lazy { StoneitDatabase.open(this) }
    val clock: () -> Clock = { Clock.systemDefaultZone() }
    val store by lazy { HabitStore(database, clock, dayEnd) }

    // These two become settings when they have a screen.
    val dayEnd: suspend () -> LocalTime = { LocalTime.MIDNIGHT }
    val weekStart: DayOfWeek = DayOfWeek.MONDAY

    /** Runs once, when the app is first opened. */
    val housekeeping: Job by lazy {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            store.deleteOldRemovedEntries()
            addSampleHabits(database, store)
        }
    }
}

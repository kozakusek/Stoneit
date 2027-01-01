package io.github.kozakusek.stoneit.ui.today

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.kozakusek.stoneit.data.EntrySource
import io.github.kozakusek.stoneit.data.HabitStore
import io.github.kozakusek.stoneit.data.StoneitDatabase
import io.github.kozakusek.stoneit.schedule.habitToday
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Offers "Add note" and "Undo" after recording, or "Put back" after removing. */
data class Message(val entryId: Long, val name: String, val at: OffsetDateTime, val isNew: Boolean)

class TodayViewModel(
    private val database: StoneitDatabase,
    private val store: HabitStore,
    private val clock: () -> Clock,
    private val dayEnd: suspend () -> LocalTime,
    private val weekStart: DayOfWeek,
) : ViewModel() {
    private val date = MutableStateFlow<LocalDate?>(null)
    private var currentDayEnd by mutableStateOf(LocalTime.MIDNIGHT)

    /** Null until the first read is finished. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val today: StateFlow<TodayState?> = date.filterNotNull().flatMapLatest { date ->
        val habits = combine(
            database.habits().groups(),
            database.habits().habits(),
            database.habits().schedules(),
            ::Triple,
        )
        // Far enough back for the longest month and for a week that began in the month before.
        val done = database.entries().doneSince(date.minusDays(31))
        combine(habits, done, database.entries().onDay(date)) { (groups, habits, schedules), done, entries ->
            todayState(date, groups, habits, schedules, done, entries, weekStart)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var message by mutableStateOf<Message?>(null)
        private set

    var draft by mutableStateOf<EntryDraft?>(null)
        private set

    val draftDay: LocalDate? get() = draft?.day(currentDayEnd)

    var isShowingEntries by mutableStateOf(false)
        private set

    /** Removed since "Recorded today" was last left. These stay in place there with "Put back". */
    var justRemoved by mutableStateOf<Set<Long>>(emptySet())
        private set

    /** True after a tap that changes what is recorded. Without one, nothing on Today may move. */
    var isTapped by mutableStateOf(false)
        private set

    /** Called often while the app is open, so that Today changes when the day ends. */
    fun refreshToday() {
        viewModelScope.launch {
            currentDayEnd = dayEnd()
            val today = habitToday(clock(), currentDayEnd)
            if (date.value != today) {
                isTapped = false
                date.value = today
            }
        }
    }

    fun record(habit: HabitRow) {
        isTapped = true
        viewModelScope.launch {
            val id = store.record(habit.id, EntrySource.APP)
            val entry = database.entries().find(id) ?: return@launch
            message = Message(id, habit.name, entry.at, isNew = true)
        }
    }

    fun undo(message: Message) {
        this.message = null
        remove(message.entryId)
    }

    fun putBack(entryId: Long) {
        isTapped = true
        message = null
        viewModelScope.launch {
            store.putBackEntry(entryId)
            justRemoved -= entryId
        }
    }

    fun remove(entryId: Long) {
        isTapped = true
        justRemoved += entryId
        viewModelScope.launch { store.removeEntry(entryId) }
    }

    fun messageTimedOut(message: Message) {
        if (this.message == message) {
            this.message = null
            isTapped = false
        }
    }

    fun showEntries() {
        message = null
        isShowingEntries = true
    }

    fun leaveEntries() {
        isShowingEntries = false
        justRemoved = emptySet()
    }

    fun edit(entryId: Long, name: String) {
        message = null
        viewModelScope.launch {
            val entry = database.entries().find(entryId) ?: return@launch
            draft = EntryDraft(entry.id, name, entry.at, entry.habitDay, entry.note.orEmpty())
        }
    }

    fun shiftDraft(minutes: Long) {
        draft = draft?.shifted(minutes, clock())
    }

    fun setDraftMinutesAgo(minutes: Long) {
        draft = draft?.minutesAgo(minutes, clock())
    }

    /** Leaves the entry as it was. */
    fun closeDraft() {
        draft = null
    }

    fun saveDraft(note: String) {
        val draft = draft ?: return
        this.draft = null
        viewModelScope.launch {
            if (draft.isMoved) store.moveEntry(draft.id, draft.at)
            if (note != draft.savedNote) store.setNote(draft.id, note)
        }
    }

    fun removeDraft() {
        val draft = draft ?: return
        this.draft = null
        remove(draft.id)
        // "Recorded today" keeps the entry in place, so it needs no message.
        if (!isShowingEntries) message = Message(draft.id, draft.name, draft.savedAt, isNew = false)
    }
}

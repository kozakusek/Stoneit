package io.github.kozakusek.stoneit.ui.today

import io.github.kozakusek.stoneit.schedule.habitDay
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZonedDateTime

/** An entry while it is being edited. Nothing is stored until it is saved. */
data class EntryDraft(
    val id: Long,
    val name: String,
    val savedAt: OffsetDateTime,
    val savedDay: LocalDate,
    val savedNote: String,
    val at: OffsetDateTime = savedAt,
    /** The last change asked for a time later than now, and got now. */
    val isHeldAtNow: Boolean = false,
) {
    val isMoved: Boolean get() = at != savedAt

    /** The day it will count for. An entry that is not moved keeps the day it was saved with. */
    fun day(dayEnd: LocalTime): LocalDate = if (isMoved) habitDay(at, dayEnd) else savedDay

    fun shifted(minutes: Long, clock: Clock): EntryDraft {
        // Where the person still is, follow the clock change. An entry from elsewhere keeps its own time zone.
        val here = at.atZoneSameInstant(clock.zone)
        val wanted = if (here.offset == at.offset) {
            here.plusMinutes(minutes).toOffsetDateTime()
        } else {
            at.plusMinutes(minutes)
        }
        val now = OffsetDateTime.now(clock)
        val isLate = Duration.between(now, wanted) > Duration.ZERO
        return copy(at = if (isLate) now.withOffsetSameInstant(wanted.offset) else wanted, isHeldAtNow = isLate)
    }

    fun minutesAgo(minutes: Long, clock: Clock): EntryDraft =
        copy(at = ZonedDateTime.now(clock).minusMinutes(minutes).toOffsetDateTime(), isHeldAtNow = false)
}

package io.github.kozakusek.stoneit.ui.today

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EntryDraftTest {
    private fun clock(at: String, zone: String = "Europe/Warsaw") = Clock.fixed(Instant.parse(at), ZoneId.of(zone))

    private val noon = clock("2026-12-30T11:00:00Z")

    private fun draft(at: String, day: String = "2026-12-30") = OffsetDateTime.parse(at).let {
        EntryDraft(id = 1, name = "Water", savedAt = it, savedDay = LocalDate.parse(day), savedNote = "")
    }

    private fun EntryDraft.time() = at.toString()

    @Test
    fun `moves by five minutes`() {
        val draft = draft("2026-12-30T09:20+01:00")
        assertEquals("2026-12-30T09:15+01:00", draft.shifted(-5, noon).time())
        assertEquals("2026-12-30T09:25+01:00", draft.shifted(5, noon).time())
    }

    @Test
    fun `is never later than now`() {
        val capped = draft("2026-12-30T11:57+01:00").shifted(5, noon)
        assertEquals("2026-12-30T12:00+01:00", capped.time())
        assertTrue(capped.isHeldAtNow)
        assertFalse(capped.shifted(-5, noon).isHeldAtNow)
        assertFalse(draft("2026-12-30T11:55+01:00").shifted(5, noon).isHeldAtNow)
    }

    @Test
    fun `jumps to now and a while ago`() {
        val draft = draft("2026-12-30T09:20+01:00")
        assertEquals("2026-12-30T12:00+01:00", draft.minutesAgo(0, noon).time())
        assertEquals("2026-12-30T11:45+01:00", draft.minutesAgo(15, noon).time())
        assertEquals("2026-12-30T11:00+01:00", draft.minutesAgo(60, noon).time())
    }

    @Test
    fun `an hour ago just after midnight is the day before`() {
        val clock = clock("2026-12-30T23:20:00Z")
        val draft = draft("2026-12-31T00:20+01:00", day = "2026-12-31")
        assertEquals(LocalDate.parse("2026-12-31"), draft.day(LocalTime.MIDNIGHT))
        val moved = draft.minutesAgo(60, clock)
        assertEquals("2026-12-30T23:20+01:00", moved.time())
        assertEquals(LocalDate.parse("2026-12-30"), moved.day(LocalTime.MIDNIGHT))
        assertEquals(LocalDate.parse("2026-12-30"), moved.day(LocalTime.of(3, 0)))
    }

    @Test
    fun `an entry whose time is not changed keeps its day`() {
        // Recorded while the day ended at 03:00, opened after that setting changed.
        val draft = draft("2026-12-30T01:30+01:00", day = "2026-12-29")
        assertEquals(LocalDate.parse("2026-12-29"), draft.day(LocalTime.MIDNIGHT))
        assertFalse(draft.isMoved)
        assertFalse(draft.shifted(-5, noon).shifted(5, noon).isMoved)
        assertTrue(draft.shifted(-5, noon).isMoved)
    }

    @Test
    fun `an entry from another time zone keeps that zone`() {
        val draft = draft("2026-12-30T14:20+09:00")
        assertEquals("2026-12-30T14:15+09:00", draft.shifted(-5, noon).time())
        assertEquals("2026-12-30T20:00+09:00", draft("2026-12-30T19:58+09:00").shifted(5, noon).time())
    }

    @Test
    fun `times follow the clock change`() {
        // On 25 October 2026 Warsaw goes from 03:00 back to 02:00.
        val clock = clock("2026-10-25T01:02:00Z")
        assertEquals("2026-10-25T02:47+02:00", draft("2026-10-25T02:02+01:00").minutesAgo(15, clock).time())
        assertEquals("2026-10-25T02:57+02:00", draft("2026-10-25T02:02+01:00").shifted(-5, clock).time())
    }
}

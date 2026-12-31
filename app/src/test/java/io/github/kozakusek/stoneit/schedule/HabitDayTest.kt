package io.github.kozakusek.stoneit.schedule

import java.time.Clock
import java.time.Instant
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class HabitDayTest {
    private val three = LocalTime.of(3, 0)

    private fun day(at: String, dayEnd: LocalTime) = habitDay(OffsetDateTime.parse(at), dayEnd).toString()

    @Test
    fun `the day changes at midnight unless set otherwise`() {
        assertEquals("2026-12-30", day("2026-12-30T23:59+01:00", LocalTime.MIDNIGHT))
        assertEquals("2026-12-31", day("2026-12-31T00:00+01:00", LocalTime.MIDNIGHT))
    }

    @Test
    fun `a late day end keeps the night with the day before`() {
        assertEquals("2026-12-30", day("2026-12-31T01:30+01:00", three))
        assertEquals("2026-12-30", day("2026-12-31T02:59:59+01:00", three))
        assertEquals("2026-12-31", day("2026-12-31T03:00+01:00", three))
    }

    @Test
    fun `the day is where the person was`() {
        assertEquals("2026-12-31", day("2026-12-31T06:30+09:00", LocalTime.MIDNIGHT))
        assertEquals("2026-12-30", day("2026-12-30T22:30+01:00", LocalTime.MIDNIGHT))
    }

    @Test
    fun `an hour that happens twice belongs to the same day both times`() {
        val warsaw = ZoneId.of("Europe/Warsaw")
        listOf("2026-10-25T00:30:00Z", "2026-10-25T01:30:00Z").forEach { instant ->
            val local = Instant.parse(instant).atZone(warsaw).toOffsetDateTime()
            assertEquals(LocalTime.of(2, 30), local.toLocalTime())
            assertEquals("2026-10-24", habitDay(local, three).toString())
        }
    }

    @Test
    fun `an hour that is skipped in spring still ends the day`() {
        val warsaw = ZoneId.of("Europe/Warsaw")
        fun at(instant: String) = habitDay(Instant.parse(instant).atZone(warsaw).toOffsetDateTime(), LocalTime.of(2, 30)).toString()
        assertEquals("2026-03-28", at("2026-03-29T00:59:00Z"))
        assertEquals("2026-03-29", at("2026-03-29T01:00:00Z"))
    }

    @Test
    fun `today follows the clock it is given`() {
        val clock = Clock.fixed(Instant.parse("2026-12-31T00:30:00Z"), ZoneId.of("Europe/Warsaw"))
        assertEquals("2026-12-30", habitToday(clock, three).toString())
        assertEquals("2026-12-31", habitToday(clock, LocalTime.MIDNIGHT).toString())
    }

    @Test
    fun `a day cannot end in the afternoon`() {
        assertThrows(IllegalArgumentException::class.java) { day("2026-12-31T01:30+01:00", LocalTime.of(13, 0)) }
    }
}

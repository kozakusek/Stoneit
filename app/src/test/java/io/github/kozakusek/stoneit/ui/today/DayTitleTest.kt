package io.github.kozakusek.stoneit.ui.today

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class DayTitleTest {
    private val lateEvening = Instant.parse("2026-12-30T22:30:00Z")

    private fun titleIn(zone: String, language: String) =
        dayTitle(LocalDate.now(Clock.fixed(lateEvening, ZoneId.of(zone))), Locale.forLanguageTag(language))

    @Test
    fun `names the day in English`() = assertEquals("Wednesday", titleIn("Europe/Warsaw", "en"))

    @Test
    fun `names the day in Polish with a capital letter`() = assertEquals("Środa", titleIn("Europe/Warsaw", "pl"))

    @Test
    fun `uses the day where the person is`() = assertEquals("Thursday", titleIn("Asia/Tokyo", "en"))
}

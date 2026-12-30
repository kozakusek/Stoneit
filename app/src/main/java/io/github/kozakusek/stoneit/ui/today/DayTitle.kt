package io.github.kozakusek.stoneit.ui.today

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** The name of the day, starting with a capital letter in every language. */
fun dayTitle(date: LocalDate, locale: Locale): String =
    date.dayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, locale)
        .replaceFirstChar { it.titlecase(locale) }

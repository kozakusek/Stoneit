package io.github.kozakusek.stoneit.ui

import android.content.Context
import android.text.format.DateFormat
import java.time.format.DateTimeFormatter

/** Hours and minutes in the phone's own 12 or 24 hour style. */
fun timeFormat(context: Context): DateTimeFormatter {
    val locale = context.resources.configuration.locales[0]
    val parts = if (DateFormat.is24HourFormat(context)) "Hm" else "hma"
    return DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, parts), locale)
}

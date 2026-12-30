package io.github.kozakusek.stoneit.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.kozakusek.stoneit.R

@OptIn(ExperimentalTextApi::class)
private fun variableFont(resource: Int, weight: FontWeight) = Font(
    resId = resource,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

private val Atkinson = FontFamily(
    variableFont(R.font.atkinson_hyperlegible_next, FontWeight.Normal),
    variableFont(R.font.atkinson_hyperlegible_next, FontWeight.SemiBold),
    variableFont(R.font.atkinson_hyperlegible_next, FontWeight.Bold),
)

private val Shantell = FontFamily(
    variableFont(R.font.shantell_sans, FontWeight.SemiBold),
    variableFont(R.font.shantell_sans, FontWeight.Bold),
)

@Immutable
data class StoneitTextStyles(
    val mainTitle: TextStyle,
    val pageTitle: TextStyle,
    val group: TextStyle,
    val rowName: TextStyle,
    val body: TextStyle,
    val button: TextStyle,
    val small: TextStyle,
)

/** With [plainHeadings] on, headings use the same face as the rest of the app. */
fun stoneitTextStyles(plainHeadings: Boolean): StoneitTextStyles {
    val heading = TextStyle(
        fontFamily = if (plainHeadings) Atkinson else Shantell,
        letterSpacing = (-0.01).em,
    )
    val reading = TextStyle(fontFamily = Atkinson, lineHeight = 1.35.em)
    return StoneitTextStyles(
        mainTitle = heading.copy(fontSize = 38.sp, lineHeight = 1.1.em, fontWeight = FontWeight.Bold),
        pageTitle = heading.copy(fontSize = 28.sp, lineHeight = 1.2.em, fontWeight = FontWeight.Bold),
        group = heading.copy(fontSize = 20.sp, lineHeight = 1.3.em, fontWeight = FontWeight.SemiBold),
        rowName = reading.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
        body = reading.copy(fontSize = 16.sp),
        button = reading.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
        small = reading.copy(fontSize = 15.sp),
    )
}

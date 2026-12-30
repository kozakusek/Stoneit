package io.github.kozakusek.stoneit.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastTest {
    @Test
    fun `text is readable in light`() = check(LightColors)

    @Test
    fun `text is readable in dark`() = check(DarkColors)

    /** 4.5 to 1 is the WCAG AA minimum for normal text. */
    private fun check(colors: StoneitColors) = with(colors) {
        val pairs = mapOf(
            "text on background" to (text to background),
            "text on panel" to (text to panel),
            "secondary text on background" to (secondaryText to background),
            "secondary text on panel" to (secondaryText to panel),
            "text on goal" to (onGoal to goal),
            "text on limit" to (onLimit to limit),
            "text on quiet goal" to (text to quietGoal),
            "text on quiet limit" to (text to quietLimit),
        )
        pairs.forEach { (name, pair) ->
            val ratio = contrast(pair.first, pair.second)
            assertTrue("$name is $ratio to 1", ratio >= 4.5f)
        }
    }

    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }
}

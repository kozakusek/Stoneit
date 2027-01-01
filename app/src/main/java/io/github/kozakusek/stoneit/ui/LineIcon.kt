package io.github.kozakusek.stoneit.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp

/** Hand-drawn lines on a 24 by 24 grid, with a soft [fill] behind habit icons. */
class LineIcon(val lines: String, val fill: String? = null)

object LineIcons {
    val plus = LineIcon("M12.1 5.4c-.2 4.4.1 8.8-.1 13.2M5.4 12.1c4.4-.2 8.8.1 13.2-.1")
    val tick = LineIcon("M5 12.8c1.5 1.2 2.9 2.6 4.3 4.2 2.8-3.6 5.9-6.7 9.7-9.8")
    val back = LineIcon("M15.2 5.1c-2.4 2.2-4.7 4.5-7 7 2.3 2.2 4.6 4.5 6.9 6.9")
    val close = LineIcon("M6.2 5.9c3.7 4 7.5 7.9 11.7 11.9M18 6.1C14 9.9 10.1 13.8 6 18.1")
    val pencil = LineIcon(
        "M4.2 20.1c.2-1.7.5-3 1.1-4.3C8.7 12 12.5 8.2 16.4 4.3c1.5-.2 2.9 1.3 3.2 2.9-3.7 4.2-7.4 7.9-11.2 11.7" +
            "-1.4.5-2.7.9-4.2 1.2M14.3 6.7c1 .8 1.9 1.7 2.7 2.8",
    )

    /** The habit icons by the name stored with the habit. An unknown name shows a plain stone. */
    fun habit(name: String): LineIcon = habits[name] ?: stone

    private val stone = LineIcon(
        "M4 13.5c-.3-4 3.2-7.2 8.2-7.2 4.8 0 8.1 3 7.8 6.8-.3 3.6-3.5 5.2-8 5.2-4.6 0-7.7-1.5-8-4.8z",
        "M6 14.5c-.3-3.5 3-6 7.2-6 4 0 6.9 2.3 6.6 5.3-.4 2.9-3.2 4.3-7 4.3-3.8 0-6.6-1.1-6.8-3.6z",
    )

    private val habits = mapOf(
        "pill" to LineIcon(
            "M6.2 13.4c2.5-2.6 4.9-5 7.4-7.4 1.7-1.5 4.4-1.5 6 .3 1.6 1.8 1.5 4.2-.1 5.8-2.4 2.5-4.8 4.9-7.3 7.3" +
                "-1.7 1.7-4.5 1.7-6.1.1-1.4-1.5-1.5-3.7-.5-5.4M9.9 9.9c1.8 1.5 3.8 3.5 5.6 5.7",
            "M7.7 14.6l4-3.8 5.7 5.9-3.9 3.8c-1.8 1.6-4.4 1.5-5.9-.1-1.5-1.6-1.5-4.2.1-5.8z",
        ),
        "stretch" to LineIcon(
            "M13 6.2c-1.3-1.3.2-3.5 1.9-2.9 1.9.8 1.2 3.5-.8 3.4M12 9.5c-1.3 2-1.9 3.8-2 6M12 9.5c-2-.2-3.5-1.6-4.3-3.7" +
                "M12 9.5c2.2.5 4.4 0 6.5-1.6M10 15.5c-1.2 1.9-2.6 3.5-4.5 4.9M10 15.5c2 1.1 3.4 2.9 4.2 5.3",
            "M8 13c-.5-4 2.7-6.8 6.5-6.5 4 .3 6.7 3 6.3 6.8-.4 3.6-3.3 5.9-6.8 5.5C10.6 18.5 8.3 16.5 8 13z",
        ),
        "glass" to LineIcon(
            "M6.3 4.5c.4 5.4.9 10 1.7 15.2 2.7.5 5.4.5 8.2-.1.7-4.9 1.2-9.8 1.5-15M6.8 10.2c1.9-1.1 3.4.9 5.2.2" +
                " 1.9-.8 3.2-.9 4.6-.2",
            "M8.3 11.7c2-1 3.4.8 5 .2 1.9-.8 3.3-.8 5.2 0l-1 8.8c-2.7.6-5.3.6-8 .1z",
        ),
        "boot" to LineIcon(
            "M8.3 4.2c.3 3.8.1 6.9-.9 10.2-.6 1.8-.9 3.3-.7 5.1 4.6.3 8.9.3 13.4 0 .1-2.6-1.5-3.8-4-4.5-2-.6-2.9-1.7-3-3.5" +
                "-.1-2.5 0-4.7.3-7.2M13 8.6l-2.1.3M13.1 11.2l-2.2.5M7 17.3c4.3.4 8.3.4 12.4.1",
            "M9.8 5.7c1.5-.3 2.9-.2 4.5 0-.3 2.5-.3 4.6-.2 7.1.2 1.8 1.3 2.9 3.2 3.5 2.4.7 3.9 1.8 3.9 4.2" +
                "-4.4.3-8.5.3-12.9 0-.1-1.7.1-3.1.7-4.9.9-3.2 1-6.2.8-9.9z",
        ),
        "cup" to LineIcon(
            "M4.5 8.7c4.2-.5 8.2-.5 12.2 0-.1 3.9-.5 7.2-2.1 10.7-2.7.6-5.3.6-7.9 0C5.3 16.3 4.7 13.2 4.5 10" +
                "M16.6 10.4c2.5-.6 4.1.6 3.7 2.7-.4 2-2.3 3-4.7 2.7M8.3 6c-.9-1 .8-1.7 0-2.9M12.4 6c-.9-1 .8-1.7 0-2.9",
            "M6.2 10.3c4-.4 7.8-.4 11.6 0-.2 3.7-.6 6.9-2 10.2-2.6.5-5 .5-7.5 0-1.3-3.2-2-6.5-2.1-10.2z",
        ),
    )
}

fun pathOf(data: String): Path = PathParser().parsePathString(data).toPath()

/** Decoration only. The control around it carries the label. */
@Composable
fun LineIcon(
    icon: LineIcon,
    size: Dp,
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Float = 2f,
    fillColor: Color = Color.Transparent,
) {
    val lines = remember(icon) { pathOf(icon.lines) }
    val fill = remember(icon) { icon.fill?.let(::pathOf) }
    Canvas(modifier.size(size)) {
        scale(this.size.width / 24f, pivot = Offset.Zero) {
            fill?.let { drawPath(it, fillColor) }
            drawPath(lines, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

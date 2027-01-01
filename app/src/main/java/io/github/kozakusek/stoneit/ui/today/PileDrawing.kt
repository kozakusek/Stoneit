package io.github.kozakusek.stoneit.ui.today

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import io.github.kozakusek.stoneit.ui.SETTLE_MILLIS
import io.github.kozakusek.stoneit.ui.pathOf
import io.github.kozakusek.stoneit.ui.rememberMovement
import io.github.kozakusek.stoneit.ui.theme.StoneitTheme

/** From the bottom up, on a 120 by 110 grid: the outline of each stone and the lines on it. */
private val Stones = listOf(
    "M9 97c-3-6 1-13 10-15 13-4 30-3 46-4 14-1 30 0 40 5 7 4 8 11 3 15-8 6-22 5-36 6-17 0-34 2-49-1-7-1-12-3-14-6z" to
        "M24 91c10-2 19-1 27-2M70 96c9 0 17-2 24-1M60 85l16-1",
    "M22 74c-2-7 5-13 15-14 14-2 28-3 41 0 10 2 18 6 17 12-1 5-9 6-19 6-14 1-27 1-39 1-8 0-13-1-15-5z" to
        "M37 69c8-2 14-1 20-2M66 73l13-1",
    "M31 54c-2-7 4-12 13-13 11-1 25-1 33 4 5 4 6 9 1 11-7 3-16 1-25 2-9 0-20 2-22-4z" to
        "M46 50c6-1 10 0 15-1",
    "M42 36c-2-6 3-11 10-12 8-1 17 0 21 5 3 5 1 8-5 9-8 1-24 3-26-2z" to
        "M52 32c4-1 7 0 10 0",
    "M49 18c-2-6 2-11 8-12 7-1 12 3 12 8s-4 8-10 8c-4 0-9 0-10-4z" to null,
)

/** Decoration only: the line "3 of 5 recorded" says the same in words. */
@Composable
fun PileDrawing(pile: Pile, isTapped: Boolean, modifier: Modifier = Modifier) {
    val colors = StoneitTheme.colors
    val stones = remember { Stones.map { (outline, lines) -> pathOf(outline) to lines?.let(::pathOf) } }
    var shown by rememberSaveable { mutableIntStateOf(pile.placed) }
    val settle = rememberMovement(pile.placed, moves = isTapped && pile.placed > shown, SETTLE_MILLIS)
    LaunchedEffect(pile.placed) { shown = pile.placed }
    val hollow = remember {
        Stroke(1.3f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 4f, 26f, 5f)))
    }
    Canvas(modifier.size(142.dp, 130.dp)) {
        scale(size.width / 120f, pivot = Offset.Zero) {
            stones.take(pile.stones).forEachIndexed { index, (outline, lines) ->
                if (index >= pile.placed) {
                    drawPath(outline, colors.secondaryText, style = hollow)
                } else {
                    val progress = if (index == pile.placed - 1) settle.value else 1f
                    val alpha = settleAlpha(progress)
                    translate(top = -14f * (1f - progress)) {
                        drawPath(outline, colors.goal, alpha)
                        lines?.let {
                            drawPath(it, colors.background, 0.6f * alpha, Stroke(1.5f, cap = StrokeCap.Round))
                        }
                    }
                }
            }
        }
    }
}

/** A settling stone is never fully gone, so the eye can follow it down. */
internal fun settleAlpha(progress: Float): Float = 0.2f + 0.8f * progress

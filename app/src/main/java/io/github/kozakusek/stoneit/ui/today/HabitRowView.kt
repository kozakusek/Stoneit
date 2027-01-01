package io.github.kozakusek.stoneit.ui.today

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.kozakusek.stoneit.R
import io.github.kozakusek.stoneit.ui.FILL_MILLIS
import io.github.kozakusek.stoneit.ui.LineIcon
import io.github.kozakusek.stoneit.ui.LineIcons
import io.github.kozakusek.stoneit.ui.SETTLE_MILLIS
import io.github.kozakusek.stoneit.ui.rememberMovement
import io.github.kozakusek.stoneit.ui.theme.StoneitShapes
import io.github.kozakusek.stoneit.ui.theme.StoneitTheme
import io.github.kozakusek.stoneit.ui.theme.UnevenShape

/** One habit. [position] only picks the shape of the record button. */
@Composable
fun HabitRowView(row: HabitRow, position: Int, isTapped: Boolean, onRecord: () -> Unit, modifier: Modifier = Modifier) {
    val colors = StoneitTheme.colors
    val text = StoneitTheme.text
    val status = statusText(row.status)
    val sentence = stringResource(R.string.row_sentence, row.name, status)
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            Modifier
                .weight(1f)
                .clearAndSetSemantics { contentDescription = sentence },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LineIcon(
                icon = LineIcons.habit(row.icon),
                size = 34.dp,
                color = colors.text,
                strokeWidth = 1.6f,
                fillColor = if (row.isLimit) colors.limitTint else colors.goalTint,
            )
            Column(Modifier.padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(row.name, color = colors.text, style = text.rowName.copy(lineHeight = 1.1.em))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    if (row.marks.isNotEmpty()) Marks(row, isTapped)
                    Text(status, color = colors.secondaryText, style = text.small.copy(lineHeight = 1.1.em))
                }
            }
        }
        RecordButton(row, position, isTapped, onRecord)
    }
}

@Composable
private fun RecordButton(row: HabitRow, position: Int, isTapped: Boolean, onRecord: () -> Unit) {
    val colors = StoneitTheme.colors
    val label = stringResource(R.string.record_now, row.name)
    val spec = if (isTapped) tween<Color>(FILL_MILLIS, easing = LinearOutSlowInEasing) else snap()
    val background by animateColorAsState(
        when {
            row.isLimit -> colors.quietLimit
            row.isGoalMet -> colors.goal
            else -> colors.quietGoal
        },
        spec,
        label = "record button",
    )
    val foreground by animateColorAsState(
        if (row.isGoalMet) colors.onGoal else colors.text,
        spec,
        label = "record icon",
    )
    Box(
        Modifier
            .size(54.dp, 49.dp)
            .clip(StoneitShapes.stones[position % StoneitShapes.stones.size])
            .background(background)
            .clickable(role = Role.Button, onClick = onRecord)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        LineIcon(if (row.isGoalMet) LineIcons.tick else LineIcons.plus, 24.dp, foreground, strokeWidth = 2.3f)
    }
}

/** A stone for each time of a goal, an upright block for each time of a limit. They grow with the text. */
@Composable
private fun Marks(row: HabitRow, isTapped: Boolean) {
    var shown by rememberSaveable { mutableIntStateOf(row.done) }
    val settle = rememberMovement(row.done, moves = isTapped && row.done > shown, SETTLE_MILLIS)
    LaunchedEffect(row.done) { shown = row.done }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        row.marks.forEachIndexed { index, isDone ->
            val settling = if (index == row.newestMark) {
                Modifier.graphicsLayer {
                    alpha = settleAlpha(settle.value)
                    translationY = -14.dp.toPx() * (1f - settle.value)
                }
            } else {
                Modifier
            }
            Mark(row.isLimit, isDone, index, settling)
        }
    }
}

/** Drawn like the edge of a pebble: corners and line widths differ a little on each side. */
private class MarkLook(val shape: UnevenShape, val top: Float, val end: Float, val bottom: Float, val start: Float, val turn: Float)

private val StoneLooks = listOf(
    MarkLook(UnevenShape(listOf(52, 48, 45, 55), listOf(60, 55, 45, 40)), 1.5f, 2f, 2.3f, 1.6f, turn = 0f),
    MarkLook(UnevenShape(listOf(46, 54, 52, 48), listOf(53, 62, 38, 47)), 2.2f, 1.6f, 1.7f, 2f, turn = -7f),
    MarkLook(UnevenShape(listOf(55, 45, 48, 52), listOf(58, 50, 50, 42)), 1.7f, 2.3f, 1.6f, 1.9f, turn = 6f),
)

private val BlockLooks = listOf(
    MarkLook(UnevenShape(listOf(33, 56, 40, 60), listOf(36, 21, 43, 29)), 1.6f, 1.6f, 1.6f, 1.6f, turn = 0f),
    MarkLook(UnevenShape(listOf(56, 33, 60, 40), listOf(21, 43, 29, 36)), 1.6f, 1.6f, 1.6f, 1.6f, turn = 3f),
    MarkLook(UnevenShape(listOf(44, 56, 33, 56), listOf(43, 29, 36, 21)), 1.6f, 1.6f, 1.6f, 1.6f, turn = -2.5f),
)

@Composable
private fun Mark(isLimit: Boolean, isDone: Boolean, index: Int, modifier: Modifier) {
    val colors = StoneitTheme.colors
    val look = (if (isLimit) BlockLooks else StoneLooks)[index % 3]
    val color = when {
        !isDone -> colors.secondaryText
        isLimit -> colors.limit
        else -> colors.goal
    }
    val size = with(LocalDensity.current) { if (isLimit) Size(9.sp.toPx(), 14.sp.toPx()) else Size(14.sp.toPx(), 12.sp.toPx()) }
    val unit = with(LocalDensity.current) { 1.sp.toPx() }
    Canvas(
        modifier
            .size(with(LocalDensity.current) { size.toDpSize() })
            .graphicsLayer { rotationZ = look.turn },
    ) {
        val path = Path().apply {
            fillType = PathFillType.EvenOdd
            addRoundRect(look.shape.roundRect(this@Canvas.size.toRect()))
            if (!isDone) {
                val inside = Rect(
                    left = look.start * unit,
                    top = look.top * unit,
                    right = this@Canvas.size.width - look.end * unit,
                    bottom = this@Canvas.size.height - look.bottom * unit,
                )
                addRoundRect(look.shape.roundRect(inside))
            }
        }
        drawPath(path, color)
    }
}

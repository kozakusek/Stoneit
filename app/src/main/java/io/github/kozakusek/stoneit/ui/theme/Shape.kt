package io.github.kozakusek.stoneit.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** Slightly uneven corners, as if cut by hand. */
object StoneitShapes {
    val button = RoundedCornerShape(13.dp, 18.dp, 14.dp, 20.dp)
    val choice = RoundedCornerShape(9.dp, 13.dp, 10.dp, 14.dp)
    val panel = RoundedCornerShape(8.dp, 11.dp, 9.dp, 12.dp)
    val sheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    /** Record buttons take turns, so no two next to each other are quite the same. */
    val stones = listOf(
        UnevenShape(listOf(47, 53, 44, 56), listOf(58, 51, 49, 42)),
        UnevenShape(listOf(54, 46, 52, 48), listOf(50, 59, 41, 50)),
        UnevenShape(listOf(49, 51, 56, 44), listOf(55, 47, 53, 45)),
        UnevenShape(listOf(56, 44, 47, 53), listOf(52, 57, 43, 48)),
        UnevenShape(listOf(45, 55, 50, 50), listOf(57, 53, 47, 43)),
    )
}

/**
 * Corners as percentages of the width ([across]) and the height ([down]),
 * from the top left one clockwise.
 */
class UnevenShape(private val across: List<Int>, private val down: List<Int>) : Shape {
    fun roundRect(rect: Rect): RoundRect {
        fun corner(i: Int) = CornerRadius(rect.width * across[i] / 100f, rect.height * down[i] / 100f)
        return RoundRect(rect, corner(0), corner(1), corner(2), corner(3))
    }

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Rounded(roundRect(size.toRect()))
}

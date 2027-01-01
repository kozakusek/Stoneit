package io.github.kozakusek.stoneit.ui

import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

// Movement only ever follows a tap, and "Remove animations" makes every change instant.

const val SETTLE_MILLIS = 360
const val FILL_MILLIS = 200
const val RISE_MILLIS = 240

private val Settling = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)

/** Goes from 0 to 1 for each new [key] if it [moves], and is simply 1 otherwise. */
@Composable
fun rememberMovement(key: Any, moves: Boolean, millis: Int): Animatable<Float, AnimationVector1D> {
    val progress = remember(key) { Animatable(if (moves && ValueAnimator.areAnimatorsEnabled()) 0f else 1f) }
    LaunchedEffect(progress) { progress.animateTo(1f, tween(millis, easing = Settling)) }
    return progress
}

/** Comes up from below, once for each [key]. Turning the phone does not repeat it. */
@Composable
fun Modifier.rise(key: String): Modifier {
    var hasRisen by rememberSaveable(key) { mutableStateOf(false) }
    val progress = rememberMovement(key, moves = !hasRisen, RISE_MILLIS)
    LaunchedEffect(key) { hasRisen = true }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 28.dp.toPx()
    }
}

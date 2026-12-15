package com.naveenapps.expensemanager.feature.onboarding.flow

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// Timing for the introduction pages' looping pictures. With animations switched off on the phone
// they show one still, complete picture.

/** The point of a loop where everything is on screen, used when animations are off. */
private const val STILL_FRAME = 0.9f

@Composable
internal fun animationsEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
}

/** 0 to 1 over [millis], again and again. */
@Composable
internal fun rememberLoop(millis: Int): State<Float> {
    if (!animationsEnabled()) return remember { mutableFloatStateOf(STILL_FRAME) }
    return rememberInfiniteTransition(label = "scene").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(millis, easing = LinearEasing), RepeatMode.Restart),
        label = "progress",
    )
}

/** How far [progress] is through the part of the loop from [from] to [to], eased. */
internal fun part(progress: Float, from: Float, to: Float): Float = FastOutSlowInEasing.transform(((progress - from) / (to - from)).coerceIn(0f, 1f))

/** The value at [progress] on a line through [stops] of (point in the loop, value). */
internal fun track(progress: Float, vararg stops: Pair<Float, Float>): Float {
    val next = stops.indexOfFirst { it.first >= progress }
    if (next == 0) return stops.first().second
    if (next < 0) return stops.last().second
    val (from, start) = stops[next - 1]
    val (to, end) = stops[next]
    return start + (end - start) * part(progress, from, to)
}

/** 1 for most of the loop, fading to 0 just before it restarts. */
internal fun leaving(progress: Float): Float = 1f - part(progress, 0.93f, 0.99f)

/** Slides in from the right during [from]..[to] and fades out at the end of the loop. */
internal fun Modifier.slideIn(progress: State<Float>, from: Float, to: Float): Modifier = graphicsLayer {
    val shown = part(progress.value, from, to)
    alpha = shown * leaving(progress.value)
    translationX = (1f - shown) * 64.dp.toPx()
}

/** Grows into place during [from]..[to]. */
internal fun Modifier.popIn(progress: State<Float>, from: Float, to: Float): Modifier = graphicsLayer {
    val shown = part(progress.value, from, to)
    alpha = shown * leaving(progress.value)
    scaleX = 0.5f + shown / 2f
    scaleY = 0.5f + shown / 2f
}

/** 0 to 1 once, [delayMillis] after the page appears. */
@Composable
internal fun rememberEntrance(delayMillis: Int): State<Float> {
    val animate = animationsEnabled()
    val entrance = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) { entrance.animateTo(1f, tween(durationMillis = 600, delayMillis = delayMillis)) }
    return entrance.asState()
}

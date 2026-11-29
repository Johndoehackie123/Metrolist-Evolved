/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.rememberReducedMotion
import kotlinx.coroutines.flow.collectLatest
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun AudioVisualizerBars(
    isPlaying: Boolean,
    color: Color = MaterialTheme.colorScheme.primary,
    barCount: Int = 4,
    barWidth: Dp = 3.dp,
    maxHeight: Dp = 14.dp,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotion()
    val animate = isPlaying && !reducedMotion
    val transition = rememberInfiniteTransition(label = "audioVisualizer")
    val barFractions =
        if (animate) {
            val durations = remember(barCount) { List(barCount) { index -> 380 + (index * 135) % 420 } }
            durations.mapIndexed { index, durationMs ->
                val anim by transition.animateFloat(
                    initialValue = 0.28f,
                    targetValue = 1f,
                    animationSpec =
                        infiniteRepeatable(
                            animation =
                                tween(
                                    durationMillis = durationMs,
                                    delayMillis = index * 70,
                                    easing = FastOutSlowInEasing,
                                ),
                            repeatMode = RepeatMode.Reverse,
                        ),
                    label = "visualizerBar$index",
                )
                anim
            }
        } else {
            List(barCount) { index -> if (isPlaying) 0.45f + (index % 2) * 0.3f else 0.30f }
        }

    val spacing = 2.dp
    val totalWidth = (barWidth * barCount) + (spacing * (barCount - 1).coerceAtLeast(0))
    Canvas(modifier = modifier.size(width = totalWidth, height = maxHeight)) {
        val barWidthPx = barWidth.toPx()
        val gapPx = spacing.toPx()
        val radius = CornerRadius(barWidthPx / 2f, barWidthPx / 2f)
        barFractions.forEachIndexed { index, fraction ->
            val h = (size.height * fraction.coerceIn(0.22f, 1f)).coerceAtLeast(barWidthPx)
            val left = index * (barWidthPx + gapPx)
            val top = (size.height - h) / 2f
            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(barWidthPx, h),
                cornerRadius = radius,
            )
        }
    }
}

@Composable
fun PlayerVisualizerPill(
    isPlaying: Boolean,
    label: String? = null,
    contentColor: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
    modifier: Modifier = Modifier,
) {
    if (!Settings.shared.playerVisualizerBadge || !Settings.shared.uiEnhancements) return
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.32f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AudioVisualizerBars(
                isPlaying = isPlaying,
                color = contentColor,
                barCount = 4,
                barWidth = 2.5.dp,
                maxHeight = 12.dp,
            )
            if (!label.isNullOrBlank()) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                    maxLines = 1,
                )
            }
        }
    }
}

fun Modifier.playerAmbientGlow(
    enabled: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    intensity: Float = 0.46f,
): Modifier {
    if (!enabled) return this
    return drawBehind {
        val radius = size.maxDimension * 0.68f
        if (radius <= 0f) return@drawBehind
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors =
                        listOf(
                            primaryColor.copy(alpha = intensity),
                            secondaryColor.copy(alpha = intensity * 0.45f),
                            Color.Transparent,
                        ),
                    center = center,
                    radius = radius,
                ),
            radius = radius,
            center = center,
        )
    }
}

private const val VINYL_ROTATION_CYCLE_MILLIS = 14_000L

@Composable
fun rememberVinylRotation(isPlaying: Boolean): State<Float> {
    val angle = remember { Animatable(0f) }
    val motionScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    val reducedMotion = rememberReducedMotion()
    val visualWork = LocalVisualWorkActive.current
    val enabled = Settings.shared.playerVinylArtwork && Settings.shared.uiEnhancements && motionScale > 0f && !reducedMotion
    LaunchedEffect(isPlaying, enabled, visualWork) {
        if (!enabled || !isPlaying) return@LaunchedEffect
        visualWork.collectLatest { visible ->
            if (!visible) return@collectLatest
            val origin = withFrameMillis { it } - (angle.value % 360f / 360f * VINYL_ROTATION_CYCLE_MILLIS).toLong()
            var frameMillis = 0L
            while (true) {
                withPlaybackAnimationFrame(33.milliseconds) { frameMillis = it }
                angle.snapTo(
                    (frameMillis - origin).mod(VINYL_ROTATION_CYCLE_MILLIS) * 360f / VINYL_ROTATION_CYCLE_MILLIS,
                )
            }
        }
    }
    return angle.asState()
}

@Composable
fun VinylDiscOverlay(
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val radius = size.minDimension / 2f
        if (radius <= 0f) return@Canvas
        // Outer vinyl rim sheen + subtle concentric grooves
        drawCircle(
            color = Color.Black.copy(alpha = 0.28f),
            radius = radius * 0.98f,
            style = Stroke(width = radius * 0.04f),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.14f),
            radius = radius * 0.84f,
            style = Stroke(width = 1.dp.toPx()),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.10f),
            radius = radius * 0.68f,
            style = Stroke(width = 1.dp.toPx()),
        )
        // Center vinyl label ring + spindle hole
        drawCircle(
            color = accentColor.copy(alpha = 0.82f),
            radius = radius * 0.19f,
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.35f),
            radius = radius * 0.19f,
            style = Stroke(width = 1.5.dp.toPx()),
        )
        drawCircle(
            color = Color(0xFF101014),
            radius = radius * 0.055f,
        )
    }
}

@Composable
fun TonalGlassDockContainer(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (!enabled) {
        Box(modifier = modifier) { content() }
        return
    }
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        shape = CircleShape,
        color = scheme.surfaceContainerHigh.copy(alpha = 0.56f),
        border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.24f)),
        shadowElevation = 2.dp,
    ) {
        Box(modifier = Modifier.padding(vertical = 2.dp)) {
            content()
        }
    }
}

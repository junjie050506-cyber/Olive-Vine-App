package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.LocalSereneHaptics
import kotlin.math.ln

/**
 * Reusable Material 3 pull-to-refresh container styled in the Olive & Plum palette.
 *
 * Pulling down physically shifts the entire page content downward so the empty space
 * at the top expands smoothly as you pull, revealing the official watercolor Olive & Vine
 * bird centered inside that expanded space ONLY while pulling or refreshing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SerenePullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    indicatorStatusBarPadding: Boolean = true,
    darkSurface: Boolean = false,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val density = LocalDensity.current
    val state = rememberPullToRefreshState()
    val useDark = darkSurface || colors.isDarkCanvas

    // Compute how far down the whole page shifts so the empty top area expands smoothly as you pull
    val targetRevealDp by remember(isRefreshing, state) {
        derivedStateOf {
            when {
                isRefreshing -> 100f
                state.distanceFraction <= 0.005f -> 0f
                else -> {
                    val f = state.distanceFraction.coerceAtLeast(0f)
                    if (f <= 1f) {
                        f * 102f
                    } else {
                        // Elastic rubber-band stretch past threshold so the top gap expands even longer
                        102f + (ln(1f + (f - 1f) * 2.2f) * 46f).coerceAtMost(74f)
                    }
                }
            }
        }
    }

    val isDragging by remember(isRefreshing, state) {
        derivedStateOf { !isRefreshing && state.distanceFraction > 0.005f }
    }

    val animatedRevealPx by animateFloatAsState(
        targetValue = with(density) { targetRevealDp.dp.toPx() },
        animationSpec = if (isDragging) {
            tween(durationMillis = 24)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            )
        },
        label = "page_pull_reveal_offset",
    )

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            haptics.onSoftTap()
            onRefresh()
        },
        state = state,
        modifier = modifier.clipToBounds(),
        contentAlignment = contentAlignment,
        indicator = {
            BirdPullToRefreshIndicator(
                state = state,
                isRefreshing = isRefreshing,
                revealHeightPx = animatedRevealPx,
                useDark = useDark,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .then(if (indicatorStatusBarPadding) Modifier.statusBarsPadding() else Modifier),
            )
        },
        content = {
            // Physically slide the entire page content downward to expand the top gap
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = animatedRevealPx
                    },
                contentAlignment = contentAlignment,
                content = content,
            )
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirdPullToRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    revealHeightPx: Float,
    useDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val density = LocalDensity.current

    // Strictly hide the bird indicator unless the user is pulling down or actively refreshing.
    val isVisible by remember(isRefreshing, state) {
        derivedStateOf { isRefreshing || state.distanceFraction > 0.04f }
    }

    val pullFraction by remember(isRefreshing, state) {
        derivedStateOf {
            if (isRefreshing) {
                1f
            } else {
                state.distanceFraction.coerceIn(0f, 1.4f)
            }
        }
    }

    val readyScale by animateFloatAsState(
        targetValue = when {
            isRefreshing -> 1f
            pullFraction >= 1f -> 1.07f
            else -> 0.72f + (0.28f * pullFraction.coerceIn(0f, 1f))
        },
        animationSpec = tween(durationMillis = 140),
        label = "bird_refresh_scale",
    )

    val revealHeightDp = with(density) { revealHeightPx.coerceAtLeast(0f).toDp() }

    Box(
        modifier = modifier.height(revealHeightDp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = isVisible && revealHeightDp >= 18.dp,
            enter = fadeIn(animationSpec = tween(140)) + scaleIn(
                initialScale = 0.70f,
                animationSpec = tween(160),
            ),
            exit = fadeOut(animationSpec = tween(160)) + scaleOut(
                targetScale = 0.70f,
                animationSpec = tween(160),
            ),
            modifier = Modifier.graphicsLayer {
                scaleX = readyScale
                scaleY = readyScale
            },
        ) {
            val infinite = rememberInfiniteTransition(label = "bird_refresh_flight")

            val spinAngle by infinite.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1050, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "bird_ring_spin",
            )

            val flightBobPx by infinite.animateFloat(
                initialValue = -3.4f,
                targetValue = 3.4f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "bird_flight_bob",
            )

            val flightTiltDeg by infinite.animateFloat(
                initialValue = -6f,
                targetValue = 5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 560, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "bird_flight_tilt",
            )

            val wingBeatScaleY by infinite.animateFloat(
                initialValue = 0.93f,
                targetValue = 1.06f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 340, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "bird_wing_beat",
            )

            // Crisp parchment/white medallion keeps the watercolor bird vivid on both light & dark pages
            val containerColor = if (useDark) colors.cream else colors.boneWhite
            val borderColor = if (useDark) {
                colors.honeyGold.copy(alpha = 0.55f)
            } else {
                colors.lavender.copy(alpha = 0.70f)
            }
            val primaryArcColor = colors.oliveGreen
            val secondaryArcColor = colors.deepPlum

            Surface(
                modifier = Modifier
                    .size(64.dp)
                    .semantics {
                        contentDescription = if (isRefreshing) "Refreshing page" else "Pull to refresh"
                    },
                shape = CircleShape,
                color = containerColor,
                border = BorderStroke(1.dp, borderColor),
                shadowElevation = 5.dp,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    // Circular Olive Green & Deep Plum progress halo
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp),
                    ) {
                        val strokePx = 2.8.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        val topLeft = Offset(inset, inset)

                        drawArc(
                            color = borderColor.copy(alpha = 0.35f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )

                        val startAngle = if (isRefreshing) {
                            spinAngle - 90f
                        } else {
                            -90f + (pullFraction * 50f)
                        }
                        val sweepAngle = if (isRefreshing) {
                            250f
                        } else {
                            (pullFraction.coerceIn(0f, 1f) * 300f).coerceAtLeast(18f)
                        }

                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    primaryArcColor,
                                    secondaryArcColor,
                                    primaryArcColor,
                                ),
                            ),
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )
                    }

                    // Official watercolor Olive & Vine bird artwork gliding while refreshing
                    Image(
                        painter = painterResource(id = R.drawable.olive_vine_emblem),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(46.dp)
                            .graphicsLayer {
                                if (isRefreshing) {
                                    translationY = flightBobPx
                                    rotationZ = flightTiltDeg
                                    scaleY = wingBeatScaleY
                                } else {
                                    rotationZ = -8f + (pullFraction.coerceIn(0f, 1f) * 12f)
                                }
                            },
                    )
                }
            }
        }
    }
}

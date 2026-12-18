package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.BreathPhase
import com.example.ui.theme.SereneTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Olive & Vine minimalist full-bleed concentric breathing canvas.
 * - Ultra-subtle radial watercolor aura shifts organically between Botanical Sage (Inhale),
 *   Honey Gold / Aqua Sage (Hold), and Soft Lavender (Exhale).
 * - Concentric tonal rings trimmed in crisp 1.dp Honey Gold (#E6C57A) expand with sinusoidal
 *   motion on Inhale, hold serenely on Hold, and contract gently on Exhale.
 * - Delicate low-alpha botanical olive leaves orbit slowly along the outer hairline ring,
 *   while a luminous Honey Gold breath-progress arc traces phase cadence along the middle ring.
 * - Smoothly settles into a whisper-quiet resting sanctuary ring on Nocturnal Deep Plum when Paused.
 */
@Composable
fun MinimalConcentricBreathingCanvas(
    phase: BreathPhase,
    phaseProgress: Float,
    isPaused: Boolean,
    ringColor: Color,
    modifier: Modifier = Modifier,
    goldTrimColor: Color = SereneTheme.colors.honeyGold,
    inhaleAuraColor: Color = SereneTheme.colors.sage,
    holdAuraColor: Color = SereneTheme.colors.aquaSage,
    exhaleAuraColor: Color = SereneTheme.colors.lavender,
    hapticPulseEpoch: Int = 0,
    touchPoint: Offset? = null,
) {
    val colors = SereneTheme.colors

    // Expanding luminous pulse wave synced directly to each haptic timer tick
    val hapticRipple = remember { Animatable(1f) }
    LaunchedEffect(hapticPulseEpoch) {
        if (hapticPulseEpoch > 0 && !isPaused) {
            hapticRipple.snapTo(0f)
            hapticRipple.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            )
        }
    }

    // Smooth finger-rest aura state so touch feedback fades organically on release
    var lastTouchPoint by remember { mutableStateOf<Offset?>(null) }
    if (touchPoint != null) {
        lastTouchPoint = touchPoint
    }
    val touchAuraStrength by animateFloatAsState(
        targetValue = if (touchPoint != null) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "breathing_touch_aura",
    )
    // True sinusoidal breath curve (0..1) for organic lung-like acceleration and deceleration
    val clamped = phaseProgress.coerceIn(0f, 1f)
    val sinusoidalProgress = (0.5 - 0.5 * cos(clamped * PI)).toFloat()

    val targetExpansion = when {
        isPaused -> 0.70f
        phase == BreathPhase.INHALE -> 0.60f + (0.54f * sinusoidalProgress)
        phase == BreathPhase.HOLD -> 1.14f + (0.025f * sin(clamped * PI).toFloat())
        phase == BreathPhase.EXHALE -> 1.14f - (0.54f * sinusoidalProgress)
        else -> 0.60f
    }

    val smoothExpansion by animateFloatAsState(
        targetValue = targetExpansion,
        animationSpec = tween(durationMillis = 120, easing = LinearEasing),
        label = "concentric_breath_expansion",
    )

    val ringsAlpha by animateFloatAsState(
        targetValue = if (isPaused) 0f else 1f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "concentric_rings_alpha",
    )

    val targetAuraPrimary = when (phase) {
        BreathPhase.INHALE -> inhaleAuraColor
        BreathPhase.HOLD -> goldTrimColor
        BreathPhase.EXHALE, BreathPhase.REST -> exhaleAuraColor
    }
    val targetAuraSecondary = when (phase) {
        BreathPhase.INHALE -> holdAuraColor
        BreathPhase.HOLD -> holdAuraColor
        BreathPhase.EXHALE, BreathPhase.REST -> colors.softLilac
    }

    val animatedAuraPrimary by animateColorAsState(
        targetValue = targetAuraPrimary,
        animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing),
        label = "breathing_aura_primary",
    )
    val animatedAuraSecondary by animateColorAsState(
        targetValue = targetAuraSecondary,
        animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing),
        label = "breathing_aura_secondary",
    )

    val holdGlowBoost by animateFloatAsState(
        targetValue = if (!isPaused && phase == BreathPhase.HOLD) 1f else 0f,
        animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
        label = "hold_gold_glow",
    )

    // Slow serene orbital rotation + gentle harmonic leaf breath flutter
    val infiniteOrbit = rememberInfiniteTransition(label = "breathing_leaf_orbit")
    val orbitAngle by infiniteOrbit.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 42_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "leaf_orbit_deg",
    )
    val leafFlutterPhase by infiniteOrbit.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6_400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "leaf_flutter_phase",
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val minDim = size.minDimension
        val hairlineStroke = Stroke(width = 1.dp.toPx())

        // Whisper-quiet resting sanctuary halo when paused on Nocturnal Plum
        val pausedAlpha = 1f - ringsAlpha
        if (pausedAlpha > 0.01f) {
            val restR = minDim * 0.30f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        goldTrimColor.copy(alpha = 0.08f * pausedAlpha),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = restR * 1.45f,
                ),
                radius = restR * 1.45f,
                center = center,
            )
            drawCircle(
                color = goldTrimColor.copy(alpha = 0.22f * pausedAlpha),
                radius = restR,
                center = center,
                style = hairlineStroke,
            )
            drawCircle(
                color = goldTrimColor.copy(alpha = 0.11f * pausedAlpha),
                radius = restR * 1.24f,
                center = center,
                style = Stroke(width = 0.75.dp.toPx()),
            )
        }

        if (ringsAlpha <= 0.005f) return@Canvas

        val baseRadius = minDim * 0.50f * smoothExpansion
        val midGoldStroke = Stroke(width = 1.25.dp.toPx())

        // 1) Ultra-subtle full-bleed radial watercolor aura wash synced to breath phase
        val auraRadius = (baseRadius * 1.68f).coerceAtLeast(minDim * 0.55f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    animatedAuraPrimary.copy(alpha = (0.26f + 0.09f * holdGlowBoost) * ringsAlpha),
                    animatedAuraSecondary.copy(alpha = 0.16f * ringsAlpha),
                    Color.Transparent,
                ),
                center = center,
                radius = auraRadius,
            ),
            radius = auraRadius,
            center = center,
        )

        // 2) Outermost soft watercolor halo ring + crisp 1.dp Honey Gold hairline trim
        val outerR = baseRadius * 1.14f
        drawCircle(
            color = ringColor.copy(alpha = 0.09f * ringsAlpha),
            radius = outerR,
            center = center,
        )
        drawCircle(
            color = goldTrimColor.copy(alpha = (0.30f + 0.14f * holdGlowBoost) * ringsAlpha),
            radius = outerR,
            center = center,
            style = hairlineStroke,
        )

        // 3) Phase-synced orbiting twin-leaf olive sprigs along the outer Honey Gold ring
        val leafCount = 4
        val breathBloom = ((smoothExpansion - 0.60f) / 0.54f).coerceIn(0f, 1f)
        val leafAlpha = (0.24f + 0.10f * breathBloom + 0.08f * holdGlowBoost) * ringsAlpha
        val leafLen = ((minDim * 0.062f).coerceIn(16.dp.toPx(), 28.dp.toPx())) * (0.94f + 0.14f * breathBloom)
        val leafWid = leafLen * 0.25f
        for (i in 0 until leafCount) {
            val angleDeg = orbitAngle + i * (360f / leafCount)
            val rad = angleDeg * (PI / 180.0)
            val anchor = Offset(
                x = center.x + (outerR * cos(rad)).toFloat(),
                y = center.y + (outerR * sin(rad)).toFloat(),
            )
            // Tangent direction along the ring + organic breath unfurl + staggered flutter
            val tangentDeg = angleDeg + 90f
            val flutterDeg = sin(leafFlutterPhase + i * 1.57f) * 3.2f
            val unfurlDeg = -14f - (8f * breathBloom) + flutterDeg

            // Leading slender S-curved olive leaf
            drawOrbitBotanicalLeaf(
                origin = anchor,
                length = leafLen,
                width = leafWid,
                angleDeg = tangentDeg + unfurlDeg,
                color = ringColor.copy(alpha = leafAlpha),
                veinColor = goldTrimColor.copy(alpha = (leafAlpha * 1.45f).coerceAtMost(0.58f)),
                shadeColor = colors.nocturnalPlum.copy(alpha = (leafAlpha * 0.32f).coerceAtMost(0.18f)),
                curveDirection = -1f,
            )
            // Delicate companion bud leaf curving gently inward on the opposite side of the node
            drawOrbitBotanicalLeaf(
                origin = anchor,
                length = leafLen * 0.66f,
                width = leafWid * 0.88f,
                angleDeg = tangentDeg + 18f + (5f * breathBloom) - flutterDeg * 0.8f,
                color = ringColor.copy(alpha = leafAlpha * 0.82f),
                veinColor = goldTrimColor.copy(alpha = (leafAlpha * 1.25f).coerceAtMost(0.48f)),
                shadeColor = colors.nocturnalPlum.copy(alpha = (leafAlpha * 0.26f).coerceAtMost(0.15f)),
                curveDirection = 1f,
            )
            // Tiny tilted Honey Gold olive dew bud at each orbital node
            rotate(degrees = tangentDeg, pivot = anchor) {
                val budRx = 2.6.dp.toPx()
                val budRy = 1.8.dp.toPx()
                drawOval(
                    color = goldTrimColor.copy(alpha = (0.50f + 0.22f * holdGlowBoost) * ringsAlpha),
                    topLeft = Offset(anchor.x - budRx, anchor.y - budRy),
                    size = Size(budRx * 2f, budRy * 2f),
                )
                drawOval(
                    color = colors.cream.copy(alpha = 0.65f * ringsAlpha),
                    topLeft = Offset(anchor.x - budRx * 0.5f, anchor.y - budRy * 0.55f),
                    size = Size(budRx * 0.55f, budRy * 0.36f),
                )
            }
        }

        // 3b) 12 Organic shimmering breath motes drifting softly between outerR and middleR
        val moteCount = 12
        for (m in 0 until moteCount) {
            val baseAngleDeg = m * (360f / moteCount) - orbitAngle * 0.45f
            val mRad = baseAngleDeg * (PI / 180.0)
            val mPhase = leafFlutterPhase + m * 0.88f
            val radialDrift = 0.64f + 0.34f * ((sin(mPhase) + 1f) * 0.5f) - 0.10f * breathBloom
            val moteDist = (baseRadius * radialDrift).coerceIn(baseRadius * 0.58f, outerR * 0.96f)
            val motePos = Offset(
                x = center.x + (moteDist * cos(mRad)).toFloat(),
                y = center.y + (moteDist * sin(mRad)).toFloat(),
            )
            val twinkle = (sin(mPhase * 1.4f + 0.6f) + 1f) * 0.5f
            val moteRadius = (1.35.dp.toPx() + 1.25.dp.toPx() * twinkle) * (1f + 0.25f * holdGlowBoost)
            val moteColor = if (m % 2 == 0) goldTrimColor else colors.cream
            val moteAlpha = (0.18f + 0.28f * twinkle + 0.24f * holdGlowBoost) * ringsAlpha
            // Soft outer watercolor halo on brightest motes
            if (twinkle > 0.45f || holdGlowBoost > 0.2f) {
                drawCircle(
                    color = moteColor.copy(alpha = moteAlpha * 0.28f),
                    radius = moteRadius * 2.4f,
                    center = motePos,
                )
            }
            drawCircle(
                color = moteColor.copy(alpha = moteAlpha.coerceAtMost(0.85f)),
                radius = moteRadius,
                center = motePos,
            )
        }

        // 4) Second concentric tonal ring + Honey Gold trim + luminous Hold-phase bloom corona
        val secondR = baseRadius * 0.84f
        if (holdGlowBoost > 0.01f) {
            val bloomPulse = 1f + 0.03f * sin(leafFlutterPhase * 1.6f)
            val coronaR = secondR * 1.18f * bloomPulse
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        goldTrimColor.copy(alpha = 0.16f * holdGlowBoost * ringsAlpha),
                        goldTrimColor.copy(alpha = 0.05f * holdGlowBoost * ringsAlpha),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = coronaR.coerceAtLeast(1f),
                ),
                radius = coronaR,
                center = center,
            )
            // Delicate outer Hold constellation ring with 8 tiny sunlit jewel nodes
            val constellationR = secondR * 1.07f
            drawCircle(
                color = goldTrimColor.copy(alpha = 0.24f * holdGlowBoost * ringsAlpha),
                radius = constellationR,
                center = center,
                style = Stroke(width = 0.75.dp.toPx()),
            )
            for (k in 0 until 8) {
                val kRad = (orbitAngle * 0.6f + k * 45f) * (PI / 180.0)
                drawCircle(
                    color = colors.cream.copy(alpha = 0.56f * holdGlowBoost * ringsAlpha),
                    radius = 1.5.dp.toPx(),
                    center = Offset(
                        x = center.x + (constellationR * cos(kRad)).toFloat(),
                        y = center.y + (constellationR * sin(kRad)).toFloat(),
                    ),
                )
            }
        }
        drawCircle(
            color = ringColor.copy(alpha = 0.13f * ringsAlpha),
            radius = secondR,
            center = center,
        )
        drawCircle(
            color = goldTrimColor.copy(alpha = (0.42f + 0.16f * holdGlowBoost) * ringsAlpha),
            radius = secondR,
            center = center,
            style = hairlineStroke,
        )

        // 5) Middle luminous concentric ring + crisp 1.25.dp Honey Gold hairline
        val middleR = baseRadius * 0.56f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ringColor.copy(alpha = 0.28f * ringsAlpha),
                    ringColor.copy(alpha = 0.12f * ringsAlpha),
                ),
                center = center,
                radius = middleR.coerceAtLeast(1f),
            ),
            radius = middleR,
            center = center,
        )
        drawCircle(
            color = goldTrimColor.copy(alpha = (0.42f + 0.16f * holdGlowBoost) * ringsAlpha),
            radius = middleR,
            center = center,
            style = midGoldStroke,
        )

        // 5b) Subliminal Honey Gold breath-cadence progress arc along the middle ring
        val sweepFraction = when (phase) {
            BreathPhase.INHALE -> sinusoidalProgress
            BreathPhase.HOLD -> 1f
            BreathPhase.EXHALE -> 1f - sinusoidalProgress
            BreathPhase.REST -> 0f
        }.coerceIn(0f, 1f)
        val sweepAngle = 360f * sweepFraction
        if (sweepAngle > 1.5f) {
            val arcTopLeft = Offset(center.x - middleR, center.y - middleR)
            val arcSize = Size(middleR * 2f, middleR * 2f)
            // Soft olive-tinted contrast backing so the Honey Gold filament pops on pastel Sage/Aqua/Lavender
            drawArc(
                color = colors.oliveGreen.copy(alpha = (0.22f + 0.08f * holdGlowBoost) * ringsAlpha),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round),
            )
            // Crisp Honey Gold cadence filament
            drawArc(
                color = goldTrimColor.copy(alpha = (0.90f + 0.10f * holdGlowBoost) * ringsAlpha),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
            )
            // Luminous dew point at the leading edge of the breath arc
            if (sweepAngle < 358f) {
                val tipRad = (-90.0 + sweepAngle) * (PI / 180.0)
                val tipOffset = Offset(
                    x = center.x + (middleR * cos(tipRad)).toFloat(),
                    y = center.y + (middleR * sin(tipRad)).toFloat(),
                )
                drawCircle(
                    color = colors.oliveGreen.copy(alpha = 0.30f * ringsAlpha),
                    radius = 5.5.dp.toPx(),
                    center = tipOffset,
                )
                drawCircle(
                    color = ringColor.copy(alpha = 0.96f * ringsAlpha),
                    radius = 2.6.dp.toPx(),
                    center = tipOffset,
                )
            }
        }

        // 6) Inner calm sanctuary core behind the centered phase label
        val coreR = baseRadius * 0.34f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ringColor.copy(alpha = (0.28f + 0.08f * holdGlowBoost) * ringsAlpha),
                    ringColor.copy(alpha = (0.10f + 0.04f * holdGlowBoost) * ringsAlpha),
                    Color.Transparent,
                ),
                center = center,
                radius = coreR.coerceAtLeast(1f),
            ),
            radius = coreR,
            center = center,
        )
        drawCircle(
            color = goldTrimColor.copy(alpha = (0.20f + 0.10f * holdGlowBoost) * ringsAlpha),
            radius = coreR * 0.88f,
            center = center,
            style = Stroke(width = 0.75.dp.toPx()),
        )

        // 7) Synced visual pulse ring radiating outward on every haptic phase/timer cue
        val pulseVal = hapticRipple.value
        if (pulseVal < 0.99f) {
            val pulseAlpha = ((1f - pulseVal) * (1f - pulseVal)).coerceIn(0f, 1f) * ringsAlpha
            val pulseR = middleR + (outerR * 1.18f - middleR) * pulseVal
            drawCircle(
                color = goldTrimColor.copy(alpha = 0.56f * pulseAlpha),
                radius = pulseR,
                center = center,
                style = Stroke(width = (2.4f * pulseAlpha + 0.7f).dp.toPx()),
            )
            drawCircle(
                color = ringColor.copy(alpha = 0.24f * pulseAlpha),
                radius = pulseR * 0.94f,
                center = center,
                style = Stroke(width = (1.4f * pulseAlpha + 0.4f).dp.toPx()),
            )
        }

        // 8) Tactile finger-rest aura & gentle concentric ripple when user touches the canvas
        val activeTouch = lastTouchPoint
        if (activeTouch != null && touchAuraStrength > 0.01f) {
            val touchPulse = 0.5f + 0.5f * sin(leafFlutterPhase * 2.2f)
            val touchRadius = minDim * (0.14f + 0.025f * touchPulse) * (0.75f + 0.25f * touchAuraStrength)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        goldTrimColor.copy(alpha = 0.34f * touchAuraStrength),
                        ringColor.copy(alpha = 0.20f * touchAuraStrength),
                        Color.Transparent,
                    ),
                    center = activeTouch,
                    radius = touchRadius * 1.55f,
                ),
                radius = touchRadius * 1.55f,
                center = activeTouch,
            )
            drawCircle(
                color = goldTrimColor.copy(alpha = 0.48f * touchAuraStrength),
                radius = touchRadius * 0.62f,
                center = activeTouch,
                style = Stroke(width = 1.2.dp.toPx()),
            )
            drawCircle(
                color = colors.cream.copy(alpha = 0.28f * touchAuraStrength),
                radius = touchRadius * (0.92f + 0.14f * touchPulse),
                center = activeTouch,
                style = Stroke(width = 0.85.dp.toPx()),
            )
        }
    }
}

private fun DrawScope.drawOrbitBotanicalLeaf(
    origin: Offset,
    length: Float,
    width: Float,
    angleDeg: Float,
    color: Color,
    veinColor: Color,
    shadeColor: Color,
    curveDirection: Float = 1f,
) {
    rotate(degrees = angleDeg, pivot = origin) {
        val petiole = length * 0.10f
        val bladeLen = (length - petiole).coerceAtLeast(1f)
        val baseX = origin.x + petiole
        val bend = width * 0.36f * curveDirection
        val tipX = baseX + bladeLen
        val tipY = origin.y - bend * 0.30f

        drawLine(
            color = veinColor,
            start = origin,
            end = Offset(baseX + bladeLen * 0.04f, origin.y),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round,
        )

        val leafPath = Path().apply {
            moveTo(baseX, origin.y)
            cubicTo(
                baseX + bladeLen * 0.28f,
                origin.y - width * 0.96f + bend * 0.32f,
                baseX + bladeLen * 0.70f,
                origin.y - width * 0.66f - bend * 0.32f,
                tipX,
                tipY,
            )
            cubicTo(
                baseX + bladeLen * 0.68f,
                origin.y + width * 0.68f - bend * 0.24f,
                baseX + bladeLen * 0.28f,
                origin.y + width * 0.94f + bend * 0.32f,
                baseX,
                origin.y,
            )
            close()
        }
        drawPath(
            path = leafPath,
            brush = Brush.linearGradient(
                colors = listOf(color.copy(alpha = color.alpha * 0.84f), color),
                start = Offset(baseX, origin.y),
                end = Offset(tipX, tipY),
            ),
        )

        val shadedHalf = Path().apply {
            moveTo(baseX, origin.y)
            cubicTo(
                baseX + bladeLen * 0.34f,
                origin.y + bend * 0.28f,
                baseX + bladeLen * 0.68f,
                origin.y - bend * 0.24f,
                tipX,
                tipY,
            )
            cubicTo(
                baseX + bladeLen * 0.68f,
                origin.y + width * 0.68f - bend * 0.24f,
                baseX + bladeLen * 0.28f,
                origin.y + width * 0.94f + bend * 0.32f,
                baseX,
                origin.y,
            )
            close()
        }
        drawPath(path = shadedHalf, color = shadeColor)

        val midrib = Path().apply {
            moveTo(baseX, origin.y)
            cubicTo(
                baseX + bladeLen * 0.34f,
                origin.y + bend * 0.28f,
                baseX + bladeLen * 0.66f,
                origin.y - bend * 0.20f,
                baseX + bladeLen * 0.86f,
                origin.y - bend * 0.22f,
            )
        }
        drawPath(
            path = midrib,
            color = veinColor,
            style = Stroke(width = 0.95.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

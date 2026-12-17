package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrandOliveInk
import com.example.ui.theme.BrandWarmStone
import com.example.ui.theme.SereneTheme
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Signature Olive & Vine soft watercolor & Honey Gold-trimmed wave wash for top screen headers
 * and hero card corners. Uses translucent Lavender (#C8B6DA), Soft Lilac (#E6D9F3), and
 * Botanical Sage (#A8B997) layered waves accented with a delicate 1.dp Honey Gold (#E6C57A) Bezier curve.
 */
@Composable
fun OliveVineWatercolorWaveHeader(
    modifier: Modifier = Modifier,
    flipHorizontal: Boolean = false,
) {
    val colors = SereneTheme.colors
    val isDark = colors.isDarkCanvas
    val infinite = rememberInfiniteTransition(label = "watercolor_wave_header")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "watercolor_wave_phase",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val driftPrimary = sin(wavePhase.toDouble()).toFloat()
        val driftSecondary = cos(wavePhase.toDouble()).toFloat()
        val shimmerWave = 0.5f + 0.5f * sin((wavePhase * 2f + 0.7f).toDouble()).toFloat()
        val dewTwinkle = 0.5f + 0.5f * cos((wavePhase * 2f - 0.9f).toDouble()).toFloat()

        val drawContent: DrawScope.() -> Unit = {
            // Soft Lilac & Lavender cloud wash tucked in upper-right corner with slow organic breath
            val lilacCenter = Offset(
                x = w * (0.86f + 0.016f * driftPrimary),
                y = h * (0.15f + 0.024f * driftSecondary),
            )
            val lilacRadius = maxOf(w, h) * (0.58f + 0.016f * driftSecondary)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.lavender.copy(alpha = (if (isDark) 0.14f else 0.25f) + 0.02f * shimmerWave),
                        colors.softLilac.copy(alpha = if (isDark) 0.07f else 0.15f),
                        Color.Transparent,
                    ),
                    center = lilacCenter,
                    radius = lilacRadius,
                ),
                radius = lilacRadius,
                center = lilacCenter,
            )

            // Botanical Sage & Aqua Sage wash sweeping gently from upper-left in counter-phase
            val sageCenter = Offset(
                x = w * (0.14f - 0.015f * driftSecondary),
                y = h * (0.22f + 0.020f * driftPrimary),
            )
            val sageRadius = maxOf(w, h) * (0.50f + 0.014f * driftPrimary)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.sage.copy(alpha = (if (isDark) 0.13f else 0.21f) + 0.02f * dewTwinkle),
                        colors.aquaSage.copy(alpha = if (isDark) 0.06f else 0.14f),
                        Color.Transparent,
                    ),
                    center = sageCenter,
                    radius = sageRadius,
                ),
                radius = sageRadius,
                center = sageCenter,
            )

            // Primary translucent layered watercolor wave ribbon with gentle undulating crest
            val wavePath = Path().apply {
                moveTo(0f, h * (0.44f + 0.018f * driftPrimary))
                cubicTo(
                    w * 0.26f,
                    h * (0.15f + 0.026f * driftSecondary),
                    w * 0.56f,
                    h * (0.68f - 0.026f * driftPrimary),
                    w,
                    h * (0.26f + 0.016f * driftSecondary),
                )
                lineTo(w, 0f)
                lineTo(0f, 0f)
                close()
            }
            drawPath(
                path = wavePath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        colors.sage.copy(alpha = if (isDark) 0.09f else 0.13f),
                        colors.softSurface.copy(alpha = if (isDark) 0.24f else 0.45f),
                        colors.lavender.copy(alpha = if (isDark) 0.11f else 0.18f),
                    ),
                ),
            )

            // Secondary softer Aqua-to-Lavender watercolor veil gliding smoothly in counter-phase
            val secondaryWave = Path().apply {
                moveTo(0f, h * (0.30f - 0.016f * driftSecondary))
                cubicTo(
                    w * 0.34f,
                    h * (0.56f - 0.022f * driftPrimary),
                    w * 0.68f,
                    h * (0.14f + 0.022f * driftSecondary),
                    w,
                    h * (0.40f - 0.015f * driftPrimary),
                )
                lineTo(w, 0f)
                lineTo(0f, 0f)
                close()
            }
            drawPath(
                path = secondaryWave,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        colors.aquaSage.copy(alpha = if (isDark) 0.06f else 0.11f),
                        Color.Transparent,
                        colors.softLilac.copy(alpha = if (isDark) 0.06f else 0.13f),
                    ),
                ),
            )

            // Delicate 1.dp Honey Gold Bezier ribbon with whisper-soft warm under-glow & shimmer
            val goldRibbon = Path().apply {
                moveTo(0f, h * (0.58f + 0.016f * driftPrimary))
                cubicTo(
                    w * 0.30f,
                    h * (0.24f + 0.024f * driftSecondary),
                    w * 0.62f,
                    h * (0.76f - 0.024f * driftPrimary),
                    w,
                    h * (0.35f + 0.014f * driftSecondary),
                )
            }
            drawPath(
                path = goldRibbon,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        colors.honeyGold.copy(alpha = (if (isDark) 0.08f else 0.11f) + 0.04f * shimmerWave),
                        colors.honeyGold.copy(alpha = (if (isDark) 0.12f else 0.15f) + 0.04f * dewTwinkle),
                        Color.Transparent,
                    ),
                ),
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round),
            )
            drawPath(
                path = goldRibbon,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        colors.honeyGold.copy(alpha = (if (isDark) 0.36f else 0.44f) + 0.10f * shimmerWave),
                        colors.honeyGold.copy(alpha = (if (isDark) 0.56f else 0.72f) + 0.12f * dewTwinkle),
                        colors.honeyGold.copy(alpha = if (isDark) 0.16f else 0.22f),
                    ),
                ),
                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
            )

            // Gently twinkling Honey Gold botanical dew accents near crest
            drawFourPointSparkle(
                center = Offset(
                    x = w * (0.78f + 0.005f * driftPrimary),
                    y = h * (0.26f - 0.014f * driftSecondary),
                ),
                radius = (3.8f + 0.85f * shimmerWave).dp.toPx(),
                color = colors.honeyGold.copy(alpha = (if (isDark) 0.34f else 0.48f) + 0.18f * shimmerWave),
            )
            drawCircle(
                color = colors.honeyGold.copy(alpha = (if (isDark) 0.24f else 0.36f) + 0.16f * dewTwinkle),
                radius = (1.5f + 0.45f * dewTwinkle).dp.toPx(),
                center = Offset(
                    x = w * (0.24f - 0.004f * driftSecondary),
                    y = h * (0.34f + 0.012f * driftPrimary),
                ),
            )
        }

        val effectiveFlip = flipHorizontal xor (layoutDirection == LayoutDirection.Rtl)
        if (effectiveFlip) {
            withTransform({ scale(scaleX = -1f, scaleY = 1f, pivot = Offset(w / 2f, h / 2f)) }) {
                drawContent()
            }
        } else {
            drawContent()
        }
    }
}

/**
 * Delicate artisanal Olive & Vine botanical sprig tucked cleanly into corners of hero cards.
 * Uses a real arching multi-node olive twig, alternating slender S-curved leaves with split-tone
 * shading, elliptical Mediterranean olive fruits, and optional whisper-soft organic sway.
 */
@Composable
fun OliveVineCornerSprigCanvas(
    modifier: Modifier = Modifier,
    leafColor: Color = SereneTheme.colors.sage,
    stemColor: Color = SereneTheme.colors.oliveGreen,
    accentColor: Color = SereneTheme.colors.honeyGold,
    flipHorizontal: Boolean = false,
    animateSway: Boolean = true,
) {
    val colors = SereneTheme.colors
    val isDark = colors.isDarkCanvas
    val effectiveStem = if (isDark && stemColor == colors.oliveGreen) colors.sage else stemColor

    val swayPhase = if (animateSway) {
        val infinite = rememberInfiniteTransition(label = "corner_sprig_breeze")
        val phase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "corner_sprig_phase",
        )
        phase
    } else {
        0f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val primarySway = if (animateSway) sin(swayPhase) * 2.4f + sin(swayPhase * 2f + 0.9f) * 0.7f else 0f
        val shimmer = if (animateSway) (sin(swayPhase + 0.6f) + 1f) * 0.5f else 0.5f

        val drawSprig: DrawScope.() -> Unit = {
            // Primary arching olive branch entering from top-right
            drawArchingOliveBranch(
                p0 = Offset(w * 0.98f, h * 0.04f),
                p1 = Offset(w * 0.76f, h * 0.16f),
                p2 = Offset(w * 0.54f, h * 0.36f),
                p3 = Offset(w * 0.24f, h * 0.68f),
                stemColor = effectiveStem.copy(alpha = if (isDark) 0.50f else 0.56f),
                leafColor = leafColor.copy(alpha = if (isDark) 0.38f else 0.46f),
                veinColor = accentColor.copy(alpha = if (isDark) 0.48f else 0.44f),
                shadeColor = colors.nocturnalPlum.copy(alpha = if (isDark) 0.18f else 0.14f),
                baseLeafLength = w * 0.28f,
                stemBaseWidth = 1.45.dp.toPx(),
                nodeFractions = listOf(0.20f, 0.42f, 0.65f, 0.86f),
                swayDeg = primarySway,
                berryColor = accentColor.copy(alpha = 0.86f),
                berryHighlight = colors.cream.copy(alpha = 0.76f),
                berryNodeIndex = 1,
            )

            // Secondary delicate upper side-twig with subtle staggered phase lag
            drawArchingOliveBranch(
                p0 = Offset(w * 0.74f, h * 0.19f),
                p1 = Offset(w * 0.62f, h * 0.14f),
                p2 = Offset(w * 0.48f, h * 0.14f),
                p3 = Offset(w * 0.36f, h * 0.21f),
                stemColor = effectiveStem.copy(alpha = if (isDark) 0.38f else 0.44f),
                leafColor = leafColor.copy(alpha = if (isDark) 0.30f else 0.36f),
                veinColor = accentColor.copy(alpha = 0.40f),
                shadeColor = colors.nocturnalPlum.copy(alpha = 0.14f),
                baseLeafLength = w * 0.20f,
                stemBaseWidth = 1.0.dp.toPx(),
                nodeFractions = listOf(0.45f, 0.82f),
                swayDeg = primarySway * 1.25f,
                berryColor = accentColor.copy(alpha = 0.74f),
                berryHighlight = colors.cream.copy(alpha = 0.68f),
                berryNodeIndex = -1,
            )

            // Whisper-subtle shimmering Honey Gold dew sparkle
            drawFourPointSparkle(
                center = Offset(w * 0.28f, h * 0.32f),
                radius = w * (0.036f + 0.008f * shimmer),
                color = accentColor.copy(alpha = 0.56f + 0.24f * shimmer),
            )
        }

        val effectiveFlip = flipHorizontal xor (layoutDirection == LayoutDirection.Rtl)
        if (effectiveFlip) {
            withTransform({ scale(scaleX = -1f, scaleY = 1f, pivot = Offset(w / 2f, h / 2f)) }) {
                drawSprig()
            }
        } else {
            drawSprig()
        }
    }
}

/**
 * Signature Olive & Vine ornamental leaf divider rendered natively on Compose Canvas
 * with Honey Gold tapering hairlines flanking an artisanal slender S-curved olive crest.
 */
@Composable
fun OliveVineOrnamentalDivider(
    modifier: Modifier = Modifier,
    lineColor: Color = SereneTheme.colors.honeyGold,
    leafColor: Color = SereneTheme.colors.oliveGreen,
    secondaryLeafColor: Color = SereneTheme.colors.sage,
) {
    val colors = SereneTheme.colors
    val isDark = colors.isDarkCanvas
    val primaryLeaf = if (isDark && leafColor == colors.oliveGreen) colors.sage else leafColor
    val pairedLeaf = if (isDark && secondaryLeafColor == colors.sage) colors.lavender else secondaryLeafColor

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp),
    ) {
        val w = size.width
        val cy = size.height / 2f
        val cx = w / 2f
        val gap = 30.dp.toPx()
        val strokePx = 1.dp.toPx()

        // Left tapering Honey Gold hairline
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, lineColor.copy(alpha = 0.82f)),
                startX = 0f,
                endX = (cx - gap).coerceAtLeast(1f),
            ),
            start = Offset(0f, cy),
            end = Offset((cx - gap).coerceAtLeast(0f), cy),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )

        // Right tapering Honey Gold hairline
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(lineColor.copy(alpha = 0.82f), Color.Transparent),
                startX = (cx + gap).coerceAtMost(w - 1f),
                endX = w,
            ),
            start = Offset((cx + gap).coerceAtMost(w), cy),
            end = Offset(w, cy),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )

        // Tiny flanking Honey Gold olive buds framing the botanical crest
        drawOliveFruit(
            center = Offset((cx - gap + 6.5.dp.toPx()).coerceAtLeast(0f), cy),
            rx = 1.8.dp.toPx(),
            ry = 1.2.dp.toPx(),
            angleDeg = -18f,
            color = lineColor.copy(alpha = 0.86f),
            highlightColor = colors.cream.copy(alpha = 0.70f),
        )
        drawOliveFruit(
            center = Offset((cx + gap - 6.5.dp.toPx()).coerceAtMost(w), cy),
            rx = 1.8.dp.toPx(),
            ry = 1.2.dp.toPx(),
            angleDeg = 18f,
            color = lineColor.copy(alpha = 0.86f),
            highlightColor = colors.cream.copy(alpha = 0.70f),
        )

        // Delicate curved central cradle stem
        val cradleStem = Path().apply {
            moveTo(cx - 5.dp.toPx(), cy + 3.5.dp.toPx())
            quadraticTo(cx, cy + 1.5.dp.toPx(), cx + 5.dp.toPx(), cy + 3.5.dp.toPx())
        }
        drawPath(
            path = cradleStem,
            color = lineColor.copy(alpha = 0.72f),
            style = Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round),
        )

        // Centered slender S-curved twin olive leaves + upright delicate center shoot
        val leafLen = 14.5.dp.toPx()
        val leafWid = 3.5.dp.toPx()
        drawBotanicalLeaf(
            origin = Offset(cx - 1.2.dp.toPx(), cy + 2.2.dp.toPx()),
            length = leafLen,
            width = leafWid,
            angleDeg = -156f,
            color = primaryLeaf.copy(alpha = 0.92f),
            veinColor = lineColor.copy(alpha = 0.72f),
            curveDirection = -1f,
            showPetiole = false,
        )
        drawBotanicalLeaf(
            origin = Offset(cx + 1.2.dp.toPx(), cy + 2.2.dp.toPx()),
            length = leafLen,
            width = leafWid,
            angleDeg = -24f,
            color = pairedLeaf.copy(alpha = 0.94f),
            veinColor = lineColor.copy(alpha = 0.72f),
            curveDirection = 1f,
            showPetiole = false,
        )
        drawBotanicalLeaf(
            origin = Offset(cx, cy + 1.8.dp.toPx()),
            length = 9.2.dp.toPx(),
            width = 2.4.dp.toPx(),
            angleDeg = -90f,
            color = primaryLeaf.copy(alpha = 0.78f),
            veinColor = lineColor.copy(alpha = 0.62f),
            curveDirection = 0.4f,
            showPetiole = false,
        )
        // Tiny Honey Gold center olive jewel bud
        drawOliveFruit(
            center = Offset(cx, cy + 3.2.dp.toPx()),
            rx = 2.2.dp.toPx(),
            ry = 1.5.dp.toPx(),
            angleDeg = 0f,
            color = lineColor,
            highlightColor = colors.cream.copy(alpha = 0.78f),
        )
    }
}

/**
 * Iconic sculpted Olive & Vine Peace Dove + Olive Sprig emblem drawn natively on Compose Canvas.
 * Replaces wireframe strokes with a balanced layered editorial silhouette:
 * - Atmospheric back wing with subtle depth opacity
 * - Continuous sculpted head, curved breast, and forked fanned tail
 * - Swept aerodynamic near wing with scalloped primary feather tips & subtle tonal highlight
 * - Refined two-leaf Honey Gold olive sprig tucked neatly at the beak
 *
 * Set [animateGlide] = true on large hero placements for serene living wing-breath & hover motion.
 */
@Composable
fun OliveVineDoveMark(
    modifier: Modifier = Modifier,
    color: Color = SereneTheme.colors.boneWhite,
    accentColor: Color = SereneTheme.colors.honeyGold,
    animateGlide: Boolean = false,
) {
    val glidePhase = if (animateGlide) {
        val infinite = rememberInfiniteTransition(label = "olive_dove_glide")
        val phase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "olive_dove_phase",
        )
        phase
    } else {
        0f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val hoverOffsetY = if (animateGlide) sin(glidePhase) * h * 0.032f else 0f
        val bodyPitchDeg = if (animateGlide) cos(glidePhase) * 1.6f else 0f
        val nearWingBreathDeg = if (animateGlide) sin(glidePhase - 0.45f) * 3.8f else 0f
        val farWingBreathDeg = if (animateGlide) sin(glidePhase + 0.35f) * 3.0f else 0f
        val sprigSwayDeg = if (animateGlide) sin(glidePhase - 1.1f) * 4.5f else 0f

        withTransform({
            translate(left = 0f, top = hoverOffsetY)
            rotate(degrees = bodyPitchDeg, pivot = Offset(w * 0.48f, h * 0.50f))
        }) {
            // 1) Far / Back uplifted wing (layered behind body for sculptural depth)
            rotate(degrees = farWingBreathDeg, pivot = Offset(w * 0.46f, h * 0.44f)) {
                val farWing = Path().apply {
                    moveTo(w * 0.43f, h * 0.45f)
                    cubicTo(w * 0.40f, h * 0.30f, w * 0.45f, h * 0.16f, w * 0.55f, h * 0.11f)
                    cubicTo(w * 0.59f, h * 0.17f, w * 0.61f, h * 0.25f, w * 0.585f, h * 0.31f)
                    cubicTo(w * 0.615f, h * 0.33f, w * 0.62f, h * 0.39f, w * 0.57f, h * 0.45f)
                    close()
                }
                drawPath(
                    path = farWing,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            color.copy(alpha = 0.72f),
                            color.copy(alpha = 0.48f),
                        ),
                        start = Offset(w * 0.55f, h * 0.11f),
                        end = Offset(w * 0.46f, h * 0.46f),
                    ),
                )
            }

            // 2) Sculpted Dove Body, Head, Curved Breast & Forked Fanned Tail
            val doveBody = Path().apply {
                // Delicate pointed beak tip
                moveTo(w * 0.14f, h * 0.42f)
                // Forehead rising smoothly into rounded dove crown
                cubicTo(w * 0.18f, h * 0.37f, w * 0.22f, h * 0.31f, w * 0.295f, h * 0.31f)
                // Silky S-curved nape descending into back
                cubicTo(w * 0.365f, h * 0.31f, w * 0.39f, h * 0.39f, w * 0.455f, h * 0.445f)
                // Upper back flowing cleanly into sweeping upper tail feather
                cubicTo(w * 0.56f, h * 0.50f, w * 0.73f, h * 0.545f, w * 0.905f, h * 0.57f)
                // Graceful feathered tail notch
                cubicTo(w * 0.865f, h * 0.615f, w * 0.815f, h * 0.635f, w * 0.77f, h * 0.64f)
                // Lower fanned tail feather tip
                cubicTo(w * 0.81f, h * 0.665f, w * 0.835f, h * 0.705f, w * 0.805f, h * 0.735f)
                // Under-tail sweep gliding into full rounded dove breast
                cubicTo(w * 0.695f, h * 0.745f, w * 0.58f, h * 0.715f, w * 0.47f, h * 0.69f)
                // Plump breast curving warmly up throat
                cubicTo(w * 0.305f, h * 0.665f, w * 0.225f, h * 0.56f, w * 0.215f, h * 0.47f)
                // Delicate chin returning to beak tip
                cubicTo(w * 0.195f, h * 0.45f, w * 0.165f, h * 0.44f, w * 0.14f, h * 0.42f)
                close()
            }
            drawPath(
                path = doveBody,
                brush = Brush.linearGradient(
                    colors = listOf(
                        color,
                        color.copy(alpha = 0.92f),
                    ),
                    start = Offset(w * 0.24f, h * 0.32f),
                    end = Offset(w * 0.84f, h * 0.72f),
                ),
            )

            // 3) Swept Sculpted Near Wing with scalloped primary feather contour
            rotate(degrees = nearWingBreathDeg, pivot = Offset(w * 0.42f, h * 0.51f)) {
                // Soft subtle shadow crease beneath wing root so the near wing lifts off the breast
                val wingRootArc = Path().apply {
                    moveTo(w * 0.39f, h * 0.525f)
                    cubicTo(w * 0.48f, h * 0.575f, w * 0.58f, h * 0.555f, w * 0.65f, h * 0.50f)
                }
                drawPath(
                    path = wingRootArc,
                    color = accentColor.copy(alpha = 0.34f),
                    style = Stroke(width = (minOf(w, h) * 0.036f).coerceAtLeast(1.1f), cap = StrokeCap.Round),
                )

                val nearWing = Path().apply {
                    moveTo(w * 0.385f, h * 0.515f)
                    // Sweeping aerodynamic leading edge to graceful high wingtip
                    cubicTo(w * 0.49f, h * 0.34f, w * 0.675f, h * 0.19f, w * 0.875f, h * 0.165f)
                    // Outer primary feather sweep
                    cubicTo(w * 0.855f, h * 0.26f, w * 0.81f, h * 0.335f, w * 0.755f, h * 0.375f)
                    // Sculptural secondary feather scallop
                    cubicTo(w * 0.765f, h * 0.415f, w * 0.71f, h * 0.465f, w * 0.635f, h * 0.495f)
                    // Smooth lower wing edge tucking into shoulder
                    cubicTo(w * 0.56f, h * 0.545f, w * 0.465f, h * 0.56f, w * 0.385f, h * 0.515f)
                    close()
                }
                drawPath(
                    path = nearWing,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            color,
                            color.copy(alpha = 0.94f),
                        ),
                        start = Offset(w * 0.86f, h * 0.17f),
                        end = Offset(w * 0.40f, h * 0.54f),
                    ),
                )

                // Whisper-fine luminous feather quill highlight along the inner wing arch (visible on hero sizes)
                if (minOf(w, h) >= 22.dp.toPx()) {
                    val quillHighlight = Path().apply {
                        moveTo(w * 0.49f, h * 0.46f)
                        cubicTo(w * 0.60f, h * 0.37f, w * 0.71f, h * 0.28f, w * 0.80f, h * 0.22f)
                    }
                    drawPath(
                        path = quillHighlight,
                        color = accentColor.copy(alpha = 0.42f),
                        style = Stroke(width = (minOf(w, h) * 0.026f).coerceAtLeast(1f), cap = StrokeCap.Round),
                    )
                }
            }

            // 4) Refined Honey Gold Olive Sprig tucked neatly at the beak
            rotate(degrees = sprigSwayDeg, pivot = Offset(w * 0.15f, h * 0.425f)) {
                val sprigStem = Path().apply {
                    moveTo(w * 0.155f, h * 0.425f)
                    cubicTo(w * 0.105f, h * 0.49f, w * 0.085f, h * 0.575f, w * 0.115f, h * 0.665f)
                }
                drawPath(
                    path = sprigStem,
                    color = accentColor,
                    style = Stroke(width = (minOf(w, h) * 0.038f).coerceAtLeast(1.1f), cap = StrokeCap.Round),
                )
                // Upper outer tiny olive leaf
                drawBotanicalLeaf(
                    origin = Offset(w * 0.11f, h * 0.50f),
                    length = w * 0.155f,
                    width = w * 0.044f,
                    angleDeg = 148f,
                    color = accentColor,
                    veinColor = color.copy(alpha = 0.55f),
                    curveDirection = -1f,
                    showPetiole = false,
                )
                // Lower inner tiny olive leaf
                drawBotanicalLeaf(
                    origin = Offset(w * 0.10f, h * 0.585f),
                    length = w * 0.135f,
                    width = w * 0.038f,
                    angleDeg = 38f,
                    color = accentColor.copy(alpha = 0.92f),
                    veinColor = color.copy(alpha = 0.50f),
                    curveDirection = 1f,
                    showPetiole = false,
                )
                // Delicate miniature olive bud at sprig tip
                drawOliveFruit(
                    center = Offset(w * 0.12f, h * 0.68f),
                    rx = w * 0.028f,
                    ry = w * 0.020f,
                    angleDeg = -22f,
                    color = accentColor,
                    highlightColor = color.copy(alpha = 0.72f),
                )
            }
        }
    }
}

/**
 * Editorial flat-vector Compose Canvas illustration of a person practicing
 * warm self-compassion (self-embrace) in the Olive & Vine botanical palette.
 */
@Composable
fun SelfCompassionCanvasIllustration(modifier: Modifier = Modifier) {
    val colors = SereneTheme.colors
    val isDark = colors.isDarkCanvas
    val infinite = rememberInfiniteTransition(label = "self_compassion_ambient")
    val breathFloat by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "self_compassion_breath",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val floatDy = (breathFloat - 0.5f) * h * 0.018f
        val haloScale = 1f + (breathFloat - 0.5f) * 0.04f

        // Layered Soft Lilac & Aqua Sage watercolor halo backdrop
        val haloPath = Path().apply {
            moveTo(w * 0.14f, h * 0.56f)
            cubicTo(w * 0.08f, h * 0.24f, w * 0.34f, h * 0.08f, w * 0.62f, h * 0.14f)
            cubicTo(w * 0.88f, h * 0.20f, w * 0.94f, h * 0.54f, w * 0.84f, h * 0.78f)
            cubicTo(w * 0.74f, h * 0.96f, w * 0.22f, h * 0.94f, w * 0.14f, h * 0.56f)
            close()
        }
        drawPath(
            path = haloPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    colors.softLilac.copy(alpha = if (isDark) 0.28f else 0.58f),
                    colors.aquaSage.copy(alpha = if (isDark) 0.20f else 0.44f),
                ),
            ),
        )

        // Subtle gently breathing Botanical Sage sunlit aura circle
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.sage.copy(alpha = if (isDark) 0.26f else 0.34f),
                    colors.aquaSage.copy(alpha = if (isDark) 0.12f else 0.18f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.50f, h * 0.48f),
                radius = w * 0.36f * haloScale,
            ),
            radius = w * 0.36f * haloScale,
            center = Offset(w * 0.50f, h * 0.48f),
        )

        // Delicate luminous Honey Gold botanical halo arc
        drawArc(
            color = colors.honeyGold.copy(alpha = 0.58f + 0.22f * breathFloat),
            startAngle = -148f,
            sweepAngle = 116f,
            useCenter = false,
            topLeft = Offset(w * 0.16f, h * 0.13f),
            size = Size(w * 0.68f, h * 0.68f),
            style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round),
        )

        // Artisanal arched Sage & Olive sprigs flanking left and right with gentle breath sway
        val secondaryLeafTint = if (isDark) colors.aquaSage.copy(alpha = 0.52f) else colors.oliveGreen.copy(alpha = 0.56f)
        val sprigBreathDeg = (breathFloat - 0.5f) * 4.2f
        drawArchingOliveBranch(
            p0 = Offset(w * 0.25f, h * 0.82f),
            p1 = Offset(w * 0.20f, h * 0.70f),
            p2 = Offset(w * 0.16f, h * 0.58f),
            p3 = Offset(w * 0.15f, h * 0.48f),
            stemColor = secondaryLeafTint,
            leafColor = colors.sage.copy(alpha = 0.90f),
            veinColor = colors.boneWhite.copy(alpha = 0.54f),
            shadeColor = colors.nocturnalPlum.copy(alpha = 0.15f),
            baseLeafLength = w * 0.16f,
            stemBaseWidth = 1.25.dp.toPx(),
            nodeFractions = listOf(0.28f, 0.62f, 0.92f),
            swayDeg = -sprigBreathDeg,
            berryColor = colors.honeyGold.copy(alpha = 0.86f),
            berryHighlight = colors.cream.copy(alpha = 0.78f),
            berryNodeIndex = 1,
        )
        drawArchingOliveBranch(
            p0 = Offset(w * 0.75f, h * 0.82f),
            p1 = Offset(w * 0.80f, h * 0.70f),
            p2 = Offset(w * 0.84f, h * 0.58f),
            p3 = Offset(w * 0.85f, h * 0.48f),
            stemColor = secondaryLeafTint,
            leafColor = colors.sage.copy(alpha = 0.90f),
            veinColor = colors.boneWhite.copy(alpha = 0.54f),
            shadeColor = colors.nocturnalPlum.copy(alpha = 0.15f),
            baseLeafLength = w * 0.16f,
            stemBaseWidth = 1.25.dp.toPx(),
            nodeFractions = listOf(0.28f, 0.62f, 0.92f),
            swayDeg = sprigBreathDeg,
            berryColor = colors.honeyGold.copy(alpha = 0.86f),
            berryHighlight = colors.cream.copy(alpha = 0.78f),
            berryNodeIndex = 1,
        )

        // Gently breathing portrait group (serene living self-embrace rhythm)
        withTransform({ translate(left = 0f, top = floatDy * 0.42f) }) {
            // Layered flowing back hair volume with soft sunlit crown halo
            val hairBack = Path().apply {
                moveTo(w * 0.34f, h * 0.38f)
                cubicTo(w * 0.31f, h * 0.16f, w * 0.69f, h * 0.16f, w * 0.66f, h * 0.38f)
                cubicTo(w * 0.70f, h * 0.51f, w * 0.64f, h * 0.58f, w * 0.50f, h * 0.56f)
                cubicTo(w * 0.36f, h * 0.58f, w * 0.30f, h * 0.51f, w * 0.34f, h * 0.38f)
                close()
            }
            drawPath(
                path = hairBack,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        BrandOliveInk,
                        colors.nocturnalPlum,
                    ),
                    startY = h * 0.18f,
                    endY = h * 0.58f,
                ),
            )
            // Warm sunlit rim sheen along upper hair crown
            val crownSheen = Path().apply {
                moveTo(w * 0.38f, h * 0.27f)
                cubicTo(w * 0.43f, h * 0.21f, w * 0.54f, h * 0.20f, w * 0.60f, h * 0.25f)
            }
            drawPath(
                path = crownSheen,
                color = colors.honeyGold.copy(alpha = 0.28f),
                style = Stroke(width = w * 0.015f, cap = StrokeCap.Round),
            )

            // Tailored cozy Lavender sweater torso with tonal shoulder drape gradient
            val torsoPath = Path().apply {
                moveTo(w * 0.24f, h * 0.89f)
                cubicTo(w * 0.23f, h * 0.65f, w * 0.33f, h * 0.525f, w * 0.50f, h * 0.525f)
                cubicTo(w * 0.67f, h * 0.525f, w * 0.77f, h * 0.65f, w * 0.76f, h * 0.89f)
                close()
            }
            drawPath(
                path = torsoPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colors.lavender,
                        colors.deepPlum.copy(alpha = 0.36f),
                    ),
                    startY = h * 0.52f,
                    endY = h * 0.90f,
                ),
            )
            // Soft warm rim highlight along left shoulder contour
            val leftShoulderRim = Path().apply {
                moveTo(w * 0.28f, h * 0.67f)
                cubicTo(w * 0.31f, h * 0.57f, w * 0.38f, h * 0.535f, w * 0.45f, h * 0.53f)
            }
            drawPath(
                path = leftShoulderRim,
                color = colors.cream.copy(alpha = 0.34f),
                style = Stroke(width = w * 0.010f, cap = StrokeCap.Round),
            )
            // Soft sweater knit drape folds
            val sweaterFoldLeft = Path().apply {
                moveTo(w * 0.35f, h * 0.86f)
                cubicTo(w * 0.37f, h * 0.78f, w * 0.40f, h * 0.73f, w * 0.44f, h * 0.70f)
            }
            val sweaterFoldRight = Path().apply {
                moveTo(w * 0.65f, h * 0.86f)
                cubicTo(w * 0.62f, h * 0.79f, w * 0.59f, h * 0.74f, w * 0.56f, h * 0.71f)
            }
            drawPath(
                path = sweaterFoldLeft,
                color = colors.deepPlum.copy(alpha = 0.16f),
                style = Stroke(width = w * 0.009f, cap = StrokeCap.Round),
            )
            drawPath(
                path = sweaterFoldRight,
                color = colors.deepPlum.copy(alpha = 0.16f),
                style = Stroke(width = w * 0.009f, cap = StrokeCap.Round),
            )

            // Cozy ribbed Cream turtleneck collar
            val collarPath = Path().apply {
                moveTo(w * 0.42f, h * 0.53f)
                cubicTo(w * 0.44f, h * 0.50f, w * 0.56f, h * 0.50f, w * 0.58f, h * 0.53f)
                cubicTo(w * 0.57f, h * 0.575f, w * 0.43f, h * 0.575f, w * 0.42f, h * 0.53f)
                close()
            }
            drawPath(
                path = collarPath,
                brush = Brush.verticalGradient(
                    colors = listOf(colors.boneWhite, colors.cream.copy(alpha = 0.82f)),
                    startY = h * 0.50f,
                    endY = h * 0.58f,
                ),
            )
            drawLine(
                color = BrandWarmStone.copy(alpha = 0.50f),
                start = Offset(w * 0.465f, h * 0.515f),
                end = Offset(w * 0.465f, h * 0.56f),
                strokeWidth = 1.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = BrandWarmStone.copy(alpha = 0.50f),
                start = Offset(w * 0.535f, h * 0.515f),
                end = Offset(w * 0.535f, h * 0.56f),
                strokeWidth = 1.dp.toPx(),
                cap = StrokeCap.Round,
            )

            // Neck with subtle warm chin-cast shadow
            drawRoundRect(
                color = BrandWarmStone,
                topLeft = Offset(w * 0.462f, h * 0.445f),
                size = Size(w * 0.076f, h * 0.095f),
                cornerRadius = CornerRadius(18f, 18f),
            )
            drawOval(
                color = colors.nocturnalPlum.copy(alpha = 0.14f),
                topLeft = Offset(w * 0.462f, h * 0.458f),
                size = Size(w * 0.076f, h * 0.036f),
            )

            // Sculpted oval face with soft sunlit warm radial skin gradient
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.cream.copy(alpha = 0.96f),
                        BrandWarmStone,
                    ),
                    center = Offset(w * 0.47f, h * 0.34f),
                    radius = w * 0.16f,
                ),
                topLeft = Offset(w * 0.39f, h * 0.252f),
                size = Size(w * 0.22f, h * 0.222f),
            )
            // Subtle ears tucked softly beneath side hair
            drawCircle(color = BrandWarmStone, radius = w * 0.018f, center = Offset(w * 0.392f, h * 0.372f))
            drawCircle(color = BrandWarmStone, radius = w * 0.018f, center = Offset(w * 0.608f, h * 0.372f))

            // Layered parted bangs sweep with natural asymmetric softness
            val bangsPath = Path().apply {
                moveTo(w * 0.382f, h * 0.352f)
                cubicTo(w * 0.385f, h * 0.225f, w * 0.615f, h * 0.225f, w * 0.618f, h * 0.352f)
                cubicTo(w * 0.585f, h * 0.312f, w * 0.545f, h * 0.295f, w * 0.515f, h * 0.305f)
                cubicTo(w * 0.475f, h * 0.315f, w * 0.425f, h * 0.318f, w * 0.382f, h * 0.352f)
                close()
            }
            drawPath(path = bangsPath, color = BrandOliveInk)
            // Soft hair highlight strand
            val hairHighlight = Path().apply {
                moveTo(w * 0.43f, h * 0.275f)
                cubicTo(w * 0.47f, h * 0.255f, w * 0.52f, h * 0.255f, w * 0.555f, h * 0.272f)
            }
            drawPath(
                path = hairHighlight,
                color = colors.lavender.copy(alpha = 0.24f),
                style = Stroke(width = w * 0.008f, cap = StrokeCap.Round),
            )

            // Delicate arched eyebrows, serene closed eyes, subtle nose hint & warm smile
            val browStroke = Stroke(width = w * 0.009f, cap = StrokeCap.Round)
            val eyeStroke = Stroke(width = w * 0.013f, cap = StrokeCap.Round)
            drawArc(
                color = BrandOliveInk.copy(alpha = 0.65f),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(w * 0.422f, h * 0.332f),
                size = Size(w * 0.056f, h * 0.022f),
                style = browStroke,
            )
            drawArc(
                color = BrandOliveInk.copy(alpha = 0.65f),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(w * 0.522f, h * 0.332f),
                size = Size(w * 0.056f, h * 0.022f),
                style = browStroke,
            )
            drawArc(
                color = BrandOliveInk,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.425f, h * 0.356f),
                size = Size(w * 0.050f, h * 0.030f),
                style = eyeStroke,
            )
            drawArc(
                color = BrandOliveInk,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.525f, h * 0.356f),
                size = Size(w * 0.050f, h * 0.030f),
                style = eyeStroke,
            )
            // Minimal editorial nose contour
            drawArc(
                color = BrandOliveInk.copy(alpha = 0.35f),
                startAngle = 25f,
                sweepAngle = 115f,
                useCenter = false,
                topLeft = Offset(w * 0.492f, h * 0.382f),
                size = Size(w * 0.018f, h * 0.016f),
                style = Stroke(width = w * 0.008f, cap = StrokeCap.Round),
            )
            // Soft rosy-lavender watercolor cheek glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.lavender.copy(alpha = 0.52f), Color.Transparent),
                    center = Offset(w * 0.432f, h * 0.402f),
                    radius = w * 0.034f,
                ),
                radius = w * 0.034f,
                center = Offset(w * 0.432f, h * 0.402f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.lavender.copy(alpha = 0.52f), Color.Transparent),
                    center = Offset(w * 0.568f, h * 0.402f),
                    radius = w * 0.034f,
                ),
                radius = w * 0.034f,
                center = Offset(w * 0.568f, h * 0.402f),
            )
            // Gentle serene smile
            drawArc(
                color = BrandOliveInk,
                startAngle = 18f,
                sweepAngle = 144f,
                useCenter = false,
                topLeft = Offset(w * 0.468f, h * 0.400f),
                size = Size(w * 0.064f, h * 0.038f),
                style = eyeStroke,
            )

            // Sculpted curved embracing arms (tapered sleeve paths instead of uniform strokes)
            val leftSleeve = Path().apply {
                moveTo(w * 0.255f, h * 0.72f)
                cubicTo(w * 0.36f, h * 0.625f, w * 0.51f, h * 0.605f, w * 0.645f, h * 0.635f)
                cubicTo(w * 0.655f, h * 0.655f, w * 0.652f, h * 0.682f, w * 0.632f, h * 0.692f)
                cubicTo(w * 0.50f, h * 0.680f, w * 0.38f, h * 0.705f, w * 0.285f, h * 0.785f)
                close()
            }
            drawPath(
                path = leftSleeve,
                brush = Brush.horizontalGradient(
                    colors = listOf(colors.oliveGreen, colors.oliveGreen.copy(alpha = 0.88f)),
                    startX = w * 0.25f,
                    endX = w * 0.66f,
                ),
            )
            // Subtle cuff seam & sleeve fold on Olive Green sleeve
            drawLine(
                color = colors.cream.copy(alpha = 0.34f),
                start = Offset(w * 0.628f, h * 0.636f),
                end = Offset(w * 0.622f, h * 0.688f),
                strokeWidth = 1.2.dp.toPx(),
                cap = StrokeCap.Round,
            )

            // Contoured right hand resting tenderly on left shoulder (under right sleeve edge)
            rotate(degrees = 14f, pivot = Offset(w * 0.665f, h * 0.662f)) {
                drawOval(
                    color = BrandWarmStone,
                    topLeft = Offset(w * 0.630f, h * 0.635f),
                    size = Size(w * 0.072f, h * 0.052f),
                )
                drawOval(
                    color = colors.cream.copy(alpha = 0.45f),
                    topLeft = Offset(w * 0.642f, h * 0.642f),
                    size = Size(w * 0.036f, h * 0.020f),
                )
            }

            // Soft shadow under overlapping Sage foreground sleeve
            val sleeveShadow = Path().apply {
                moveTo(w * 0.355f, h * 0.718f)
                cubicTo(w * 0.46f, h * 0.735f, w * 0.57f, h * 0.765f, w * 0.685f, h * 0.815f)
            }
            drawPath(
                path = sleeveShadow,
                color = colors.nocturnalPlum.copy(alpha = 0.16f),
                style = Stroke(width = w * 0.018f, cap = StrokeCap.Round),
            )

            // Foreground Botanical Sage sleeve wrapping warmly across chest
            val rightSleeve = Path().apply {
                moveTo(w * 0.745f, h * 0.76f)
                cubicTo(w * 0.62f, h * 0.685f, w * 0.48f, h * 0.662f, w * 0.355f, h * 0.652f)
                cubicTo(w * 0.342f, h * 0.672f, w * 0.344f, h * 0.702f, w * 0.362f, h * 0.712f)
                cubicTo(w * 0.485f, h * 0.728f, w * 0.605f, h * 0.760f, w * 0.715f, h * 0.828f)
                close()
            }
            drawPath(
                path = rightSleeve,
                brush = Brush.horizontalGradient(
                    colors = listOf(colors.sage, colors.aquaSage.copy(alpha = 0.90f)),
                    startX = w * 0.34f,
                    endX = w * 0.75f,
                ),
            )
            drawLine(
                color = colors.cream.copy(alpha = 0.42f),
                start = Offset(w * 0.368f, h * 0.656f),
                end = Offset(w * 0.372f, h * 0.708f),
                strokeWidth = 1.2.dp.toPx(),
                cap = StrokeCap.Round,
            )
            // Contoured left hand resting gently on right shoulder
            rotate(degrees = -16f, pivot = Offset(w * 0.335f, h * 0.682f)) {
                drawOval(
                    color = BrandWarmStone,
                    topLeft = Offset(w * 0.298f, h * 0.656f),
                    size = Size(w * 0.074f, h * 0.052f),
                )
                drawOval(
                    color = colors.cream.copy(alpha = 0.45f),
                    topLeft = Offset(w * 0.312f, h * 0.663f),
                    size = Size(w * 0.036f, h * 0.020f),
                )
            }
        }

        // Floating Honey Gold & Lavender botanical sparkles + gently rising heart above
        val sparkleAlpha = 0.68f + 0.30f * breathFloat
        drawFourPointSparkle(
            Offset(w * 0.25f, h * 0.24f - floatDy * 0.7f),
            w * (0.036f + 0.008f * breathFloat),
            colors.honeyGold.copy(alpha = sparkleAlpha),
        )
        drawFourPointSparkle(
            Offset(w * 0.76f, h * 0.28f + floatDy * 0.6f),
            w * (0.032f + 0.006f * (1f - breathFloat)),
            colors.honeyGold.copy(alpha = 0.96f - 0.26f * breathFloat),
        )
        drawFourPointSparkle(
            Offset(w * 0.72f, h * 0.16f - floatDy * 0.5f),
            w * 0.023f,
            colors.lavender.copy(alpha = sparkleAlpha),
        )
        drawMiniHeart(
            center = Offset(w * 0.50f, h * 0.145f - floatDy),
            heartSize = w * 0.076f,
            color = colors.lavender,
            rotationDeg = (breathFloat - 0.5f) * 5f,
        )
    }
}

/**
 * Bespoke Compose Canvas frosted apothecary gratitude jar with authentic frosted glass depth,
 * curved specular glass sheen, inner refraction highlights, layered cork & bevelled Honey Gold
 * collar lid with botanical twin-leaf accent, and multi-phase drifting hearts.
 */
@Composable
fun GratitudeHeartJarCanvasIllustration(modifier: Modifier = Modifier) {
    val colors = SereneTheme.colors
    val isDark = colors.isDarkCanvas
    val infinite = rememberInfiniteTransition(label = "gratitude_jar_ambient")
    // Coprime continuous oscillators for natural, independent multi-phase heart buoyancy
    val phaseA by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "gratitude_jar_phase_a",
    )
    val phaseB by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "gratitude_jar_phase_b",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val waveA = sin(phaseA.toDouble()).toFloat()
        val waveB = cos(phaseB.toDouble()).toFloat()
        val shimmerA = 0.5f + 0.5f * sin((phaseA + 0.6f).toDouble()).toFloat()
        val shimmerB = 0.5f + 0.5f * cos((phaseB - 0.5f).toDouble()).toFloat()
        val shimmerC = 0.5f + 0.5f * sin((phaseA + phaseB * 0.5f).toDouble()).toFloat()

        // Layered Soft Lilac, Aqua Sage & warm sunlit Honey Gold watercolor halo behind the jar
        val haloCenter = Offset(w * 0.50f, h * 0.56f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.softLilac.copy(alpha = (if (isDark) 0.25f else 0.54f) + 0.04f * shimmerA),
                    colors.aquaSage.copy(alpha = if (isDark) 0.14f else 0.28f),
                    Color.Transparent,
                ),
                center = haloCenter,
                radius = w * (0.47f + 0.012f * waveA),
            ),
            radius = w * (0.47f + 0.012f * waveA),
            center = haloCenter,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.honeyGold.copy(alpha = (if (isDark) 0.14f else 0.20f) + 0.04f * shimmerB),
                    colors.sage.copy(alpha = if (isDark) 0.14f else 0.20f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.50f, h * 0.54f),
                radius = w * 0.32f,
            ),
            radius = w * 0.32f,
            center = Offset(w * 0.50f, h * 0.54f),
        )

        // Two-tier soft grounding shadow beneath the glass base
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (isDark) colors.nocturnalPlum.copy(alpha = 0.72f) else colors.warmStone.copy(alpha = 0.78f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.50f, h * 0.895f),
                radius = w * 0.30f,
            ),
            topLeft = Offset(w * 0.21f, h * 0.858f),
            size = Size(w * 0.58f, h * 0.078f),
        )
        drawOval(
            color = if (isDark) colors.nocturnalPlum.copy(alpha = 0.52f) else BrandOliveInk.copy(alpha = 0.12f),
            topLeft = Offset(w * 0.31f, h * 0.874f),
            size = Size(w * 0.38f, h * 0.036f),
        )

        // Sculpted apothecary jar body silhouette
        val jarLeft = w * 0.255f
        val jarRight = w * 0.745f
        val jarTop = h * 0.255f
        val jarBottom = h * 0.885f
        val jarBody = Path().apply {
            moveTo(w * 0.355f, jarTop)
            lineTo(w * 0.645f, jarTop)
            cubicTo(w * 0.660f, h * 0.318f, jarRight, h * 0.332f, jarRight, h * 0.432f)
            lineTo(jarRight, h * 0.788f)
            cubicTo(jarRight, jarBottom, w * 0.662f, jarBottom, w * 0.50f, jarBottom)
            cubicTo(w * 0.338f, jarBottom, jarLeft, jarBottom, jarLeft, h * 0.788f)
            lineTo(jarLeft, h * 0.432f)
            cubicTo(jarLeft, h * 0.332f, w * 0.340f, h * 0.318f, w * 0.355f, jarTop)
            close()
        }

        // Translucent frosted glass back-wall fill adapted for Warm Cream & Nocturnal Plum
        drawPath(
            path = jarBody,
            brush = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(
                        colors.cream.copy(alpha = 0.22f),
                        colors.softLilac.copy(alpha = 0.16f),
                        colors.aquaSage.copy(alpha = 0.12f),
                        colors.cardSurface.copy(alpha = 0.48f),
                    )
                } else {
                    listOf(
                        colors.boneWhite.copy(alpha = 0.96f),
                        colors.cream.copy(alpha = 0.90f),
                        colors.softLilac.copy(alpha = 0.46f),
                        colors.aquaSage.copy(alpha = 0.30f),
                    )
                },
                startY = jarTop,
                endY = jarBottom,
            ),
        )

        // Warm inner frosted luminescence radiating softly from the collected gratitude hearts
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.honeyGold.copy(alpha = (if (isDark) 0.16f else 0.22f) + 0.04f * shimmerA),
                    colors.softLilac.copy(alpha = if (isDark) 0.10f else 0.18f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.50f, h * 0.64f),
                radius = w * 0.24f,
            ),
            radius = w * 0.24f,
            center = Offset(w * 0.50f, h * 0.64f),
        )

        // Recessed cork stopper peeking softly inside the frosted glass neck
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    colors.terracotta.copy(alpha = if (isDark) 0.52f else 0.44f),
                    colors.honeyGold.copy(alpha = if (isDark) 0.58f else 0.56f),
                    colors.terracotta.copy(alpha = if (isDark) 0.46f else 0.38f),
                ),
                startX = w * 0.375f,
                endX = w * 0.625f,
            ),
            topLeft = Offset(w * 0.375f, h * 0.275f),
            size = Size(w * 0.25f, h * 0.050f),
            cornerRadius = CornerRadius(w * 0.025f, w * 0.025f),
        )

        // Subtle glass neck cast-shadow meniscus right beneath the lid collar
        drawOval(
            color = if (isDark) colors.nocturnalPlum.copy(alpha = 0.32f) else colors.oliveGreen.copy(alpha = 0.12f),
            topLeft = Offset(w * 0.345f, h * 0.285f),
            size = Size(w * 0.31f, h * 0.030f),
        )

        // Heavy-bottomed glass base inner meniscus thickness crescent
        val baseMeniscus = Path().apply {
            moveTo(w * 0.315f, h * 0.818f)
            cubicTo(w * 0.385f, h * 0.866f, w * 0.615f, h * 0.866f, w * 0.685f, h * 0.818f)
            cubicTo(w * 0.625f, h * 0.848f, w * 0.375f, h * 0.848f, w * 0.315f, h * 0.818f)
            close()
        }
        drawPath(
            path = baseMeniscus,
            color = if (isDark) colors.aquaSage.copy(alpha = 0.26f) else colors.boneWhite.copy(alpha = 0.72f),
        )

        val heartGlint = colors.boneWhite.copy(alpha = if (isDark) 0.52f else 0.64f)

        // Multi-phase gently buoyant hearts inside the jar (each on its own harmonic phase)
        val h1Dy = sin((phaseA + 0.3f).toDouble()).toFloat() * h * 0.008f
        val h2Dy = sin((phaseB + 1.4f).toDouble()).toFloat() * h * 0.009f
        val h3Dy = sin((phaseA + 2.1f).toDouble()).toFloat() * h * 0.012f
        val h4Dy = cos((phaseB + 0.5f).toDouble()).toFloat() * h * 0.011f
        val h5Dy = sin((phaseA + 3.8f).toDouble()).toFloat() * h * 0.012f
        val h6Dy = cos((phaseA + 1.2f).toDouble()).toFloat() * h * 0.014f

        drawMiniHeart(
            center = Offset(w * 0.405f + waveB * w * 0.005f, h * 0.748f + h1Dy),
            heartSize = w * 0.114f,
            color = colors.lavender,
            rotationDeg = -12f + waveA * 2.5f,
            highlightColor = heartGlint,
        )
        drawMiniHeart(
            center = Offset(w * 0.585f - waveA * w * 0.005f, h * 0.764f + h2Dy),
            heartSize = w * 0.122f,
            color = colors.sage,
            rotationDeg = 11f - waveB * 2.5f,
            highlightColor = heartGlint,
        )
        drawMiniHeart(
            center = Offset(w * 0.500f + waveA * w * 0.006f, h * 0.642f + h3Dy),
            heartSize = w * 0.134f,
            color = if (isDark) colors.aquaSage.copy(alpha = 0.94f) else colors.oliveGreen.copy(alpha = 0.90f),
            rotationDeg = -4f + waveB * 3.2f,
            highlightColor = heartGlint,
        )
        drawMiniHeart(
            center = Offset(w * 0.382f - waveB * w * 0.006f, h * 0.568f + h4Dy),
            heartSize = w * 0.096f,
            color = colors.honeyGold,
            rotationDeg = -17f - waveA * 3.5f,
            highlightColor = heartGlint,
        )
        drawMiniHeart(
            center = Offset(w * 0.620f + waveB * w * 0.006f, h * 0.578f + h5Dy),
            heartSize = w * 0.102f,
            color = colors.lavender.copy(alpha = 0.92f),
            rotationDeg = 14f + waveA * 3.2f,
            highlightColor = heartGlint,
        )
        drawMiniHeart(
            center = Offset(w * 0.486f - waveA * w * 0.007f, h * 0.464f + h6Dy),
            heartSize = w * 0.104f,
            color = colors.sage,
            rotationDeg = 6f - waveB * 3.8f,
            highlightColor = heartGlint,
        )

        // Soft frosted front-glass atmospheric veil layered OVER inner hearts for authentic depth
        drawPath(
            path = jarBody,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    colors.boneWhite.copy(alpha = if (isDark) 0.10f else 0.24f),
                    Color.Transparent,
                    Color.Transparent,
                    colors.aquaSage.copy(alpha = if (isDark) 0.11f else 0.16f),
                ),
                startX = jarLeft,
                endX = jarRight,
            ),
        )

        // Curved Aqua Sage & Soft Lilac right-side inner glass refraction arc
        val rightRefraction = Path().apply {
            moveTo(w * 0.668f, h * 0.358f)
            cubicTo(w * 0.706f, h * 0.402f, w * 0.708f, h * 0.545f, w * 0.702f, h * 0.746f)
            cubicTo(w * 0.698f, h * 0.798f, w * 0.674f, h * 0.832f, w * 0.635f, h * 0.848f)
        }
        drawPath(
            path = rightRefraction,
            brush = Brush.verticalGradient(
                colors = listOf(
                    colors.softLilac.copy(alpha = if (isDark) 0.34f else 0.48f),
                    colors.aquaSage.copy(alpha = if (isDark) 0.44f else 0.58f),
                    colors.boneWhite.copy(alpha = if (isDark) 0.22f else 0.42f),
                ),
                startY = h * 0.358f,
                endY = h * 0.848f,
            ),
            style = Stroke(width = w * 0.016f, cap = StrokeCap.Round),
        )

        // Sweeping curved specular glass highlight hugging the left shoulder & belly contour
        val leftSpecularGlow = Path().apply {
            moveTo(w * 0.334f, h * 0.352f)
            cubicTo(w * 0.296f, h * 0.400f, w * 0.296f, h * 0.558f, w * 0.302f, h * 0.748f)
        }
        drawPath(
            path = leftSpecularGlow,
            color = colors.boneWhite.copy(alpha = (if (isDark) 0.20f else 0.36f) + 0.06f * shimmerA),
            style = Stroke(width = w * 0.044f, cap = StrokeCap.Round),
        )
        val leftSpecularCore = Path().apply {
            moveTo(w * 0.324f, h * 0.422f)
            cubicTo(w * 0.304f, h * 0.488f, w * 0.304f, h * 0.625f, w * 0.309f, h * 0.735f)
        }
        drawPath(
            path = leftSpecularCore,
            color = colors.boneWhite.copy(alpha = (if (isDark) 0.64f else 0.94f) + 0.04f * shimmerA),
            style = Stroke(width = w * 0.020f, cap = StrokeCap.Round),
        )
        // Curved shoulder specular droplet glint
        drawCircle(
            color = colors.boneWhite.copy(alpha = if (isDark) 0.74f else 0.98f),
            radius = w * 0.014f,
            center = Offset(w * 0.332f, h * 0.364f),
        )

        // Subtle inner rim refraction highlight + crisp outer hairline glass contour
        drawPath(
            path = jarBody,
            color = colors.boneWhite.copy(alpha = if (isDark) 0.20f else 0.46f),
            style = Stroke(width = w * 0.026f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawPath(
            path = jarBody,
            color = if (isDark) colors.honeyGold.copy(alpha = 0.54f) else colors.oliveGreen.copy(alpha = 0.48f),
            style = Stroke(width = w * 0.014f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Sculpted Olive Green upper cap with soft sunlit vertical depth & specular crown glint
        val capRectTopLeft = Offset(w * 0.332f, h * 0.202f)
        val capRectSize = Size(w * 0.336f, h * 0.062f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    colors.sage,
                    colors.oliveGreen,
                ),
                startY = capRectTopLeft.y,
                endY = capRectTopLeft.y + capRectSize.height,
            ),
            topLeft = capRectTopLeft,
            size = capRectSize,
            cornerRadius = CornerRadius(w * 0.062f, w * 0.062f),
        )
        drawLine(
            color = colors.boneWhite.copy(alpha = if (isDark) 0.36f else 0.52f),
            start = Offset(w * 0.382f, h * 0.218f),
            end = Offset(w * 0.548f, h * 0.218f),
            strokeWidth = w * 0.011f,
            cap = StrokeCap.Round,
        )

        // Bevelled Honey Gold metallic collar rim with specular band & hairline trim
        val collarTopLeft = Offset(w * 0.306f, h * 0.250f)
        val collarSize = Size(w * 0.388f, h * 0.039f)
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    colors.honeyGold.copy(alpha = 0.86f),
                    colors.boneWhite.copy(alpha = if (isDark) 0.80f else 0.92f),
                    colors.honeyGold,
                    colors.honeyGold.copy(alpha = 0.78f),
                ),
                startX = collarTopLeft.x,
                endX = collarTopLeft.x + collarSize.width,
            ),
            topLeft = collarTopLeft,
            size = collarSize,
            cornerRadius = CornerRadius(w * 0.055f, w * 0.055f),
        )
        drawRoundRect(
            color = colors.oliveGreen.copy(alpha = if (isDark) 0.52f else 0.42f),
            topLeft = collarTopLeft,
            size = collarSize,
            cornerRadius = CornerRadius(w * 0.055f, w * 0.055f),
            style = Stroke(width = w * 0.010f),
        )

        // Delicate botanical twin-leaf olive sprig charm tucked at the right collar rim
        val charmAnchor = Offset(w * 0.672f, h * 0.272f)
        drawBotanicalLeaf(
            origin = charmAnchor,
            length = w * 0.088f,
            width = w * 0.028f,
            angleDeg = 22f + waveA * 3.5f,
            color = if (isDark) colors.aquaSage else colors.sage,
            veinColor = colors.honeyGold.copy(alpha = 0.72f),
            curveDirection = 1f,
            shadeColor = colors.oliveGreen.copy(alpha = 0.22f),
            showPetiole = false,
        )
        drawBotanicalLeaf(
            origin = charmAnchor,
            length = w * 0.072f,
            width = w * 0.023f,
            angleDeg = 68f + waveB * 3.0f,
            color = colors.oliveGreen.copy(alpha = if (isDark) 0.90f else 0.86f),
            veinColor = colors.honeyGold.copy(alpha = 0.65f),
            curveDirection = -1f,
            shadeColor = colors.nocturnalPlum.copy(alpha = 0.18f),
            showPetiole = false,
        )
        drawCircle(
            color = colors.honeyGold,
            radius = w * 0.014f,
            center = charmAnchor,
        )

        // Multi-phase gently ascending hearts floating above the jar rim
        val rising1Dy = sin((phaseA + 0.9f).toDouble()).toFloat() * h * 0.018f
        val rising2Dy = cos((phaseB + 0.4f).toDouble()).toFloat() * h * 0.016f
        val rising3Dy = sin((phaseB + 2.3f).toDouble()).toFloat() * h * 0.015f
        drawMiniHeart(
            center = Offset(w * 0.425f + waveA * w * 0.010f, h * 0.132f - rising1Dy),
            heartSize = w * 0.076f,
            color = colors.lavender,
            rotationDeg = -11f + waveB * 5f,
            highlightColor = heartGlint,
        )
        drawMiniHeart(
            center = Offset(w * 0.578f - waveB * w * 0.009f, h * 0.098f + rising2Dy),
            heartSize = w * 0.060f,
            color = colors.honeyGold,
            rotationDeg = 13f - waveA * 5.5f,
            highlightColor = heartGlint,
        )
        drawMiniHeart(
            center = Offset(w * 0.506f + waveB * w * 0.007f, h * 0.155f + rising3Dy),
            heartSize = w * 0.048f,
            color = if (isDark) colors.aquaSage else colors.sage,
            rotationDeg = 4f + waveA * 4f,
            highlightColor = heartGlint,
        )

        // Three staggered twinkling Honey Gold & Lavender sparkles framing the jar
        drawFourPointSparkle(
            center = Offset(w * 0.195f, h * 0.342f - waveA * h * 0.010f),
            radius = w * (0.029f + 0.008f * shimmerA),
            color = colors.honeyGold.copy(alpha = 0.64f + 0.32f * shimmerA),
        )
        drawFourPointSparkle(
            center = Offset(w * 0.805f, h * 0.392f + waveB * h * 0.010f),
            radius = w * (0.024f + 0.007f * shimmerB),
            color = colors.honeyGold.copy(alpha = 0.62f + 0.34f * shimmerB),
        )
        drawFourPointSparkle(
            center = Offset(w * 0.728f, h * 0.148f - waveB * h * 0.008f),
            radius = w * (0.018f + 0.005f * shimmerC),
            color = colors.lavender.copy(alpha = (if (isDark) 0.52f else 0.62f) + 0.28f * shimmerC),
        )
    }
}

/**
 * Full-bleed Olive & Vine serene botanical lavender-and-olive watercolor backdrop
 * with multi-harmonic wind-swaying arching Mediterranean olive branches across three depth
 * planes (background bokeh, midground arching boughs, foreground sunlit sprigs), dappled
 * canopy sun rays, and gently drifting pollen/dew motes.
 */
@Composable
fun BotanicalFoliageBackdropCanvas(modifier: Modifier = Modifier) {
    val colors = SereneTheme.colors
    val infinite = rememberInfiniteTransition(label = "botanical_backdrop_breeze")
    // Coprime dual harmonic oscillators for natural, non-repetitive Mediterranean breeze motion
    val primaryPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10_400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "botanical_primary_wind",
    )
    val gustPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6_700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "botanical_gust_ripple",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        fun harmonicWind(phaseOffset: Float, amplitude: Float): Float {
            return (sin(primaryPhase + phaseOffset) * 0.72f +
                sin(gustPhase + phaseOffset * 1.65f) * 0.28f) * amplitude
        }

        val canopyDrift = harmonicWind(0.0f, 1f)
        val shimmerA = (sin(primaryPhase + 0.4f) + 1f) * 0.5f
        val shimmerB = (sin(gustPhase + 2.1f) + 1f) * 0.5f
        val shimmerC = (sin(primaryPhase + 3.8f) + 1f) * 0.5f

        // Theme-adaptive deep botanical gradient base preserving crisp white quote contrast across light & dark presets
        val canopyMid = if (colors.isDarkCanvas) colors.deepPlum else colors.oliveGreen.copy(alpha = 0.92f)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    if (colors.isDarkCanvas) colors.cardSurface else colors.oliveGreen,
                    canopyMid,
                    colors.nocturnalPlum,
                ),
            ),
        )

        // Luminous Lavender & Deep Plum watercolor wash near top-right & center
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.lavender.copy(alpha = 0.30f + 0.05f * shimmerA),
                    colors.deepPlum.copy(alpha = 0.24f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.78f + canopyDrift * w * 0.014f, h * 0.24f),
                radius = maxOf(w, h) * 0.56f,
            ),
            radius = maxOf(w, h) * 0.56f,
            center = Offset(w * 0.78f + canopyDrift * w * 0.014f, h * 0.24f),
        )

        // Soft Sage botanical glow behind center quote
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.sage.copy(alpha = 0.23f + 0.05f * shimmerB),
                    colors.aquaSage.copy(alpha = 0.12f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.36f - canopyDrift * w * 0.012f, h * 0.48f),
                radius = maxOf(w, h) * 0.54f,
            ),
            radius = maxOf(w, h) * 0.54f,
            center = Offset(w * 0.36f - canopyDrift * w * 0.012f, h * 0.48f),
        )

        // Layer 1 (Background atmospheric bokeh foliage silhouettes — slow, low alpha)
        drawArchingOliveBranch(
            p0 = Offset(-w * 0.06f, h * 0.18f),
            p1 = Offset(w * 0.10f, h * 0.12f),
            p2 = Offset(w * 0.24f, h * 0.16f),
            p3 = Offset(w * 0.38f, h * 0.25f),
            stemColor = colors.sage.copy(alpha = 0.13f),
            leafColor = colors.sage.copy(alpha = 0.12f),
            veinColor = colors.cream.copy(alpha = 0.08f),
            shadeColor = colors.nocturnalPlum.copy(alpha = 0.08f),
            baseLeafLength = w * 0.16f,
            stemBaseWidth = 1.6.dp.toPx(),
            nodeFractions = listOf(0.26f, 0.54f, 0.80f),
            swayDeg = harmonicWind(0.3f, 2.2f),
        )
        drawArchingOliveBranch(
            p0 = Offset(w * 1.06f, h * 0.22f),
            p1 = Offset(w * 0.90f, h * 0.14f),
            p2 = Offset(w * 0.76f, h * 0.18f),
            p3 = Offset(w * 0.62f, h * 0.27f),
            stemColor = colors.lavender.copy(alpha = 0.13f),
            leafColor = colors.lavender.copy(alpha = 0.13f),
            veinColor = colors.cream.copy(alpha = 0.08f),
            shadeColor = colors.nocturnalPlum.copy(alpha = 0.08f),
            baseLeafLength = w * 0.15f,
            stemBaseWidth = 1.5.dp.toPx(),
            nodeFractions = listOf(0.28f, 0.58f, 0.84f),
            swayDeg = harmonicWind(1.9f, -2.0f),
        )

        // Subtle warm depth vignette around perimeter for gallery-grade quote legibility
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    colors.nocturnalPlum.copy(alpha = 0.28f),
                ),
                center = Offset(w * 0.5f, h * 0.48f),
                radius = maxOf(w, h) * 0.76f,
            ),
        )

        // Soft diagonal sunlit watercolor light rays gently drifting through olive canopy
        val rayShiftA = harmonicWind(0.2f, w * 0.020f)
        val rayShiftB = harmonicWind(2.4f, w * 0.015f)
        val sunRayPrimary = Path().apply {
            moveTo(w * 0.14f + rayShiftA, 0f)
            lineTo(w * 0.44f + rayShiftA, 0f)
            lineTo(w * 0.78f + rayShiftA, h)
            lineTo(w * 0.42f + rayShiftA, h)
            close()
        }
        drawPath(
            path = sunRayPrimary,
            brush = Brush.linearGradient(
                colors = listOf(
                    colors.cream.copy(alpha = 0.10f + 0.03f * shimmerA),
                    colors.honeyGold.copy(alpha = 0.055f),
                    Color.Transparent,
                ),
                start = Offset(w * 0.25f, 0f),
                end = Offset(w * 0.65f, h * 0.88f),
            ),
        )
        val sunRaySecondary = Path().apply {
            moveTo(w * 0.56f - rayShiftB, 0f)
            lineTo(w * 0.74f - rayShiftB, 0f)
            lineTo(w * 1.04f - rayShiftB, h * 0.74f)
            lineTo(w * 0.84f - rayShiftB, h * 0.82f)
            close()
        }
        drawPath(
            path = sunRaySecondary,
            brush = Brush.linearGradient(
                colors = listOf(
                    colors.aquaSage.copy(alpha = 0.08f + 0.025f * shimmerB),
                    colors.cream.copy(alpha = 0.04f),
                    Color.Transparent,
                ),
                start = Offset(w * 0.64f, 0f),
                end = Offset(w * 0.94f, h * 0.78f),
            ),
        )

        // Subtle arched Honey Gold hairline inner botanical frame (visible on tall quote canvases)
        if (h > w * 0.85f) {
            val insetX = 16.dp.toPx()
            val topArchY = h * 0.12f
            val archPeakY = h * 0.06f
            val bottomY = h * 0.78f
            val innerArch = Path().apply {
                moveTo(insetX, bottomY)
                lineTo(insetX, topArchY)
                quadraticTo(w * 0.5f, archPeakY, w - insetX, topArchY)
                lineTo(w - insetX, bottomY)
            }
            drawPath(
                path = innerArch,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colors.honeyGold.copy(alpha = 0.36f),
                        colors.honeyGold.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                ),
                style = Stroke(width = 0.85.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        // Sweeping Honey Gold watercolor Bezier ribbon curves
        val upperGoldCurve = Path().apply {
            moveTo(-w * 0.06f, h * 0.26f)
            cubicTo(w * 0.28f, h * 0.12f + canopyDrift * h * 0.01f, w * 0.64f, h * 0.36f, w * 1.06f, h * 0.16f)
        }
        drawPath(
            path = upperGoldCurve,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    colors.honeyGold.copy(alpha = 0.40f),
                    colors.honeyGold.copy(alpha = 0.62f),
                    Color.Transparent,
                ),
            ),
            style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
        )
        val lowerGoldCurve = Path().apply {
            moveTo(-w * 0.05f, h * 0.74f)
            cubicTo(w * 0.34f, h * 0.84f, w * 0.68f, h * 0.64f - canopyDrift * h * 0.01f, w * 1.05f, h * 0.78f)
        }
        drawPath(
            path = lowerGoldCurve,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    colors.honeyGold.copy(alpha = 0.36f),
                    colors.honeyGold.copy(alpha = 0.52f),
                    Color.Transparent,
                ),
            ),
            style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
        )

        // Layer 2 & 3 (Midground & Foreground crisp arching Mediterranean olive branches framing all 4 corners)
        // Top-left overhanging olive bough
        drawArchingOliveBranch(
            p0 = Offset(-w * 0.04f, h * 0.02f),
            p1 = Offset(w * 0.10f, h * 0.06f),
            p2 = Offset(w * 0.24f, h * 0.13f),
            p3 = Offset(w * 0.36f, h * 0.22f),
            stemColor = colors.honeyGold.copy(alpha = 0.42f),
            leafColor = colors.sage.copy(alpha = 0.34f),
            veinColor = colors.honeyGold.copy(alpha = 0.44f),
            shadeColor = colors.nocturnalPlum.copy(alpha = 0.18f),
            baseLeafLength = w * 0.155f,
            stemBaseWidth = 1.8.dp.toPx(),
            nodeFractions = listOf(0.18f, 0.40f, 0.62f, 0.84f),
            swayDeg = harmonicWind(0.0f, 3.4f),
            berryColor = colors.honeyGold.copy(alpha = 0.72f),
            berryHighlight = colors.cream.copy(alpha = 0.70f),
            berryNodeIndex = 1,
        )
        // Top-right overhanging olive & soft lavender sprig
        drawArchingOliveBranch(
            p0 = Offset(w * 1.04f, h * 0.04f),
            p1 = Offset(w * 0.88f, h * 0.08f),
            p2 = Offset(w * 0.75f, h * 0.15f),
            p3 = Offset(w * 0.64f, h * 0.23f),
            stemColor = colors.honeyGold.copy(alpha = 0.40f),
            leafColor = colors.lavender.copy(alpha = 0.32f),
            veinColor = colors.honeyGold.copy(alpha = 0.42f),
            shadeColor = colors.nocturnalPlum.copy(alpha = 0.18f),
            baseLeafLength = w * 0.145f,
            stemBaseWidth = 1.7.dp.toPx(),
            nodeFractions = listOf(0.20f, 0.44f, 0.68f, 0.88f),
            swayDeg = harmonicWind(1.5f, -3.2f),
            berryColor = colors.honeyGold.copy(alpha = 0.68f),
            berryHighlight = colors.cream.copy(alpha = 0.68f),
            berryNodeIndex = 2,
        )

        // Bottom-left upward-reaching olive branch
        drawArchingOliveBranch(
            p0 = Offset(-w * 0.04f, h * 0.94f),
            p1 = Offset(w * 0.09f, h * 0.86f),
            p2 = Offset(w * 0.22f, h * 0.80f),
            p3 = Offset(w * 0.34f, h * 0.75f),
            stemColor = colors.honeyGold.copy(alpha = 0.38f),
            leafColor = colors.sage.copy(alpha = 0.30f),
            veinColor = colors.honeyGold.copy(alpha = 0.40f),
            shadeColor = colors.nocturnalPlum.copy(alpha = 0.18f),
            baseLeafLength = w * 0.15f,
            stemBaseWidth = 1.7.dp.toPx(),
            nodeFractions = listOf(0.22f, 0.48f, 0.74f),
            swayDeg = harmonicWind(2.8f, -3.0f),
            berryColor = colors.honeyGold.copy(alpha = 0.66f),
            berryHighlight = colors.cream.copy(alpha = 0.64f),
            berryNodeIndex = 1,
        )

        // Bottom-right graceful framing olive branch
        drawArchingOliveBranch(
            p0 = Offset(w * 1.04f, h * 0.92f),
            p1 = Offset(w * 0.89f, h * 0.84f),
            p2 = Offset(w * 0.76f, h * 0.78f),
            p3 = Offset(w * 0.64f, h * 0.73f),
            stemColor = colors.honeyGold.copy(alpha = 0.40f),
            leafColor = colors.sage.copy(alpha = 0.33f),
            veinColor = colors.honeyGold.copy(alpha = 0.42f),
            shadeColor = colors.nocturnalPlum.copy(alpha = 0.18f),
            baseLeafLength = w * 0.155f,
            stemBaseWidth = 1.75.dp.toPx(),
            nodeFractions = listOf(0.20f, 0.44f, 0.68f, 0.90f),
            swayDeg = harmonicWind(4.1f, 3.3f),
            berryColor = colors.honeyGold.copy(alpha = 0.72f),
            berryHighlight = colors.cream.copy(alpha = 0.68f),
            berryNodeIndex = 1,
        )

        // Delicate softly shimmering & gently drifting Honey Gold & Cream pollen motes
        drawFourPointSparkle(
            Offset(w * 0.18f + harmonicWind(0.7f, w * 0.008f), h * 0.30f + harmonicWind(1.4f, h * 0.006f)),
            w * (0.017f + 0.004f * shimmerA),
            colors.honeyGold.copy(alpha = 0.46f + 0.30f * shimmerA),
        )
        drawFourPointSparkle(
            Offset(w * 0.82f + harmonicWind(2.2f, w * 0.008f), h * 0.26f + harmonicWind(3.1f, h * 0.006f)),
            w * (0.015f + 0.004f * shimmerB),
            colors.honeyGold.copy(alpha = 0.44f + 0.32f * shimmerB),
        )
        drawFourPointSparkle(
            Offset(w * 0.76f + harmonicWind(4.0f, w * 0.007f), h * 0.64f + harmonicWind(0.5f, h * 0.006f)),
            w * (0.014f + 0.003f * shimmerC),
            colors.honeyGold.copy(alpha = 0.42f + 0.28f * shimmerC),
        )

        val motes = listOf(
            Triple(0.24f, 0.68f, 0.0055f),
            Triple(0.54f, 0.18f, 0.0048f),
            Triple(0.32f, 0.20f, 0.0042f),
            Triple(0.68f, 0.38f, 0.0040f),
        )
        motes.forEachIndexed { idx, (fx, fy, fr) ->
            val phaseOff = idx * 1.45f
            val moteAlpha = 0.20f + 0.18f * ((sin(gustPhase + phaseOff) + 1f) * 0.5f)
            val dx = harmonicWind(phaseOff, w * 0.012f)
            val dy = sin(primaryPhase + phaseOff) * h * 0.010f
            drawCircle(
                color = colors.cream.copy(alpha = moteAlpha),
                radius = w * fr,
                center = Offset(w * fx + dx, h * fy + dy),
            )
        }
    }
}

/**
 * Calm editorial illustrated video-consultation studio scene for Dr. Hannah Lector
 * (Certified Psychiatrist) in the Olive & Vine botanical palette, featuring warm sunlit
 * window atmosphere, sculpted tailored lapels, soft tonal shading, and gentle living presence.
 */
@Composable
fun SpecialistPortraitCanvasIllustration(modifier: Modifier = Modifier) {
    val colors = SereneTheme.colors
    val infinite = rememberInfiniteTransition(label = "specialist_studio_presence")
    val presencePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "specialist_breath_phase",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        // Aspect-safe portrait coordinate unit so landscape, foldables, and tablets never stretch facial features
        val unit = minOf(w, h * 0.62f)
        val portraitTop = (h - unit * 1.48f) * 0.44f
        val px = { fx: Float -> cx + (fx - 0.5f) * unit }
        val py = { fy: Float -> portraitTop + fy * unit * 1.48f }
        val breathWave = sin(presencePhase)
        val breathDy = breathWave * unit * 0.008f
        val saplingSway = sin(presencePhase + 0.9f) * 2.2f

        // Theme-adaptive studio wall gradient backdrop (never washes out in dark mode)
        val studioMid = if (colors.isDarkCanvas) colors.deepPlum else colors.oliveGreen.copy(alpha = 0.92f)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    if (colors.isDarkCanvas) colors.cardSurface else colors.oliveGreen,
                    studioMid,
                    colors.nocturnalPlum.copy(alpha = 0.96f),
                ),
            ),
        )

        // Subtle warm studio radial ambience behind the window frame
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.13f else 0.18f),
                    Color.Transparent,
                ),
                center = Offset(cx, py(0.34f)),
                radius = maxOf(w, h) * 0.56f,
            ),
            radius = maxOf(w, h) * 0.56f,
            center = Offset(cx, py(0.34f)),
        )

        // Arched sunlit studio window behind clinician (Cream, Bone White & Warm Stone)
        val winLeft = px(0.10f)
        val winRight = px(0.90f)
        val winArchTop = py(0.08f)
        val winSpringY = py(0.34f)
        val winBottom = py(0.76f)
        val windowPath = Path().apply {
            moveTo(winLeft, winBottom)
            lineTo(winLeft, winSpringY)
            cubicTo(winLeft, winArchTop, winRight, winArchTop, winRight, winSpringY)
            lineTo(winRight, winBottom)
            close()
        }
        drawPath(
            path = windowPath,
            brush = Brush.verticalGradient(
                colors = if (colors.isDarkCanvas) {
                    listOf(
                        colors.cream.copy(alpha = 0.88f),
                        colors.warmStone.copy(alpha = 0.56f),
                        colors.softSurface.copy(alpha = 0.82f),
                    )
                } else {
                    listOf(
                        colors.boneWhite,
                        colors.cream,
                        colors.warmStone,
                    )
                },
                startY = winArchTop,
                endY = winBottom,
            ),
        )
        // Soft golden morning light halo & gentle diagonal sunbeam inside arched window
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.honeyGold.copy(alpha = 0.24f + 0.04f * ((breathWave + 1f) * 0.5f)),
                    colors.softLilac.copy(alpha = 0.12f),
                    Color.Transparent,
                ),
                center = Offset(cx - unit * 0.06f, py(0.24f)),
                radius = unit * 0.44f,
            ),
            radius = unit * 0.44f,
            center = Offset(cx - unit * 0.06f, py(0.24f)),
        )
        val studioSunbeam = Path().apply {
            moveTo(px(0.22f), py(0.14f))
            lineTo(px(0.46f), py(0.12f))
            lineTo(px(0.84f), py(0.74f))
            lineTo(px(0.56f), py(0.74f))
            close()
        }
        drawPath(
            path = studioSunbeam,
            brush = Brush.linearGradient(
                colors = listOf(
                    colors.honeyGold.copy(alpha = 0.14f),
                    colors.cream.copy(alpha = 0.06f),
                    Color.Transparent,
                ),
                start = Offset(px(0.32f), py(0.14f)),
                end = Offset(px(0.74f), py(0.72f)),
            ),
        )
        // Subtle Honey Gold arch trim
        drawPath(
            path = windowPath,
            color = colors.honeyGold.copy(alpha = 0.62f),
            style = Stroke(width = 1.4.dp.toPx()),
        )

        // Subtle shelf & books on right harmonized to active palette
        drawRoundRect(
            color = colors.oliveGreen.copy(alpha = 0.58f),
            topLeft = Offset(px(0.68f), py(0.37f)),
            size = Size(unit * 0.18f, unit * 0.016f),
            cornerRadius = CornerRadius(6f, 6f),
        )
        drawRoundRect(
            color = colors.sage,
            topLeft = Offset(px(0.71f), py(0.315f)),
            size = Size(unit * 0.032f, unit * 0.072f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        drawRoundRect(
            color = colors.lavender,
            topLeft = Offset(px(0.75f), py(0.328f)),
            size = Size(unit * 0.028f, unit * 0.056f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        drawRoundRect(
            color = colors.honeyGold,
            topLeft = Offset(px(0.785f), py(0.308f)),
            size = Size(unit * 0.035f, unit * 0.080f),
            cornerRadius = CornerRadius(4f, 4f),
        )

        // Potted miniature botanical olive sapling on left side of room with whisper sway
        drawArchingOliveBranch(
            p0 = Offset(px(0.21f), py(0.51f)),
            p1 = Offset(px(0.19f), py(0.45f)),
            p2 = Offset(px(0.17f), py(0.41f)),
            p3 = Offset(px(0.155f), py(0.37f)),
            stemColor = colors.oliveGreen.copy(alpha = 0.78f),
            leafColor = colors.oliveGreen.copy(alpha = 0.88f),
            veinColor = colors.cream.copy(alpha = 0.42f),
            shadeColor = colors.nocturnalPlum.copy(alpha = 0.16f),
            baseLeafLength = unit * 0.11f,
            stemBaseWidth = 1.4.dp.toPx(),
            nodeFractions = listOf(0.38f, 0.76f),
            swayDeg = saplingSway,
        )
        drawArchingOliveBranch(
            p0 = Offset(px(0.215f), py(0.51f)),
            p1 = Offset(px(0.23f), py(0.45f)),
            p2 = Offset(px(0.255f), py(0.41f)),
            p3 = Offset(px(0.275f), py(0.38f)),
            stemColor = colors.oliveGreen.copy(alpha = 0.72f),
            leafColor = colors.sage,
            veinColor = colors.cream.copy(alpha = 0.42f),
            shadeColor = colors.nocturnalPlum.copy(alpha = 0.15f),
            baseLeafLength = unit * 0.105f,
            stemBaseWidth = 1.3.dp.toPx(),
            nodeFractions = listOf(0.40f, 0.78f),
            swayDeg = -saplingSway * 0.8f,
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(colors.cream, BrandWarmStone),
                startX = px(0.155f),
                endX = px(0.265f),
            ),
            topLeft = Offset(px(0.155f), py(0.50f)),
            size = Size(unit * 0.11f, unit * 0.115f),
            cornerRadius = CornerRadius(14f, 14f),
        )
        drawRoundRect(
            color = colors.oliveGreen.copy(alpha = 0.35f),
            topLeft = Offset(px(0.155f), py(0.50f)),
            size = Size(unit * 0.11f, unit * 0.115f),
            cornerRadius = CornerRadius(14f, 14f),
            style = Stroke(width = 1.dp.toPx()),
        )

        // Gently breathing specialist portrait group
        withTransform({ translate(left = 0f, top = breathDy) }) {
            // Layered back hair silhouette with soft warm rim glow
            val hairBackPath = Path().apply {
                moveTo(px(0.325f), py(0.44f))
                cubicTo(px(0.31f), py(0.28f), px(0.69f), py(0.28f), px(0.675f), py(0.44f))
                cubicTo(px(0.69f), py(0.53f), px(0.63f), py(0.58f), cx, py(0.57f))
                cubicTo(px(0.37f), py(0.58f), px(0.31f), py(0.53f), px(0.325f), py(0.44f))
                close()
            }
            drawPath(
                path = hairBackPath,
                brush = Brush.verticalGradient(
                    colors = listOf(BrandOliveInk, colors.nocturnalPlum),
                    startY = py(0.27f),
                    endY = py(0.58f),
                ),
            )

            // Tailored Pure Bone White blazer shoulders with subtle sunlit gradient & drape folds
            val blazerPath = Path().apply {
                moveTo(px(0.15f), h + 4f)
                lineTo(px(0.175f), py(0.84f))
                cubicTo(px(0.19f), py(0.575f), px(0.315f), py(0.515f), cx, py(0.515f))
                cubicTo(px(0.685f), py(0.515f), px(0.81f), py(0.575f), px(0.825f), py(0.84f))
                lineTo(px(0.85f), h + 4f)
                close()
            }
            drawPath(
                path = blazerPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        colors.boneWhite,
                        colors.cream.copy(alpha = 0.96f),
                        colors.warmStone.copy(alpha = 0.55f),
                    ),
                    startX = px(0.16f),
                    endX = px(0.86f),
                ),
            )
            drawPath(
                path = blazerPath,
                color = BrandWarmStone.copy(alpha = 0.82f),
                style = Stroke(width = 1.2.dp.toPx()),
            )

            // Subtle shoulder & sleeve drape seams
            drawPath(
                path = Path().apply {
                    moveTo(px(0.27f), py(0.64f))
                    cubicTo(px(0.26f), py(0.74f), px(0.255f), py(0.82f), px(0.255f), py(0.92f))
                },
                color = BrandWarmStone.copy(alpha = 0.58f),
                style = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round),
            )
            drawPath(
                path = Path().apply {
                    moveTo(px(0.73f), py(0.64f))
                    cubicTo(px(0.74f), py(0.74f), px(0.745f), py(0.82f), px(0.745f), py(0.92f))
                },
                color = BrandWarmStone.copy(alpha = 0.58f),
                style = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round),
            )

            // Botanical Sage silk inner top V-neck with gentle tonal shadow
            val innerTop = Path().apply {
                moveTo(px(0.415f), py(0.515f))
                lineTo(px(0.585f), py(0.515f))
                lineTo(cx, py(0.715f))
                close()
            }
            drawPath(
                path = innerTop,
                brush = Brush.verticalGradient(
                    colors = listOf(colors.sage, colors.oliveGreen.copy(alpha = 0.85f)),
                    startY = py(0.515f),
                    endY = py(0.72f),
                ),
            )

            // Sculpted notched blazer lapels
            val leftLapel = Path().apply {
                moveTo(px(0.415f), py(0.515f))
                lineTo(px(0.365f), py(0.555f))
                lineTo(px(0.395f), py(0.605f))
                lineTo(px(0.375f), py(0.625f))
                lineTo(cx, py(0.718f))
                close()
            }
            val rightLapel = Path().apply {
                moveTo(px(0.585f), py(0.515f))
                lineTo(px(0.635f), py(0.555f))
                lineTo(px(0.605f), py(0.605f))
                lineTo(px(0.625f), py(0.625f))
                lineTo(cx, py(0.718f))
                close()
            }
            drawPath(leftLapel, color = colors.boneWhite)
            drawPath(rightLapel, color = colors.cream)
            drawPath(leftLapel, color = colors.oliveGreen.copy(alpha = 0.24f), style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round))
            drawPath(rightLapel, color = colors.oliveGreen.copy(alpha = 0.24f), style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round))

            // Neck with subtle collarbone shadow & delicate Honey Gold pendant necklace
            drawRoundRect(
                color = BrandWarmStone,
                topLeft = Offset(px(0.455f), py(0.45f)),
                size = Size(unit * 0.09f, unit * 0.125f),
                cornerRadius = CornerRadius(18f, 18f),
            )
            drawOval(
                color = colors.nocturnalPlum.copy(alpha = 0.14f),
                topLeft = Offset(px(0.455f), py(0.468f)),
                size = Size(unit * 0.09f, unit * 0.040f),
            )
            val necklaceChain = Path().apply {
                moveTo(px(0.448f), py(0.516f))
                quadraticTo(cx, py(0.562f), px(0.552f), py(0.516f))
            }
            drawPath(
                path = necklaceChain,
                color = colors.honeyGold.copy(alpha = 0.78f),
                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
            )
            drawCircle(
                color = colors.honeyGold,
                radius = unit * 0.011f,
                center = Offset(cx, py(0.542f)),
            )

            // Sculpted oval face with soft sunlit warm radial shading + delicate ears
            drawCircle(color = BrandWarmStone, radius = unit * 0.020f, center = Offset(px(0.390f), py(0.402f)))
            drawCircle(color = BrandWarmStone, radius = unit * 0.020f, center = Offset(px(0.610f), py(0.402f)))
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.cream.copy(alpha = 0.96f),
                        BrandWarmStone,
                    ),
                    center = Offset(px(0.46f), py(0.36f)),
                    radius = unit * 0.18f,
                ),
                topLeft = Offset(px(0.39f), py(0.304f)),
                size = Size(unit * 0.22f, unit * 0.256f),
            )

            // Layered parted front hair sweep with sunlit Honey Gold crown highlight
            val frontHair = Path().apply {
                moveTo(px(0.382f), py(0.386f))
                cubicTo(px(0.376f), py(0.272f), px(0.595f), py(0.262f), px(0.618f), py(0.386f))
                cubicTo(px(0.565f), py(0.340f), px(0.515f), py(0.324f), px(0.482f), py(0.330f))
                cubicTo(px(0.448f), py(0.336f), px(0.412f), py(0.354f), px(0.382f), py(0.386f))
                close()
            }
            drawPath(frontHair, color = BrandOliveInk)
            val hairRim = Path().apply {
                moveTo(px(0.418f), py(0.312f))
                cubicTo(px(0.462f), py(0.285f), px(0.530f), py(0.282f), px(0.574f), py(0.305f))
            }
            drawPath(
                path = hairRim,
                color = colors.honeyGold.copy(alpha = 0.28f),
                style = Stroke(width = (unit * 0.011f).coerceAtLeast(1.2.dp.toPx()), cap = StrokeCap.Round),
            )

            // Soft eyebrows, warm cheek blush & subtle nose bridge
            val eyeY = py(0.392f)
            val glassR = unit * 0.036f
            val browStroke = Stroke(width = (unit * 0.0075f).coerceAtLeast(1.1.dp.toPx()), cap = StrokeCap.Round)
            drawArc(
                color = BrandOliveInk.copy(alpha = 0.65f),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(px(0.422f), py(0.356f)),
                size = Size(unit * 0.058f, unit * 0.022f),
                style = browStroke,
            )
            drawArc(
                color = BrandOliveInk.copy(alpha = 0.65f),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(px(0.520f), py(0.356f)),
                size = Size(unit * 0.058f, unit * 0.022f),
                style = browStroke,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.lavender.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(px(0.432f), py(0.425f)),
                    radius = unit * 0.032f,
                ),
                radius = unit * 0.032f,
                center = Offset(px(0.432f), py(0.425f)),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.lavender.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(px(0.568f), py(0.425f)),
                    radius = unit * 0.032f,
                ),
                radius = unit * 0.032f,
                center = Offset(px(0.568f), py(0.425f)),
            )

            // Attentive eyes + Honey Gold round glasses with translucent lens sheen & glint
            drawCircle(color = BrandOliveInk, radius = unit * 0.010f, center = Offset(px(0.452f), eyeY))
            drawCircle(color = BrandOliveInk, radius = unit * 0.010f, center = Offset(px(0.548f), eyeY))
            drawCircle(color = colors.boneWhite.copy(alpha = 0.85f), radius = unit * 0.0035f, center = Offset(px(0.449f), eyeY - unit * 0.003f))
            drawCircle(color = colors.boneWhite.copy(alpha = 0.85f), radius = unit * 0.0035f, center = Offset(px(0.545f), eyeY - unit * 0.003f))

            val glassesStroke = Stroke(width = (unit * 0.0085f).coerceAtLeast(1.4.dp.toPx()))
            listOf(px(0.452f), px(0.548f)).forEach { gx ->
                drawCircle(
                    color = colors.boneWhite.copy(alpha = 0.16f),
                    radius = glassR,
                    center = Offset(gx, eyeY),
                )
                drawLine(
                    color = colors.boneWhite.copy(alpha = 0.42f),
                    start = Offset(gx - glassR * 0.48f, eyeY - glassR * 0.18f),
                    end = Offset(gx - glassR * 0.12f, eyeY - glassR * 0.54f),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = colors.honeyGold,
                    radius = glassR,
                    center = Offset(gx, eyeY),
                    style = glassesStroke,
                )
            }
            drawLine(
                color = colors.honeyGold,
                start = Offset(px(0.452f) + glassR, eyeY),
                end = Offset(px(0.548f) - glassR, eyeY),
                strokeWidth = glassesStroke.width,
            )

            // Warm reassuring smile
            drawArc(
                color = BrandOliveInk,
                startAngle = 16f,
                sweepAngle = 148f,
                useCenter = false,
                topLeft = Offset(px(0.464f), py(0.422f)),
                size = Size(unit * 0.072f, unit * 0.038f),
                style = Stroke(width = (unit * 0.010f).coerceAtLeast(1.5.dp.toPx()), cap = StrokeCap.Round),
            )
        }
    }
}

/**
 * Cohesive editorial self-view illustrated preview for the Video Consultation PiP card.
 */
@Composable
fun SelfViewPiPCanvasIllustration(modifier: Modifier = Modifier) {
    val colors = SereneTheme.colors
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.50f
        val u = minOf(w, h * 0.82f)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    colors.deepPlum.copy(alpha = 0.84f),
                    colors.nocturnalPlum,
                ),
            ),
        )
        // Soft Lavender & Honey Gold ambient studio lamp glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.honeyGold.copy(alpha = 0.30f),
                    colors.lavender.copy(alpha = 0.16f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.22f, h * 0.18f),
                radius = u * 0.64f,
            ),
            radius = u * 0.64f,
            center = Offset(w * 0.22f, h * 0.18f),
        )
        // Sculpted Sage sweater shoulders with warm rim light
        val shoulderPath = Path().apply {
            moveTo(cx - u * 0.40f, h + 4f)
            cubicTo(cx - u * 0.38f, h * 0.64f, cx - u * 0.22f, h * 0.56f, cx, h * 0.56f)
            cubicTo(cx + u * 0.22f, h * 0.56f, cx + u * 0.38f, h * 0.64f, cx + u * 0.40f, h + 4f)
            close()
        }
        drawPath(
            path = shoulderPath,
            brush = Brush.verticalGradient(
                colors = listOf(colors.sage, colors.oliveGreen.copy(alpha = 0.82f)),
                startY = h * 0.56f,
                endY = h,
            ),
        )
        // Cozy Cream collar highlight
        drawOval(
            color = colors.cream.copy(alpha = 0.72f),
            topLeft = Offset(cx - u * 0.11f, h * 0.55f),
            size = Size(u * 0.22f, u * 0.085f),
        )
        // Neck & chin shadow
        drawRoundRect(
            color = BrandWarmStone,
            topLeft = Offset(cx - u * 0.065f, h * 0.49f),
            size = Size(u * 0.13f, u * 0.12f),
            cornerRadius = CornerRadius(12f, 12f),
        )
        drawOval(
            color = colors.nocturnalPlum.copy(alpha = 0.16f),
            topLeft = Offset(cx - u * 0.065f, h * 0.505f),
            size = Size(u * 0.13f, u * 0.045f),
        )
        // Layered hair & sculpted oval portrait face with lamp rim light
        drawOval(
            color = BrandOliveInk,
            topLeft = Offset(cx - u * 0.23f, h * 0.21f),
            size = Size(u * 0.46f, u * 0.42f),
        )
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(colors.cream.copy(alpha = 0.94f), BrandWarmStone),
                center = Offset(cx - u * 0.04f, h * 0.38f),
                radius = u * 0.24f,
            ),
            topLeft = Offset(cx - u * 0.165f, h * 0.26f),
            size = Size(u * 0.33f, u * 0.33f),
        )
        val pipHair = Path().apply {
            moveTo(cx - u * 0.175f, h * 0.37f)
            cubicTo(cx - u * 0.17f, h * 0.22f, cx + u * 0.17f, h * 0.22f, cx + u * 0.175f, h * 0.37f)
            cubicTo(cx + u * 0.09f, h * 0.31f, cx - u * 0.06f, h * 0.31f, cx - u * 0.175f, h * 0.37f)
            close()
        }
        drawPath(pipHair, color = BrandOliveInk)
        drawArc(
            color = colors.honeyGold.copy(alpha = 0.34f),
            startAngle = 200f,
            sweepAngle = 85f,
            useCenter = false,
            topLeft = Offset(cx - u * 0.19f, h * 0.24f),
            size = Size(u * 0.38f, u * 0.28f),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
        )
        // Calm warm eyes & friendly smile
        drawCircle(color = BrandOliveInk, radius = u * 0.017f, center = Offset(cx - u * 0.06f, h * 0.405f))
        drawCircle(color = BrandOliveInk, radius = u * 0.017f, center = Offset(cx + u * 0.06f, h * 0.405f))
        drawArc(
            color = BrandOliveInk,
            startAngle = 18f,
            sweepAngle = 144f,
            useCenter = false,
            topLeft = Offset(cx - u * 0.055f, h * 0.435f),
            size = Size(u * 0.11f, u * 0.062f),
            style = Stroke(width = (u * 0.022f).coerceAtLeast(1.2.dp.toPx()), cap = StrokeCap.Round),
        )
    }
}

/**
 * Artisanal Mediterranean olive leaf renderer:
 * - Organic slender S-curved blade with tapered acuminate apex and optional petiole stem
 * - Split-tone light/shadow shading along the curved midrib for editorial botanical depth
 * - Base-to-tip sunlit gradient and whisper-fine lateral veins on larger foliage scales
 */
private fun DrawScope.drawBotanicalLeaf(
    origin: Offset,
    length: Float,
    width: Float,
    angleDeg: Float,
    color: Color,
    veinColor: Color,
    curveDirection: Float = 1f,
    shadeColor: Color? = null,
    showPetiole: Boolean = true,
) {
    if (length <= 1f || width <= 0.5f) return
    rotate(degrees = angleDeg, pivot = origin) {
        val petioleLen = if (showPetiole) length * 0.10f else 0f
        val bladeLen = (length - petioleLen).coerceAtLeast(1f)
        val baseX = origin.x + petioleLen
        val bend = width * 0.38f * curveDirection
        val tipX = baseX + bladeLen
        val tipY = origin.y - bend * 0.32f

        // Tapered petiole stem attaching leaf cleanly to parent twig
        if (showPetiole) {
            drawLine(
                color = veinColor.copy(alpha = (veinColor.alpha * 1.15f).coerceAtMost(0.92f)),
                start = origin,
                end = Offset(baseX + bladeLen * 0.04f, origin.y + bend * 0.06f),
                strokeWidth = (width * 0.14f).coerceIn(0.8f, 2.2f),
                cap = StrokeCap.Round,
            )
        }

        // Full slender S-curved Mediterranean olive leaf silhouette
        val fullLeafPath = Path().apply {
            moveTo(baseX, origin.y)
            // Upper lit contour
            cubicTo(
                baseX + bladeLen * 0.28f,
                origin.y - width * 0.96f + bend * 0.35f,
                baseX + bladeLen * 0.70f,
                origin.y - width * 0.68f - bend * 0.35f,
                tipX,
                tipY,
            )
            // Lower shaded contour returning to petiole base
            cubicTo(
                baseX + bladeLen * 0.68f,
                origin.y + width * 0.70f - bend * 0.25f,
                baseX + bladeLen * 0.28f,
                origin.y + width * 0.94f + bend * 0.35f,
                baseX,
                origin.y,
            )
            close()
        }

        // Base-to-tip sunlit watercolor gradient fill
        drawPath(
            path = fullLeafPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    color.copy(alpha = (color.alpha * 0.86f).coerceIn(0f, 1f)),
                    color,
                    color.copy(alpha = (color.alpha * 1.08f).coerceIn(0f, 1f)),
                ),
                start = Offset(baseX, origin.y),
                end = Offset(tipX, tipY),
            ),
        )

        // Split-tone lower half-blade shade along the curved midrib for 3D botanical dimensionality
        val shadedHalfPath = Path().apply {
            moveTo(baseX, origin.y)
            // Curved midrib spine from base to apex
            cubicTo(
                baseX + bladeLen * 0.34f,
                origin.y + bend * 0.30f,
                baseX + bladeLen * 0.70f,
                origin.y - bend * 0.26f,
                tipX,
                tipY,
            )
            // Lower outer edge returning to base
            cubicTo(
                baseX + bladeLen * 0.68f,
                origin.y + width * 0.70f - bend * 0.25f,
                baseX + bladeLen * 0.28f,
                origin.y + width * 0.94f + bend * 0.35f,
                baseX,
                origin.y,
            )
            close()
        }
        val effectiveShade = shadeColor ?: Color(0xFF1D281D).copy(alpha = (color.alpha * 0.22f).coerceAtMost(0.24f))
        drawPath(path = shadedHalfPath, color = effectiveShade)

        // Graceful curved midrib vein
        val midribPath = Path().apply {
            moveTo(baseX, origin.y)
            cubicTo(
                baseX + bladeLen * 0.34f,
                origin.y + bend * 0.30f,
                baseX + bladeLen * 0.66f,
                origin.y - bend * 0.22f,
                baseX + bladeLen * 0.87f,
                origin.y - bend * 0.24f,
            )
        }
        drawPath(
            path = midribPath,
            color = veinColor,
            style = Stroke(
                width = (width * 0.085f).coerceIn(0.85f, 1.8f),
                cap = StrokeCap.Round,
            ),
        )

        // Delicate feather-fine lateral veins on larger leaves (>= 26.dp)
        if (bladeLen >= 26.dp.toPx()) {
            val lateralStroke = Stroke(
                width = (width * 0.048f).coerceIn(0.65f, 1.2f),
                cap = StrokeCap.Round,
            )
            val lateralColor = veinColor.copy(alpha = (veinColor.alpha * 0.56f).coerceIn(0f, 1f))
            val veinNodes = listOf(0.26f, 0.48f, 0.68f)
            veinNodes.forEach { t ->
                val mx = baseX + bladeLen * t
                val my = origin.y + bend * (0.26f * (1f - t) - 0.24f * t)
                val reach = width * (0.58f - 0.18f * t)
                val forward = bladeLen * 0.14f
                // Upper lateral vein
                drawLine(
                    color = lateralColor,
                    start = Offset(mx, my),
                    end = Offset(mx + forward, my - reach),
                    strokeWidth = lateralStroke.width,
                    cap = StrokeCap.Round,
                )
                // Lower lateral vein
                drawLine(
                    color = lateralColor,
                    start = Offset(mx, my),
                    end = Offset(mx + forward, my + reach * 0.92f),
                    strokeWidth = lateralStroke.width,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

/**
 * Tilted elliptical Mediterranean olive fruit with subtle sunlit sheen.
 */
private fun DrawScope.drawOliveFruit(
    center: Offset,
    rx: Float,
    ry: Float,
    angleDeg: Float,
    color: Color,
    highlightColor: Color,
) {
    rotate(degrees = angleDeg, pivot = center) {
        drawOval(
            color = color,
            topLeft = Offset(center.x - rx, center.y - ry),
            size = Size(rx * 2f, ry * 2f),
        )
        drawOval(
            color = highlightColor,
            topLeft = Offset(center.x - rx * 0.54f, center.y - ry * 0.56f),
            size = Size(rx * 0.55f, ry * 0.36f),
        )
    }
}

/**
 * Evaluates a cubic Bezier branch spine [p0]..[p3] and draws a tapering arched woody stem
 * carrying opposite pairs of slender S-curved olive leaves aligned to the true analytical
 * tangent with progressive tip-lag wind sway, terminal apical leaf, and optional olive fruit.
 */
private fun DrawScope.drawArchingOliveBranch(
    p0: Offset,
    p1: Offset,
    p2: Offset,
    p3: Offset,
    stemColor: Color,
    leafColor: Color,
    veinColor: Color,
    shadeColor: Color,
    baseLeafLength: Float,
    stemBaseWidth: Float,
    nodeFractions: List<Float>,
    swayDeg: Float = 0f,
    berryColor: Color? = null,
    berryHighlight: Color? = null,
    berryNodeIndex: Int = -1,
) {
    fun bezierPoint(t: Float): Offset {
        val u = 1f - t
        val tt = t * t
        val uu = u * u
        val uuu = uu * u
        val ttt = tt * t
        return Offset(
            x = uuu * p0.x + 3f * uu * t * p1.x + 3f * u * tt * p2.x + ttt * p3.x,
            y = uuu * p0.y + 3f * uu * t * p1.y + 3f * u * tt * p2.y + ttt * p3.y,
        )
    }

    fun bezierTangentDeg(t: Float): Float {
        val u = 1f - t
        val dx = 3f * u * u * (p1.x - p0.x) + 6f * u * t * (p2.x - p1.x) + 3f * t * t * (p3.x - p2.x)
        val dy = 3f * u * u * (p1.y - p0.y) + 6f * u * t * (p2.y - p1.y) + 3f * t * t * (p3.y - p2.y)
        return (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat()
    }

    // Subtle whole-branch wind pivot around entry anchor p0
    rotate(degrees = swayDeg * 0.42f, pivot = p0) {
        // Tapered curved woody stem (drawn cleanly as full fine stem + thicker basal half)
        val fullStem = Path().apply {
            moveTo(p0.x, p0.y)
            cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)
        }
        drawPath(
            path = fullStem,
            color = stemColor,
            style = Stroke(width = (stemBaseWidth * 0.56f).coerceAtLeast(0.85f), cap = StrokeCap.Round),
        )
        val midPt = bezierPoint(0.55f)
        val baseHalfStem = Path().apply {
            moveTo(p0.x, p0.y)
            quadraticTo(
                (p0.x + p1.x) * 0.5f,
                (p0.y + p1.y) * 0.5f,
                midPt.x,
                midPt.y,
            )
        }
        drawPath(
            path = baseHalfStem,
            color = stemColor,
            style = Stroke(width = stemBaseWidth, cap = StrokeCap.Round),
        )

        // Paired alternating olive leaves along stem nodes with organic tip-lag sway
        nodeFractions.forEachIndexed { idx, t ->
            val pt = bezierPoint(t)
            val tangent = bezierTangentDeg(t)
            val scale = (1.06f - 0.34f * t).coerceIn(0.62f, 1.08f)
            val len = baseLeafLength * scale
            val wid = len * 0.235f // Authentic slender Mediterranean olive proportion
            val tipLagSway = swayDeg * (0.40f + 0.85f * t)
            val spread = 44f - 8f * t

            // Upper / Left-side phyllotaxis leaf
            drawBotanicalLeaf(
                origin = pt,
                length = len,
                width = wid,
                angleDeg = tangent - spread + tipLagSway,
                color = leafColor,
                veinColor = veinColor,
                curveDirection = -1f,
                shadeColor = shadeColor,
            )
            // Opposing staggered slightly smaller sister leaf
            drawBotanicalLeaf(
                origin = bezierPoint((t + 0.045f).coerceAtMost(0.95f)),
                length = len * 0.90f,
                width = wid * 0.92f,
                angleDeg = tangent + spread * 0.96f + tipLagSway * 1.08f,
                color = leafColor.copy(alpha = (leafColor.alpha * 0.88f).coerceIn(0f, 1f)),
                veinColor = veinColor,
                curveDirection = 1f,
                shadeColor = shadeColor,
            )

            // Optional tucked Mediterranean olive fruit nestled at the chosen node
            if (idx == berryNodeIndex && berryColor != null && berryHighlight != null) {
                val rad = ((tangent + 30f) * PI / 180.0)
                val berryOffset = Offset(
                    x = pt.x + (cos(rad) * len * 0.24f).toFloat(),
                    y = pt.y + (sin(rad) * len * 0.24f).toFloat(),
                )
                drawLine(
                    color = stemColor,
                    start = pt,
                    end = berryOffset,
                    strokeWidth = (stemBaseWidth * 0.45f).coerceAtLeast(0.75f),
                    cap = StrokeCap.Round,
                )
                drawOliveFruit(
                    center = berryOffset,
                    rx = (baseLeafLength * 0.115f).coerceAtLeast(2.4.dp.toPx()),
                    ry = (baseLeafLength * 0.082f).coerceAtLeast(1.7.dp.toPx()),
                    angleDeg = tangent + 22f,
                    color = berryColor,
                    highlightColor = berryHighlight,
                )
            }
        }

        // Graceful terminal apical leaf extending naturally from the branch tip
        val tipTangent = bezierTangentDeg(0.98f)
        val tipLen = baseLeafLength * 0.68f
        drawBotanicalLeaf(
            origin = p3,
            length = tipLen,
            width = tipLen * 0.23f,
            angleDeg = tipTangent + swayDeg * 1.15f,
            color = leafColor.copy(alpha = (leafColor.alpha * 0.94f).coerceIn(0f, 1f)),
            veinColor = veinColor,
            curveDirection = 0.6f,
            shadeColor = shadeColor,
            showPetiole = false,
        )
    }
}

private fun DrawScope.drawMiniHeart(
    center: Offset,
    heartSize: Float,
    color: Color,
    rotationDeg: Float = 0f,
    highlightColor: Color? = null,
) {
    rotate(degrees = rotationDeg, pivot = center) {
        val half = heartSize / 2f
        val topY = center.y - half * 0.45f
        val path = Path().apply {
            moveTo(center.x, center.y + half * 0.85f)
            cubicTo(
                center.x - half * 1.15f,
                center.y + half * 0.15f,
                center.x - half * 1.05f,
                topY - half * 0.55f,
                center.x,
                topY + half * 0.15f,
            )
            cubicTo(
                center.x + half * 1.05f,
                topY - half * 0.55f,
                center.x + half * 1.15f,
                center.y + half * 0.15f,
                center.x,
                center.y + half * 0.85f,
            )
            close()
        }
        drawPath(path = path, color = color)
        if (highlightColor != null) {
            drawCircle(
                color = highlightColor,
                radius = (half * 0.17f).coerceAtLeast(1f),
                center = Offset(center.x - half * 0.34f, topY + half * 0.08f),
            )
        }
    }
}

private fun DrawScope.drawFourPointSparkle(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val path = Path()
    for (i in 0 until 8) {
        val r = if (i % 2 == 0) radius else radius * 0.28f
        val angle = (i * PI / 4.0)
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}

package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.SoundscapeMixerUiState
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.LocalSereneHaptics
import kotlin.math.PI
import kotlin.math.sin

/**
 * Persistent floating Olive & Vine Material 3 mini-player docked above primary navigation
 * whenever an ambient nature soundscape is actively playing across tabs.
 * Styled in Deep Plum + Honey Gold active highlights with AA+ Cream & Warm Stone contrast.
 */
@Composable
fun AmbientMiniPlayerBar(
    visible: Boolean,
    mixerState: SoundscapeMixerUiState,
    onOpenMixer: () -> Unit,
    onToggleMute: () -> Unit,
    onPausePlayback: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current

    val emphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val emphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = tween(280, easing = emphasizedDecelerate),
            initialOffsetY = { it / 2 },
        ) + fadeIn(tween(240, easing = emphasizedDecelerate)),
        exit = slideOutVertically(
            animationSpec = tween(190, easing = emphasizedAccelerate),
            targetOffsetY = { it / 2 },
        ) + fadeOut(tween(160, easing = emphasizedAccelerate)),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.nocturnalPlum,
                border = BorderStroke(
                    1.dp,
                    colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.64f else 0.52f),
                ),
                shadowElevation = if (colors.isDarkCanvas) 0.dp else 4.dp,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .serenePressClickable(
                        pressedScale = 0.98f,
                        clipShape = RoundedCornerShape(24.dp),
                        onClick = {
                            haptics.onSoftTap()
                            onOpenMixer()
                        },
                    )
                    .testTag("ambient_mini_player_bar"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    colors.nocturnalPlum,
                                    colors.deepPlum.copy(alpha = 0.92f),
                                ),
                            ),
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Animated 5-bar nature audio visualizer badge synced to live soundscape energy
                        val activeEnergy = ((mixerState.masterVolume * 0.72f) +
                            (mixerState.activeLayerCount.coerceIn(1, 6) / 6f) * 0.28f).coerceIn(0.28f, 1f)
                        Surface(
                            shape = CircleShape,
                            color = colors.warmSandText.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.42f)),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                MiniAudioEqualizer(
                                    isAnimating = mixerState.isPlaying && !mixerState.isMuted,
                                    audioEnergy = activeEnergy,
                                    barColor = colors.honeyGold,
                                    secondaryBarColor = colors.sage,
                                )
                            }
                        }

                        // Active soundscape title + live layer / timer subtitle
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = mixerState.activeSceneTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = FrauncesFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.cream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val timerPrefix = mixerState.sleepTimerRemainingSeconds?.let { rem ->
                                val mins = rem / 60
                                val secs = rem % 60
                                "%d:%02d left · ".format(mins, secs)
                            } ?: ""
                            Text(
                                text = if (mixerState.isMuted) {
                                    "Muted · ${mixerState.activeMixSummary}"
                                } else {
                                    "$timerPrefix${mixerState.activeMixSummary}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.warmStone,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        // 48dp accessible Mute/Unmute button with frosted circular medallion
                        val muteTint by animateColorAsState(
                            targetValue = if (mixerState.isMuted) colors.warmStone else colors.honeyGold,
                            animationSpec = tween(200),
                            label = "mini_player_mute_tint",
                        )
                        val muteBorder by animateColorAsState(
                            targetValue = if (mixerState.isMuted) {
                                colors.warmSandText.copy(alpha = 0.16f)
                            } else {
                                colors.honeyGold.copy(alpha = 0.36f)
                            },
                            animationSpec = tween(200),
                            label = "mini_player_mute_border",
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .serenePressClickable(
                                    pressedScale = 0.90f,
                                    clipShape = CircleShape,
                                    onClick = {
                                        haptics.onToggle(isOn = mixerState.isMuted)
                                        onToggleMute()
                                    },
                                )
                                .testTag("ambient_mini_player_mute"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.warmSandText.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, muteBorder),
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    AnimatedContent(
                                        targetState = mixerState.isMuted,
                                        transitionSpec = {
                                            (scaleIn(spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium), initialScale = 0.65f) + fadeIn(tween(150)))
                                                .togetherWith(scaleOut(tween(120), targetScale = 0.7f) + fadeOut(tween(120)))
                                        },
                                        label = "mini_player_mute_icon",
                                    ) { muted ->
                                        Icon(
                                            imageVector = if (muted) {
                                                Icons.AutoMirrored.Rounded.VolumeOff
                                            } else {
                                                Icons.AutoMirrored.Rounded.VolumeUp
                                            },
                                            contentDescription = stringResource(
                                                if (muted) R.string.mini_player_unmute else R.string.mini_player_mute,
                                            ),
                                            tint = muteTint,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // 48dp accessible Honey Gold Pause pill button with Nocturnal Plum icon
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .serenePressClickable(
                                    pressedScale = 0.93f,
                                    clipShape = CircleShape,
                                    onClick = {
                                        haptics.onToggle(isOn = false)
                                        onPausePlayback()
                                    },
                                )
                                .testTag("ambient_mini_player_pause"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.honeyGold,
                                border = BorderStroke(1.dp, colors.cream.copy(alpha = 0.45f)),
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Pause,
                                        contentDescription = stringResource(R.string.mini_player_pause),
                                        tint = colors.nocturnalPlum,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniAudioEqualizer(
    isAnimating: Boolean,
    audioEnergy: Float = 1f,
    barColor: Color,
    secondaryBarColor: Color = barColor,
) {
    val activeBlend by animateFloatAsState(
        targetValue = if (isAnimating) audioEnergy.coerceIn(0.25f, 1f) else 0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "mini_eq_blend",
    )
    val infinite = rememberInfiniteTransition(label = "mini_player_eq")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "mini_eq_phase",
    )

    val idleLevels = listOf(0.24f, 0.36f, 0.44f, 0.34f, 0.24f)
    val phaseOffsets = listOf(0.0f, 1.15f, 2.35f, 3.60f, 4.90f)
    val speedMultipliers = listOf(1.0f, 1.45f, 1.15f, 1.65f, 0.95f)
    val archWeights = listOf(0.76f, 0.94f, 1.0f, 0.92f, 0.74f)

    Canvas(
        modifier = Modifier
            .width(22.dp)
            .height(18.dp),
    ) {
        val count = 5
        val gap = 2.2.dp.toPx()
        val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(2.dp.toPx())
        val maxH = size.height

        // Subtle warm center harmonic glow while actively playing
        if (activeBlend > 0.02f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        barColor.copy(alpha = 0.22f * activeBlend),
                        Color.Transparent,
                    ),
                    center = Offset(size.width / 2f, maxH / 2f),
                    radius = size.width * 0.62f,
                ),
                radius = size.width * 0.62f,
                center = Offset(size.width / 2f, maxH / 2f),
            )
        }

        for (i in 0 until count) {
            val h1 = (sin(wavePhase * speedMultipliers[i] + phaseOffsets[i]) + 1f) * 0.5f
            val h2 = (sin(wavePhase * 1.8f - phaseOffsets[i] * 0.7f) + 1f) * 0.5f
            val activeLevel = (0.28f + 0.72f * (0.64f * h1 + 0.36f * h2)) * archWeights[i]
            val level = idleLevels[i] + (activeLevel - idleLevels[i]) * activeBlend
            val barH = (maxH * level).coerceAtLeast(barWidth)
            val x = i * (barWidth + gap)
            val y = (maxH - barH) / 2f
            val topColor = if (i % 2 == 1) secondaryBarColor else barColor
            val bottomColor = if (i % 2 == 1) barColor else secondaryBarColor
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topColor, bottomColor),
                    startY = y,
                    endY = y + barH,
                ),
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

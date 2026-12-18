package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.LocalSereneHaptics
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Granular Haptic Feedback settings section for ProfileHubScreen allowing independent
 * vibration intensity customization for Meditation Ticks and Button Presses, complete
 * with quick presets, spring-gliding tactile sliders, and live vibration preview tests.
 */
@Composable
fun GranularHapticsSettingsSection(
    hapticsEnabled: Boolean,
    meditationTickIntensity: Float,
    buttonPressIntensity: Float,
    onToggleHaptics: (Boolean) -> Unit,
    onMeditationIntensityChange: (Float) -> Unit,
    onButtonIntensityChange: (Float) -> Unit,
    onApplyPreset: (meditationIntensity: Float, buttonIntensity: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current

    val medPct = (meditationTickIntensity * 100f).roundToInt().coerceIn(0, 100)
    val btnPct = (buttonPressIntensity * 100f).roundToInt().coerceIn(0, 100)

    val iconBg by animateColorAsState(
        targetValue = if (hapticsEnabled) {
            colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.22f else 0.44f)
        } else {
            colors.softSurface
        },
        animationSpec = tween(220),
        label = "granular_haptics_icon_bg",
    )
    val iconBorder by animateColorAsState(
        targetValue = if (hapticsEnabled) {
            colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.52f else 0.60f)
        } else {
            colors.warmBorder
        },
        animationSpec = tween(220),
        label = "granular_haptics_icon_border",
    )
    val iconTint by animateColorAsState(
        targetValue = if (hapticsEnabled) {
            if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
        } else {
            colors.textSecondary
        },
        animationSpec = tween(220),
        label = "granular_haptics_icon_tint",
    )

    val buzzOffset = remember { Animatable(0f) }
    var lastEnabled by remember { mutableStateOf(hapticsEnabled) }
    LaunchedEffect(hapticsEnabled) {
        if (hapticsEnabled && !lastEnabled) {
            buzzOffset.animateTo(-4f, tween(45))
            buzzOffset.animateTo(4f, tween(45))
            buzzOffset.animateTo(-2.5f, tween(45))
            buzzOffset.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
        }
        lastEnabled = hapticsEnabled
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.cardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (hapticsEnabled && colors.isDarkCanvas) {
                colors.honeyGold.copy(alpha = 0.34f)
            } else {
                colors.warmBorder
            },
        ),
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_granular_haptics_section"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.12f else 0.20f),
                            Color.Transparent,
                        ),
                    ),
                ),
        ) {
            // Section Master Toggle Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp)
                    .serenePressClickable(
                        role = Role.Switch,
                        pressedScale = 0.985f,
                        clipShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        onClick = { onToggleHaptics(!hapticsEnabled) },
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .testTag("profile_row_haptics"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(iconBg)
                        .border(1.dp, iconBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier
                            .size(21.dp)
                            .graphicsLayer { translationX = buzzOffset.value },
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_haptics_section_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    AnimatedContent(
                        targetState = if (hapticsEnabled) {
                            "Meditation $medPct% · Buttons $btnPct%"
                        } else {
                            "Muted across controls"
                        },
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(130)) },
                        label = "granular_haptics_subtitle",
                    ) { statusText ->
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (hapticsEnabled) {
                                if (colors.isDarkCanvas) colors.aquaSage else colors.oliveGreen
                            } else {
                                colors.textSecondary
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Switch(
                    checked = hapticsEnabled,
                    onCheckedChange = onToggleHaptics,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = if (colors.isDarkCanvas) colors.nocturnalPlum else colors.boneWhite,
                        checkedTrackColor = if (colors.isDarkCanvas) colors.sage else colors.oliveGreen,
                        checkedBorderColor = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.78f else 0.65f),
                        uncheckedThumbColor = if (colors.isDarkCanvas) colors.warmStone else colors.textSecondary,
                        uncheckedTrackColor = if (colors.isDarkCanvas) colors.nocturnalPlum.copy(alpha = 0.72f) else colors.softSurface,
                        uncheckedBorderColor = colors.warmBorder.copy(alpha = if (colors.isDarkCanvas) 0.95f else 1f),
                    ),
                    modifier = Modifier.testTag("profile_haptics_switch"),
                )
            }

            // Granular Intensity Controls & Presets
            AnimatedVisibility(
                visible = hapticsEnabled,
                enter = expandVertically(
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                ) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(150)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = colors.divider.copy(alpha = if (colors.isDarkCanvas) 0.85f else 0.72f),
                    )

                    // Quick Intensity Presets Row
                    val presets = listOf(
                        Triple(stringResource(R.string.settings_haptics_preset_gentle), 0.35f, "haptics_preset_gentle"),
                        Triple(stringResource(R.string.settings_haptics_preset_balanced), 0.70f, "haptics_preset_balanced"),
                        Triple(stringResource(R.string.settings_haptics_preset_crisp), 1.00f, "haptics_preset_crisp"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        presets.forEach { (label, level, tag) ->
                            val isSelected = abs(meditationTickIntensity - level) < 0.04f &&
                                abs(buttonPressIntensity - level) < 0.04f
                            HapticPresetChip(
                                label = label,
                                selected = isSelected,
                                onClick = {
                                    onApplyPreset(level, level)
                                    haptics.onPreviewButtonPress(level)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag(tag),
                            )
                        }
                    }

                    // Channel 1: Meditation Ticks Intensity
                    HapticIntensityChannelCard(
                        icon = Icons.Outlined.Spa,
                        title = stringResource(R.string.settings_haptics_meditation_title),
                        subtitle = stringResource(R.string.settings_haptics_meditation_desc),
                        intensity = meditationTickIntensity,
                        accentColor = if (colors.isDarkCanvas) colors.aquaSage else colors.oliveGreen,
                        badgeContainerColor = colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.20f else 0.42f),
                        sliderTestTag = "haptics_meditation_slider",
                        testButtonTestTag = "haptics_meditation_test_button",
                        onIntensityChange = { next ->
                            onMeditationIntensityChange(next)
                        },
                        onPreviewTick = { level ->
                            haptics.onPreviewMeditationTick(level)
                        },
                    )

                    // Channel 2: Button Presses Intensity
                    HapticIntensityChannelCard(
                        icon = Icons.Rounded.TouchApp,
                        title = stringResource(R.string.settings_haptics_button_title),
                        subtitle = stringResource(R.string.settings_haptics_button_desc),
                        intensity = buttonPressIntensity,
                        accentColor = if (colors.isDarkCanvas) colors.honeyGold else colors.deepPlum,
                        badgeContainerColor = colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.22f else 0.42f),
                        sliderTestTag = "haptics_button_slider",
                        testButtonTestTag = "haptics_button_test_button",
                        onIntensityChange = { next ->
                            onButtonIntensityChange(next)
                        },
                        onPreviewTick = { level ->
                            haptics.onPreviewButtonPress(level)
                        },
                    )

                    // Interactive Feel Vocabulary Preview Strip
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Preview Tactile Cues",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.textSecondary,
                        )
                        HapticFeelPreviewStrip(hapticsEnabled = hapticsEnabled)
                    }
                }
            }
        }
    }
}

@Composable
private fun HapticPresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val bgColor by animateColorAsState(
        targetValue = when {
            selected && colors.isDarkCanvas -> colors.oliveGreen
            selected -> colors.oliveGreen
            else -> colors.softSurface
        },
        animationSpec = tween(220),
        label = "haptic_preset_bg_$label",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            colors.honeyGold.copy(alpha = 0.78f)
        } else {
            colors.warmBorder
        },
        animationSpec = tween(220),
        label = "haptic_preset_border_$label",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) colors.boneWhite else colors.textSecondary,
        animationSpec = tween(220),
        label = "haptic_preset_text_$label",
    )
    val chipScale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "haptic_preset_scale_$label",
    )

    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(width = if (selected) 1.25.dp else 1.dp, color = borderColor),
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = chipScale
                scaleY = chipScale
            }
            .semantics {
                this.selected = selected
                contentDescription = "$label haptic intensity preset"
            }
            .serenePressClickable(
                role = Role.RadioButton,
                pressedScale = 0.95f,
                clipShape = RoundedCornerShape(50),
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HapticIntensityChannelCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    intensity: Float,
    accentColor: Color,
    badgeContainerColor: Color,
    sliderTestTag: String,
    testButtonTestTag: String,
    onIntensityChange: (Float) -> Unit,
    onPreviewTick: (Float) -> Unit,
) {
    val colors = SereneTheme.colors
    val scope = rememberCoroutineScope()
    val testPulse = remember { Animatable(0f) }

    val pct = (intensity * 100f).roundToInt().coerceIn(0, 100)
    val tierLabel = remember(pct) {
        when {
            pct == 0 -> "Off"
            pct <= 25 -> "Whisper"
            pct <= 50 -> "Gentle"
            pct <= 80 -> "Balanced"
            else -> "Crisp"
        }
    }

    val flash = testPulse.value

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.canvas.copy(alpha = if (colors.isDarkCanvas) 0.52f else 0.76f),
        border = BorderStroke(
            width = if (flash > 0.05f) 1.5.dp else 1.dp,
            color = if (flash > 0.05f) {
                accentColor.copy(alpha = (0.45f + 0.55f * flash).coerceIn(0f, 1f))
            } else {
                colors.warmBorder.copy(alpha = if (colors.isDarkCanvas) 0.72f else 0.92f)
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .graphicsLayer {
                            val s = 1f + 0.10f * flash
                            scaleX = s
                            scaleY = s
                        }
                        .clip(CircleShape)
                        .background(badgeContainerColor)
                        .border(1.dp, accentColor.copy(alpha = 0.42f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Live Test Button (48.dp touch target)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (pct > 0) badgeContainerColor else colors.softSurface.copy(alpha = 0.5f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (pct > 0) accentColor.copy(alpha = 0.55f) else colors.warmBorder,
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .serenePressClickable(
                            enabled = pct > 0,
                            role = Role.Button,
                            pressedScale = 0.93f,
                            clipShape = RoundedCornerShape(50),
                            onClick = {
                                onPreviewTick(intensity)
                                scope.launch {
                                    testPulse.snapTo(1f)
                                    testPulse.animateTo(0f, tween(380))
                                }
                            },
                        )
                        .testTag(testButtonTestTag),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_haptics_test_cta),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = if (pct > 0) accentColor else colors.textSubtle,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Intensity Slider + Rolling Readout
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    AnimatedContent(
                        targetState = tierLabel,
                        transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                        label = "haptic_tier_$title",
                    ) { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = if (pct > 0) accentColor else colors.textSubtle,
                        )
                    }
                    RollingCounterText(
                        count = pct,
                        suffix = "%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.textPrimary,
                    )
                }

                HapticIntensitySlider(
                    value = intensity,
                    accentColor = accentColor,
                    contentDescriptionText = "$title vibration intensity",
                    onValueChange = { next ->
                        onIntensityChange(next)
                    },
                    onDetentStep = { level ->
                        onPreviewTick(level)
                        scope.launch {
                            testPulse.snapTo(0.65f)
                            testPulse.animateTo(0f, tween(280))
                        }
                    },
                    modifier = Modifier.testTag(sliderTestTag),
                )
            }
        }
    }
}

@Composable
private fun HapticIntensitySlider(
    value: Float,
    accentColor: Color,
    contentDescriptionText: String,
    onValueChange: (Float) -> Unit,
    onDetentStep: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    var isDragged by remember { mutableStateOf(false) }
    var lastDetentBucket by remember { mutableIntStateOf((value * 10f).roundToInt()) }

    val smoothValue by animateFloatAsState(
        targetValue = value.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMedium),
        label = "haptic_slider_glide",
    )
    val renderedValue = if (isDragged) value.coerceIn(0f, 1f) else smoothValue

    val thumbScale by animateFloatAsState(
        targetValue = if (isDragged) 1.22f else 1f,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium),
        label = "haptic_slider_thumb_scale",
    )

    val pct = (value * 100f).roundToInt().coerceIn(0, 100)
    val trackInactive = colors.warmBorder.copy(alpha = if (colors.isDarkCanvas) 0.52f else 0.75f)
    val thumbCoreColor = if (colors.isDarkCanvas) colors.boneWhite else colors.cardSurface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = contentDescriptionText
                stateDescription = if (pct == 0) "Off" else "$pct percent"
                progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f)
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val widthPx = size.width.toFloat().coerceAtLeast(1f)
                    val padPx = 12.dp.toPx()
                    val usable = (widthPx - padPx * 2f).coerceAtLeast(1f)
                    val nextRaw = ((offset.x - padPx) / usable).coerceIn(0f, 1f)
                    val snapped = ((nextRaw * 20f).roundToInt() / 20f).coerceIn(0f, 1f)
                    lastDetentBucket = (snapped * 10f).roundToInt()
                    onValueChange(snapped)
                    onDetentStep(snapped)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragged = true
                        val widthPx = size.width.toFloat().coerceAtLeast(1f)
                        val padPx = 12.dp.toPx()
                        val usable = (widthPx - padPx * 2f).coerceAtLeast(1f)
                        val nextRaw = ((offset.x - padPx) / usable).coerceIn(0f, 1f)
                        val snapped = ((nextRaw * 20f).roundToInt() / 20f).coerceIn(0f, 1f)
                        lastDetentBucket = (snapped * 10f).roundToInt()
                        onValueChange(snapped)
                    },
                    onDragEnd = { isDragged = false },
                    onDragCancel = { isDragged = false },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val widthPx = size.width.toFloat().coerceAtLeast(1f)
                        val padPx = 12.dp.toPx()
                        val usable = (widthPx - padPx * 2f).coerceAtLeast(1f)
                        val nextRaw = ((change.position.x - padPx) / usable).coerceIn(0f, 1f)
                        val snapped = ((nextRaw * 20f).roundToInt() / 20f).coerceIn(0f, 1f)
                        val nextBucket = (snapped * 10f).roundToInt()
                        if (nextBucket != lastDetentBucket) {
                            lastDetentBucket = nextBucket
                            onDetentStep(snapped)
                        }
                        onValueChange(snapped)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val padPx = 12.dp.toPx()
            val trackHeight = 6.dp.toPx()
            val cy = size.height / 2f
            val trackLeft = padPx
            val trackWidth = (size.width - padPx * 2f).coerceAtLeast(1f)
            val fillWidth = trackWidth * renderedValue

            // Inactive track
            drawRoundRect(
                color = trackInactive,
                topLeft = Offset(trackLeft, cy - trackHeight / 2f),
                size = Size(trackWidth, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
            )

            // Active gradient track
            if (fillWidth > 1f) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(accentColor.copy(alpha = 0.72f), accentColor),
                        startX = trackLeft,
                        endX = trackLeft + fillWidth,
                    ),
                    topLeft = Offset(trackLeft, cy - trackHeight / 2f),
                    size = Size(fillWidth, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
                )
            }

            // Subtle 25% / 50% / 75% notch ticks
            listOf(0.25f, 0.50f, 0.75f).forEach { mark ->
                val x = trackLeft + trackWidth * mark
                drawCircle(
                    color = if (renderedValue >= mark) {
                        thumbCoreColor.copy(alpha = 0.75f)
                    } else {
                        colors.textSubtle.copy(alpha = 0.35f)
                    },
                    radius = 1.75.dp.toPx(),
                    center = Offset(x, cy),
                )
            }

            // Tactile thumb with Honey Gold outer halo
            val thumbCenter = Offset(trackLeft + fillWidth, cy)
            val baseThumbRadius = 10.dp.toPx() * thumbScale
            drawCircle(
                color = accentColor.copy(alpha = if (isDragged) 0.24f else 0.14f),
                radius = baseThumbRadius + 5.dp.toPx(),
                center = thumbCenter,
            )
            drawCircle(
                color = accentColor,
                radius = baseThumbRadius,
                center = thumbCenter,
            )
            drawCircle(
                color = thumbCoreColor,
                radius = baseThumbRadius * 0.46f,
                center = thumbCenter,
            )
        }
    }
}

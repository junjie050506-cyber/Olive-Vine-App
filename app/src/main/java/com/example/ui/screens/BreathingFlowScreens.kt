package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VoiceOverOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.AmbientPreset
import com.example.audio.BreathingVoiceGuide
import com.example.data.ai.BreathingGoal
import com.example.data.local.BreathingSessionEntity
import com.example.ui.BreathPhase
import com.example.ui.HapticTimerMode
import com.example.ui.SereneViewModel
import com.example.ui.components.BotanicalFourPetalIcon
import com.example.ui.components.MinimalConcentricBreathingCanvas
import com.example.ui.components.OliveVineCornerSprigCanvas
import com.example.ui.components.OliveVineOrnamentalDivider
import com.example.ui.components.OliveVineWatercolorWaveHeader
import com.example.ui.components.RollingCounterText
import com.example.ui.components.SelfCompassionCanvasIllustration
import com.example.ui.components.SereneHorizontalEdgeFadeOverlay
import com.example.ui.components.SereneScrollAwareTopDivider
import com.example.ui.components.SereneStatusBarScrollScrim
import com.example.ui.components.SereneTopBar
import com.example.ui.components.serenePressClickable
import com.example.ui.theme.BrandOliveInk
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.KeepScreenOnEffect
import com.example.ui.utils.LocalSereneHaptics
import com.example.ui.utils.SereneSystemBarsEffect
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SoundscapeSetupScreen(
    viewModel: SereneViewModel,
    onBack: () -> Unit,
    onNavigateToCountdown: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val colors = SereneTheme.colors
    val state by viewModel.breathingState.collectAsStateWithLifecycle()
    val mixerState by viewModel.soundscapeMixer.collectAsStateWithLifecycle()
    val hapticsEnabled by viewModel.hapticsEnabled.collectAsStateWithLifecycle()
    val haptics = LocalSereneHaptics.current
    var showMixerSheet by remember { mutableStateOf(false) }

    val quickPresets = remember {
        listOf(
            "Gentle rain tapping on a bamboo forest" to AmbientPreset.GENTLE_RAIN,
            "Waves softly crashing on a hidden cove" to AmbientPreset.OCEAN_WAVES,
        )
    }

    val setupScrollState = rememberScrollState()
    val isSetupScrolled by remember { derivedStateOf { setupScrollState.canScrollBackward } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentAlignment = Alignment.TopCenter,
    ) {
        OliveVineWatercolorWaveHeader(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.TopCenter),
            flipHorizontal = true,
        )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(setupScrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top row: Back + Ambient sound pill dropdown + Mute toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = {
                    haptics.onSoftTap()
                    onBack()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("soundscape_back_button"),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.cardSurface.copy(alpha = if (colors.isDarkCanvas) 0.84f else 0.90f),
                    border = BorderStroke(
                        1.dp,
                        if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.34f) else colors.warmBorder.copy(alpha = 0.88f),
                    ),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.action_back),
                            tint = colors.textPrimary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = colors.cardSurface.copy(alpha = if (colors.isDarkCanvas) 0.88f else 0.94f),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (mixerState.isPlaying) {
                        colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.62f else 0.55f)
                    } else {
                        colors.warmBorder
                    },
                ),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(horizontal = 8.dp)
                    .heightIn(min = 48.dp)
                    .serenePressClickable(
                        pressedScale = 0.96f,
                        clipShape = RoundedCornerShape(50),
                        onClick = {
                            haptics.onSoftTap()
                            showMixerSheet = true
                        },
                    )
                    .testTag("soundscape_preset_dropdown"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = mixerState.activeSceneTitle,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.sageContainer,
                        border = BorderStroke(
                            1.dp,
                            if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.42f) else colors.sage.copy(alpha = 0.45f),
                        ),
                    ) {
                        Text(
                            text = "${mixerState.activeLayerCount}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
                        )
                    }
                }
            }

            val muteIconTint by animateColorAsState(
                targetValue = when {
                    state.isMuted -> colors.textSubtle
                    colors.isDarkCanvas -> colors.honeyGold
                    else -> colors.oliveGreen
                },
                animationSpec = tween(220),
                label = "setup_mute_tint",
            )
            IconButton(
                onClick = {
                    haptics.onToggle(isOn = state.isMuted)
                    viewModel.toggleMute()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("soundscape_mute_button"),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.cardSurface.copy(alpha = if (colors.isDarkCanvas) 0.78f else 0.88f),
                    border = BorderStroke(
                        1.dp,
                        if (!state.isMuted) colors.honeyGold.copy(alpha = 0.45f) else colors.warmBorder.copy(alpha = 0.85f),
                    ),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (state.isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Toggle ambient audio",
                            tint = muteIconTint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Editorial Prompt Container: Pure Bone White with focus-aware hairline & botanical sprig
        var isPromptFocused by remember { mutableStateOf(false) }
        val promptCardBorder by animateColorAsState(
            targetValue = when {
                isPromptFocused && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.78f)
                isPromptFocused -> colors.oliveGreen.copy(alpha = 0.85f)
                else -> colors.warmBorder
            },
            animationSpec = tween(220),
            label = "soundscape_prompt_card_border",
        )
        val promptBadgeBorder by animateColorAsState(
            targetValue = when {
                isPromptFocused && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.65f)
                isPromptFocused -> colors.oliveGreen.copy(alpha = 0.55f)
                else -> colors.warmBorder.copy(alpha = 0.85f)
            },
            animationSpec = tween(220),
            label = "soundscape_prompt_badge_border",
        )
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.cardSurface,
            border = BorderStroke(if (isPromptFocused) 1.5.dp else 1.dp, promptCardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.cardSurface,
                                if (colors.isDarkCanvas) {
                                    colors.softSurface.copy(alpha = 0.25f)
                                } else {
                                    colors.softLilac.copy(alpha = 0.16f)
                                },
                            ),
                        ),
                    ),
            ) {
                OliveVineCornerSprigCanvas(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(84.dp),
                    leafColor = colors.sage,
                    stemColor = colors.oliveGreen,
                    accentColor = colors.honeyGold,
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // "Write anything!" Pill Badge
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (colors.isDarkCanvas) colors.softSurface else colors.aquaSage.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, promptBadgeBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Create,
                                contentDescription = null,
                                tint = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(R.string.soundscape_write_anything),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Large Editorial Serif Prompt Input (23.sp Fraunces)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = 216.dp)
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicTextField(
                            value = state.scenePrompt,
                            onValueChange = viewModel::updateScenePrompt,
                            textStyle = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = FrauncesFontFamily,
                                fontSize = 23.sp,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.Normal,
                            ),
                            cursorBrush = SolidColor(if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isPromptFocused = it.isFocused }
                                .testTag("soundscape_prompt_input"),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                                    if (state.scenePrompt.isBlank()) {
                                        Text(
                                            text = stringResource(R.string.soundscape_prompt_placeholder),
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontFamily = FrauncesFontFamily,
                                                fontSize = 23.sp,
                                                lineHeight = 32.sp,
                                                color = colors.textSubtle,
                                                textAlign = TextAlign.Center,
                                            ),
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI Breathing Goal Selector Chips with RTL-safe edge fades
        val goalScrollState = rememberScrollState()
        val canScrollGoalsBack by remember { derivedStateOf { goalScrollState.canScrollBackward } }
        val canScrollGoalsForward by remember { derivedStateOf { goalScrollState.canScrollForward } }
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(goalScrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BreathingGoal.entries.forEach { goal ->
                    val selected = state.selectedGoal == goal
                    val chipBg by animateColorAsState(
                        targetValue = if (selected) colors.oliveGreen else colors.cardSurface,
                        animationSpec = tween(220),
                        label = "goal_chip_bg",
                    )
                    val chipBorder by animateColorAsState(
                        targetValue = if (selected) {
                            colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.78f else 0.65f)
                        } else {
                            colors.warmBorder
                        },
                        animationSpec = tween(220),
                        label = "goal_chip_border",
                    )
                    val chipScale by animateFloatAsState(
                        targetValue = if (selected) 1.03f else 1f,
                        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
                        label = "goal_chip_scale",
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = chipBg,
                        border = BorderStroke(
                            width = if (selected) 1.25.dp else 1.dp,
                            color = chipBorder,
                        ),
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = chipScale
                                scaleY = chipScale
                            }
                            .heightIn(min = 48.dp)
                            .semantics(mergeDescendants = true) {
                                this.selected = selected
                                stateDescription = if (selected) "Selected" else "Not selected"
                            }
                            .serenePressClickable(
                                role = Role.RadioButton,
                                pressedScale = 0.96f,
                                clipShape = RoundedCornerShape(50),
                                onClick = {
                                    haptics.onSegmentSelect()
                                    viewModel.selectBreathingGoal(goal)
                                },
                            )
                            .testTag("breathing_goal_${goal.name.lowercase()}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = when {
                                    selected -> colors.honeyGold
                                    colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.85f)
                                    else -> colors.sageDeep
                                },
                                modifier = Modifier.size(16.dp),
                            )
                            Column {
                                Text(
                                    text = goal.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = if (selected) colors.boneWhite else colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = goal.shortHint,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = if (selected) colors.cream.copy(alpha = 0.88f) else colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
            SereneHorizontalEdgeFadeOverlay(
                canScrollBackward = canScrollGoalsBack,
                canScrollForward = canScrollGoalsForward,
                fadeColor = colors.canvas,
                fadeWidth = 20.dp,
                modifier = Modifier.matchParentSize(),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Session duration selector pills (full-width equal alignment)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(3, 5, 10, 15).forEach { mins ->
                val selected = state.targetMinutes == mins
                val durationBg by animateColorAsState(
                    targetValue = when {
                        selected && !colors.isDarkCanvas -> colors.aquaSage.copy(alpha = 0.65f)
                        selected -> colors.sageContainer
                        else -> colors.cardSurface
                    },
                    animationSpec = tween(220),
                    label = "duration_bg",
                )
                val durationBorder by animateColorAsState(
                    targetValue = when {
                        selected && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.78f)
                        selected -> colors.oliveGreen
                        else -> colors.warmBorder
                    },
                    animationSpec = tween(220),
                    label = "duration_border",
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = durationBg,
                    border = BorderStroke(
                        width = if (selected) 1.25.dp else 1.dp,
                        color = durationBorder,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .semantics(mergeDescendants = true) {
                            this.selected = selected
                            stateDescription = if (selected) "Selected" else "Not selected"
                        }
                        .serenePressClickable(
                            role = Role.RadioButton,
                            pressedScale = 0.96f,
                            clipShape = RoundedCornerShape(50),
                            onClick = {
                                haptics.onSegmentSelect()
                                viewModel.selectTargetMinutes(mins)
                            },
                        )
                        .testTag("duration_chip_$mins"),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "$mins min",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                fontFeatureSettings = "tnum",
                            ),
                            color = when {
                                selected && colors.isDarkCanvas -> colors.honeyGold
                                selected -> colors.sageDeep
                                else -> colors.textSecondary
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Haptic Feedback Timer Mode Card (1s Pulse / Phase Cues / Silent)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.warmBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("soundscape_haptic_timer_card"),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (colors.isDarkCanvas) colors.sageContainer else colors.aquaSage.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, colors.warmBorder.copy(alpha = 0.85f)),
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Vibration,
                                contentDescription = null,
                                tint = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.breathing_haptic_timer_label),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                        )
                        AnimatedContent(
                            targetState = state.hapticTimerMode.description,
                            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(130)) },
                            label = "haptic_mode_desc",
                        ) { desc ->
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HapticTimerMode.entries.forEach { mode ->
                        val active = state.hapticTimerMode == mode && (hapticsEnabled || mode == HapticTimerMode.OFF)
                        val modeBg by animateColorAsState(
                            targetValue = if (active) colors.sageContainer else colors.softSurface,
                            animationSpec = tween(220),
                            label = "haptic_mode_bg",
                        )
                        val modeBorder by animateColorAsState(
                            targetValue = when {
                                active && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.72f)
                                active -> colors.oliveGreen.copy(alpha = 0.85f)
                                else -> colors.warmBorder
                            },
                            animationSpec = tween(220),
                            label = "haptic_mode_border",
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = modeBg,
                            border = BorderStroke(
                                width = if (active) 1.25.dp else 1.dp,
                                color = modeBorder,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .semantics(mergeDescendants = true) {
                                    this.selected = active
                                    stateDescription = if (active) "Selected" else "Not selected"
                                }
                                .serenePressClickable(
                                    role = Role.RadioButton,
                                    pressedScale = 0.96f,
                                    clipShape = RoundedCornerShape(50),
                                    onClick = {
                                        if (mode != HapticTimerMode.OFF && !hapticsEnabled) {
                                            viewModel.toggleHaptics()
                                        }
                                        viewModel.selectHapticTimerMode(mode)
                                        if (mode == HapticTimerMode.HEARTBEAT_TIMER) {
                                            haptics.onBreathInhale()
                                        } else if (mode == HapticTimerMode.PHASE_CUES) {
                                            haptics.onSegmentSelect()
                                        } else {
                                            haptics.onToggle(isOn = false)
                                        }
                                    },
                                )
                                .testTag("haptic_timer_mode_${mode.name.lowercase()}"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = when {
                                        active && colors.isDarkCanvas -> colors.honeyGold
                                        active -> colors.sageDeep
                                        else -> colors.textSecondary
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Two Equal-Height Quick-Inspiration Cards (20.dp nested radius, Pure Bone White, 1.dp Warm Stone border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            quickPresets.forEachIndexed { idx, (promptText, preset) ->
                val isLoaded = state.scenePrompt.trim().equals(promptText, ignoreCase = true)
                val badgeBg = if (idx % 2 == 0) {
                    if (colors.isDarkCanvas) colors.sageContainer else colors.aquaSage.copy(alpha = 0.52f)
                } else {
                    if (colors.isDarkCanvas) colors.terracottaContainer else colors.softLilac.copy(alpha = 0.52f)
                }
                val presetBorder by animateColorAsState(
                    targetValue = when {
                        isLoaded && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.68f)
                        isLoaded -> colors.oliveGreen.copy(alpha = 0.72f)
                        else -> colors.warmBorder
                    },
                    animationSpec = tween(220),
                    label = "quick_preset_border",
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(if (isLoaded) 1.25.dp else 1.dp, presetBorder),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 120.dp)
                        .semantics(mergeDescendants = true) {
                            this.selected = isLoaded
                            stateDescription = if (isLoaded) "Active prompt" else "Tap to use prompt"
                        }
                        .serenePressClickable(
                            pressedScale = 0.97f,
                            clipShape = RoundedCornerShape(20.dp),
                            onClick = {
                                haptics.onSegmentSelect()
                                viewModel.updateScenePrompt(promptText)
                                viewModel.selectPreset(preset)
                            },
                        )
                        .testTag("quick_preset_card_$idx"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = badgeBg,
                            border = BorderStroke(
                                1.dp,
                                if (idx % 2 == 0) {
                                    colors.sage.copy(alpha = 0.48f)
                                } else {
                                    colors.lavender.copy(alpha = 0.48f)
                                },
                            ),
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = when {
                                        idx % 2 == 0 && colors.isDarkCanvas -> colors.honeyGold
                                        idx % 2 == 0 -> colors.sageDeep
                                        colors.isDarkCanvas -> colors.lavender
                                        else -> colors.deepPlum
                                    },
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Text(
                            text = promptText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Normal,
                                lineHeight = 18.sp,
                            ),
                            color = colors.textPrimary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Full-width Olive Green CTA Pill Button: "Generate ->"
        Button(
            onClick = {
                haptics.onConfirm()
                viewModel.generatePlanAndBeginCountdown(onReadyForCountdown = onNavigateToCountdown)
            },
            enabled = !state.isGeneratingPlan,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.oliveGreen,
                contentColor = colors.boneWhite,
            ),
            border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.72f)),
            contentPadding = PaddingValues(vertical = 17.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag("soundscape_generate_button"),
        ) {
            AnimatedContent(
                targetState = state.isGeneratingPlan,
                transitionSpec = {
                    fadeIn(tween(220, easing = FastOutSlowInEasing)) togetherWith
                        fadeOut(tween(150, easing = FastOutSlowInEasing))
                },
                label = "soundscape_generate_cta",
            ) { isGenerating ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            color = colors.boneWhite,
                            trackColor = colors.boneWhite.copy(alpha = 0.24f),
                            strokeWidth = 2.2.dp,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.soundscape_generating),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.soundscape_generate),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    SereneStatusBarScrollScrim(
        scrolled = isSetupScrolled,
        modifier = Modifier.align(Alignment.TopCenter),
    )

    if (showMixerSheet) {
        SoundscapeMixerBottomSheet(
            viewModel = viewModel,
            onDismiss = { showMixerSheet = false },
        )
    }
    }
}

@Composable
fun BreathingCountdownScreen(
    viewModel: SereneViewModel,
    onCancel: () -> Unit,
    onCountdownComplete: () -> Unit,
) {
    BackHandler {
        viewModel.stopAudioAndTimers()
        onCancel()
    }
    KeepScreenOnEffect()
    val colors = SereneTheme.colors
    val state by viewModel.breathingState.collectAsStateWithLifecycle()
    val haptics = LocalSereneHaptics.current

    SereneSystemBarsEffect(useDarkIcons = !colors.isDarkCanvas)

    LaunchedEffect(Unit) {
        viewModel.startCountdown(onFinished = onCountdownComplete)
    }

    LaunchedEffect(state.countdownNumber) {
        haptics.onCountdownBeat(state.countdownNumber)
    }

    val clampedCount = state.countdownNumber.coerceIn(1, 3)
    val dialProgress by animateFloatAsState(
        targetValue = when (clampedCount) {
            3 -> 0.34f
            2 -> 0.67f
            else -> 1f
        },
        animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
        label = "countdown_dial_progress",
    )

    val haloBreathScale by animateFloatAsState(
        targetValue = when (clampedCount) {
            3 -> 0.90f
            2 -> 0.97f
            else -> 1.04f
        },
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "countdown_halo_scale",
    )

    val backgroundBrush = if (colors.isDarkCanvas) {
        Brush.verticalGradient(
            colors = listOf(
                colors.canvas,
                colors.softSurface,
                colors.nocturnalPlum,
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                colors.canvas,
                colors.sageContainer.copy(alpha = 0.55f),
                colors.breathingInhale.copy(alpha = 0.68f),
            ),
        )
    }

    val accentColor = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
    val trackColor = if (colors.isDarkCanvas) {
        colors.warmBorder.copy(alpha = 0.45f)
    } else {
        colors.oliveGreen.copy(alpha = 0.14f)
    }
    val innerSurfaceColor = if (colors.isDarkCanvas) {
        colors.cardSurface.copy(alpha = 0.92f)
    } else {
        colors.boneWhite.copy(alpha = 0.94f)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush),
        contentAlignment = Alignment.Center,
    ) {
        val isCompactHeight = maxHeight < 600.dp
        val dialSize = if (isCompactHeight) 188.dp else 236.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: balanced Cancel action + quiet threshold eyebrow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                IconButton(
                    onClick = {
                        haptics.onSoftTap()
                        viewModel.stopAudioAndTimers()
                        onCancel()
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(48.dp)
                        .testTag("countdown_cancel_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.cardSurface.copy(alpha = if (colors.isDarkCanvas) 0.72f else 0.82f),
                        border = BorderStroke(
                            1.dp,
                            if (colors.isDarkCanvas) colors.warmBorder.copy(alpha = 0.6f) else colors.oliveGreen.copy(alpha = 0.16f),
                        ),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_cancel),
                                tint = colors.textPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Text(
                    text = "GET READY",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp,
                    ),
                    color = colors.textSecondary,
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Self-contained tactile countdown dial: zero overlap with any surrounding copy
            Box(
                modifier = Modifier.size(dialSize),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val outerRadius = (size.minDimension / 2f) * haloBreathScale
                    // Soft ambient radial breathing aura contained strictly inside the hero zone
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = if (colors.isDarkCanvas) 0.16f else 0.11f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = outerRadius,
                        ),
                        radius = outerRadius,
                        center = center,
                    )

                    val strokeWidthPx = 4.dp.toPx()
                    val ringInset = 18.dp.toPx()
                    val arcDiameter = size.minDimension - ringInset * 2f
                    val arcTopLeft = Offset(
                        (size.width - arcDiameter) / 2f,
                        (size.height - arcDiameter) / 2f,
                    )
                    val arcSize = Size(arcDiameter, arcDiameter)

                    // Elevated tactile center medallion
                    val innerRadius = (arcDiameter / 2f) - 10.dp.toPx()
                    drawCircle(
                        color = innerSurfaceColor,
                        radius = innerRadius,
                        center = center,
                    )
                    drawCircle(
                        color = if (colors.isDarkCanvas) {
                            colors.honeyGold.copy(alpha = 0.20f)
                        } else {
                            colors.oliveGreen.copy(alpha = 0.10f)
                        },
                        radius = innerRadius,
                        center = center,
                        style = Stroke(width = 1.dp.toPx()),
                    )

                    // Circular progress track
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
                    )

                    // Smooth sweep arc advancing on 3 -> 2 -> 1
                    drawArc(
                        color = accentColor,
                        startAngle = -90f,
                        sweepAngle = 360f * dialProgress,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
                    )
                }

                // Non-overlapping sequential transition: outgoing digit exits before next enters
                AnimatedContent(
                    targetState = state.countdownNumber,
                    transitionSpec = {
                        (fadeIn(tween(durationMillis = 220, delayMillis = 90, easing = FastOutSlowInEasing)) +
                            scaleIn(
                                initialScale = 0.88f,
                                animationSpec = tween(durationMillis = 220, delayMillis = 90, easing = FastOutSlowInEasing),
                            )) togetherWith
                            (fadeOut(tween(durationMillis = 95, easing = FastOutSlowInEasing)) +
                                scaleOut(
                                    targetScale = 1.06f,
                                    animationSpec = tween(durationMillis = 95, easing = FastOutSlowInEasing),
                                ))
                    },
                    label = "countdown_number_anim",
                ) { num ->
                    Text(
                        text = num.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = FrauncesFontFamily,
                            fontSize = if (isCompactHeight) 68.sp else 88.sp,
                            lineHeight = if (isCompactHeight) 74.sp else 94.sp,
                            fontWeight = FontWeight.Normal,
                            fontFeatureSettings = "tnum",
                        ),
                        color = accentColor,
                        modifier = Modifier
                            .semantics {
                                liveRegion = LiveRegionMode.Polite
                                contentDescription = "Starting in $num"
                            }
                            .testTag("countdown_number_text"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 20.dp else 32.dp))

            // Editorial grounding phrase
            Text(
                text = state.plan.groundingPhrase,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = FrauncesFontFamily,
                    fontSize = if (isCompactHeight) 22.sp else 26.sp,
                    lineHeight = if (isCompactHeight) 28.sp else 34.sp,
                    fontWeight = FontWeight.Normal,
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Relax your shoulders and soften your jaw.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                ),
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            Spacer(modifier = Modifier.weight(1.1f))

            // Grounded Material 3 session cadence card at the bottom
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.cardSurface.copy(alpha = if (colors.isDarkCanvas) 0.78f else 0.86f),
                border = BorderStroke(
                    1.dp,
                    if (colors.isDarkCanvas) colors.warmBorder.copy(alpha = 0.65f) else colors.oliveGreen.copy(alpha = 0.14f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = state.plan.techniqueName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Inhale · Hold · Exhale rhythm",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (colors.isDarkCanvas) {
                            colors.honeyGold.copy(alpha = 0.16f)
                        } else {
                            colors.oliveGreen.copy(alpha = 0.10f)
                        },
                    ) {
                        Text(
                            text = state.cadenceLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun ImmersiveBreathingScreen(
    viewModel: SereneViewModel,
    onSessionCompleted: () -> Unit,
) {
    BackHandler {
        viewModel.completeBreathingEarly(onCompleted = onSessionCompleted)
    }
    KeepScreenOnEffect()

    val colors = SereneTheme.colors
    val context = LocalContext.current
    val state by viewModel.breathingState.collectAsStateWithLifecycle()
    val mixerState by viewModel.soundscapeMixer.collectAsStateWithLifecycle()
    val hapticsEnabled by viewModel.hapticsEnabled.collectAsStateWithLifecycle()
    val haptics = LocalSereneHaptics.current
    val voiceGuide = remember(context) { BreathingVoiceGuide(context) }
    var showLiveMixerSheet by remember { mutableStateOf(false) }

    SereneSystemBarsEffect(
        useDarkIcons = !state.isPaused,
        useDarkNavIcons = !state.isPaused,
    )

    LaunchedEffect(Unit) {
        viewModel.startBreathingSession(onSessionFinished = onSessionCompleted)
    }

    // 1) Distinct tactile cue + soothing on-device voice guidance ("Breathe in", "Hold", "Breathe out", "Rest")
    LaunchedEffect(state.phase, state.completedCycles, state.isPaused, state.voiceGuideEnabled, state.isMuted) {
        if (state.isPaused || state.isMuted || !state.voiceGuideEnabled) {
            voiceGuide.stop()
        } else {
            voiceGuide.speakPhase(
                phase = state.phase,
                masterVolume = mixerState.masterVolume,
            )
        }
    }

    LaunchedEffect(state.phase, state.completedCycles) {
        if (!state.isPaused && hapticsEnabled && state.hapticTimerMode != HapticTimerMode.OFF) {
            when (state.phase) {
                BreathPhase.INHALE -> haptics.onBreathInhale()
                BreathPhase.HOLD -> haptics.onBreathHold()
                BreathPhase.EXHALE -> haptics.onBreathExhale()
                BreathPhase.REST -> haptics.onBreathRest()
            }
            viewModel.notifyHapticPulseFired()
        }
    }

    // 2) Rhythmic 1-second haptic timer pulse synced to phase progression (when 1s Pulse mode active)
    LaunchedEffect(state.secondTickEpoch) {
        if (state.secondTickEpoch > 0 &&
            !state.isPaused &&
            hapticsEnabled &&
            state.hapticTimerMode == HapticTimerMode.HEARTBEAT_TIMER
        ) {
            haptics.onBreathTimerSecond(
                isInhale = state.phase == BreathPhase.INHALE,
                isExhale = state.phase == BreathPhase.EXHALE,
                normalizedProgress = state.phaseProgress,
            )
            viewModel.notifyHapticPulseFired()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceGuide.shutdown()
            viewModel.stopAudioAndTimers()
        }
    }

    val targetBackground = when {
        state.isPaused -> colors.breathingPaused
        state.phase == BreathPhase.INHALE -> colors.breathingInhale
        state.phase == BreathPhase.HOLD -> colors.aquaSage
        else -> colors.breathingExhale
    }
    val animatedBg by animateColorAsState(
        targetValue = targetBackground,
        animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
        label = "breathing_bg",
    )

    // Always guarantee AA+ contrast on pastel Sage/AquaSage/Lavender (active) and Nocturnal Plum (paused)
    val animatedForeground by animateColorAsState(
        targetValue = if (state.isPaused) colors.cream else BrandOliveInk,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "breathing_fg",
    )

    val playPauseContainerColor by animateColorAsState(
        targetValue = if (state.isPaused) colors.honeyGold else colors.boneWhite,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "breathing_btn_bg",
    )
    val playPauseIconTint = if (state.isPaused) colors.nocturnalPlum else colors.oliveGreen

    val phaseText = when {
        state.isPaused -> stringResource(R.string.breathing_paused)
        state.phase == BreathPhase.INHALE -> stringResource(R.string.breathing_inhale)
        state.phase == BreathPhase.HOLD -> stringResource(R.string.breathing_hold)
        state.phase == BreathPhase.EXHALE -> stringResource(R.string.breathing_exhale)
        else -> stringResource(R.string.breathing_rest)
    }

    val minutes = state.remainingTotalSeconds / 60
    val seconds = state.remainingTotalSeconds % 60
    val timerFormatted = "%02d:%02d".format(minutes, seconds)

    var chromeVisible by remember { mutableStateOf(true) }
    var activeTouchPoint by remember { mutableStateOf<Offset?>(null) }
    val showChrome = chromeVisible || state.isPaused

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(animatedBg),
    ) {
        val isCompactHeight = maxHeight < 580.dp

        // Full-bleed concentric rings with phase-synced watercolor aura, Honey Gold hairlines,
        // haptic pulse wave, and direct finger-rest touch aura + tap-to-toggle chrome
        MinimalConcentricBreathingCanvas(
            phase = state.phase,
            phaseProgress = state.phaseProgress,
            isPaused = state.isPaused,
            ringColor = colors.cream,
            goldTrimColor = colors.honeyGold,
            inhaleAuraColor = colors.sage,
            holdAuraColor = colors.aquaSage,
            exhaleAuraColor = colors.lavender,
            hapticPulseEpoch = state.hapticPulseEpoch,
            touchPoint = activeTouchPoint,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    val tapSlopPx = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val downPos = down.position
                        val downTime = down.uptimeMillis
                        activeTouchPoint = downPos
                        var movedFar = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val activeChange = event.changes.firstOrNull { it.id == down.id }
                            if (activeChange == null || !activeChange.pressed) {
                                val elapsed = (activeChange?.uptimeMillis ?: downTime) - downTime
                                if (!movedFar && elapsed < 360L) {
                                    haptics.onSoftTap()
                                    chromeVisible = !chromeVisible
                                }
                                activeTouchPoint = null
                                break
                            } else {
                                activeTouchPoint = activeChange.position
                                if ((activeChange.position - downPos).getDistance() > tapSlopPx) {
                                    movedFar = true
                                }
                            }
                        }
                    }
                },
        )

        // Top Center: Frosted Soundscape Selector Pill (fades cleanly when chrome is toggled off)
        val topPillSurface by animateColorAsState(
            targetValue = if (state.isPaused) colors.deepPlum.copy(alpha = 0.56f) else colors.boneWhite.copy(alpha = 0.62f),
            animationSpec = tween(420, easing = FastOutSlowInEasing),
            label = "breathing_top_pill_bg",
        )
        val topPillBorder by animateColorAsState(
            targetValue = if (state.isPaused) colors.honeyGold.copy(alpha = 0.52f) else colors.warmStone.copy(alpha = 0.78f),
            animationSpec = tween(420, easing = FastOutSlowInEasing),
            label = "breathing_top_pill_border",
        )
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn(tween(260, easing = FastOutSlowInEasing)) + slideInVertically(
                animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { -it / 2 },
            ),
            exit = fadeOut(tween(220, easing = FastOutSlowInEasing)) + slideOutVertically(
                animationSpec = tween(220, easing = FastOutSlowInEasing),
                targetOffsetY = { -it / 2 },
            ),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = if (isCompactHeight) 8.dp else 16.dp, start = 24.dp, end = 24.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .serenePressClickable(
                            pressedScale = 0.96f,
                            clipShape = RoundedCornerShape(50),
                            onClick = {
                                haptics.onSoftTap()
                                showLiveMixerSheet = true
                            },
                        )
                        .testTag("active_breathing_sound_pill"),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = topPillSurface,
                        border = BorderStroke(width = 1.dp, color = topPillBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = "Choose ambient soundscape",
                                tint = if (state.isPaused) colors.honeyGold else colors.oliveGreen,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = mixerState.activeSceneTitle,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = animatedForeground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = animatedForeground,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                // On-Device Voice Guidance Toggle ("Breathe in", "Hold", "Breathe out")
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .semantics {
                            selected = state.voiceGuideEnabled
                            stateDescription = if (state.voiceGuideEnabled) "Voice guidance on" else "Voice guidance off"
                        }
                        .serenePressClickable(
                            role = Role.Switch,
                            pressedScale = 0.93f,
                            clipShape = CircleShape,
                            onClick = {
                                val nextEnabled = viewModel.toggleVoiceGuide()
                                haptics.onToggle(isOn = nextEnabled)
                                if (!nextEnabled) {
                                    voiceGuide.stop()
                                }
                            },
                        )
                        .testTag("active_breathing_voice_toggle"),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = topPillSurface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (state.voiceGuideEnabled) {
                                colors.honeyGold.copy(alpha = 0.78f)
                            } else {
                                topPillBorder
                            },
                        ),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (state.voiceGuideEnabled) {
                                    Icons.Rounded.RecordVoiceOver
                                } else {
                                    Icons.Rounded.VoiceOverOff
                                },
                                contentDescription = if (state.voiceGuideEnabled) {
                                    "Mute voice guidance"
                                } else {
                                    "Enable voice guidance"
                                },
                                tint = if (state.voiceGuideEnabled) {
                                    if (state.isPaused) colors.honeyGold else colors.oliveGreen
                                } else {
                                    animatedForeground.copy(alpha = 0.52f)
                                },
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
            }
        }

        // Exact Screen Center: Clean Editorial Breathing Phase Label (Fraunces)
        AnimatedContent(
            targetState = phaseText,
            transitionSpec = {
                (fadeIn(tween(340, easing = FastOutSlowInEasing)) +
                    scaleIn(
                        initialScale = 0.94f,
                        animationSpec = tween(340, easing = FastOutSlowInEasing),
                    )) togetherWith fadeOut(tween(220, easing = FastOutSlowInEasing))
            },
            label = "phase_label_transition",
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
        ) { label ->
            Text(
                text = label,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FrauncesFontFamily,
                    fontSize = if (isCompactHeight) 28.sp else 34.sp,
                    lineHeight = if (isCompactHeight) 36.sp else 42.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                ),
                color = animatedForeground,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .semantics {
                        liveRegion = LiveRegionMode.Polite
                    }
                    .testTag("breathing_phase_label"),
            )
        }

        // Bottom Center: Rock-Steady Tabular Countdown Timer + 64.dp Pause/Resume Button + End Session Control
        val timerPillSurface by animateColorAsState(
            targetValue = if (state.isPaused) colors.deepPlum.copy(alpha = 0.50f) else colors.boneWhite.copy(alpha = 0.54f),
            animationSpec = tween(420, easing = FastOutSlowInEasing),
            label = "breathing_timer_bg",
        )
        val timerPillBorder by animateColorAsState(
            targetValue = if (state.isPaused) colors.honeyGold.copy(alpha = 0.44f) else colors.honeyGold.copy(alpha = 0.62f),
            animationSpec = tween(420, easing = FastOutSlowInEasing),
            label = "breathing_timer_border",
        )
        val endSessionSurface by animateColorAsState(
            targetValue = if (state.isPaused) colors.deepPlum.copy(alpha = 0.56f) else colors.boneWhite.copy(alpha = 0.58f),
            animationSpec = tween(420, easing = FastOutSlowInEasing),
            label = "breathing_end_bg",
        )
        val endSessionBorder by animateColorAsState(
            targetValue = if (state.isPaused) colors.honeyGold.copy(alpha = 0.48f) else animatedForeground.copy(alpha = 0.30f),
            animationSpec = tween(420, easing = FastOutSlowInEasing),
            label = "breathing_end_border",
        )
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn(tween(260, easing = FastOutSlowInEasing)) + slideInVertically(
                animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { it / 2 },
            ),
            exit = fadeOut(tween(220, easing = FastOutSlowInEasing)) + slideOutVertically(
                animationSpec = tween(220, easing = FastOutSlowInEasing),
                targetOffsetY = { it / 2 },
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (isCompactHeight) 14.dp else 28.dp),
        ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = timerPillSurface,
                border = BorderStroke(width = 1.dp, color = timerPillBorder),
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 104.dp)
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = timerFormatted,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp,
                            fontFeatureSettings = "tnum",
                        ),
                        color = animatedForeground,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("breathing_timer_text"),
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = playPauseContainerColor,
                border = BorderStroke(1.5.dp, colors.honeyGold.copy(alpha = 0.88f)),
                shadowElevation = if (state.isPaused) 2.dp else 4.dp,
                modifier = Modifier
                    .size(if (isCompactHeight) 56.dp else 64.dp)
                    .serenePressClickable(
                        pressedScale = 0.90f,
                        clipShape = CircleShape,
                        onClick = {
                            haptics.onToggle(isOn = state.isPaused)
                            viewModel.togglePauseBreathing()
                        },
                    )
                    .testTag("breathing_pause_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AnimatedContent(
                        targetState = state.isPaused,
                        transitionSpec = {
                            (scaleIn(spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium), initialScale = 0.6f) + fadeIn(tween(160)))
                                .togetherWith(scaleOut(tween(120), targetScale = 0.65f) + fadeOut(tween(120)))
                        },
                        label = "breathing_pause_icon",
                    ) { paused ->
                        Icon(
                            imageVector = if (paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = if (paused) "Resume breathing" else "Pause breathing",
                            tint = playPauseIconTint,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = endSessionSurface,
                border = BorderStroke(width = 1.dp, color = endSessionBorder),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .serenePressClickable(
                        pressedScale = 0.96f,
                        clipShape = RoundedCornerShape(50),
                        onClick = {
                            haptics.onConfirm()
                            viewModel.completeBreathingEarly(onCompleted = onSessionCompleted)
                        },
                    )
                    .testTag("breathing_end_session_button"),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.breathing_end_session),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = animatedForeground,
                    )
                }
            }
        }
        }

        if (showLiveMixerSheet) {
            SoundscapeMixerBottomSheet(
                viewModel = viewModel,
                onDismiss = { showLiveMixerSheet = false },
            )
        }
    }
}

@Composable
fun SessionCompletionScreen(
    viewModel: SereneViewModel,
    onDoneHome: () -> Unit,
    onOpenKeyMetrics: () -> Unit,
) {
    BackHandler(onBack = onDoneHome)
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val state by viewModel.breathingState.collectAsStateWithLifecycle()
    val displayName by viewModel.displayName.collectAsStateWithLifecycle()
    val session = state.lastCompletedSession

    var countersEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        haptics.onCelebration()
        countersEntered = true
    }
    val animatedScoreDelta by animateIntAsState(
        targetValue = if (countersEntered) (session?.mindfulScoreDelta ?: 8) else 0,
        animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
        label = "completion_score_delta",
    )
    val animatedStressDelta by animateIntAsState(
        targetValue = if (countersEntered) (session?.stressDelta ?: -1) else 0,
        animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
        label = "completion_stress_delta",
    )

    val completionScrollState = rememberScrollState()
    val isCompletionScrolled by remember { derivedStateOf { completionScrollState.canScrollBackward } }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isCompactHeight = maxHeight < 640.dp

        OliveVineWatercolorWaveHeader(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isCompactHeight) 150.dp else 210.dp)
                .align(Alignment.TopCenter),
        )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(completionScrollState)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Signature Olive & Vine Arched Celebration Hero Frame
            val archShape = RoundedCornerShape(
                topStart = 128.dp,
                topEnd = 128.dp,
                bottomStart = 28.dp,
                bottomEnd = 28.dp,
            )
            val celebrationInfinite = rememberInfiniteTransition(label = "completion_sanctuary_celebration")
            val celebrationPhase by celebrationInfinite.animateFloat(
                initialValue = 0f,
                targetValue = (2.0 * PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 9600, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "completion_celebration_phase",
            )

            Surface(
                shape = archShape,
                color = colors.cardSurface,
                border = BorderStroke(
                    1.dp,
                    colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.46f else 0.40f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    if (colors.isDarkCanvas) colors.softSurface.copy(alpha = 0.56f) else colors.softLilac.copy(alpha = 0.28f),
                                    colors.cardSurface,
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    OliveVineCornerSprigCanvas(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(92.dp),
                        leafColor = colors.sage,
                        stemColor = colors.oliveGreen,
                        accentColor = colors.honeyGold,
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val heroArtSize = if (isCompactHeight) 156.dp else 216.dp
                        Box(
                            modifier = Modifier.size(heroArtSize + 24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            // Living botanical celebration halo & floating sanctuary motes behind portrait
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val breath = 0.5f + 0.5f * sin(celebrationPhase.toDouble()).toFloat()
                                val counterBreath = 0.5f + 0.5f * cos(celebrationPhase.toDouble()).toFloat()
                                val outerR = size.minDimension * 0.485f
                                val innerR = size.minDimension * 0.425f

                                // Warm sunlit Honey Gold & Soft Lilac sanctuary radiance
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            colors.honeyGold.copy(
                                                alpha = (if (colors.isDarkCanvas) 0.14f else 0.20f) + 0.05f * breath,
                                            ),
                                            colors.softLilac.copy(
                                                alpha = (if (colors.isDarkCanvas) 0.10f else 0.18f) + 0.04f * counterBreath,
                                            ),
                                            Color.Transparent,
                                        ),
                                        center = center,
                                        radius = outerR * 1.06f,
                                    ),
                                    radius = outerR * 1.06f,
                                    center = center,
                                )

                                // Two delicate concentric botanical hairline celebration rings
                                drawCircle(
                                    color = colors.honeyGold.copy(
                                        alpha = (if (colors.isDarkCanvas) 0.26f else 0.34f) + 0.14f * breath,
                                    ),
                                    radius = innerR * (0.985f + 0.020f * breath),
                                    style = Stroke(width = 1.dp.toPx()),
                                )
                                drawCircle(
                                    color = colors.sage.copy(
                                        alpha = (if (colors.isDarkCanvas) 0.18f else 0.24f) + 0.10f * counterBreath,
                                    ),
                                    radius = outerR * (0.99f + 0.015f * counterBreath),
                                    style = Stroke(width = 0.75.dp.toPx()),
                                )

                                // Eight gently orbiting botanical shimmer motes framing the celebration badge
                                for (i in 0 until 8) {
                                    val baseAngle = (i * 45.0 - 90.0) * PI / 180.0
                                    val driftAngle = baseAngle + sin((celebrationPhase + i * 0.8f).toDouble()) * 0.06
                                    val radialOffset = if (i % 2 == 0) outerR else innerR
                                    val twinkle = 0.5f + 0.5f * sin((celebrationPhase * 2f + i * 1.15f).toDouble()).toFloat()
                                    val moteColor = when (i % 3) {
                                        0 -> colors.honeyGold
                                        1 -> colors.lavender
                                        else -> if (colors.isDarkCanvas) colors.aquaSage else colors.sage
                                    }
                                    val moteCenter = Offset(
                                        x = center.x + (radialOffset * cos(driftAngle)).toFloat(),
                                        y = center.y + (radialOffset * sin(driftAngle)).toFloat(),
                                    )
                                    drawCircle(
                                        color = moteColor.copy(alpha = (0.28f + 0.44f * twinkle)),
                                        radius = (1.6f + 0.9f * twinkle).dp.toPx(),
                                        center = moteCenter,
                                    )
                                }
                            }
                            SelfCompassionCanvasIllustration(
                                modifier = Modifier.size(heroArtSize),
                            )
                        }

                        Spacer(modifier = Modifier.height(if (isCompactHeight) 10.dp else 14.dp))

                        Text(
                            text = "Good Job, $displayName!",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val minsText = session?.durationMinutes ?: state.targetMinutes
                        Text(
                            text = "You've completed your $minsText-minute mindfulness session.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        OliveVineOrnamentalDivider(
                            modifier = Modifier.padding(horizontal = 24.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Optically balanced 2-Column Stat Cards (+8 Mindful Score & -1 Stress Level)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics(mergeDescendants = true) {},
                    shape = RoundedCornerShape(24.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(
                        1.dp,
                        colors.sage.copy(alpha = if (colors.isDarkCanvas) 0.50f else 0.56f),
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        if (colors.isDarkCanvas) colors.sageContainer.copy(alpha = 0.28f) else colors.aquaSage.copy(alpha = 0.26f),
                                        colors.cardSurface,
                                    ),
                                ),
                            ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(52.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val pulse = 0.5f + 0.5f * sin(celebrationPhase.toDouble()).toFloat()
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                colors.honeyGold.copy(alpha = (if (colors.isDarkCanvas) 0.20f else 0.28f) + 0.08f * pulse),
                                                Color.Transparent,
                                            ),
                                            center = center,
                                            radius = size.minDimension / 2f,
                                        ),
                                        radius = size.minDimension / 2f,
                                        center = center,
                                    )
                                    drawCircle(
                                        color = colors.honeyGold.copy(alpha = 0.28f + 0.14f * pulse),
                                        radius = size.minDimension / 2f - 1.dp.toPx(),
                                        style = Stroke(width = 0.75.dp.toPx()),
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (colors.isDarkCanvas) colors.sageContainer else colors.aquaSage.copy(alpha = 0.62f),
                                    border = BorderStroke(
                                        1.dp,
                                        colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.62f else 0.58f),
                                    ),
                                    modifier = Modifier.size(44.dp),
                                ) {
                                    Box(
                                        modifier = Modifier.background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    colors.boneWhite.copy(alpha = if (colors.isDarkCanvas) 0.14f else 0.42f),
                                                    Color.Transparent,
                                                ),
                                            ),
                                        ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        BotanicalFourPetalIcon(
                                            modifier = Modifier.size(20.dp),
                                            color = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "+$animatedScoreDelta",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = if (colors.isDarkCanvas) colors.aquaSage else colors.sageDeep,
                            )
                            Text(
                                text = "Mindful Score",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics(mergeDescendants = true) {},
                    shape = RoundedCornerShape(24.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(
                        1.dp,
                        colors.lavender.copy(alpha = if (colors.isDarkCanvas) 0.50f else 0.56f),
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        if (colors.isDarkCanvas) colors.terracottaContainer.copy(alpha = 0.28f) else colors.softLilac.copy(alpha = 0.30f),
                                        colors.cardSurface,
                                    ),
                                ),
                            ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(52.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val counterPulse = 0.5f + 0.5f * cos(celebrationPhase.toDouble()).toFloat()
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                colors.lavender.copy(alpha = (if (colors.isDarkCanvas) 0.22f else 0.30f) + 0.08f * counterPulse),
                                                Color.Transparent,
                                            ),
                                            center = center,
                                            radius = size.minDimension / 2f,
                                        ),
                                        radius = size.minDimension / 2f,
                                        center = center,
                                    )
                                    drawCircle(
                                        color = colors.lavender.copy(alpha = 0.30f + 0.14f * counterPulse),
                                        radius = size.minDimension / 2f - 1.dp.toPx(),
                                        style = Stroke(width = 0.75.dp.toPx()),
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (colors.isDarkCanvas) colors.terracottaContainer else colors.softLilac.copy(alpha = 0.66f),
                                    border = BorderStroke(
                                        1.dp,
                                        colors.lavender.copy(alpha = if (colors.isDarkCanvas) 0.64f else 0.60f),
                                    ),
                                    modifier = Modifier.size(44.dp),
                                ) {
                                    Box(
                                        modifier = Modifier.background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    colors.boneWhite.copy(alpha = if (colors.isDarkCanvas) 0.14f else 0.44f),
                                                    Color.Transparent,
                                                ),
                                            ),
                                        ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SentimentSatisfied,
                                            contentDescription = null,
                                            tint = if (colors.isDarkCanvas) colors.lavender else colors.deepPlum,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "$animatedStressDelta",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = if (colors.isDarkCanvas) colors.lavender else colors.deepPlum,
                            )
                            Text(
                                text = "Stress Level",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = {
                    haptics.onConfirm()
                    onDoneHome()
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.oliveGreen,
                    contentColor = colors.boneWhite,
                ),
                border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.72f)),
                contentPadding = PaddingValues(vertical = 17.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("session_complete_done_button"),
            ) {
                Text(
                    text = stringResource(R.string.breathing_complete_cta),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }

            OutlinedButton(
                onClick = {
                    haptics.onSoftTap()
                    onOpenKeyMetrics()
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = colors.cardSurface,
                    contentColor = colors.textPrimary,
                ),
                border = BorderStroke(1.dp, colors.warmBorder),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("session_view_metrics_button"),
            ) {
                Text(
                    text = stringResource(R.string.breathing_view_metrics),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                )
            }
        }
    }

    SereneStatusBarScrollScrim(
        scrolled = isCompletionScrolled,
        modifier = Modifier.align(Alignment.TopCenter),
    )
    }
}

@Composable
fun KeyMetricsDetailScreen(
    sessions: List<BreathingSessionEntity>,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val colors = SereneTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
    ) {
        OliveVineWatercolorWaveHeader(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .align(Alignment.TopCenter),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SereneTopBar(
                title = stringResource(R.string.metrics_title),
                onBack = onBack,
                modifier = Modifier.widthIn(max = 620.dp),
            )
            KeyMetricsContent(
                sessions = sessions,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun KeyMetricsContent(
    sessions: List<BreathingSessionEntity>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val totalMinutes = sessions.sumOf { it.durationMinutes }.coerceAtLeast(25)
    var metricsEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { metricsEntered = true }
    val animatedTotalMinutes by animateIntAsState(
        targetValue = if (metricsEntered) totalMinutes else 0,
        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
        label = "metrics_total_minutes",
    )
    var selectedSessionId by remember(sessions) { mutableStateOf(sessions.firstOrNull()?.id) }
    val inspected = sessions.firstOrNull { it.id == selectedSessionId } ?: sessions.firstOrNull()
    val isLatestInspected = inspected == null || inspected.id == sessions.firstOrNull()?.id
    val metricsListState = rememberLazyListState()
    val isMetricsScrolled by remember { derivedStateOf { metricsListState.canScrollBackward } }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SereneScrollAwareTopDivider(
            scrolled = isMetricsScrolled,
            modifier = Modifier.widthIn(max = 620.dp),
        )
        LazyColumn(
            state = metricsListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                // Arched Olive & Vine Hero Summary Card
                val heroArchShape = RoundedCornerShape(
                    topStart = 96.dp,
                    topEnd = 96.dp,
                    bottomStart = 24.dp,
                    bottomEnd = 24.dp,
                )
                Surface(
                    shape = heroArchShape,
                    color = colors.cardSurface,
                    border = BorderStroke(
                        1.dp,
                        colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.44f else 0.36f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        if (colors.isDarkCanvas) colors.softSurface.copy(alpha = 0.48f) else colors.aquaSage.copy(alpha = 0.28f),
                                        colors.cardSurface,
                                    ),
                                ),
                            ),
                    ) {
                        OliveVineCornerSprigCanvas(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(88.dp),
                            leafColor = colors.sage,
                            stemColor = colors.oliveGreen,
                            accentColor = colors.honeyGold,
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier.size(66.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val r = size.minDimension / 2f - 1.5.dp.toPx()
                                    drawCircle(
                                        color = colors.honeyGold.copy(alpha = 0.44f),
                                        radius = r,
                                        style = Stroke(width = 1.dp.toPx()),
                                    )
                                    val dotR = 2.dp.toPx()
                                    listOf(
                                        Offset(center.x, center.y - r),
                                        Offset(center.x + r, center.y),
                                        Offset(center.x, center.y + r),
                                        Offset(center.x - r, center.y),
                                    ).forEach { pt ->
                                        drawCircle(color = colors.honeyGold.copy(alpha = 0.85f), radius = dotR, center = pt)
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (colors.isDarkCanvas) colors.sageContainer else colors.aquaSage.copy(alpha = 0.58f),
                                    border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.65f)),
                                    modifier = Modifier.size(52.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Schedule,
                                            contentDescription = null,
                                            tint = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "$animatedTotalMinutes min",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.metrics_total_mindful),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = FrauncesFontFamily,
                                    fontWeight = FontWeight.Normal,
                                ),
                                color = colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OliveVineOrnamentalDivider(
                                modifier = Modifier.padding(horizontal = 28.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "${inspected?.dateLabel ?: com.example.ui.utils.SereneDateProvider.todayFullDateLabel()} • ${inspected?.timeLabel ?: com.example.ui.utils.SereneDateProvider.currentTimeLabel()}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "You've built a calm, consistent rhythm across ${sessions.size.coerceAtLeast(1)} mindfulness sessions.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp),
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.metrics_key_metrics),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() },
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (colors.isDarkCanvas) colors.softSurface else colors.softLilac.copy(alpha = 0.48f),
                        border = BorderStroke(
                            1.dp,
                            if (!isLatestInspected) {
                                colors.honeyGold.copy(alpha = 0.62f)
                            } else {
                                colors.warmBorder
                            },
                        ),
                    ) {
                        Text(
                            text = if (isLatestInspected) "Latest Session" else "Selected Session",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (colors.isDarkCanvas) colors.lavender else colors.deepPlum,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, colors.warmBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val softDivider = colors.divider.copy(alpha = if (colors.isDarkCanvas) 0.85f else 0.72f)
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        MetricDetailRow(
                            icon = Icons.Outlined.Schedule,
                            label = stringResource(R.string.metrics_total_duration),
                            value = "${inspected?.durationMinutes ?: 15} min",
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 44.dp), color = softDivider)
                        MetricDetailRow(
                            icon = Icons.Rounded.MusicNote,
                            label = stringResource(R.string.metrics_soundscape),
                            value = inspected?.soundscapeName ?: "Morning Breeze",
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 44.dp), color = softDivider)
                        val inhaleSec = (inspected?.inhaleSec ?: 4).coerceAtLeast(1)
                        val holdSec = (inspected?.holdSec ?: 4).coerceAtLeast(0)
                        val exhaleSec = (inspected?.exhaleSec ?: 6).coerceAtLeast(1)
                        MetricDetailRow(
                            icon = Icons.Outlined.AutoAwesome,
                            label = "Breath Cadence",
                            value = "$inhaleSec-$holdSec-$exhaleSec sec",
                        )
                        // Smoothly animated proportional Olive & Vine breath ratio bar
                        val animInhaleW by animateFloatAsState(
                            targetValue = inhaleSec.toFloat(),
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                            label = "cadence_inhale_w",
                        )
                        val animHoldW by animateFloatAsState(
                            targetValue = holdSec.toFloat().coerceAtLeast(0.01f),
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                            label = "cadence_hold_w",
                        )
                        val animExhaleW by animateFloatAsState(
                            targetValue = exhaleSec.toFloat(),
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                            label = "cadence_exhale_w",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 44.dp, bottom = 10.dp)
                                .height(5.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(animInhaleW.coerceAtLeast(0.1f))
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.sage),
                            )
                            if (holdSec > 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(animHoldW.coerceAtLeast(0.1f))
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(colors.honeyGold),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(animExhaleW.coerceAtLeast(0.1f))
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.lavender),
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(start = 44.dp), color = softDivider)
                        MetricDetailRow(
                            icon = Icons.Outlined.StopCircle,
                            label = stringResource(R.string.metrics_early_end),
                            value = if (inspected?.earlyEnd == true) "Yes" else "No",
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 44.dp), color = softDivider)
                        MetricDetailRow(
                            icon = Icons.Outlined.PauseCircle,
                            label = stringResource(R.string.metrics_pause_events),
                            value = (inspected?.pauseEvents ?: 0).toString(),
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 44.dp), color = softDivider)
                        MetricDetailRow(
                            icon = Icons.Outlined.NotificationsOff,
                            label = stringResource(R.string.metrics_disruption),
                            value = (inspected?.disruptionCount ?: 0).toString(),
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 44.dp), color = softDivider)
                        MetricDetailRow(
                            icon = Icons.Outlined.TrendingDown,
                            label = stringResource(R.string.metrics_trend),
                            value = inspected?.stressTrendLabel ?: "-15% vs last month",
                            valueColor = if (colors.isDarkCanvas) colors.aquaSage else colors.sageDeep,
                        )
                    }
                }
            }

            if (sessions.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Recent Sessions",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { heading() },
                        )
                        Text(
                            text = "Tap to inspect",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                        )
                    }
                }
                val maxSessionMinutes = sessions.maxOfOrNull { it.durationMinutes }?.coerceAtLeast(1) ?: 15
                items(sessions, key = { it.id }) { item ->
                    val isSelected = item.id == inspected?.id
                    val cardBg by animateColorAsState(
                        targetValue = when {
                            isSelected && !colors.isDarkCanvas -> colors.aquaSage.copy(alpha = 0.34f)
                            isSelected -> colors.softSurface
                            else -> colors.cardSurface
                        },
                        animationSpec = tween(220),
                        label = "metrics_session_bg_${item.id}",
                    )
                    val cardBorder by animateColorAsState(
                        targetValue = when {
                            isSelected && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.68f)
                            isSelected -> colors.oliveGreen
                            else -> colors.warmBorder
                        },
                        animationSpec = tween(220),
                        label = "metrics_session_border_${item.id}",
                    )
                    val durationFraction = (item.durationMinutes.toFloat() / maxSessionMinutes.toFloat()).coerceIn(0.16f, 1f)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = cardBg,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = cardBorder,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics(mergeDescendants = true) {
                                this.selected = isSelected
                                stateDescription = if (isSelected) "Currently inspected" else "Tap to inspect"
                            }
                            .serenePressClickable(
                                pressedScale = 0.98f,
                                clipShape = RoundedCornerShape(20.dp),
                                onClick = {
                                    haptics.onSegmentSelect()
                                    selectedSessionId = item.id
                                },
                            )
                            .testTag("metrics_session_card_${item.id}"),
                    ) {
                        Column(
                            modifier = Modifier
                                .animateContentSize(
                                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "${item.soundscapeName} • ${item.durationMinutes} min",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${item.dateLabel} • ${item.inhaleSec}-${item.holdSec}-${item.exhaleSec} breath",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                val scoreBadgeBg by animateColorAsState(
                                    targetValue = if (isSelected) colors.oliveGreen else colors.sageContainer,
                                    animationSpec = tween(220),
                                    label = "metrics_badge_bg_${item.id}",
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = scoreBadgeBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) {
                                            colors.honeyGold.copy(alpha = 0.68f)
                                        } else {
                                            colors.sage.copy(alpha = if (colors.isDarkCanvas) 0.40f else 0.45f)
                                        },
                                    ),
                                ) {
                                    Text(
                                        text = "+${item.mindfulScoreDelta} pts",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = when {
                                            isSelected -> colors.boneWhite
                                            colors.isDarkCanvas -> colors.honeyGold
                                            else -> colors.sageDeep
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                            // Visual session duration proportion track animated on entry
                            val animatedDurationFraction by animateFloatAsState(
                                targetValue = if (metricsEntered) durationFraction else 0.06f,
                                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow),
                                label = "metrics_duration_bar_${item.id}",
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.warmBorder.copy(alpha = if (colors.isDarkCanvas) 0.35f else 0.45f)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedDurationFraction)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (isSelected) {
                                                Brush.horizontalGradient(listOf(colors.oliveGreen, colors.honeyGold))
                                            } else {
                                                Brush.horizontalGradient(listOf(colors.sage, colors.aquaSage))
                                            },
                                        ),
                                )
                            }
                            if (isSelected) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${item.timeLabel} · ${item.pauseEvents} pauses · ${item.disruptionCount} disruptions",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = item.stressTrendLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = if (colors.isDarkCanvas) colors.aquaSage else colors.sageDeep,
                                        maxLines = 1,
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
private fun MetricDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = SereneTheme.colors.textPrimary,
) {
    val colors = SereneTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = colors.softSurface,
                border = BorderStroke(1.dp, colors.warmBorder.copy(alpha = 0.72f)),
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = valueColor,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 180.dp),
        )
    }
}

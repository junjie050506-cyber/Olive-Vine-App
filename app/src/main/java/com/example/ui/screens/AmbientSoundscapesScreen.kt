package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.AmbientSoundLayer
import com.example.audio.CURATED_SOUNDSCAPE_MIXES
import com.example.audio.CuratedSoundscapeMix
import com.example.ui.SereneViewModel
import com.example.ui.SoundscapeMixerUiState
import com.example.ui.components.OliveVineCornerSprigCanvas
import com.example.ui.components.OliveVineWatercolorWaveHeader
import com.example.ui.components.SereneHorizontalEdgeFadeOverlay
import com.example.ui.components.SereneScrollAwareTopDivider
import com.example.ui.components.SereneSheetDragHandle
import com.example.ui.components.SereneTopBar
import com.example.ui.components.serenePressClickable
import com.example.ui.theme.BrandOliveInk
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.LocalSereneHaptics
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

private fun AmbientSoundLayer.icon(): ImageVector = when (this) {
    AmbientSoundLayer.BIRDS -> Icons.Rounded.Forest
    AmbientSoundLayer.RAIN -> Icons.Rounded.WaterDrop
    AmbientSoundLayer.OCEAN -> Icons.Rounded.Waves
    AmbientSoundLayer.BREEZE -> Icons.Rounded.Air
    AmbientSoundLayer.FIREPLACE -> Icons.Rounded.LocalFireDepartment
    AmbientSoundLayer.CREEK -> Icons.Rounded.Water
}

@Composable
private fun AmbientSoundLayer.accentColor(): Color {
    val colors = SereneTheme.colors
    return when (this) {
        AmbientSoundLayer.BIRDS -> colors.oliveGreen
        AmbientSoundLayer.RAIN -> colors.deepPlum
        AmbientSoundLayer.OCEAN -> colors.mistyBlue
        AmbientSoundLayer.BREEZE -> colors.aquaSage
        AmbientSoundLayer.FIREPLACE -> colors.honeyGold
        AmbientSoundLayer.CREEK -> colors.lavender
    }
}

private fun AmbientSoundLayer.isLightAccent(): Boolean = when (this) {
    AmbientSoundLayer.OCEAN,
    AmbientSoundLayer.BREEZE,
    AmbientSoundLayer.FIREPLACE,
    AmbientSoundLayer.CREEK,
    -> true
    AmbientSoundLayer.BIRDS,
    AmbientSoundLayer.RAIN,
    -> false
}

private fun AmbientSoundLayer.usesCoolSageWash(): Boolean = when (this) {
    AmbientSoundLayer.BIRDS,
    AmbientSoundLayer.OCEAN,
    AmbientSoundLayer.BREEZE,
    -> true
    AmbientSoundLayer.RAIN,
    AmbientSoundLayer.FIREPLACE,
    AmbientSoundLayer.CREEK,
    -> false
}

/**
 * Full-screen Ambient Soundscapes Player & Multi-Layer Nature Volume Mixer.
 * Supports continuous looping, sleep timer countdown, curated nature blends,
 * and 6 independent real-time procedural audio channels.
 */
@Composable
fun AmbientSoundscapesScreen(
    viewModel: SereneViewModel,
    onBack: () -> Unit,
    onStartBreathing: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val mixer by viewModel.soundscapeMixer.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val isScrolled by remember { derivedStateOf { listState.canScrollBackward } }
    val carouselState = rememberLazyListState()
    val carouselCanScrollStart by remember { derivedStateOf { carouselState.canScrollBackward } }
    val carouselCanScrollEnd by remember { derivedStateOf { carouselState.canScrollForward } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentAlignment = Alignment.TopCenter,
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
                .widthIn(max = 640.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            SereneTopBar(
                title = stringResource(R.string.mixer_title),
                onBack = onBack,
                trailingContent = {
                    IconButton(
                        onClick = {
                            haptics.onSoftTap()
                            viewModel.resetAmbientMix()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("mixer_reset_button"),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.cardSurface.copy(alpha = if (colors.isDarkCanvas) 0.78f else 0.88f),
                            border = BorderStroke(1.dp, colors.warmBorder.copy(alpha = 0.85f)),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = "Reset soundscape mix",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                },
            )

            SereneScrollAwareTopDivider(scrolled = isScrolled)

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("ambient_soundscapes_list"),
                contentPadding = PaddingValues(top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Hero Live Player + Animated Waveform + Master Volume
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        AmbientHeroPlayerCard(
                            mixer = mixer,
                            onTogglePlay = {
                                if (mixer.isPlaying) haptics.onToggle(isOn = false) else haptics.onConfirm()
                                viewModel.toggleAmbientPlayback()
                            },
                            onToggleMute = {
                                haptics.onToggle(isOn = mixer.isMuted)
                                viewModel.toggleAmbientMute()
                            },
                            onMasterVolumeChange = { vol ->
                                viewModel.setAmbientMasterVolume(vol)
                            },
                        )
                    }
                }

                // Loop & Sleep Timer Selector
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        SleepTimerSelectorCard(
                            selectedMinutes = mixer.sleepTimerMinutes,
                            remainingSeconds = mixer.sleepTimerRemainingSeconds,
                            isPlaying = mixer.isPlaying,
                            onSelectMinutes = { mins ->
                                haptics.onSegmentSelect()
                                viewModel.setAmbientSleepTimer(mins)
                            },
                        )
                    }
                }

                // Full-bleed Curated Nature Mixes Carousel with subtle edge fades
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = stringResource(R.string.mixer_curated_scenes),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            LazyRow(
                                state = carouselState,
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(CURATED_SOUNDSCAPE_MIXES, key = { it.id }) { scene ->
                                    CuratedMixPresetCard(
                                        scene = scene,
                                        isSelected = mixer.activeSceneId == scene.id,
                                        onClick = {
                                            haptics.onConfirm()
                                            viewModel.applyCuratedMix(scene, autoPlay = true)
                                        },
                                    )
                                }
                            }
                            SereneHorizontalEdgeFadeOverlay(
                                canScrollBackward = carouselCanScrollStart,
                                canScrollForward = carouselCanScrollEnd,
                                fadeColor = colors.canvas,
                                fadeWidth = 20.dp,
                                modifier = Modifier.matchParentSize(),
                            )
                        }
                    }
                }

                // 6-Channel Nature Volume Mixer Section Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.mixer_layers_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = colors.sageContainer,
                        ) {
                            Text(
                                text = "${mixer.activeLayerCount} active",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.sageDeep,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                // Individual Mixable Nature Sound Layer Sliders
                items(AmbientSoundLayer.entries, key = { it.name }) { layer ->
                    val layerVolume = mixer.layerVolumes[layer] ?: 0f
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        NatureLayerSliderCard(
                            layer = layer,
                            volume = layerVolume,
                            onToggleLayer = {
                                haptics.onToggle(isOn = layerVolume <= 0.02f)
                                viewModel.toggleAmbientLayer(layer)
                            },
                            onVolumeChange = { vol ->
                                viewModel.setAmbientLayerVolume(layer, vol)
                            },
                        )
                    }
                }

                // Pair with Guided Breathing CTA
                item {
                    Button(
                        onClick = {
                            haptics.onConfirm()
                            onStartBreathing()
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
                            .padding(horizontal = 20.dp)
                            .heightIn(min = 56.dp)
                            .testTag("mixer_launch_breathing_cta"),
                    ) {
                        Text(
                            text = "Pair Mix with Guided Breathing",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable live multi-layer Volume Mixer Bottom Sheet launched directly from Breathing screens
 * so users can balance rain, birds, ocean, breeze, fireplace, and creek without leaving their exercise.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundscapeMixerBottomSheet(
    viewModel: SereneViewModel,
    onDismiss: () -> Unit,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val mixer by viewModel.soundscapeMixer.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetListState = rememberLazyListState()
    val sheetScrolled by remember { derivedStateOf { sheetListState.canScrollBackward } }
    val sheetScenesState = rememberLazyListState()
    val sheetScenesCanStart by remember { derivedStateOf { sheetScenesState.canScrollBackward } }
    val sheetScenesCanEnd by remember { derivedStateOf { sheetScenesState.canScrollForward } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        contentColor = colors.textPrimary,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SereneSheetDragHandle() },
        modifier = Modifier.testTag("soundscape_mixer_bottom_sheet"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        SereneScrollAwareTopDivider(
            scrolled = sheetScrolled,
            modifier = Modifier.widthIn(max = 580.dp),
        )
        LazyColumn(
            state = sheetListState,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.sageContainer,
                            border = BorderStroke(
                                1.dp,
                                colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.48f else 0.42f),
                            ),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.mixer_sheet_title),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FrauncesFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${mixer.activeSceneTitle} · ${mixer.activeLayerCount} looping",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    val sheetPlayBg by animateColorAsState(
                        targetValue = if (mixer.isPlaying) colors.deepPlum else colors.oliveGreen,
                        animationSpec = tween(240),
                        label = "sheet_play_bg",
                    )
                    val sheetPlayBorder by animateColorAsState(
                        targetValue = if (mixer.isPlaying) colors.honeyGold.copy(alpha = 0.85f) else colors.honeyGold.copy(alpha = 0.55f),
                        animationSpec = tween(240),
                        label = "sheet_play_border",
                    )
                    Surface(
                        shape = CircleShape,
                        color = sheetPlayBg,
                        border = BorderStroke(width = 1.dp, color = sheetPlayBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .serenePressClickable(
                                pressedScale = 0.93f,
                                clipShape = CircleShape,
                                onClick = {
                                    haptics.onToggle(isOn = !mixer.isPlaying)
                                    viewModel.toggleAmbientPlayback()
                                },
                            )
                            .testTag("sheet_mixer_play_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (mixer.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (mixer.isPlaying) "Pause ambient mix" else "Play ambient mix",
                                tint = if (mixer.isPlaying) colors.honeyGold else colors.boneWhite,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }

            // Quick curated scenes row (full-bleed with subtle card-matched edge fades)
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    LazyRow(
                        state = sheetScenesState,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(CURATED_SOUNDSCAPE_MIXES, key = { it.id }) { scene ->
                            val active = mixer.activeSceneId == scene.id
                            val sceneBg by animateColorAsState(
                                targetValue = when {
                                    active && !colors.isDarkCanvas -> colors.aquaSage.copy(alpha = 0.58f)
                                    active -> colors.sageContainer
                                    else -> colors.softSurface
                                },
                                animationSpec = tween(220),
                                label = "sheet_scene_bg",
                            )
                            val sceneBorder by animateColorAsState(
                                targetValue = when {
                                    active && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.78f)
                                    active -> colors.oliveGreen
                                    else -> colors.warmBorder
                                },
                                animationSpec = tween(220),
                                label = "sheet_scene_border",
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = sceneBg,
                                border = BorderStroke(
                                    width = if (active) 1.25.dp else 1.dp,
                                    color = sceneBorder,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .serenePressClickable(
                                        pressedScale = 0.96f,
                                        clipShape = RoundedCornerShape(50),
                                        onClick = {
                                            haptics.onSegmentSelect()
                                            viewModel.applyCuratedMix(scene, autoPlay = true)
                                        },
                                    )
                                    .testTag("sheet_scene_${scene.id}"),
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = scene.title,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        ),
                                        color = when {
                                            active && colors.isDarkCanvas -> colors.honeyGold
                                            active -> colors.sageDeep
                                            else -> colors.textPrimary
                                        },
                                    )
                                }
                            }
                        }
                    }
                    SereneHorizontalEdgeFadeOverlay(
                        canScrollBackward = sheetScenesCanStart,
                        canScrollForward = sheetScenesCanEnd,
                        fadeColor = colors.cardSurface,
                        fadeWidth = 24.dp,
                        modifier = Modifier.matchParentSize(),
                    )
                }
            }

            // Master volume row
            item {
                Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                    MasterVolumeControlRow(
                        volume = mixer.masterVolume,
                        isMuted = mixer.isMuted,
                        onToggleMute = {
                            haptics.onToggle(isOn = mixer.isMuted)
                            viewModel.toggleAmbientMute()
                        },
                        onVolumeChange = { viewModel.setAmbientMasterVolume(it) },
                        darkBackground = false,
                    )
                }
            }

            // All 6 nature layers
            items(AmbientSoundLayer.entries, key = { it.name }) { layer ->
                val vol = mixer.layerVolumes[layer] ?: 0f
                Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                    NatureLayerSliderCard(
                        layer = layer,
                        volume = vol,
                        compact = true,
                        onToggleLayer = {
                            haptics.onToggle(isOn = vol <= 0.02f)
                            viewModel.toggleAmbientLayer(layer)
                        },
                        onVolumeChange = { viewModel.setAmbientLayerVolume(layer, it) },
                    )
                }
            }
        }
        }
    }
}

/**
 * Compact interactive Ambient Soundscapes Player Card displayed on the Home Dashboard.
 */
@Composable
fun HomeAmbientSoundscapeCard(
    mixer: SoundscapeMixerUiState,
    onTogglePlay: () -> Unit,
    onOpenMixer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current

    val homeCardBorder by animateColorAsState(
        targetValue = when {
            mixer.isPlaying && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.68f)
            mixer.isPlaying -> colors.deepPlum.copy(alpha = 0.72f)
            else -> colors.warmBorder
        },
        animationSpec = tween(260),
        label = "home_ambient_border",
    )
    val homePlayBg by animateColorAsState(
        targetValue = if (mixer.isPlaying) colors.deepPlum else colors.oliveGreen,
        animationSpec = tween(240),
        label = "home_ambient_play_bg",
    )
    val homePlayBorder by animateColorAsState(
        targetValue = if (mixer.isPlaying) colors.honeyGold.copy(alpha = 0.88f) else colors.honeyGold.copy(alpha = 0.55f),
        animationSpec = tween(240),
        label = "home_ambient_play_border",
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.cardSurface,
        shadowElevation = 0.dp,
        border = BorderStroke(
            width = if (mixer.isPlaying) 1.5.dp else 1.dp,
            color = homeCardBorder,
        ),
        modifier = modifier
            .fillMaxWidth()
            .serenePressClickable(
                pressedScale = 0.98f,
                clipShape = RoundedCornerShape(24.dp),
                onClick = {
                    haptics.onSoftTap()
                    onOpenMixer()
                },
            )
            .testTag("home_ambient_mixer_card"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    when {
                        mixer.isPlaying && !colors.isDarkCanvas -> Brush.horizontalGradient(
                            colors = listOf(
                                colors.softLilac.copy(alpha = 0.24f),
                                colors.cardSurface,
                                colors.aquaSage.copy(alpha = 0.22f),
                            ),
                        )
                        mixer.isPlaying && colors.isDarkCanvas -> Brush.horizontalGradient(
                            colors = listOf(
                                colors.deepPlum.copy(alpha = 0.30f),
                                colors.cardSurface,
                                colors.oliveGreen.copy(alpha = 0.16f),
                            ),
                        )
                        else -> Brush.horizontalGradient(listOf(colors.cardSurface, colors.cardSurface))
                    },
                ),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = homePlayBg,
                        border = BorderStroke(width = 1.dp, color = homePlayBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .serenePressClickable(
                                pressedScale = 0.93f,
                                clipShape = CircleShape,
                                onClick = {
                                    if (mixer.isPlaying) haptics.onToggle(isOn = false) else haptics.onConfirm()
                                    onTogglePlay()
                                },
                            )
                            .testTag("home_ambient_play_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (mixer.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (mixer.isPlaying) "Pause ambient soundscape" else "Play ambient soundscape",
                                tint = if (mixer.isPlaying) colors.honeyGold else colors.boneWhite,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.mixer_title),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = when {
                                    mixer.isPlaying && colors.isDarkCanvas -> colors.honeyGold
                                    mixer.isPlaying -> colors.sageDeep
                                    else -> colors.textSecondary
                                },
                            )
                            if (mixer.isPlaying) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (colors.isDarkCanvas) colors.deepPlum else colors.softLilac.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.55f)),
                                ) {
                                    Text(
                                        text = "Looping",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (colors.isDarkCanvas) colors.honeyGold else colors.deepPlum,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = mixer.activeSceneTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = mixer.activeMixSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (colors.isDarkCanvas) colors.softSurface else colors.aquaSage.copy(alpha = 0.42f),
                        border = BorderStroke(
                            1.dp,
                            if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.42f) else colors.warmBorder,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .serenePressClickable(
                                pressedScale = 0.95f,
                                clipShape = RoundedCornerShape(50),
                                onClick = {
                                    haptics.onSoftTap()
                                    onOpenMixer()
                                },
                            )
                            .testTag("home_open_mixer_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Mixer",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                            )
                        }
                    }
                }

                // Compact live equalizer ribbon when playing or previewing
                AmbientWaveformVisualizer(
                    isPlaying = mixer.isPlaying && !mixer.isMuted,
                    intensity = (mixer.masterVolume * (0.4f + mixer.activeLayerCount * 0.12f)).coerceIn(0.25f, 1f),
                    barColor = when {
                        mixer.isPlaying && colors.isDarkCanvas -> colors.sage
                        mixer.isPlaying -> colors.deepPlum
                        else -> colors.warmBorder
                    },
                    secondaryColor = if (mixer.isPlaying) colors.honeyGold else colors.warmBorder,
                    barCount = 26,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp),
                )
            }
        }
    }
}

@Composable
private fun AmbientHeroPlayerCard(
    mixer: SoundscapeMixerUiState,
    onTogglePlay: () -> Unit,
    onToggleMute: () -> Unit,
    onMasterVolumeChange: (Float) -> Unit,
) {
    val colors = SereneTheme.colors
    val statusBadgeText = when {
        mixer.isPlaying && mixer.sleepTimerRemainingSeconds != null -> {
            val mins = mixer.sleepTimerRemainingSeconds / 60
            val secs = mixer.sleepTimerRemainingSeconds % 60
            "Sleep in %02d:%02d".format(mins, secs)
        }
        mixer.isPlaying -> "Looping Continuously"
        else -> "Tap Play to Loop"
    }

    val heroPlayBg by animateColorAsState(
        targetValue = if (mixer.isPlaying) colors.honeyGold else colors.boneWhite,
        animationSpec = tween(240),
        label = "hero_play_bg",
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.nocturnalPlum,
        border = BorderStroke(
            1.dp,
            colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.54f else 0.38f),
        ),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mixer_hero_player_card"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(colors.nocturnalPlum, colors.deepPlum.copy(alpha = 0.88f)),
                    ),
                ),
        ) {
            OliveVineCornerSprigCanvas(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(116.dp),
                leafColor = colors.sage,
                stemColor = colors.lavender,
                accentColor = colors.honeyGold,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.warmSandText.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, colors.warmSandText.copy(alpha = 0.24f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (mixer.sleepTimerRemainingSeconds != null) Icons.Rounded.Bedtime else Icons.Rounded.AllInclusive,
                                contentDescription = null,
                                tint = colors.amberStar,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = statusBadgeText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.warmSandText,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.warmSandText.copy(alpha = 0.11f),
                        border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.30f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = colors.amberStar,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${mixer.activeLayerCount} layers",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.warmSandText,
                            )
                        }
                    }
                }

                // Active Scene + Play/Pause Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = mixer.activeSceneTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.warmSandText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = mixer.activeMixSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.warmSandMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Surface(
                        shape = CircleShape,
                        color = heroPlayBg,
                        border = BorderStroke(1.25.dp, colors.honeyGold),
                        shadowElevation = if (colors.isDarkCanvas) 2.dp else 4.dp,
                        modifier = Modifier
                            .size(60.dp)
                            .serenePressClickable(
                                pressedScale = 0.93f,
                                clipShape = CircleShape,
                                onClick = onTogglePlay,
                            )
                            .testTag("mixer_master_play_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (mixer.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (mixer.isPlaying) "Pause soundscape" else "Play soundscape",
                                tint = colors.nocturnalPlum,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                }

                // Animated Organic Nature Soundwave Equalizer (Honey Gold + Botanical Sage gradient)
                AmbientWaveformVisualizer(
                    isPlaying = mixer.isPlaying && !mixer.isMuted,
                    intensity = (mixer.masterVolume * (0.45f + mixer.activeLayerCount * 0.12f)).coerceIn(0.3f, 1f),
                    barColor = colors.honeyGold,
                    secondaryColor = colors.sage,
                    barCount = 28,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                )

                // Master Volume Slider
                MasterVolumeControlRow(
                    volume = mixer.masterVolume,
                    isMuted = mixer.isMuted,
                    onToggleMute = onToggleMute,
                    onVolumeChange = onMasterVolumeChange,
                    darkBackground = true,
                )
            }
        }
    }
}

@Composable
private fun MasterVolumeControlRow(
    volume: Float,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    darkBackground: Boolean,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    var lastHapticBucket by remember { mutableIntStateOf((volume * 10).roundToInt()) }

    val primaryColor = if (darkBackground) colors.warmSandText else colors.textPrimary
    val secondaryColor = if (darkBackground) colors.warmSandMuted else colors.textSecondary
    val effectiveVol = if (isMuted) 0f else volume

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(
            onClick = onToggleMute,
            modifier = Modifier
                .size(48.dp)
                .testTag("mixer_master_mute_button"),
        ) {
            Icon(
                imageVector = if (isMuted || effectiveVol <= 0.01f) {
                    Icons.AutoMirrored.Rounded.VolumeOff
                } else {
                    Icons.AutoMirrored.Rounded.VolumeUp
                },
                contentDescription = if (isMuted) "Unmute master audio" else "Mute master audio",
                tint = primaryColor,
            )
        }

        SereneTactileSlider(
            value = effectiveVol,
            onValueChange = { next ->
                val bucket = (next * 10f).roundToInt()
                if (bucket != lastHapticBucket) {
                    lastHapticBucket = bucket
                    haptics.onSliderStep()
                }
                onVolumeChange(next)
            },
            thumbColor = if (darkBackground) colors.honeyGold else colors.oliveGreen,
            thumbRimColor = if (darkBackground) colors.nocturnalPlum else colors.honeyGold.copy(alpha = 0.85f),
            activeTrackColor = if (darkBackground) colors.honeyGold else colors.oliveGreen,
            inactiveTrackColor = if (darkBackground) colors.warmSandText.copy(alpha = 0.22f) else colors.warmBorder,
            modifier = Modifier
                .weight(1f)
                .testTag("mixer_master_volume_slider"),
        )

        Text(
            text = "${(effectiveVol * 100).roundToInt()}%",
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = secondaryColor,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.widthIn(min = 44.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SereneTactileSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    thumbColor: Color,
    thumbRimColor: Color,
    activeTrackColor: Color,
    inactiveTrackColor: Color,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isDragged by interactionSource.collectIsDraggedAsState()
    val animatedGlideValue by animateFloatAsState(
        targetValue = value,
        animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow),
        label = "serene_slider_glide_value",
    )
    val displayValue = if (isDragged) value else animatedGlideValue
    val thumbScale by animateFloatAsState(
        targetValue = if (isDragged) 1.22f else 1.0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "serene_slider_thumb_scale",
    )
    val sliderColors = SliderDefaults.colors(
        thumbColor = thumbColor,
        activeTrackColor = activeTrackColor,
        inactiveTrackColor = inactiveTrackColor,
        activeTickColor = Color.Transparent,
        inactiveTickColor = Color.Transparent,
    )

    Slider(
        value = displayValue,
        onValueChange = onValueChange,
        valueRange = 0f..1f,
        interactionSource = interactionSource,
        colors = sliderColors,
        thumb = {
            Box(
                modifier = Modifier.size(22.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = CircleShape,
                    color = thumbColor,
                    border = BorderStroke(2.dp, thumbRimColor),
                    shadowElevation = if (isDragged) 3.dp else 1.dp,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            scaleX = thumbScale
                            scaleY = thumbScale
                        },
                ) {}
            }
        },
        track = { sliderState ->
            SliderDefaults.Track(
                sliderState = sliderState,
                colors = sliderColors,
                drawStopIndicator = null,
                thumbTrackGapSize = 4.dp,
                trackInsideCornerSize = 3.dp,
                modifier = Modifier.height(6.dp),
            )
        },
        modifier = modifier,
    )
}

@Composable
private fun SleepTimerSelectorCard(
    selectedMinutes: Int?,
    remainingSeconds: Int?,
    isPlaying: Boolean,
    onSelectMinutes: (Int?) -> Unit,
) {
    val colors = SereneTheme.colors
    val options: List<Pair<Int?, String>> = remember {
        listOf(
            null to "∞ Loop",
            10 to "10m",
            20 to "20m",
            30 to "30m",
            60 to "60m",
        )
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.warmBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (colors.isDarkCanvas) colors.terracottaContainer else colors.softLilac.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, colors.warmBorder.copy(alpha = 0.85f)),
                        modifier = Modifier.size(32.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Bedtime,
                                contentDescription = null,
                                tint = if (colors.isDarkCanvas) colors.honeyGold else colors.deepPlum,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.mixer_sleep_timer),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                    )
                }

                if (isPlaying && remainingSeconds != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.sageContainer,
                        border = BorderStroke(
                            1.dp,
                            if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.45f) else colors.sage.copy(alpha = 0.48f),
                        ),
                    ) {
                        Text(
                            text = "%02d:%02d left".format(remainingSeconds / 60, remainingSeconds % 60),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                options.forEach { (mins, label) ->
                    val active = selectedMinutes == mins
                    val timerBg by animateColorAsState(
                        targetValue = when {
                            active && !colors.isDarkCanvas -> colors.softLilac.copy(alpha = 0.62f)
                            active -> colors.deepPlum
                            else -> colors.cardSurface
                        },
                        animationSpec = tween(220),
                        label = "sleep_timer_bg",
                    )
                    val timerBorder by animateColorAsState(
                        targetValue = when {
                            active && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.78f)
                            active -> colors.deepPlum
                            else -> colors.warmBorder
                        },
                        animationSpec = tween(220),
                        label = "sleep_timer_border",
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = timerBg,
                        border = BorderStroke(
                            width = if (active) 1.25.dp else 1.dp,
                            color = timerBorder,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .serenePressClickable(
                                pressedScale = 0.96f,
                                clipShape = RoundedCornerShape(50),
                                onClick = { onSelectMinutes(mins) },
                            )
                            .testTag("mixer_sleep_timer_${mins ?: "loop"}"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = when {
                                    active && colors.isDarkCanvas -> colors.honeyGold
                                    active -> colors.deepPlum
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
}

@Composable
private fun CuratedMixPresetCard(
    scene: CuratedSoundscapeMix,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = SereneTheme.colors
    val primaryLayer = scene.layers.maxByOrNull { it.value }?.key ?: AmbientSoundLayer.RAIN
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.78f)
            isSelected -> colors.deepPlum
            else -> colors.warmBorder
        },
        animationSpec = tween(220),
        label = "curated_border",
    )
    val selectedSurface = when {
        colors.isDarkCanvas -> colors.softSurface
        primaryLayer.usesCoolSageWash() -> colors.aquaSage.copy(alpha = 0.42f)
        else -> colors.softLilac.copy(alpha = 0.48f)
    }
    val cardBg by animateColorAsState(
        targetValue = if (isSelected) selectedSurface else colors.cardSurface,
        animationSpec = tween(220),
        label = "curated_bg",
    )
    val iconMedallionBg by animateColorAsState(
        targetValue = if (isSelected) colors.deepPlum else colors.softSurface,
        animationSpec = tween(220),
        label = "curated_icon_bg",
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = cardBg,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .width(176.dp)
            .serenePressClickable(
                pressedScale = 0.97f,
                clipShape = RoundedCornerShape(24.dp),
                onClick = onClick,
            )
            .testTag("curated_mix_${scene.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = CircleShape,
                    color = iconMedallionBg,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) colors.honeyGold.copy(alpha = 0.80f) else colors.warmBorder.copy(alpha = 0.85f),
                    ),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = primaryLayer.icon(),
                            contentDescription = null,
                            tint = when {
                                isSelected -> colors.honeyGold
                                colors.isDarkCanvas -> colors.aquaSage
                                else -> colors.sageDeep
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                if (isSelected) {
                    Surface(
                        shape = CircleShape,
                        color = colors.deepPlum,
                        border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.65f)),
                        modifier = Modifier.size(22.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Active scene",
                                tint = colors.honeyGold,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                } else {
                    Text(
                        text = "${scene.layers.size} layers",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.textSecondary,
                    )
                }
            }

            Text(
                text = scene.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = FrauncesFontFamily,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = when {
                    isSelected && colors.isDarkCanvas -> colors.honeyGold
                    isSelected -> colors.deepPlum
                    else -> colors.textPrimary
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = scene.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun NatureLayerSliderCard(
    layer: AmbientSoundLayer,
    volume: Float,
    compact: Boolean = false,
    onToggleLayer: () -> Unit,
    onVolumeChange: (Float) -> Unit,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val isActive = volume > 0.01f
    val accent = layer.accentColor()
    var lastHapticStep by remember { mutableIntStateOf((volume * 10f).roundToInt()) }

    val borderColor by animateColorAsState(
        targetValue = when {
            !isActive -> colors.warmBorder
            colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.56f)
            layer.isLightAccent() -> colors.oliveGreen.copy(alpha = 0.65f)
            else -> accent.copy(alpha = 0.72f)
        },
        animationSpec = tween(200),
        label = "layer_card_border",
    )

    val activeCardSurface = when {
        colors.isDarkCanvas -> colors.softSurface
        layer.usesCoolSageWash() -> colors.aquaSage.copy(alpha = 0.24f)
        else -> colors.softLilac.copy(alpha = 0.28f)
    }

    val sliderTrackAccent = when {
        colors.isDarkCanvas && layer == AmbientSoundLayer.BIRDS -> colors.sage
        colors.isDarkCanvas && layer == AmbientSoundLayer.RAIN -> colors.lavender
        layer.isLightAccent() && !colors.isDarkCanvas -> colors.oliveGreen
        else -> accent
    }

    val cardSurfaceColor by animateColorAsState(
        targetValue = if (isActive) activeCardSurface else colors.cardSurface,
        animationSpec = tween(220),
        label = "layer_card_bg",
    )
    val iconCircleBg by animateColorAsState(
        targetValue = if (isActive) accent else colors.cardSurface,
        animationSpec = tween(220),
        label = "layer_icon_bg",
    )
    val badgeBg by animateColorAsState(
        targetValue = when {
            !isActive -> colors.cardSurface
            !layer.isLightAccent() -> accent
            else -> colors.cardSurface
        },
        animationSpec = tween(220),
        label = "layer_badge_bg",
    )

    val smoothWaveEnergy by animateFloatAsState(
        targetValue = if (isActive) volume.coerceIn(0.15f, 1f) else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "layer_wave_energy",
    )
    var layerWavePhase by remember { mutableFloatStateOf(layer.ordinal * 1.1f) }
    LaunchedEffect(isActive) {
        if (!isActive) return@LaunchedEffect
        var lastNanos = 0L
        val twoPi = (2.0 * PI).toFloat()
        val speed = 1.6f + (layer.ordinal % 3) * 0.45f
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    layerWavePhase = (layerWavePhase + dt * speed) % twoPi
                }
                lastNanos = frameNanos
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardSurfaceColor,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor),
        shadowElevation = if (isActive && !colors.isDarkCanvas) 2.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mixer_layer_card_${layer.name.lowercase()}"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle reactive per-layer ambient wave ribbon scaled in real time by slider volume
            if (smoothWaveEnergy > 0.01f) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    val baseY = h * 0.82f
                    val amp = (h * 0.14f) * smoothWaveEnergy
                    val wavePath = Path()
                    val fillPath = Path()
                    val samples = 28
                    for (s in 0..samples) {
                        val u = s.toFloat() / samples.toFloat()
                        val x = u * w
                        val env = sin(u * PI).toFloat()
                        val y = baseY +
                            (sin(u * 3.2f * PI + layerWavePhase) * 0.65 +
                                sin(u * 5.6f * PI - layerWavePhase * 1.35f) * 0.35).toFloat() * amp * env
                        if (s == 0) {
                            wavePath.moveTo(x, y)
                            fillPath.moveTo(x, h)
                            fillPath.lineTo(x, y)
                        } else {
                            wavePath.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                    }
                    fillPath.lineTo(w, h)
                    fillPath.close()
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                sliderTrackAccent.copy(alpha = 0.12f * smoothWaveEnergy),
                                Color.Transparent,
                            ),
                            startY = baseY - amp,
                            endY = h,
                        ),
                    )
                    drawPath(
                        path = wavePath,
                        color = sliderTrackAccent.copy(alpha = 0.24f * smoothWaveEnergy),
                        style = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }
        Column(
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = if (compact) 12.dp else 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val activeIconTint = if (layer.isLightAccent()) BrandOliveInk else colors.boneWhite
                Surface(
                    shape = CircleShape,
                    color = iconCircleBg,
                    border = BorderStroke(
                        width = 1.dp,
                        color = when {
                            isActive && !layer.isLightAccent() -> colors.honeyGold.copy(alpha = 0.65f)
                            isActive -> colors.warmBorder
                            else -> colors.warmBorder
                        },
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .serenePressClickable(
                            pressedScale = 0.93f,
                            clipShape = CircleShape,
                            onClick = onToggleLayer,
                        )
                        .testTag("mixer_toggle_${layer.name.lowercase()}"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = layer.icon(),
                            contentDescription = "Toggle ${layer.displayName}",
                            tint = if (isActive) activeIconTint else colors.textSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = layer.displayName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                    )
                    if (!compact) {
                        Text(
                            text = layer.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg,
                    border = BorderStroke(
                        width = 1.dp,
                        color = when {
                            !isActive -> colors.warmBorder
                            !layer.isLightAccent() -> colors.honeyGold.copy(alpha = 0.65f)
                            colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.52f)
                            else -> colors.oliveGreen.copy(alpha = 0.52f)
                        },
                    ),
                    modifier = Modifier.widthIn(min = 48.dp),
                ) {
                    Text(
                        text = if (isActive) "${(volume * 100).roundToInt()}%" else "Off",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = when {
                            !isActive -> colors.textSubtle
                            !layer.isLightAccent() -> colors.boneWhite
                            else -> colors.textPrimary
                        },
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            SereneTactileSlider(
                value = volume,
                onValueChange = { next ->
                    val bucket = (next * 10f).roundToInt()
                    if (bucket != lastHapticStep) {
                        val prevBucket = lastHapticStep
                        lastHapticStep = bucket
                        when {
                            bucket == 0 && prevBucket > 0 -> haptics.onToggle(isOn = false)
                            bucket == 10 && prevBucket < 10 -> haptics.onConfirm()
                            bucket == 5 -> haptics.onSegmentSelect()
                            else -> haptics.onSliderStep()
                        }
                    }
                    onVolumeChange(next)
                },
                thumbColor = when {
                    !isActive -> colors.textSubtle
                    volume >= 0.78f && colors.isDarkCanvas -> colors.honeyGold
                    else -> sliderTrackAccent
                },
                thumbRimColor = when {
                    !isActive -> colors.cardSurface
                    colors.isDarkCanvas -> colors.nocturnalPlum
                    else -> colors.boneWhite
                },
                activeTrackColor = sliderTrackAccent,
                inactiveTrackColor = colors.warmBorder.copy(alpha = if (colors.isDarkCanvas) 0.45f else 0.72f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mixer_slider_${layer.name.lowercase()}"),
            )
        }
        }
    }
}

/**
 * Custom Canvas organic audio visualizer featuring layered translucent harmonic watercolor
 * sine ribbons flowing smoothly behind multi-harmonic vertical pill bars.
 */
@Composable
fun AmbientWaveformVisualizer(
    isPlaying: Boolean,
    intensity: Float,
    barColor: Color,
    barCount: Int = 24,
    modifier: Modifier = Modifier,
    secondaryColor: Color = barColor,
) {
    // Only run frame updates when actively playing to save battery when idle on dashboard
    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var lastFrameNanos = 0L
        val twoPi = (2.0 * PI).toFloat()
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val dtSec = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    phase = (phase + dtSec * (twoPi / 3.0f)) % twoPi
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    val playBlend by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "waveform_play_blend",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val maxH = size.height
        val midY = maxH / 2f
        val count = barCount.coerceAtLeast(8)
        val gap = 4.dp.toPx()
        val barWidth = ((w - gap * (count - 1)) / count).coerceAtLeast(2.dp.toPx())
        val minH = (maxH * 0.16f).coerceAtLeast(3.dp.toPx())

        // 1) Silky translucent layered harmonic watercolor ribbons flowing smoothly behind the bars
        val ribbonSamples = 40
        val ribbonAmp = maxH * (0.14f + 0.24f * intensity * playBlend)
        val primaryRibbon = Path()
        val secondaryRibbon = Path()
        val ribbonFill = Path()
        for (s in 0..ribbonSamples) {
            val u = s.toFloat() / ribbonSamples.toFloat()
            val x = u * w
            val env = sin(u * PI).toFloat()
            val y1 = midY + (sin(u * 2.6f * PI + phase) * 0.65 + sin(u * 5.0f * PI - phase * 1.4f) * 0.35).toFloat() * ribbonAmp * env
            val y2 = midY - (sin(u * 3.1f * PI - phase * 1.15f + 0.8f) * 0.60 + sin(u * 4.4f * PI + phase * 0.85f) * 0.40).toFloat() * ribbonAmp * 0.78f * env
            if (s == 0) {
                primaryRibbon.moveTo(x, y1)
                secondaryRibbon.moveTo(x, y2)
                ribbonFill.moveTo(x, midY)
                ribbonFill.lineTo(x, y1)
            } else {
                primaryRibbon.lineTo(x, y1)
                secondaryRibbon.lineTo(x, y2)
                ribbonFill.lineTo(x, y1)
            }
        }
        ribbonFill.lineTo(w, midY)
        ribbonFill.close()

        drawPath(
            path = ribbonFill,
            brush = Brush.verticalGradient(
                colors = listOf(
                    barColor.copy(alpha = 0.14f * (0.35f + 0.65f * playBlend)),
                    secondaryColor.copy(alpha = 0.08f * (0.35f + 0.65f * playBlend)),
                    Color.Transparent,
                ),
                startY = 0f,
                endY = maxH,
            ),
        )
        drawPath(
            path = secondaryRibbon,
            color = secondaryColor.copy(alpha = 0.24f + 0.22f * playBlend),
            style = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round),
        )
        drawPath(
            path = primaryRibbon,
            color = barColor.copy(alpha = 0.30f + 0.30f * playBlend),
            style = Stroke(width = 1.45.dp.toPx(), cap = StrokeCap.Round),
        )

        // Subtle calm zero-axis horizon hairline
        drawLine(
            color = barColor.copy(alpha = 0.14f),
            start = Offset(0f, midY),
            end = Offset(w, midY),
            strokeWidth = 1.dp.toPx(),
        )

        // 2) Smooth non-kinking multi-harmonic vertical pill bars (no harsh abs-sin bounces)
        for (i in 0 until count) {
            val normPos = i.toFloat() / (count - 1).toFloat()
            val archEnvelope = sin(normPos * PI).toFloat().coerceIn(0.24f, 1f)
            val idleFraction = 0.16f + 0.14f * archEnvelope
            val h1 = (sin(phase + i * 0.48f) + 1f) * 0.5f
            val h2 = (sin(phase * 1.35f - i * 0.31f + 1.1f) + 1f) * 0.5f
            val h3 = (sin(phase * 0.72f + i * 0.82f + 2.3f) + 1f) * 0.5f
            val harmonicEnergy = 0.46f * h1 + 0.34f * h2 + 0.20f * h3
            val activeFraction = ((0.22f + 0.78f * harmonicEnergy) * archEnvelope * intensity).coerceIn(0.18f, 1f)
            val heightFraction = idleFraction + (activeFraction - idleFraction) * playBlend
            val barH = (maxH * heightFraction).coerceAtLeast(minH)
            val x = i * (barWidth + gap)
            val y = (maxH - barH) / 2f
            val alpha = 0.44f + (0.08f + 0.46f * heightFraction) * playBlend
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        barColor.copy(alpha = alpha),
                        secondaryColor.copy(alpha = alpha * 0.90f),
                        barColor.copy(alpha = alpha),
                    ),
                    startY = y,
                    endY = y + barH,
                ),
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
            // Subtle crest sparkle glint on high-energy bars
            if (playBlend > 0.4f && heightFraction > 0.68f) {
                drawCircle(
                    color = barColor.copy(alpha = 0.92f * playBlend),
                    radius = (barWidth * 0.38f).coerceAtLeast(1.2.dp.toPx()),
                    center = Offset(x + barWidth / 2f, y + barWidth / 2f),
                )
            }
        }
    }
}

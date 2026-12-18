package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.SereneViewModel
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SereneTheme
import com.example.ui.theme.SereneThemeMode
import com.example.ui.theme.rememberBlendedDynamicPalette
import com.example.ui.utils.LocalSereneHaptics

@Immutable
private data class DynamicSeedTokens(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val canvas: Color,
    val isSupported: Boolean,
)

@Composable
private fun rememberDynamicSeedTokens(): DynamicSeedTokens {
    val systemDark = isSystemInDarkTheme()
    val blended = rememberBlendedDynamicPalette(systemDark = systemDark)
    if (blended != null) {
        val (scheme, extended) = blended
        return DynamicSeedTokens(
            primary = scheme.primary,
            secondary = scheme.secondary,
            tertiary = scheme.tertiary,
            canvas = extended.canvas,
            isSupported = true,
        )
    }
    val palette = if (systemDark) SereneThemeMode.EVENING_ESPRESSO else SereneThemeMode.WARM_EDITORIAL
    return DynamicSeedTokens(
        primary = palette.swatchPrimary,
        secondary = palette.swatchSecondary,
        tertiary = palette.swatchTertiary,
        canvas = palette.swatchCanvas,
        isSupported = false,
    )
}

/**
 * Full Profile Settings tab content with live theme preview, Android 12+ Material You
 * System Dynamic Color toggle, curated earthy light & dark palettes, and tactile haptic settings.
 */
@Composable
fun ProfileAppearanceSettingsContent(
    viewModel: SereneViewModel,
    contentPadding: PaddingValues,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val hapticsEnabled by viewModel.hapticsEnabled.collectAsStateWithLifecycle()
    val dynamicTokens = rememberDynamicSeedTokens()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .testTag("profile_settings_list"),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Section Heading
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.settings_appearance_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.textPrimary,
                    )
                    Text(
                        text = stringResource(R.string.settings_appearance_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            }

            // Live Miniature Theme Preview Card
            item {
                ThemeLivePreviewCard(
                    themeMode = themeMode,
                    isDynamicSupported = dynamicTokens.isSupported,
                )
            }

            // System Dynamic Color (Material You Wallpaper Seed) Card
            item {
                DynamicColorSeedCard(
                    isDynamicSelected = themeMode.isDynamic,
                    tokens = dynamicTokens,
                    onToggle = { enabled ->
                        haptics.onToggle(isOn = enabled)
                        viewModel.setDynamicColorEnabled(enabled)
                    },
                )
            }

            // Curated Earthy Palettes Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_earthy_palettes_title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.textPrimary,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = colors.softSurface,
                            border = BorderStroke(1.dp, colors.warmBorder),
                        ) {
                            Text(
                                text = "4 Light · 2 Dark",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }

                    EarthyPaletteSwatchGrid(
                        selectedMode = themeMode,
                        onSelectMode = { mode ->
                            haptics.onSegmentSelect()
                            viewModel.selectThemeMode(mode)
                        },
                    )
                }
            }

            // Tactile Haptic Feedback Card with Interactive Pattern Tester
            item {
                HapticsSettingsCard(
                    hapticsEnabled = hapticsEnabled,
                    onToggleHaptics = { next ->
                        viewModel.toggleHaptics()
                        haptics.onToggle(isOn = next, force = next)
                    },
                )
            }
        }
    }
}

/**
 * Quick-access Material 3 Bottom Sheet launched from the top-right Palette pill on any Profile tab.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerBottomSheet(
    themeMode: SereneThemeMode,
    onSelectTheme: (SereneThemeMode) -> Unit,
    onToggleDynamic: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetScrollState = rememberScrollState()
    val isSheetScrolled by remember { derivedStateOf { sheetScrollState.canScrollBackward } }
    val dynamicTokens = rememberDynamicSeedTokens()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        contentColor = colors.textPrimary,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SereneSheetDragHandle() },
        modifier = Modifier.testTag("theme_picker_bottom_sheet"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        SereneScrollAwareTopDivider(
            scrolled = isSheetScrolled,
            modifier = Modifier.widthIn(max = 560.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .navigationBarsPadding()
                .verticalScroll(sheetScrollState)
                .padding(horizontal = 24.dp)
                .padding(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colors.mochaSoft)
                            .border(
                                1.dp,
                                colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.45f else 0.55f),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.settings_theme_sheet_title),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.textPrimary,
                        )
                        AnimatedContent(
                            targetState = "${themeMode.label} • ${themeMode.subtitle}",
                            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                            label = "theme_sheet_subtitle",
                        ) { subtitleText ->
                            Text(
                                text = subtitleText,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Live miniature palette bar reacting immediately as themes morph
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.canvas,
                border = BorderStroke(1.dp, colors.warmBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.oliveGreen,
                        border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.55f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Breathe Calm",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.boneWhite,
                                maxLines = 1,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.sageContainer,
                    ) {
                        Text(
                            text = if (colors.isDarkCanvas) "Nocturnal" else "Daylight",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.24f else 0.55f),
                    ) {
                        Text(
                            text = "Botanical",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (colors.isDarkCanvas) colors.lavender else colors.deepPlum,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // Compact System Dynamic Color Toggle Row
            DynamicColorSeedCard(
                isDynamicSelected = themeMode.isDynamic,
                tokens = dynamicTokens,
                compact = true,
                onToggle = { enabled ->
                    haptics.onToggle(isOn = enabled)
                    onToggleDynamic(enabled)
                },
            )

            // Curated Earthy Palettes Grid
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.settings_earthy_palettes_title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.textPrimary,
                )
                EarthyPaletteSwatchGrid(
                    selectedMode = themeMode,
                    onSelectMode = { mode ->
                        haptics.onSegmentSelect()
                        onSelectTheme(mode)
                    },
                )
            }
        }
        }
    }
}

@Composable
private fun ThemeLivePreviewCard(
    themeMode: SereneThemeMode,
    isDynamicSupported: Boolean,
) {
    val colors = SereneTheme.colors
    val modeBadgeText = when {
        themeMode.isDynamic && isDynamicSupported -> "Material You"
        themeMode.isDynamic -> "Adaptive"
        themeMode.isDarkPreset -> "Dark Palette"
        else -> "Light Palette"
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.warmBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_live_preview_card"),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = themeMode.label,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = themeMode.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.sageContainer,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (colors.isDarkCanvas) {
                            colors.honeyGold.copy(alpha = 0.42f)
                        } else {
                            colors.sage.copy(alpha = 0.55f)
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = when {
                                themeMode.isDynamic -> Icons.Rounded.AutoAwesome
                                themeMode.isDarkPreset -> Icons.Rounded.DarkMode
                                else -> Icons.Rounded.LightMode
                            },
                            contentDescription = null,
                            tint = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = modeBadgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.sageDeep,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Miniature live SereneSpace editorial frame reacting in real time
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.canvas,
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(colors.mochaSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(colors.mocha),
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(
                                    modifier = Modifier
                                        .width(86.dp)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(colors.textPrimary.copy(alpha = 0.85f)),
                                )
                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(colors.textSecondary.copy(alpha = 0.45f)),
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = colors.sageContainer,
                        ) {
                            Text(
                                text = "Breathe In",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.sageDeep,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = colors.mocha,
                            border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.48f)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Start Calm Session",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = colors.terracottaContainer,
                            border = BorderStroke(1.dp, colors.terracotta.copy(alpha = 0.35f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(colors.terracotta),
                                )
                                Text(
                                    text = "Exhale",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DynamicColorSeedCard(
    isDynamicSelected: Boolean,
    tokens: DynamicSeedTokens,
    compact: Boolean = false,
    onToggle: (Boolean) -> Unit,
) {
    val colors = SereneTheme.colors
    val borderColor by animateColorAsState(
        targetValue = when {
            isDynamicSelected && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.78f)
            isDynamicSelected -> colors.oliveGreen
            else -> colors.warmBorder
        },
        animationSpec = tween(220),
        label = "dynamic_card_border",
    )

    val cardBg by animateColorAsState(
        targetValue = if (isDynamicSelected) colors.softSurface else colors.cardSurface,
        animationSpec = tween(220),
        label = "dynamic_card_bg",
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = cardBg,
        border = BorderStroke(if (isDynamicSelected) 1.75.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .serenePressClickable(
                role = Role.Switch,
                pressedScale = 0.985f,
                clipShape = RoundedCornerShape(24.dp),
                onClick = { onToggle(!isDynamicSelected) },
            )
            .testTag("settings_dynamic_color_card"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = if (compact) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MaterialYouSplitSwatch(
                    primary = tokens.primary,
                    secondary = tokens.secondary,
                    tertiary = tokens.tertiary,
                    canvas = tokens.canvas,
                    isSelected = isDynamicSelected,
                    size = if (compact) 46.dp else 52.dp,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_dynamic_color_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                    )
                    Text(
                        text = if (tokens.isSupported) {
                            stringResource(R.string.settings_dynamic_color_desc)
                        } else {
                            stringResource(R.string.settings_dynamic_color_fallback)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Switch(
                    checked = isDynamicSelected,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = if (colors.isDarkCanvas) colors.nocturnalPlum else colors.boneWhite,
                        checkedTrackColor = if (colors.isDarkCanvas) colors.sage else colors.oliveGreen,
                        checkedBorderColor = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.78f else 0.65f),
                        uncheckedThumbColor = if (colors.isDarkCanvas) colors.warmStone else colors.textSecondary,
                        uncheckedTrackColor = if (colors.isDarkCanvas) colors.nocturnalPlum.copy(alpha = 0.72f) else colors.softSurface,
                        uncheckedBorderColor = colors.warmBorder.copy(alpha = if (colors.isDarkCanvas) 0.95f else 1f),
                    ),
                    modifier = Modifier.testTag("settings_dynamic_color_switch"),
                )
            }

            if (!compact) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SeedTokenChip(label = "Primary", color = tokens.primary, modifier = Modifier.weight(1f))
                    SeedTokenChip(label = "Secondary", color = tokens.secondary, modifier = Modifier.weight(1f))
                    SeedTokenChip(label = "Tertiary", color = tokens.tertiary, modifier = Modifier.weight(1f))
                    SeedTokenChip(label = "Canvas", color = tokens.canvas, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SeedTokenChip(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    Surface(
        shape = RoundedCornerShape(50),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.warmBorder),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(0.75.dp, colors.warmBorder, CircleShape),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * 3-column × 2-row curated earthy palette selector featuring Pixel-style 3-tone split-circle swatches.
 */
@Composable
fun EarthyPaletteSwatchGrid(
    selectedMode: SereneThemeMode,
    onSelectMode: (SereneThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val earthyModes = SereneThemeMode.entries.filter { !it.isDynamic }
    val rows = earthyModes.chunked(3)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        rows.forEach { rowModes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowModes.forEach { mode ->
                    PaletteSwatchCard(
                        mode = mode,
                        isSelected = selectedMode == mode,
                        onClick = { onSelectMode(mode) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(3 - rowModes.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PaletteSwatchCard(
    mode: SereneThemeMode,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.80f)
            isSelected -> colors.oliveGreen
            else -> colors.warmBorder
        },
        animationSpec = tween(220),
        label = "swatch_card_border",
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) colors.softSurface else colors.cardSurface,
        animationSpec = tween(220),
        label = "swatch_card_bg",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.dp else 1.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "swatch_card_border_w",
    )

    val activeLabelColor by animateColorAsState(
        targetValue = when {
            isSelected && colors.isDarkCanvas -> colors.honeyGold
            isSelected -> colors.oliveGreen
            else -> colors.textPrimary
        },
        animationSpec = tween(220),
        label = "swatch_card_label",
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = bgColor,
        border = BorderStroke(borderWidth, borderColor),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .semantics {
                selected = isSelected
                contentDescription = "${mode.label} palette, ${mode.subtitle}"
            }
            .serenePressClickable(
                role = Role.RadioButton,
                pressedScale = 0.96f,
                clipShape = RoundedCornerShape(24.dp),
                onClick = onClick,
            )
            .testTag("theme_palette_${mode.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isSelected) {
                        Brush.verticalGradient(
                            colors = listOf(
                                if (colors.isDarkCanvas) {
                                    colors.honeyGold.copy(alpha = 0.12f)
                                } else {
                                    colors.aquaSage.copy(alpha = 0.24f)
                                },
                                Color.Transparent,
                            ),
                        )
                    } else {
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                    },
                )
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = if (mode.isDarkPreset) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                    contentDescription = if (mode.isDarkPreset) "Dark theme" else "Light theme",
                    tint = if (isSelected) {
                        if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
                    } else {
                        colors.textSubtle
                    },
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.TopEnd),
                )
                MaterialYouSplitSwatch(
                    primary = mode.swatchPrimary,
                    secondary = mode.swatchSecondary,
                    tertiary = mode.swatchTertiary,
                    canvas = mode.swatchCanvas,
                    isSelected = isSelected,
                    size = 54.dp,
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            Text(
                text = mode.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = activeLabelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Pixel Wallpaper & Style 3-tone split-circle color swatch drawn on Compose Canvas
 * with layered Olive & Vine botanical halo rings.
 */
@Composable
fun MaterialYouSplitSwatch(
    primary: Color,
    secondary: Color,
    tertiary: Color,
    canvas: Color,
    isSelected: Boolean,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "swatch_scale",
    )
    val ringColor by animateColorAsState(
        targetValue = when {
            isSelected && colors.isDarkCanvas -> colors.honeyGold
            isSelected -> colors.oliveGreen
            else -> colors.warmBorder
        },
        animationSpec = tween(220),
        label = "swatch_ring_color",
    )
    val honeyHalo = colors.honeyGold
    val badgeBg = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
    val badgeCheckTint = if (colors.isDarkCanvas) colors.nocturnalPlum else colors.boneWhite

    Box(
        modifier = modifier
            .size(size)
            .scale(scale),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val outerStroke = if (isSelected) 2.25.dp.toPx() else 1.2.dp.toPx()
            val ringInset = outerStroke / 2f
            drawCircle(
                color = ringColor,
                radius = (this.size.minDimension / 2f) - ringInset,
                style = Stroke(width = outerStroke),
            )

            // Secondary delicate Honey Gold botanical inner halo when active
            if (isSelected) {
                drawCircle(
                    color = honeyHalo.copy(alpha = 0.45f),
                    radius = (this.size.minDimension / 2f) - outerStroke - 1.5.dp.toPx(),
                    style = Stroke(width = 0.75.dp.toPx()),
                )
            }

            val discInset = if (isSelected) 5.5.dp.toPx() else 3.75.dp.toPx()
            val discDiameter = this.size.minDimension - (discInset * 2f)
            val topLeft = Offset(discInset, discInset)
            val arcSize = Size(discDiameter, discDiameter)

            // Top semicircle: Primary accent
            drawArc(
                color = primary,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize,
            )
            // Bottom-left quadrant: Secondary accent
            drawArc(
                color = secondary,
                startAngle = 90f,
                sweepAngle = 90f,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize,
            )
            // Bottom-right quadrant: Tertiary accent
            drawArc(
                color = tertiary,
                startAngle = 0f,
                sweepAngle = 90f,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize,
            )

            // Crisp Pixel-style hairline wedge dividers in the palette's canvas color
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = discDiameter / 2f
            val dividerPx = 1.5.dp.toPx()
            drawLine(
                color = canvas,
                start = Offset(cx - r, cy),
                end = Offset(cx + r, cy),
                strokeWidth = dividerPx,
            )
            drawLine(
                color = canvas,
                start = Offset(cx, cy),
                end = Offset(cx, cy + r),
                strokeWidth = dividerPx,
            )

            // Subtle inner disc hairline framing for light-tone presets on Bone White
            drawCircle(
                color = ringColor.copy(alpha = if (isSelected) 0.35f else 0.45f),
                radius = r,
                style = Stroke(width = 0.75.dp.toPx()),
            )
        }

        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(tween(180)) + scaleIn(
                initialScale = 0.55f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            ),
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(badgeBg)
                    .border(2.dp, colors.cardSurface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected palette",
                    tint = badgeCheckTint,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
    }
}

@Composable
private fun HapticsSettingsCard(
    hapticsEnabled: Boolean,
    onToggleHaptics: (Boolean) -> Unit,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val medallionBg by animateColorAsState(
        targetValue = if (hapticsEnabled) colors.sageContainer else colors.softSurface,
        animationSpec = tween(220),
        label = "haptics_medallion_bg",
    )
    val medallionBorder by animateColorAsState(
        targetValue = if (hapticsEnabled) {
            colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.50f else 0.56f)
        } else {
            colors.warmBorder
        },
        animationSpec = tween(220),
        label = "haptics_medallion_border",
    )
    val medallionTint by animateColorAsState(
        targetValue = when {
            hapticsEnabled && colors.isDarkCanvas -> colors.honeyGold
            hapticsEnabled -> colors.sageDeep
            else -> colors.textSecondary
        },
        animationSpec = tween(220),
        label = "haptics_medallion_tint",
    )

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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(medallionBg)
                        .border(
                            width = 1.dp,
                            color = medallionBorder,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        tint = medallionTint,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_haptics_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                    )
                    Text(
                        text = stringResource(R.string.settings_haptics_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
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
                    modifier = Modifier.testTag("settings_haptics_switch"),
                )
            }

            // Interactive haptic pattern preview pills
            HapticFeelPreviewStrip(hapticsEnabled = hapticsEnabled)
        }
    }
}

/**
 * Reusable interactive 4-pattern haptic tester allowing users to feel and preview
 * Olive & Vine's tactile vocabulary (Soft, Select, Breathe, Celebrate).
 */
@Composable
fun HapticFeelPreviewStrip(
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalSereneHaptics.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HapticPreviewPill(
            label = "Soft",
            enabled = hapticsEnabled,
            onClick = { haptics.onSoftTap() },
            modifier = Modifier.weight(1f).testTag("haptic_preview_soft"),
        )
        HapticPreviewPill(
            label = "Select",
            enabled = hapticsEnabled,
            onClick = { haptics.onSegmentSelect() },
            modifier = Modifier.weight(1f).testTag("haptic_preview_select"),
        )
        HapticPreviewPill(
            label = "Breathe",
            enabled = hapticsEnabled,
            onClick = { haptics.onBreathInhale() },
            modifier = Modifier.weight(1f).testTag("haptic_preview_breathe"),
        )
        HapticPreviewPill(
            label = "Celebrate",
            enabled = hapticsEnabled,
            onClick = { haptics.onCelebration() },
            modifier = Modifier.weight(1f).testTag("haptic_preview_celebrate"),
        )
    }
}

@Composable
private fun HapticPreviewPill(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val scope = rememberCoroutineScope()
    val pulseFlash = remember { Animatable(0f) }

    val pillBg by animateColorAsState(
        targetValue = if (enabled) colors.softSurface else colors.softSurface.copy(alpha = 0.45f),
        animationSpec = tween(200),
        label = "haptic_pill_bg_$label",
    )
    val pillBorder by animateColorAsState(
        targetValue = if (enabled) {
            colors.warmBorder.copy(alpha = if (colors.isDarkCanvas) 0.92f else 1f)
        } else {
            colors.warmBorder.copy(alpha = 0.48f)
        },
        animationSpec = tween(200),
        label = "haptic_pill_border_$label",
    )
    val pillText by animateColorAsState(
        targetValue = if (enabled) colors.textPrimary else colors.textSubtle,
        animationSpec = tween(200),
        label = "haptic_pill_text_$label",
    )
    val flashValue = pulseFlash.value
    val dynamicBorder = if (flashValue > 0.02f) {
        colors.honeyGold.copy(alpha = (0.45f + 0.55f * flashValue).coerceIn(0f, 1f))
    } else {
        pillBorder
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = pillBg,
        border = BorderStroke(width = if (flashValue > 0.05f) 1.5.dp else 1.dp, color = dynamicBorder),
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                val s = 1f + (0.045f * flashValue)
                scaleX = s
                scaleY = s
            }
            .serenePressClickable(
                enabled = enabled,
                pressedScale = 0.94f,
                clipShape = RoundedCornerShape(50),
                onClick = {
                    onClick()
                    scope.launch {
                        pulseFlash.snapTo(1f)
                        pulseFlash.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(380),
                        )
                    }
                },
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.honeyGold.copy(alpha = 0.18f * flashValue))
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = pillText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

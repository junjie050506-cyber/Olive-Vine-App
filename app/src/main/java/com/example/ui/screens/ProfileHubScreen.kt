package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.SereneViewModel
import com.example.ui.components.OliveVineBrandWordmark
import com.example.ui.components.OliveVineCornerSprigCanvas
import com.example.ui.components.OliveVineOrnamentalDivider
import com.example.ui.components.OliveVineWatercolorWaveHeader
import com.example.ui.components.SereneStatusBarScrollScrim
import com.example.ui.components.WarmInitialsAvatar
import com.example.ui.components.serenePressClickable
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.LocalSereneHaptics
import kotlin.math.roundToInt

/**
 * Pixel UI & Material 3 Profile Screen designed with progressive disclosure:
 * 1. Calm identity header with editable display name
 * 2. 2-column glanceable bento row (Social Wellbeing & Mindful Practice drill-downs)
 * 3. Native Pixel grouped settings container (Default Soundscape, Daily Reminder, Appointments)
 */
@Composable
fun ProfileHubScreen(
    viewModel: SereneViewModel,
    onOpenSocialWellbeing: () -> Unit,
    onOpenKeyMetrics: () -> Unit,
    onOpenSoundscapes: () -> Unit,
    onOpenAppointments: () -> Unit,
    contentPadding: PaddingValues,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val sessions by viewModel.breathingSessions.collectAsStateWithLifecycle()
    val allCheckIns by viewModel.allSocialCheckIns.collectAsStateWithLifecycle()
    val appointments by viewModel.activeAppointments.collectAsStateWithLifecycle()
    val mixerState by viewModel.soundscapeMixer.collectAsStateWithLifecycle()
    val dailyReminderEnabled by viewModel.dailyReminderEnabled.collectAsStateWithLifecycle()
    val displayName by viewModel.displayName.collectAsStateWithLifecycle()
    val userInitials = remember(displayName) { viewModel.initialsFor(displayName) }

    var showEditNameDialog by remember { mutableStateOf(false) }
    var draftName by remember(displayName) { mutableStateOf(displayName) }

    val totalMinutes = sessions.sumOf { it.durationMinutes }.coerceAtLeast(25)
    val socialScore = viewModel.computeSocialScore(allCheckIns)
    val socialStatus = when {
        socialScore >= 75 -> "Connected"
        socialScore >= 55 -> "Balanced"
        else -> "Recharging"
    }
    val filledDots = ((socialScore / 20f).roundToInt()).coerceIn(1, 5)
    val nextAppointment = appointments.firstOrNull()

    val scrollState = rememberScrollState()
    val isScrolled by remember { derivedStateOf { scrollState.canScrollBackward } }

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
                .widthIn(max = 600.dp)
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 20.dp,
                    bottom = contentPadding.calculateBottomPadding() + 32.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // 1. Clean Identity Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .serenePressClickable(
                            pressedScale = 0.985f,
                            clipShape = RoundedCornerShape(16.dp),
                            onClick = {
                                haptics.onSoftTap()
                                draftName = displayName
                                showEditNameDialog = true
                            },
                        )
                        .padding(vertical = 4.dp)
                        .testTag("profile_edit_name_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(colors.softSurface.copy(alpha = if (colors.isDarkCanvas) 0.36f else 0.50f))
                            .border(
                                width = 1.dp,
                                color = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.56f else 0.62f),
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        WarmInitialsAvatar(
                            initials = userInitials,
                            colorIndex = 0,
                            size = 54.dp,
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() },
                        )
                        Text(
                            text = "Mindful since 2026",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptics.onSoftTap()
                        draftName = displayName
                        showEditNameDialog = true
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("profile_edit_name_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.cardSurface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.40f) else colors.warmBorder,
                        ),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit display name",
                                tint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // 2. 2-Column Bento Glance Row (12.dp gap, 24.dp radius, 1.dp hairline border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Left Bento Card: Social Wellbeing (Nocturnal Deep Plum surface)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.nocturnalPlum,
                    border = BorderStroke(
                        width = 1.dp,
                        color = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.56f else 0.44f),
                    ),
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 168.dp)
                        .semantics(mergeDescendants = true) {}
                        .serenePressClickable(
                            role = Role.Button,
                            pressedScale = 0.97f,
                            clipShape = RoundedCornerShape(24.dp),
                            onClick = {
                                haptics.onSoftTap()
                                onOpenSocialWellbeing()
                            },
                        )
                        .testTag("profile_bento_social_wellbeing"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(colors.nocturnalPlum, colors.deepPlum.copy(alpha = 0.88f)),
                                ),
                            ),
                    ) {
                        OliveVineCornerSprigCanvas(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(68.dp),
                            leafColor = colors.sage.copy(alpha = 0.24f),
                            stemColor = colors.honeyGold.copy(alpha = 0.30f),
                            accentColor = colors.honeyGold.copy(alpha = 0.50f),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Social Wellbeing",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = colors.warmSandMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = colors.honeyGold,
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row {
                                    Text(
                                        text = socialScore.toString(),
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 30.sp,
                                            lineHeight = 36.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.cream,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.alignByBaseline(),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "pts",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = FrauncesFontFamily,
                                            fontWeight = FontWeight.Normal,
                                        ),
                                        color = colors.honeyGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.alignByBaseline(),
                                    )
                                }
                                Text(
                                    text = socialStatus,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Normal,
                                    ),
                                    color = colors.cream.copy(alpha = 0.78f),
                                    maxLines = 1,
                                )
                            }

                            // Minimal 5-dot social connection preview (Sage, Aqua Sage & Honey Gold accents)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                repeat(5) { idx ->
                                    val isPeakDot = idx == filledDots - 1
                                    Box(
                                        modifier = Modifier
                                            .size(if (isPeakDot) 9.dp else 8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isPeakDot -> colors.honeyGold
                                                    idx < filledDots -> colors.sage
                                                    else -> colors.warmSandMuted.copy(alpha = 0.28f)
                                                },
                                            )
                                            .then(
                                                if (isPeakDot) {
                                                    Modifier.border(1.dp, colors.cream.copy(alpha = 0.60f), CircleShape)
                                                } else {
                                                    Modifier
                                                },
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }

                // Right Bento Card: Mindful Practice
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, colors.warmBorder),
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 168.dp)
                        .semantics(mergeDescendants = true) {}
                        .serenePressClickable(
                            role = Role.Button,
                            pressedScale = 0.97f,
                            clipShape = RoundedCornerShape(24.dp),
                            onClick = {
                                haptics.onSoftTap()
                                onOpenKeyMetrics()
                            },
                        )
                        .testTag("profile_bento_mindful_practice"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.14f else 0.26f),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    ) {
                        OliveVineCornerSprigCanvas(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(64.dp),
                            leafColor = colors.sage.copy(alpha = if (colors.isDarkCanvas) 0.16f else 0.20f),
                            stemColor = colors.oliveGreen.copy(alpha = if (colors.isDarkCanvas) 0.20f else 0.16f),
                            accentColor = colors.honeyGold.copy(alpha = 0.36f),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Mindful Practice",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = if (colors.isDarkCanvas) colors.honeyGold else colors.mocha,
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row {
                                    Text(
                                        text = totalMinutes.toString(),
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 30.sp,
                                            lineHeight = 36.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.alignByBaseline(),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "min",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = FrauncesFontFamily,
                                            fontWeight = FontWeight.Normal,
                                        ),
                                        color = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.alignByBaseline(),
                                    )
                                }
                                Text(
                                    text = "Total session time",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Normal,
                                    ),
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.18f else 0.44f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.42f else 0.55f),
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (colors.isDarkCanvas) colors.sage else colors.oliveGreen),
                                    )
                                    Text(
                                        text = "-15% stress",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = if (colors.isDarkCanvas) colors.aquaSage else colors.oliveGreen,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Native Pixel Grouped Settings List
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.warmBorder),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_settings_group"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    if (colors.isDarkCanvas) {
                                        colors.deepPlum.copy(alpha = 0.18f)
                                    } else {
                                        colors.softLilac.copy(alpha = 0.14f)
                                    },
                                    Color.Transparent,
                                ),
                            ),
                        ),
                ) {
                    // Row 1: Default Soundscape
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .semantics(mergeDescendants = true) {}
                            .serenePressClickable(
                                role = Role.Button,
                                pressedScale = 0.985f,
                                clipShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                                onClick = {
                                    haptics.onSoftTap()
                                    onOpenSoundscapes()
                                },
                            )
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                            .testTag("profile_row_default_soundscape"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.20f else 0.46f))
                                .border(
                                    width = 1.dp,
                                    color = colors.lavender.copy(alpha = if (colors.isDarkCanvas) 0.36f else 0.56f),
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MusicNote,
                                contentDescription = null,
                                tint = if (colors.isDarkCanvas) colors.lavender else colors.deepPlum,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "Default Soundscape",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = mixerState.activeSceneTitle,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Normal,
                                ),
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Choose default soundscape",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = colors.divider.copy(alpha = if (colors.isDarkCanvas) 0.85f else 0.72f),
                        modifier = Modifier.padding(start = 78.dp, end = 20.dp),
                    )

                    // Row 2: Daily Mindful Reminder
                    val reminderIconBg by animateColorAsState(
                        targetValue = if (dailyReminderEnabled) {
                            colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.20f else 0.44f)
                        } else {
                            colors.softSurface
                        },
                        animationSpec = tween(220),
                        label = "reminder_icon_bg",
                    )
                    val reminderIconBorder by animateColorAsState(
                        targetValue = if (dailyReminderEnabled) {
                            colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.48f else 0.56f)
                        } else {
                            colors.warmBorder
                        },
                        animationSpec = tween(220),
                        label = "reminder_icon_border",
                    )
                    val reminderIconTint by animateColorAsState(
                        targetValue = if (dailyReminderEnabled) {
                            if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
                        } else {
                            colors.textSecondary
                        },
                        animationSpec = tween(220),
                        label = "reminder_icon_tint",
                    )
                    val reminderStatusColor by animateColorAsState(
                        targetValue = when {
                            dailyReminderEnabled && colors.isDarkCanvas -> colors.aquaSage
                            dailyReminderEnabled -> colors.oliveGreen
                            else -> colors.textSecondary
                        },
                        animationSpec = tween(220),
                        label = "reminder_status_color",
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .serenePressClickable(
                                role = Role.Switch,
                                pressedScale = 0.985f,
                                clipShape = RoundedCornerShape(4.dp),
                                onClick = {
                                    val next = !dailyReminderEnabled
                                    haptics.onToggle(isOn = next)
                                    viewModel.setDailyReminderEnabled(next)
                                },
                            )
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                            .testTag("profile_row_daily_reminder"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(reminderIconBg)
                                .border(
                                    width = 1.dp,
                                    color = reminderIconBorder,
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsNone,
                                contentDescription = null,
                                tint = reminderIconTint,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "Daily Mindful Reminder",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (dailyReminderEnabled) "Daily at 8:00 AM" else "Paused",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = if (dailyReminderEnabled) FontWeight.SemiBold else FontWeight.Normal,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = reminderStatusColor,
                                maxLines = 1,
                            )
                        }
                        Switch(
                            checked = dailyReminderEnabled,
                            onCheckedChange = { enabled ->
                                haptics.onToggle(isOn = enabled)
                                viewModel.setDailyReminderEnabled(enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = if (colors.isDarkCanvas) colors.nocturnalPlum else colors.boneWhite,
                                checkedTrackColor = if (colors.isDarkCanvas) colors.sage else colors.oliveGreen,
                                checkedBorderColor = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.78f else 0.65f),
                                uncheckedThumbColor = if (colors.isDarkCanvas) colors.warmStone else colors.textSecondary,
                                uncheckedTrackColor = if (colors.isDarkCanvas) colors.nocturnalPlum.copy(alpha = 0.72f) else colors.softSurface,
                                uncheckedBorderColor = colors.warmBorder.copy(alpha = if (colors.isDarkCanvas) 0.95f else 1f),
                            ),
                            modifier = Modifier.testTag("profile_daily_reminder_switch"),
                        )
                    }

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = colors.divider.copy(alpha = if (colors.isDarkCanvas) 0.85f else 0.72f),
                        modifier = Modifier.padding(start = 78.dp, end = 20.dp),
                    )

                    // Row 3: Therapist Appointments
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .serenePressClickable(
                                role = Role.Button,
                                pressedScale = 0.985f,
                                clipShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                                onClick = {
                                    haptics.onSoftTap()
                                    onOpenAppointments()
                                },
                            )
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                            .testTag("profile_row_appointments"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.16f else 0.34f))
                                .border(
                                    width = 1.dp,
                                    color = colors.sage.copy(alpha = if (colors.isDarkCanvas) 0.38f else 0.58f),
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = if (colors.isDarkCanvas) colors.aquaSage else colors.oliveGreen,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "Therapist Appointments",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = nextAppointment?.doctorName ?: "Schedule a consultation",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Normal,
                                ),
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (nextAppointment != null) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.18f else 0.42f),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.48f else 0.55f),
                                    ),
                                ) {
                                    Text(
                                        text = nextAppointment.hourLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Open therapist appointments",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // Official Olive & Vine Company Brand Signature
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OliveVineOrnamentalDivider(
                    modifier = Modifier.padding(horizontal = 36.dp),
                )
                OliveVineBrandWordmark(
                    height = 46.dp,
                    modifier = Modifier.testTag("profile_brand_logo"),
                )
                Text(
                    text = "Olive & Vine · Mindful Sanctuary",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.Normal,
                    ),
                    color = colors.textSecondary,
                )
            }
        }

        SereneStatusBarScrollScrim(
            scrolled = isScrolled,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        if (showEditNameDialog) {
            val activeAccent = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
            AlertDialog(
                onDismissRequest = { showEditNameDialog = false },
                containerColor = colors.cardSurface,
                titleContentColor = colors.textPrimary,
                textContentColor = colors.textSecondary,
                tonalElevation = 0.dp,
                shape = RoundedCornerShape(28.dp),
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Edit Display Name",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.textPrimary,
                        )
                        OliveVineOrnamentalDivider()
                    }
                },
                text = {
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { draftName = it.take(28) },
                        label = {
                            Text(
                                text = "Your name",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = PlusJakartaSansFontFamily),
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Normal,
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            focusedContainerColor = colors.canvas,
                            unfocusedContainerColor = colors.canvas.copy(alpha = 0.72f),
                            focusedBorderColor = activeAccent,
                            unfocusedBorderColor = colors.warmBorder,
                            cursorColor = activeAccent,
                            focusedLabelColor = activeAccent,
                            unfocusedLabelColor = colors.textSecondary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input"),
                    )
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            haptics.onSoftTap()
                            showEditNameDialog = false
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textSecondary,
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            haptics.onConfirm()
                            viewModel.updateDisplayName(draftName)
                            showEditNameDialog = false
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.oliveGreen,
                            contentColor = colors.boneWhite,
                        ),
                        border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.72f)),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("profile_name_save_button"),
                    ) {
                        Text(
                            text = "Save",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                },
            )
        }
    }
}

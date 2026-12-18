package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.example.R
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import com.example.notifications.DailyReminderScheduler
import com.example.ui.SereneViewModel
import com.example.ui.components.GranularHapticsSettingsSection
import com.example.ui.components.MaterialYouSplitSwatch
import com.example.ui.components.OliveVineBrandWordmark
import com.example.ui.components.OliveVineOrnamentalDivider
import com.example.ui.components.OliveVineWatercolorWaveHeader
import com.example.ui.components.RollingCounterText
import com.example.ui.components.SerenePullToRefreshBox
import com.example.ui.components.SereneStatusBarScrollScrim
import com.example.ui.components.ThemePickerBottomSheet
import com.example.ui.components.WarmInitialsAvatar
import com.example.ui.components.serenePressClickable
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.LocalSereneHaptics
import com.example.ui.utils.SereneDateProvider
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
    onOpenAppointments: () -> Unit,
    contentPadding: PaddingValues,
    onSignOut: () -> Unit = {},
) {
    val colors = SereneTheme.colors
    val context = LocalContext.current
    val haptics = LocalSereneHaptics.current
    val sessions by viewModel.breathingSessions.collectAsStateWithLifecycle()
    val allCheckIns by viewModel.allSocialCheckIns.collectAsStateWithLifecycle()
    val appointments by viewModel.activeAppointments.collectAsStateWithLifecycle()
    val dailyReminderEnabled by viewModel.dailyReminderEnabled.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val hapticsEnabled by viewModel.hapticsEnabled.collectAsStateWithLifecycle()
    val meditationTickIntensity by viewModel.meditationTickIntensity.collectAsStateWithLifecycle()
    val buttonPressIntensity by viewModel.buttonPressIntensity.collectAsStateWithLifecycle()
    val displayName by viewModel.displayName.collectAsStateWithLifecycle()
    val userEmail by viewModel.userEmail.collectAsStateWithLifecycle()
    val userPhotoUrl by viewModel.userPhotoUrl.collectAsStateWithLifecycle()
    val isGuestMode by viewModel.isGuestMode.collectAsStateWithLifecycle()
    val userInitials = remember(displayName) { viewModel.initialsFor(displayName) }

    var reminderPermissionDenied by remember { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            reminderPermissionDenied = false
            viewModel.setDailyReminderEnabled(true)
            DailyReminderScheduler.scheduleDailyReminder(context)
        } else {
            reminderPermissionDenied = true
            viewModel.setDailyReminderEnabled(false)
            DailyReminderScheduler.cancelDailyReminder(context)
        }
    }

    val handleReminderToggle: (Boolean) -> Unit = { enabled ->
        haptics.onToggle(isOn = enabled)
        if (enabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !DailyReminderScheduler.hasNotificationPermission(context)
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                reminderPermissionDenied = false
                viewModel.setDailyReminderEnabled(true)
                DailyReminderScheduler.scheduleDailyReminder(context)
            }
        } else {
            reminderPermissionDenied = false
            viewModel.setDailyReminderEnabled(false)
            DailyReminderScheduler.cancelDailyReminder(context)
        }
    }

    var showEditNameDialog by remember { mutableStateOf(false) }
    var showThemeSheet by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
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
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    SerenePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = viewModel::refreshAppData,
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
                            photoUrl = userPhotoUrl,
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
                            text = when {
                                isGuestMode -> stringResource(R.string.profile_guest_subtitle)
                                !userEmail.isNullOrBlank() -> userEmail!!
                                else -> "Mindful since ${SereneDateProvider.currentYear()}"
                            },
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

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = {
                            haptics.onSoftTap()
                            showThemeSheet = true
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("profile_quick_theme_button"),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.cardSurface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.50f else 0.56f),
                            ),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = "Choose appearance palette",
                                    tint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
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
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = "Account and sign out",
                                    tint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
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
                                    RollingCounterText(
                                        count = socialScore,
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 30.sp,
                                            lineHeight = 36.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.cream,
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
                                    val dotColor by animateColorAsState(
                                        targetValue = when {
                                            isPeakDot -> colors.honeyGold
                                            idx < filledDots -> colors.sage
                                            else -> colors.warmSandMuted.copy(alpha = 0.28f)
                                        },
                                        animationSpec = tween(240),
                                        label = "profile_social_dot_color_$idx",
                                    )
                                    val dotScale by animateFloatAsState(
                                        targetValue = if (isPeakDot) 1.2f else if (idx < filledDots) 1f else 0.85f,
                                        animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium),
                                        label = "profile_social_dot_scale_$idx",
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .graphicsLayer {
                                                scaleX = dotScale
                                                scaleY = dotScale
                                            }
                                            .clip(CircleShape)
                                            .background(dotColor)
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
                                    RollingCounterText(
                                        count = totalMinutes,
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 30.sp,
                                            lineHeight = 36.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.textPrimary,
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
                    // Row 1: Daily Mindful Reminder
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
                    val bellRotation = remember { Animatable(0f) }
                    var lastReminderState by remember { mutableStateOf(dailyReminderEnabled) }
                    LaunchedEffect(dailyReminderEnabled) {
                        if (dailyReminderEnabled && !lastReminderState) {
                            bellRotation.animateTo(-16f, tween(80))
                            bellRotation.animateTo(14f, tween(90))
                            bellRotation.animateTo(-8f, tween(80))
                            bellRotation.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
                        }
                        lastReminderState = dailyReminderEnabled
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .serenePressClickable(
                                role = Role.Switch,
                                pressedScale = 0.985f,
                                clipShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                                onClick = {
                                    handleReminderToggle(!dailyReminderEnabled)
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
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer { rotationZ = bellRotation.value },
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
                            AnimatedContent(
                                targetState = dailyReminderEnabled to reminderPermissionDenied,
                                transitionSpec = {
                                    fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                                },
                                label = "reminder_status_text",
                            ) { (enabled, denied) ->
                                Text(
                                    text = when {
                                        enabled -> "Daily at 8:00 AM"
                                        denied -> "Allow notifications to enable"
                                        else -> "Off"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = if (enabled) FontWeight.SemiBold else FontWeight.Normal,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = reminderStatusColor,
                                    maxLines = 1,
                                )
                            }
                        }
                        Switch(
                            checked = dailyReminderEnabled,
                            onCheckedChange = { enabled ->
                                handleReminderToggle(enabled)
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
                                clipShape = RoundedCornerShape(4.dp),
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

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = colors.divider.copy(alpha = if (colors.isDarkCanvas) 0.85f else 0.72f),
                        modifier = Modifier.padding(start = 78.dp, end = 20.dp),
                    )

                    // Row 4: Appearance & Palette Studio
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .semantics(mergeDescendants = true) {}
                            .serenePressClickable(
                                role = Role.Button,
                                pressedScale = 0.985f,
                                clipShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                                onClick = {
                                    haptics.onSoftTap()
                                    showThemeSheet = true
                                },
                            )
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .testTag("profile_row_appearance"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        MaterialYouSplitSwatch(
                            primary = if (themeMode.isDynamic) colors.oliveGreen else themeMode.swatchPrimary,
                            secondary = if (themeMode.isDynamic) colors.sage else themeMode.swatchSecondary,
                            tertiary = if (themeMode.isDynamic) colors.honeyGold else themeMode.swatchTertiary,
                            canvas = if (themeMode.isDynamic) colors.canvas else themeMode.swatchCanvas,
                            isSelected = false,
                            size = 42.dp,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "Appearance & Palette",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            AnimatedContent(
                                targetState = themeMode.label,
                                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                                label = "profile_theme_label",
                            ) { activeThemeLabel ->
                                Text(
                                    text = activeThemeLabel,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Normal,
                                    ),
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Choose appearance palette",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // 4. Granular Haptic Feedback Intensity Settings Section
            GranularHapticsSettingsSection(
                hapticsEnabled = hapticsEnabled,
                meditationTickIntensity = meditationTickIntensity,
                buttonPressIntensity = buttonPressIntensity,
                onToggleHaptics = { next ->
                    viewModel.toggleHaptics()
                    haptics.onToggle(isOn = next, force = next)
                },
                onMeditationIntensityChange = { level ->
                    viewModel.setMeditationTickIntensity(level)
                },
                onButtonIntensityChange = { level ->
                    viewModel.setButtonPressIntensity(level)
                },
                onApplyPreset = { med, btn ->
                    viewModel.applyHapticIntensityPreset(med, btn)
                },
            )

            // 5. Account Sign Out Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = colors.cardSurface,
                border = BorderStroke(0.75.dp, colors.warmBorder),
                shadowElevation = 0.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .semantics(mergeDescendants = true) {}
                        .serenePressClickable(
                            role = Role.Button,
                            pressedScale = 0.985f,
                            clipShape = RoundedCornerShape(24.dp),
                            onClick = {
                                haptics.onSoftTap()
                                showSignOutDialog = true
                            },
                        )
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .testTag("profile_sign_out_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(colors.coralContainer.copy(alpha = if (colors.isDarkCanvas) 0.45f else 0.65f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = if (colors.isDarkCanvas) colors.cream else colors.deepPlum,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(
                                if (isGuestMode) R.string.profile_guest_exit else R.string.profile_sign_out,
                            ),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = if (colors.isDarkCanvas) colors.cream else colors.deepPlum,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = when {
                                isGuestMode -> stringResource(R.string.profile_guest_exit_subtitle)
                                !userEmail.isNullOrBlank() -> userEmail!!
                                else -> stringResource(R.string.profile_sign_out_subtitle)
                            },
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
                        contentDescription = stringResource(R.string.profile_sign_out),
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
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

        if (showThemeSheet) {
            ThemePickerBottomSheet(
                themeMode = themeMode,
                onSelectTheme = { mode -> viewModel.selectThemeMode(mode) },
                onToggleDynamic = { enabled -> viewModel.setDynamicColorEnabled(enabled) },
                onDismiss = { showThemeSheet = false },
            )
        }

        if (showSignOutDialog) {
            AlertDialog(
                onDismissRequest = { showSignOutDialog = false },
                containerColor = colors.cardSurface,
                titleContentColor = colors.textPrimary,
                textContentColor = colors.textSecondary,
                tonalElevation = 0.dp,
                shape = RoundedCornerShape(28.dp),
                title = {
                    Text(
                        text = stringResource(
                            if (isGuestMode) R.string.profile_guest_exit_dialog_title else R.string.profile_sign_out_dialog_title,
                        ),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.textPrimary,
                    )
                },
                text = {
                    Text(
                        text = stringResource(
                            if (isGuestMode) R.string.profile_guest_exit_dialog_body else R.string.profile_sign_out_dialog_body,
                        ),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            lineHeight = 21.sp,
                        ),
                        color = colors.textSecondary,
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            haptics.onConfirm()
                            showSignOutDialog = false
                            onSignOut()
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.deepPlum,
                            contentColor = colors.boneWhite,
                        ),
                        modifier = Modifier.testTag("profile_sign_out_confirm_button"),
                    ) {
                        Text(
                            text = stringResource(
                                if (isGuestMode) R.string.profile_guest_exit else R.string.profile_sign_out_confirm,
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            haptics.onSoftTap()
                            showSignOutDialog = false
                        },
                        modifier = Modifier.testTag("profile_sign_out_cancel_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.action_cancel),
                            color = colors.textSecondary,
                        )
                    }
                },
            )
        }

        if (showEditNameDialog) {
            Dialog(
                onDismissRequest = { showEditNameDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, colors.warmBorder),
                    shadowElevation = 6.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        // 1. Google Account Identity Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(colors.softSurface.copy(alpha = if (colors.isDarkCanvas) 0.40f else 0.56f))
                                    .border(
                                        width = 1.dp,
                                        color = colors.honeyGold.copy(alpha = 0.65f),
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                WarmInitialsAvatar(
                                    initials = userInitials,
                                    colorIndex = 0,
                                    size = 50.dp,
                                    photoUrl = userPhotoUrl,
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = FrauncesFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (isGuestMode) {
                                        stringResource(R.string.profile_guest_subtitle)
                                    } else {
                                        userEmail ?: "Signed in with Google"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                    ),
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            IconButton(
                                onClick = {
                                    haptics.onSoftTap()
                                    showEditNameDialog = false
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("profile_dialog_close_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.action_close),
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        // 2. Synced Google Account or Guest Mode Info Container
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = colors.softSurface.copy(alpha = if (colors.isDarkCanvas) 0.36f else 0.48f),
                            border = BorderStroke(0.75.dp, colors.warmBorder),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (isGuestMode) {
                                    Text(
                                        text = "Guest Session",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = colors.textPrimary,
                                    )
                                    Text(
                                        text = "Your entries stay safely on this device. Exit Guest Mode anytime to sign in with your Google account and sync your profile.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            lineHeight = 19.sp,
                                        ),
                                        color = colors.textSecondary,
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(colors.boneWhite),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_google_g_logo),
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        }
                                        Text(
                                            text = "Connected with Google Account",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                            color = colors.textPrimary,
                                        )
                                    }

                                    HorizontalDivider(
                                        thickness = 0.75.dp,
                                        color = colors.divider.copy(alpha = 0.85f),
                                    )

                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Name",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = PlusJakartaSansFontFamily,
                                            ),
                                            color = colors.textSubtle,
                                        )
                                        Text(
                                            text = displayName,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                            ),
                                            color = colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Email",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = PlusJakartaSansFontFamily,
                                            ),
                                            color = colors.textSubtle,
                                        )
                                        Text(
                                            text = userEmail ?: "Connected via Google",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                            ),
                                            color = colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Direct Sign Out / Exit Guest Mode Action Button
                        Button(
                            onClick = {
                                haptics.onSoftTap()
                                showEditNameDialog = false
                                showSignOutDialog = true
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.deepPlum,
                                contentColor = colors.boneWhite,
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 13.dp),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("profile_dialog_sign_out_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp),
                                )
                                Text(
                                    text = stringResource(
                                        if (isGuestMode) R.string.profile_guest_exit else R.string.profile_sign_out,
                                    ),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

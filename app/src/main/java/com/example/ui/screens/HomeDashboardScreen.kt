package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import java.util.Calendar
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.SereneViewModel
import com.example.ui.components.MindfulnessStreakCard
import com.example.ui.components.OliveVineBrandEmblem
import com.example.ui.components.OliveVineBrandWordmark
import com.example.ui.components.OliveVineOrnamentalDivider
import com.example.ui.components.OliveVineWatercolorWaveHeader
import com.example.ui.components.RollingCounterText
import com.example.ui.components.SereneStatusBarScrollScrim
import com.example.ui.components.WarmInitialsAvatar
import com.example.ui.components.SerenePullToRefreshBox
import com.example.ui.components.serenePressClickable
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.LocalSereneHaptics
import com.example.ui.utils.SereneDateProvider

@Composable
fun HomeDashboardScreen(
    viewModel: SereneViewModel,
    onStartBreathing: () -> Unit,
    onOpenMetrics: () -> Unit,
    onOpenSocialWellbeing: () -> Unit,
    onOpenGratitude: () -> Unit,
    onOpenLogGratitude: () -> Unit,
    onOpenQuoteDetails: () -> Unit,
    onOpenAppointments: () -> Unit,
    contentPadding: PaddingValues,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val sessions by viewModel.breathingSessions.collectAsStateWithLifecycle()
    val gratitudeList by viewModel.gratitudeEntries.collectAsStateWithLifecycle()
    val checkIns by viewModel.allSocialCheckIns.collectAsStateWithLifecycle()
    val appointments by viewModel.activeAppointments.collectAsStateWithLifecycle()
    val quotes by viewModel.reflectionQuotes.collectAsStateWithLifecycle()
    val streakState by viewModel.mindfulnessStreak.collectAsStateWithLifecycle()
    val displayName by viewModel.displayName.collectAsStateWithLifecycle()
    val userPhotoUrl by viewModel.userPhotoUrl.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val userInitials = remember(displayName) { viewModel.initialsFor(displayName) }

    val totalMindfulMinutes = sessions.sumOf { it.durationMinutes }.coerceAtLeast(25)
    val socialScore = viewModel.computeSocialScore(checkIns)
    val latestGratitude = gratitudeList.firstOrNull()
    val nextAppointment = appointments.firstOrNull()
    val featuredQuote = quotes.firstOrNull()

    val listState = rememberLazyListState()
    val isScrolled by remember { derivedStateOf { listState.canScrollBackward } }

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
                .height(210.dp)
                .align(Alignment.TopCenter),
        )
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Official Olive & Vine Brand Masthead & Editorial Greeting Header
        item {
            val greetingPrefix = remember(isRefreshing) {
                when (Calendar.getInstance(SereneDateProvider.APP_TIME_ZONE).get(Calendar.HOUR_OF_DAY)) {
                    in 5..11 -> "Good morning"
                    in 12..16 -> "Good afternoon"
                    else -> "Good evening"
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    OliveVineBrandWordmark(
                        height = 42.dp,
                        modifier = Modifier.testTag("home_brand_logo"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                        color = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.14f else 0.18f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.50f else 0.56f),
                        ),
                        modifier = Modifier
                            .size(50.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Open social wellbeing calendar"
                            }
                            .serenePressClickable(
                                role = Role.Button,
                                pressedScale = 0.94f,
                                clipShape = CircleShape,
                                onClick = {
                                    haptics.onSoftTap()
                                    onOpenSocialWellbeing()
                                },
                            )
                            .testTag("home_profile_avatar"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            WarmInitialsAvatar(
                                initials = userInitials,
                                colorIndex = 0,
                                size = 44.dp,
                                photoUrl = userPhotoUrl,
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "$greetingPrefix, $displayName",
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
                            text = stringResource(R.string.home_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = colors.cardSurface.copy(alpha = if (colors.isDarkCanvas) 0.84f else 0.92f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.36f) else colors.warmBorder,
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .serenePressClickable(
                            pressedScale = 0.93f,
                            clipShape = CircleShape,
                            onClick = {
                                haptics.onSoftTap()
                                onOpenAppointments()
                            },
                        )
                        .testTag("home_notifications_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = stringResource(R.string.action_notifications),
                            tint = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                }
            }
        }

        // Hero Guided Breathing & AI Soundscape Launcher Card
        item {
            val heroDeep = if (colors.isDarkCanvas) colors.oliveGreen else colors.sageDeep
            val heroMid = colors.oliveGreen
            val heroMist = colors.aquaSage
            val heroGold = colors.honeyGold
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = heroDeep,
                shadowElevation = if (colors.isDarkCanvas) 0.dp else 3.dp,
                border = BorderStroke(0.75.dp, heroGold.copy(alpha = 0.36f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .serenePressClickable(
                        pressedScale = 0.98f,
                        clipShape = RoundedCornerShape(28.dp),
                        onClick = {
                            haptics.onConfirm()
                            onStartBreathing()
                        },
                    )
                    .testTag("home_breathing_hero_card"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    heroDeep,
                                    heroMid,
                                    heroDeep,
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(1100f, 760f),
                            ),
                        )
                        .drawBehind {
                            val w = size.width
                            val h = size.height

                            // Warm sunlit Honey Gold radial glow behind the top-right emblem
                            val sunCenter = Offset(w * 0.88f, h * 0.16f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        heroGold.copy(alpha = 0.28f),
                                        heroGold.copy(alpha = 0.08f),
                                        Color.Transparent,
                                    ),
                                    center = sunCenter,
                                    radius = w * 0.56f,
                                ),
                                radius = w * 0.56f,
                                center = sunCenter,
                            )

                            // Soft Aqua Sage atmospheric mist along the lower-right horizon
                            val mistCenter = Offset(w * 0.82f, h * 1.02f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        heroMist.copy(alpha = 0.24f),
                                        heroMist.copy(alpha = 0.06f),
                                        Color.Transparent,
                                    ),
                                    center = mistCenter,
                                    radius = w * 0.62f,
                                ),
                                radius = w * 0.62f,
                                center = mistCenter,
                            )

                            // Delicate concentric golden breath-ripple hairline rings
                            val strokeW = 1.dp.toPx()
                            drawCircle(
                                color = heroGold.copy(alpha = 0.20f),
                                radius = h * 0.36f,
                                center = sunCenter,
                                style = Stroke(width = strokeW),
                            )
                            drawCircle(
                                color = heroGold.copy(alpha = 0.12f),
                                radius = h * 0.62f,
                                center = sunCenter,
                                style = Stroke(width = strokeW),
                            )
                            drawCircle(
                                color = colors.cream.copy(alpha = 0.07f),
                                radius = h * 0.90f,
                                center = sunCenter,
                                style = Stroke(width = strokeW),
                            )

                            // Crisp bottom sunlit hairline accent
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    listOf(Color.Transparent, heroGold.copy(alpha = 0.42f), Color.Transparent),
                                ),
                                start = Offset(w * 0.10f, h * 0.985f),
                                end = Offset(w * 0.90f, h * 0.985f),
                                strokeWidth = 1.dp.toPx(),
                            )
                        },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colors.boneWhite.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, heroGold.copy(alpha = 0.44f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Spa,
                                            contentDescription = null,
                                            tint = heroGold,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "Guided Breathing • Session Audio",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = colors.cream,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            OliveVineBrandEmblem(
                                size = 44.dp,
                                showMedallion = true,
                                animateFloat = true,
                                modifier = Modifier.testTag("home_hero_brand_emblem"),
                            )
                        }

                        Text(
                            text = stringResource(R.string.home_soundscape_card_title),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.boneWhite,
                        )
                        Text(
                            text = stringResource(R.string.home_soundscape_card_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.cream.copy(alpha = 0.88f),
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                haptics.onConfirm()
                                onStartBreathing()
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.boneWhite,
                                contentColor = heroDeep,
                            ),
                            border = BorderStroke(1.25.dp, heroGold.copy(alpha = 0.72f)),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_start_breathing_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.home_start_breathing),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }

        // Daily Mindfulness Streak Tracker Card
        item {
            MindfulnessStreakCard(
                streakState = streakState,
                onDailyCheckIn = { viewModel.toggleTodayMindfulPause() },
            )
        }

        // Quick Wellness Metrics Row (Unified Material 3 Sibling Bento Tiles)
        item {
            val socialStatus = when {
                socialScore >= 75 -> "Connected"
                socialScore >= 55 -> "Balanced"
                else -> "Recharging"
            }
            val filledSocialSegments = ((socialScore + 10) / 20).coerceIn(1, 5)
            val filledMindfulSegments = ((totalMindfulMinutes + 6) / 12).coerceIn(1, 5)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Tile 1: Mindful Minutes
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(0.75.dp, colors.warmBorder),
                    shadowElevation = if (colors.isDarkCanvas) 0.dp else 1.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics(mergeDescendants = true) {}
                        .serenePressClickable(
                            role = Role.Button,
                            pressedScale = 0.97f,
                            clipShape = RoundedCornerShape(28.dp),
                            onClick = {
                                haptics.onSoftTap()
                                onOpenMetrics()
                            },
                        )
                        .testTag("home_mindful_minutes_card"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (colors.isDarkCanvas) {
                                            colors.sageContainer
                                        } else {
                                            colors.aquaSage.copy(alpha = 0.48f)
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Spa,
                                    contentDescription = null,
                                    tint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    RollingCounterText(
                                        count = totalMindfulMinutes,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = colors.textPrimary,
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "min",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.textSecondary,
                                        modifier = Modifier.padding(bottom = 4.dp),
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.home_mindful_minutes),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    repeat(5) { idx ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    if (idx < filledMindfulSegments) {
                                                        if (colors.isDarkCanvas) colors.sage else colors.oliveGreen
                                                    } else {
                                                        colors.warmBorder.copy(alpha = 0.65f)
                                                    },
                                                ),
                                        )
                                    }
                                }
                                Text(
                                    text = "${sessions.size} sessions",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = if (colors.isDarkCanvas) colors.aquaSage else colors.oliveGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Tile 2: Social Wellbeing (Clean Tonal Sibling Card)
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = colors.cardSurface,
                    shadowElevation = if (colors.isDarkCanvas) 0.dp else 1.dp,
                    border = BorderStroke(0.75.dp, colors.warmBorder),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics(mergeDescendants = true) {}
                        .serenePressClickable(
                            role = Role.Button,
                            pressedScale = 0.97f,
                            clipShape = RoundedCornerShape(28.dp),
                            onClick = {
                                haptics.onSoftTap()
                                onOpenSocialWellbeing()
                            },
                        )
                        .testTag("home_social_score_card"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (colors.isDarkCanvas) {
                                            colors.deepPlum.copy(alpha = 0.50f)
                                        } else {
                                            colors.softLilac.copy(alpha = 0.56f)
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Groups,
                                    contentDescription = null,
                                    tint = if (colors.isDarkCanvas) colors.lavender else colors.deepPlum,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    RollingCounterText(
                                        count = socialScore,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = colors.textPrimary,
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "/100",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.textSecondary,
                                        modifier = Modifier.padding(bottom = 4.dp),
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.home_social_score),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    repeat(5) { idx ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    if (idx < filledSocialSegments) {
                                                        if (colors.isDarkCanvas) colors.lavender else colors.deepPlum
                                                    } else {
                                                        colors.warmBorder.copy(alpha = 0.65f)
                                                    },
                                                ),
                                        )
                                    }
                                }
                                Text(
                                    text = socialStatus,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    color = if (colors.isDarkCanvas) colors.lavender else colors.deepPlum,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Today's Gratitude Spotlight Card
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.home_gratitude_section),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .serenePressClickable(
                            pressedScale = 0.96f,
                            clipShape = RoundedCornerShape(50),
                            onClick = {
                                haptics.onSoftTap()
                                onOpenGratitude()
                            },
                        )
                        .padding(horizontal = 10.dp)
                        .testTag("home_gratitude_see_all"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    val seeAllTint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
                    Text(
                        text = stringResource(R.string.home_see_all),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = seeAllTint,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = seeAllTint,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = colors.cardSurface,
                border = BorderStroke(0.75.dp, colors.warmBorder),
                shadowElevation = if (colors.isDarkCanvas) 0.dp else 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .serenePressClickable(
                        pressedScale = 0.98f,
                        clipShape = RoundedCornerShape(28.dp),
                        onClick = {
                            haptics.onSoftTap()
                            onOpenGratitude()
                        },
                    )
                    .testTag("home_gratitude_card"),
            ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(colors.oliveGreen, colors.deepPlum),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = latestGratitude?.fullDateLabel ?: SereneDateProvider.todayFullDateLabel(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = colors.textSecondary,
                                )
                                Text(
                                    text = "Today, I'm grateful for ${latestGratitude?.mainGratitude ?: "the sunshine"}.",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FrauncesFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = colors.textPrimary,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            shape = CircleShape,
                            color = colors.oliveGreen,
                            modifier = Modifier
                                .size(48.dp)
                                .serenePressClickable(
                                    pressedScale = 0.93f,
                                    clipShape = CircleShape,
                                    onClick = {
                                        haptics.onConfirm()
                                        onOpenLogGratitude()
                                    },
                                )
                                .testTag("home_quick_add_gratitude"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Log gratitude",
                                    tint = colors.boneWhite,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
            }
        }

        // Daily Reflection Quote Preview Card (Crisp Editorial Container Box)
        if (featuredQuote != null) {
            item {
                val cardShape = RoundedCornerShape(28.dp)
                val quoteBgTop = if (colors.isDarkCanvas) colors.espressoSurface else colors.cardSurface
                val quoteBgMid = if (colors.isDarkCanvas) colors.nocturnalPlum else colors.cream.copy(alpha = 0.85f)
                val quoteBgBottom = if (colors.isDarkCanvas) colors.espressoDark else colors.softSurface.copy(alpha = 0.72f)
                val quoteCrownGlow = if (colors.isDarkCanvas) {
                    colors.honeyGold.copy(alpha = 0.20f)
                } else {
                    colors.honeyGold.copy(alpha = 0.20f)
                }
                val quoteHorizonMist = if (colors.isDarkCanvas) {
                    colors.lavender.copy(alpha = 0.16f)
                } else {
                    colors.softLilac.copy(alpha = 0.42f)
                }
                val quoteSecondaryMist = if (colors.isDarkCanvas) {
                    colors.aquaSage.copy(alpha = 0.12f)
                } else {
                    colors.aquaSage.copy(alpha = 0.24f)
                }
                val quoteArcStroke = if (colors.isDarkCanvas) {
                    colors.honeyGold.copy(alpha = 0.16f)
                } else {
                    colors.oliveGreen.copy(alpha = 0.14f)
                }
                val quoteBorderColor = if (colors.isDarkCanvas) {
                    colors.honeyGold.copy(alpha = 0.44f)
                } else {
                    colors.oliveGreen.copy(alpha = 0.28f)
                }
                val quoteBadgeContainer = if (colors.isDarkCanvas) {
                    colors.honeyGold.copy(alpha = 0.14f)
                } else {
                    colors.oliveGreen.copy(alpha = 0.10f)
                }
                val quoteBadgeBorder = if (colors.isDarkCanvas) {
                    colors.honeyGold.copy(alpha = 0.32f)
                } else {
                    colors.oliveGreen.copy(alpha = 0.24f)
                }
                val quoteBadgeIconTint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
                val quoteBadgeTextColor = if (colors.isDarkCanvas) colors.warmSandText else colors.oliveGreen
                val quoteBodyColor = if (colors.isDarkCanvas) colors.warmSandText else colors.textPrimary
                val quoteAuthorColor = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
                val quoteWatermarkColor = if (colors.isDarkCanvas) {
                    colors.honeyGold.copy(alpha = 0.10f)
                } else {
                    colors.oliveGreen.copy(alpha = 0.08f)
                }

                Surface(
                    shape = cardShape,
                    color = quoteBgTop,
                    shadowElevation = if (colors.isDarkCanvas) 0.dp else 2.dp,
                    border = BorderStroke(1.25.dp, quoteBorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 210.dp)
                        .serenePressClickable(
                            pressedScale = 0.98f,
                            clipShape = cardShape,
                            onClick = {
                                haptics.onSoftTap()
                                onOpenQuoteDetails()
                            },
                        )
                        .testTag("home_daily_quote_card"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 216.dp)
                            .drawBehind {
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to quoteBgTop,
                                            0.55f to quoteBgMid,
                                            1.0f to quoteBgBottom,
                                        ),
                                    ),
                                )
                                val crownCenter = Offset(size.width * 0.5f, size.height * 0.06f)
                                drawRect(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            quoteCrownGlow,
                                            Color.Transparent,
                                        ),
                                        center = crownCenter,
                                        radius = size.width * 0.68f,
                                    ),
                                )
                                drawRect(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            quoteHorizonMist,
                                            Color.Transparent,
                                        ),
                                        center = Offset(size.width * 0.12f, size.height * 0.96f),
                                        radius = size.width * 0.56f,
                                    ),
                                )
                                drawRect(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            quoteSecondaryMist,
                                            Color.Transparent,
                                        ),
                                        center = Offset(size.width * 0.90f, size.height * 0.92f),
                                        radius = size.width * 0.50f,
                                    ),
                                )
                                val strokePx = 1.dp.toPx()
                                drawCircle(
                                    color = quoteArcStroke,
                                    radius = size.width * 0.42f,
                                    center = crownCenter,
                                    style = Stroke(width = strokePx),
                                )
                                drawCircle(
                                    color = quoteArcStroke.copy(alpha = quoteArcStroke.alpha * 0.55f),
                                    radius = size.width * 0.64f,
                                    center = crownCenter,
                                    style = Stroke(width = strokePx),
                                )
                            },
                    ) {
                        Text(
                            text = "“",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.Normal,
                            ),
                            color = quoteWatermarkColor,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 28.dp, top = 28.dp),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 216.dp)
                                .padding(start = 24.dp, end = 24.dp, top = 30.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = quoteBadgeContainer,
                                border = BorderStroke(1.dp, quoteBadgeBorder),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = quoteBadgeIconTint,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "${stringResource(R.string.home_daily_quote_label)} #${featuredQuote.quoteNumber}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = quoteBadgeTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Text(
                                text = "“${featuredQuote.quoteText}”",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FrauncesFontFamily,
                                    fontWeight = FontWeight.Normal,
                                ),
                                color = quoteBodyColor,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = quoteAuthorColor.copy(alpha = 0.08f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = featuredQuote.author,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = quoteAuthorColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = quoteAuthorColor,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Upcoming Therapist Care Card
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.home_appointments_section),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .serenePressClickable(
                            pressedScale = 0.96f,
                            clipShape = RoundedCornerShape(50),
                            onClick = {
                                haptics.onSoftTap()
                                onOpenAppointments()
                            },
                        )
                        .padding(horizontal = 10.dp)
                        .testTag("home_appointments_see_all"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    val seeAllTint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
                    Text(
                        text = stringResource(R.string.home_see_all),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = seeAllTint,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = seeAllTint,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = colors.cardSurface,
                border = BorderStroke(0.75.dp, colors.warmBorder),
                shadowElevation = if (colors.isDarkCanvas) 0.dp else 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {}
                    .serenePressClickable(
                        role = Role.Button,
                        pressedScale = 0.98f,
                        clipShape = RoundedCornerShape(28.dp),
                        onClick = {
                            haptics.onSoftTap()
                            onOpenAppointments()
                        },
                    )
                    .testTag("home_upcoming_appointment_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (nextAppointment != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            WarmInitialsAvatar(
                                initials = nextAppointment.doctorName.split(" ").takeLast(2).mapNotNull { it.firstOrNull() }.joinToString(""),
                                colorIndex = nextAppointment.avatarColorIndex,
                                size = 46.dp,
                                drawableRes = R.drawable.lalitha_manoharan_portrait,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = nextAppointment.doctorName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = FrauncesFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${nextAppointment.specialty} • ${nextAppointment.hourLabel}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Therapist calls via video at session time",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.18f else 0.42f),
                                border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.48f)),
                                modifier = Modifier.size(42.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        tint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Text(
                                text = "Schedule a supportive check-in session",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
        SereneStatusBarScrollScrim(
            scrolled = isScrolled,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

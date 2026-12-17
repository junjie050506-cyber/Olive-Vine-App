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
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Videocam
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
import com.example.ui.components.BotanicalFoliageBackdropCanvas
import com.example.ui.components.MindfulnessStreakCard
import com.example.ui.components.OliveVineBrandEmblem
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

@Composable
fun HomeDashboardScreen(
    viewModel: SereneViewModel,
    onStartBreathing: () -> Unit,
    onOpenSoundscapeMixer: () -> Unit,
    onOpenMetrics: () -> Unit,
    onOpenSocialWellbeing: () -> Unit,
    onOpenGratitude: () -> Unit,
    onOpenLogGratitude: () -> Unit,
    onOpenQuoteDetails: () -> Unit,
    onOpenAppointments: () -> Unit,
    onStartVideoCall: () -> Unit,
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
    val mixerState by viewModel.soundscapeMixer.collectAsStateWithLifecycle()
    val displayName by viewModel.displayName.collectAsStateWithLifecycle()
    val userInitials = remember(displayName) { viewModel.initialsFor(displayName) }

    val totalMindfulMinutes = sessions.sumOf { it.durationMinutes }.coerceAtLeast(25)
    val socialScore = viewModel.computeSocialScore(checkIns)
    val latestGratitude = gratitudeList.firstOrNull()
    val nextAppointment = appointments.firstOrNull()
    val featuredQuote = quotes.firstOrNull()

    val listState = rememberLazyListState()
    val isScrolled by remember { derivedStateOf { listState.canScrollBackward } }

    Box(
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
            val greetingPrefix = remember {
                when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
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
                            WarmInitialsAvatar(initials = userInitials, colorIndex = 0, size = 44.dp)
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
            val heroStart = colors.oliveGreen
            val heroEnd = colors.nocturnalPlum
            val heroMid = colors.deepPlum
            val heroHalo = colors.sage
            val heroAccentHalo = colors.lavender
            val heroGold = colors.honeyGold
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = heroStart,
                shadowElevation = 0.dp,
                border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.50f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .serenePressClickable(
                        pressedScale = 0.98f,
                        clipShape = RoundedCornerShape(24.dp),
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
                                listOf(
                                    heroStart,
                                    if (colors.isDarkCanvas) heroMid else colors.oliveGreen.copy(alpha = 0.90f),
                                    heroMid.copy(alpha = 0.88f),
                                    heroEnd,
                                ),
                            ),
                        )
                        .drawBehind {
                            drawCircle(
                                color = heroHalo.copy(alpha = 0.18f),
                                radius = size.minDimension * 0.72f,
                                center = Offset(size.width * 0.92f, size.height * 0.18f),
                            )
                            drawCircle(
                                color = heroAccentHalo.copy(alpha = 0.18f),
                                radius = size.minDimension * 0.50f,
                                center = Offset(size.width * 0.85f, size.height * 0.95f),
                            )
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    listOf(Color.Transparent, heroGold.copy(alpha = 0.45f), Color.Transparent),
                                ),
                                start = Offset(size.width * 0.08f, size.height * 0.98f),
                                end = Offset(size.width * 0.92f, size.height * 0.98f),
                                strokeWidth = 1.dp.toPx(),
                            )
                        },
                ) {
                    OliveVineCornerSprigCanvas(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 2.dp, end = 2.dp)
                            .size(124.dp),
                        leafColor = colors.sage,
                        stemColor = colors.cream,
                        accentColor = colors.honeyGold,
                    )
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
                                    color = colors.cream.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.42f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MusicNote,
                                            contentDescription = null,
                                            tint = colors.honeyGold,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "Guided Breathing • Ambient Sound",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = colors.warmSandText,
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
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.warmSandText,
                        )
                        Text(
                            text = stringResource(R.string.home_soundscape_card_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.warmSandText.copy(alpha = 0.88f),
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                haptics.onConfirm()
                                onStartBreathing()
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.boneWhite,
                                contentColor = colors.oliveGreen,
                            ),
                            border = BorderStroke(1.25.dp, colors.honeyGold.copy(alpha = 0.68f)),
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
                onStartBreathing = onStartBreathing,
                onOpenLogGratitude = onOpenLogGratitude,
                onToggleMindfulPause = { viewModel.toggleTodayMindfulPause() },
            )
        }

        // Ambient Soundscapes Player & Volume Mixer Card
        item {
            HomeAmbientSoundscapeCard(
                mixer = mixerState,
                onTogglePlay = { viewModel.toggleAmbientPlayback() },
                onOpenMixer = onOpenSoundscapeMixer,
            )
        }

        // Quick Wellness Metrics Row (Mindful Minutes + Social Wellbeing Espresso Card)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, colors.warmBorder),
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics(mergeDescendants = true) {}
                        .serenePressClickable(
                            role = Role.Button,
                            pressedScale = 0.97f,
                            clipShape = RoundedCornerShape(24.dp),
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
                            .background(
                                if (colors.isDarkCanvas) {
                                    Brush.verticalGradient(
                                        listOf(colors.sageContainer.copy(alpha = 0.30f), colors.cardSurface),
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        listOf(colors.aquaSage.copy(alpha = 0.24f), colors.cardSurface),
                                    )
                                },
                            )
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (colors.isDarkCanvas) {
                                    colors.sageContainer.copy(alpha = 0.85f)
                                } else {
                                    colors.aquaSage.copy(alpha = 0.58f)
                                },
                                border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.55f)),
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Spa,
                                        contentDescription = null,
                                        tint = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = if (colors.isDarkCanvas) colors.honeyGold else colors.mocha,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "$totalMindfulMinutes min",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(R.string.home_mindful_minutes),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                val socialGlow = colors.sage
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.nocturnalPlum,
                    shadowElevation = 0.dp,
                    border = BorderStroke(
                        width = 1.dp,
                        color = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.54f else 0.40f),
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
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
                        .testTag("home_social_score_card"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .background(
                                Brush.linearGradient(
                                    listOf(colors.nocturnalPlum, colors.deepPlum.copy(alpha = 0.88f)),
                                ),
                            )
                            .drawBehind {
                                drawCircle(
                                    color = socialGlow.copy(alpha = 0.16f),
                                    radius = size.minDimension * 0.65f,
                                    center = Offset(size.width * 0.92f, size.height * 0.15f),
                                )
                            },
                    ) {
                        OliveVineCornerSprigCanvas(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(64.dp),
                            leafColor = colors.sage.copy(alpha = 0.22f),
                            stemColor = colors.honeyGold.copy(alpha = 0.28f),
                            accentColor = colors.honeyGold.copy(alpha = 0.45f),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(colors.honeyGold),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(colors.sage),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(colors.aquaSage),
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = colors.honeyGold,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row {
                                    Text(
                                        text = socialScore.toString(),
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.warmSandText,
                                        modifier = Modifier.alignByBaseline(),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "pts",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.warmSandMuted,
                                        modifier = Modifier.alignByBaseline(),
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.home_social_score),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.warmSandMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Signature Olive & Vine Ornamental Leaf Section Divider
        item {
            OliveVineOrnamentalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
            )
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
                shape = RoundedCornerShape(24.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.warmBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .serenePressClickable(
                        pressedScale = 0.98f,
                        clipShape = RoundedCornerShape(24.dp),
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
                            .background(
                                if (colors.isDarkCanvas) {
                                    Brush.horizontalGradient(
                                        listOf(colors.deepPlum.copy(alpha = 0.24f), colors.cardSurface),
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        listOf(colors.softLilac.copy(alpha = 0.22f), colors.cardSurface),
                                    )
                                },
                            )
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
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(colors.sage, colors.honeyGold),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = latestGratitude?.fullDateLabel ?: "Tuesday, Jun 21, 2026",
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
                            border = BorderStroke(1.25.dp, colors.honeyGold.copy(alpha = 0.72f)),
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

        // Daily Reflection Quote Preview Card (Signature Olive & Vine Arch Frame)
        if (featuredQuote != null) {
            item {
                val archShape = RoundedCornerShape(
                    topStart = 96.dp,
                    topEnd = 96.dp,
                    bottomStart = 24.dp,
                    bottomEnd = 24.dp,
                )
                Surface(
                    shape = archShape,
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.25.dp, colors.honeyGold.copy(alpha = 0.58f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 216.dp)
                        .serenePressClickable(
                            pressedScale = 0.98f,
                            clipShape = archShape,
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
                            .heightIn(min = 216.dp),
                    ) {
                        BotanicalFoliageBackdropCanvas(
                            modifier = Modifier.matchParentSize(),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 216.dp)
                                .padding(start = 24.dp, end = 24.dp, top = 30.dp, bottom = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.nocturnalPlum.copy(alpha = 0.36f),
                                border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.45f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = colors.honeyGold,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "${stringResource(R.string.home_daily_quote_label)} #${featuredQuote.quoteNumber}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.warmSandText,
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
                                color = colors.warmSandText,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = featuredQuote.author,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.honeyGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = colors.honeyGold,
                                    modifier = Modifier.size(16.dp),
                                )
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
                shape = RoundedCornerShape(24.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.warmBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {}
                    .serenePressClickable(
                        role = Role.Button,
                        pressedScale = 0.98f,
                        clipShape = RoundedCornerShape(24.dp),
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
                        .background(
                            if (colors.isDarkCanvas) {
                                Brush.horizontalGradient(
                                    listOf(colors.sageContainer.copy(alpha = 0.22f), colors.cardSurface),
                                )
                            } else {
                                Brush.horizontalGradient(
                                    listOf(colors.aquaSage.copy(alpha = 0.16f), colors.cardSurface),
                                )
                            },
                        )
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
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = colors.oliveGreen,
                            border = BorderStroke(1.25.dp, colors.honeyGold.copy(alpha = 0.72f)),
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .serenePressClickable(
                                    pressedScale = 0.93f,
                                    clipShape = CircleShape,
                                    onClick = {
                                        haptics.onConfirm()
                                        onStartVideoCall()
                                    },
                                )
                                .testTag("home_join_video_call"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Videocam,
                                    contentDescription = "Start consultation call",
                                    tint = colors.boneWhite,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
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

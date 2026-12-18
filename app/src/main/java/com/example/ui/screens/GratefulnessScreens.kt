package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.ThumbUp
import android.content.Intent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
import com.example.data.local.GratitudeEntryEntity
import com.example.ui.SERENE_WEEK_DAYS
import com.example.ui.SereneViewModel
import com.example.ui.components.GratitudeHeartJarCanvasIllustration
import com.example.ui.components.HorizontalWeekStrip
import com.example.ui.components.OliveVineCornerSprigCanvas
import com.example.ui.components.OliveVineOrnamentalDivider
import com.example.ui.components.OliveVineWatercolorWaveHeader
import com.example.ui.components.RollingCounterText
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.components.SerenePullToRefreshBox
import com.example.ui.components.SereneScrollAwareTopDivider
import com.example.ui.components.SereneSnackbarHost
import com.example.ui.components.SereneStatusBarScrollScrim
import com.example.ui.components.SereneTopBar
import com.example.ui.components.serenePressClickable
import androidx.compose.foundation.layout.widthIn
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.utils.LocalSereneHaptics
import com.example.ui.utils.SereneSystemBarsEffect
import com.example.ui.theme.SereneTheme

@Composable
fun GratefulnessHomeScreen(
    viewModel: SereneViewModel,
    onOpenLogGratitude: () -> Unit,
    onOpenQuoteDetails: () -> Unit,
    contentPadding: PaddingValues,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val entries by viewModel.gratitudeEntries.collectAsStateWithLifecycle()
    val selectedDayKey by viewModel.selectedGratitudeDayKey.collectAsStateWithLifecycle()
    val displayName by viewModel.displayName.collectAsStateWithLifecycle()
    val userPhotoUrl by viewModel.userPhotoUrl.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val userInitials = remember(displayName) { viewModel.initialsFor(displayName) }
    var showAllHistory by remember { mutableStateOf(true) }
    var inspectedEntry by remember { mutableStateOf<GratitudeEntryEntity?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()
    val deletedLabel = stringResource(R.string.gratitude_deleted_snackbar)
    val undoLabel = stringResource(R.string.action_undo)

    val selectedDayObj = SERENE_WEEK_DAYS.firstOrNull { it.dateKey == selectedDayKey }
        ?: SERENE_WEEK_DAYS.first()
    val entryForSelectedDay = entries.firstOrNull { it.dateKey == selectedDayKey }
    val highlightedKeys = entries.map { it.dateKey }.toSet()
    val displayedHistory = if (showAllHistory) {
        entries
    } else {
        entries.filter { it.dateKey == selectedDayKey }
    }

    val phoneListState = rememberLazyListState()
    val isPhoneScrolled by remember { derivedStateOf { phoneListState.canScrollBackward } }

    SerenePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = viewModel::refreshAppData,
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
        ) {
        val isTwoPane = maxWidth >= 680.dp

        if (isTwoPane) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = contentPadding.calculateBottomPadding()),
            ) {
                // Left Pane: Warm Alabaster Gratitude Hero + Week Strip
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(colors.canvas)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SereneTopBar(
                        title = stringResource(R.string.gratefulness_title),
                        leadingAvatarInitials = userInitials,
                        leadingAvatarPhotoUrl = userPhotoUrl,
                        onNotificationClick = onOpenQuoteDetails,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalWeekStrip(
                        days = SERENE_WEEK_DAYS,
                        selectedDateKey = selectedDayKey,
                        highlightedDateKeys = highlightedKeys,
                        onSelectDate = { key ->
                            viewModel.selectGratitudeDay(key)
                            showAllHistory = false
                        },
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    val heroArchShape = RoundedCornerShape(
                        topStart = 120.dp,
                        topEnd = 120.dp,
                        bottomStart = 24.dp,
                        bottomEnd = 24.dp,
                    )
                    Surface(
                        shape = heroArchShape,
                        color = colors.cardSurface,
                        border = BorderStroke(1.dp, colors.warmBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.14f else 0.24f),
                                            Color.Transparent,
                                            colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.08f else 0.12f),
                                        ),
                                    ),
                                ),
                        ) {
                            OliveVineCornerSprigCanvas(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(96.dp),
                                leafColor = colors.sage,
                                stemColor = colors.oliveGreen,
                                accentColor = colors.honeyGold,
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 24.dp, end = 24.dp, top = 40.dp, bottom = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.16f else 0.34f),
                                    border = BorderStroke(1.dp, colors.warmBorder.copy(alpha = 0.65f)),
                                ) {
                                    Text(
                                        text = selectedDayObj.fullDateLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.mocha,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                val headlineText = if (entryForSelectedDay != null) {
                                    "Today, I'm grateful for ${entryForSelectedDay.mainGratitude}."
                                } else {
                                    "What warmed your heart on ${selectedDayObj.displayDate}?"
                                }
                                AnimatedContent(
                                    targetState = headlineText,
                                    transitionSpec = {
                                        fadeIn(tween(240)) togetherWith fadeOut(tween(160))
                                    },
                                    label = "gratitude_two_pane_headline",
                                ) { animatedHeadline ->
                                    Text(
                                        text = animatedHeadline,
                                        style = MaterialTheme.typography.displaySmall.copy(
                                            fontFamily = FrauncesFontFamily,
                                            fontWeight = FontWeight.Normal,
                                            lineHeight = 38.sp,
                                        ),
                                        color = colors.textPrimary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.testTag("gratitude_hero_headline"),
                                    )
                                }
                                Spacer(modifier = Modifier.height(24.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = colors.oliveGreen,
                                    shadowElevation = 0.dp,
                                    border = BorderStroke(1.25.dp, colors.honeyGold.copy(alpha = 0.78f)),
                                    modifier = Modifier
                                        .size(56.dp)
                                        .serenePressClickable(
                                            pressedScale = 0.93f,
                                            clipShape = CircleShape,
                                            onClick = {
                                                haptics.onConfirm()
                                                onOpenLogGratitude()
                                            },
                                        )
                                        .testTag("gratitude_add_fab"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = stringResource(R.string.gratefulness_log_title),
                                            tint = colors.boneWhite,
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Right Pane: Daily Quotes Card + Gratitude History
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(colors.softSurface),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
                ) {
                    item {
                        DailyReflectionQuotesBanner(
                            onClick = {
                                haptics.onSoftTap()
                                onOpenQuoteDetails()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(R.string.gratefulness_history),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FrauncesFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.textPrimary,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.cardSurface,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.36f) else colors.warmBorder,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .serenePressClickable(
                                        pressedScale = 0.96f,
                                        clipShape = RoundedCornerShape(50),
                                        onClick = {
                                            haptics.onSegmentSelect()
                                            showAllHistory = !showAllHistory
                                        },
                                    )
                                    .testTag("gratitude_filter_toggle"),
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (showAllHistory) "All Days (${entries.size})" else "${selectedDayObj.displayDate} • Show All",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                                    )
                                }
                            }
                        }
                    }
                    items(displayedHistory, key = { it.id }) { item ->
                        val isLilacAccent = item.id % 2L == 0L
                        val badgeFill = if (isLilacAccent) {
                            colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.20f else 0.44f)
                        } else {
                            colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.20f else 0.42f)
                        }
                        val badgeBorder = if (isLilacAccent) {
                            colors.lavender.copy(alpha = if (colors.isDarkCanvas) 0.38f else 0.56f)
                        } else {
                            colors.sage.copy(alpha = if (colors.isDarkCanvas) 0.38f else 0.56f)
                        }
                        val badgeTint = if (isLilacAccent) {
                            if (colors.isDarkCanvas) colors.lavender else colors.deepPlum
                        } else {
                            if (colors.isDarkCanvas) colors.aquaSage else colors.oliveGreen
                        }
                        SwipeToDeleteGratitudeContainer(
                            item = item,
                            onSwipedDelete = { removedEntry ->
                                haptics.onDestructive()
                                viewModel.deleteGratitude(removedEntry.id)
                                snackbarScope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState.showSnackbar(
                                        message = deletedLabel,
                                        actionLabel = undoLabel,
                                        duration = SnackbarDuration.Short,
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        haptics.onConfirm()
                                        viewModel.restoreGratitude(removedEntry)
                                    }
                                }
                            },
                            modifier = Modifier
                                .animateItem()
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                        ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.cardSurface,
                            border = BorderStroke(1.dp, colors.warmBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .serenePressClickable(
                                    pressedScale = 0.98f,
                                    clipShape = RoundedCornerShape(16.dp),
                                    onClick = {
                                        haptics.onSoftTap()
                                        inspectedEntry = item
                                    },
                                ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(badgeFill)
                                            .border(1.dp, badgeBorder, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.VolunteerActivism,
                                            contentDescription = null,
                                            tint = badgeTint,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Text(
                                        text = "I'm grateful for ${item.mainGratitude}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = FrauncesFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(start = 8.dp),
                                ) {
                                    Text(
                                        text = item.displayDate,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.textSecondary,
                                    )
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
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
            LazyColumn(
                state = phoneListState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .statusBarsPadding(),
                contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 32.dp),
            ) {
        // Warm Cream Upper Header with Signature Olive & Vine Arch Hero Card & Olive Green '+' Action Button
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.canvas),
            ) {
                OliveVineWatercolorWaveHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .align(Alignment.TopCenter),
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SereneTopBar(
                        title = stringResource(R.string.gratefulness_title),
                        leadingAvatarInitials = userInitials,
                        leadingAvatarPhotoUrl = userPhotoUrl,
                        onNotificationClick = onOpenQuoteDetails,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    HorizontalWeekStrip(
                        days = SERENE_WEEK_DAYS,
                        selectedDateKey = selectedDayKey,
                        highlightedDateKeys = highlightedKeys,
                        onSelectDate = { key ->
                            viewModel.selectGratitudeDay(key)
                            showAllHistory = false
                        },
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Signature Olive & Vine Arched Hero Card in Pure Bone White with 1.dp Warm Stone Border
                    val heroArchShape = RoundedCornerShape(
                        topStart = 120.dp,
                        topEnd = 120.dp,
                        bottomStart = 24.dp,
                        bottomEnd = 24.dp,
                    )
                    Surface(
                        shape = heroArchShape,
                        color = colors.cardSurface,
                        border = BorderStroke(1.dp, colors.warmBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.14f else 0.24f),
                                            Color.Transparent,
                                            colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.08f else 0.12f),
                                        ),
                                    ),
                                ),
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
                                    .padding(start = 24.dp, end = 24.dp, top = 36.dp, bottom = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.16f else 0.34f),
                                    border = BorderStroke(1.dp, colors.warmBorder.copy(alpha = 0.65f)),
                                ) {
                                    Text(
                                        text = selectedDayObj.fullDateLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.mocha,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                val headlineText = if (entryForSelectedDay != null) {
                                    "Today, I'm grateful for ${entryForSelectedDay.mainGratitude}."
                                } else {
                                    "What warmed your heart on ${selectedDayObj.displayDate}?"
                                }

                                AnimatedContent(
                                    targetState = headlineText,
                                    transitionSpec = {
                                        fadeIn(tween(240)) togetherWith fadeOut(tween(160))
                                    },
                                    label = "gratitude_phone_headline",
                                ) { animatedHeadline ->
                                    Text(
                                        text = animatedHeadline,
                                        style = MaterialTheme.typography.displaySmall.copy(
                                            fontFamily = FrauncesFontFamily,
                                            fontWeight = FontWeight.Normal,
                                            lineHeight = 38.sp,
                                        ),
                                        color = colors.textPrimary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.testTag("gratitude_hero_headline"),
                                    )
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Surface(
                                    shape = CircleShape,
                                    color = colors.oliveGreen,
                                    shadowElevation = 0.dp,
                                    border = BorderStroke(1.25.dp, colors.honeyGold.copy(alpha = 0.78f)),
                                    modifier = Modifier
                                        .size(56.dp)
                                        .serenePressClickable(
                                            pressedScale = 0.93f,
                                            clipShape = CircleShape,
                                            onClick = {
                                                haptics.onConfirm()
                                                onOpenLogGratitude()
                                            },
                                        )
                                        .testTag("gratitude_add_fab"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = stringResource(R.string.gratefulness_log_title),
                                            tint = colors.boneWhite,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    OliveVineOrnamentalDivider(
                        modifier = Modifier.padding(horizontal = 36.dp),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }

        // Daily Reflection Quotes Quick Entry Card
        item {
            DailyReflectionQuotesBanner(
                onClick = {
                    haptics.onSoftTap()
                    onOpenQuoteDetails()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            )
        }

        // Gratitude History Header + Filter Pill
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.gratefulness_history),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.textPrimary,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.cardSurface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.36f) else colors.warmBorder,
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .serenePressClickable(
                            pressedScale = 0.96f,
                            clipShape = RoundedCornerShape(50),
                            onClick = {
                                haptics.onSegmentSelect()
                                showAllHistory = !showAllHistory
                            },
                        )
                        .testTag("gratitude_filter_toggle"),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (showAllHistory) "All Days (${entries.size})" else "${selectedDayObj.displayDate} • Show All",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                        )
                    }
                }
            }
        }

        if (displayedHistory.isEmpty()) {
            item(key = "gratitude_empty_state") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, colors.warmBorder),
                    modifier = Modifier
                        .animateItem()
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        if (colors.isDarkCanvas) {
                                            colors.softSurface.copy(alpha = 0.42f)
                                        } else {
                                            colors.aquaSage.copy(alpha = 0.22f)
                                        },
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(
                                    colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.18f else 0.44f),
                                )
                                .border(
                                    width = 1.dp,
                                    color = colors.honeyGold.copy(alpha = 0.50f),
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VolunteerActivism,
                                contentDescription = null,
                                tint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        OliveVineOrnamentalDivider(
                            modifier = Modifier
                                .widthIn(max = 180.dp)
                                .padding(vertical = 2.dp),
                        )
                        Text(
                            text = "No gratitude logged for ${selectedDayObj.displayDate} yet.",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.Normal,
                            ),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Tap the + button above to add a warm moment to your jar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(max = 320.dp),
                        )
                    }
                    }
                }
            }
        } else {
            items(displayedHistory, key = { it.id }) { item ->
                val isLilacAccent = item.id % 2L == 0L
                val badgeFill = if (isLilacAccent) {
                    colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.20f else 0.44f)
                } else {
                    colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.20f else 0.42f)
                }
                val badgeBorder = if (isLilacAccent) {
                    colors.lavender.copy(alpha = if (colors.isDarkCanvas) 0.38f else 0.56f)
                } else {
                    colors.sage.copy(alpha = if (colors.isDarkCanvas) 0.38f else 0.56f)
                }
                val badgeTint = if (isLilacAccent) {
                    if (colors.isDarkCanvas) colors.lavender else colors.deepPlum
                } else {
                    if (colors.isDarkCanvas) colors.aquaSage else colors.oliveGreen
                }
                SwipeToDeleteGratitudeContainer(
                    item = item,
                    onSwipedDelete = { removedEntry ->
                        haptics.onDestructive()
                        viewModel.deleteGratitude(removedEntry.id)
                        snackbarScope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val result = snackbarHostState.showSnackbar(
                                message = deletedLabel,
                                actionLabel = undoLabel,
                                duration = SnackbarDuration.Short,
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                haptics.onConfirm()
                                viewModel.restoreGratitude(removedEntry)
                            }
                        }
                    },
                    modifier = Modifier
                        .animateItem()
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, colors.warmBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .serenePressClickable(
                            pressedScale = 0.98f,
                            clipShape = RoundedCornerShape(16.dp),
                            onClick = {
                                haptics.onSoftTap()
                                inspectedEntry = item
                            },
                        )
                        .testTag("gratitude_history_item_${item.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(badgeFill)
                                    .border(1.dp, badgeBorder, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VolunteerActivism,
                                    contentDescription = null,
                                    tint = badgeTint,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Text(
                                text = "I'm grateful for ${item.mainGratitude}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = FrauncesFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(start = 8.dp),
                        ) {
                            Text(
                                text = item.displayDate,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.textSecondary,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                }
            }
        }
        }
            SereneStatusBarScrollScrim(
                scrolled = isPhoneScrolled,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
        }

        SereneSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = contentPadding.calculateBottomPadding() + 4.dp),
        )
        }
    }

    inspectedEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { inspectedEntry = null },
            containerColor = colors.cardSurface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(28.dp),
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = entry.fullDateLabel,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.textPrimary,
                    )
                    OliveVineOrnamentalDivider()
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    GratitudeDetailBlock("Today, I'm grateful for", entry.mainGratitude)
                    GratitudeDetailBlock("Small thing I appreciate", entry.smallAppreciation)
                    GratitudeDetailBlock("I'm thankful for", entry.thankfulFor)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        haptics.onDestructive()
                        val removedEntry = entry
                        inspectedEntry = null
                        viewModel.deleteGratitude(removedEntry.id)
                        snackbarScope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val result = snackbarHostState.showSnackbar(
                                message = deletedLabel,
                                actionLabel = undoLabel,
                                duration = SnackbarDuration.Short,
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                haptics.onConfirm()
                                viewModel.restoreGratitude(removedEntry)
                            }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gratitude_delete_entry_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = if (colors.isDarkCanvas) colors.lavender else colors.deepPlum,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        haptics.onSoftTap()
                        inspectedEntry = null
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.oliveGreen,
                        contentColor = colors.boneWhite,
                    ),
                    border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.72f)),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = "Close",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDeleteGratitudeContainer(
    item: GratitudeEntryEntity,
    onSwipedDelete: (GratitudeEntryEntity) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = SereneTheme.colors
    val currentItem by rememberUpdatedState(item)
    val currentOnSwipedDelete by rememberUpdatedState(onSwipedDelete)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { targetValue ->
            if (targetValue == SwipeToDismissBoxValue.EndToStart) {
                currentOnSwipedDelete(currentItem)
                true
            } else {
                false
            }
        },
        positionalThreshold = { totalDistance -> totalDistance * 0.38f },
    )
    LaunchedEffect(item.id) {
        if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        modifier = modifier,
        backgroundContent = {
            val isTriggered = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart
            val bgColor by animateColorAsState(
                targetValue = if (isTriggered) colors.deepPlum else colors.deepPlum.copy(alpha = 0.64f),
                animationSpec = tween(180),
                label = "gratitude_swipe_bg_${item.id}",
            )
            val iconScale by animateFloatAsState(
                targetValue = if (isTriggered) 1.18f else 0.90f,
                animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium),
                label = "gratitude_swipe_icon_${item.id}",
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.cream,
                    )
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = colors.honeyGold,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            },
                    )
                }
            }
        },
        content = { content() },
    )
}

@Composable
private fun GratitudeDetailBlock(label: String, value: String) {
    val colors = SereneTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .width(2.5.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.verticalGradient(
                        listOf(colors.sage, colors.honeyGold),
                    ),
                ),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FrauncesFontFamily,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 24.sp,
                ),
                color = colors.textPrimary,
            )
        }
    }
}

@Composable
fun LogGratitudeScreen(
    viewModel: SereneViewModel,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    var mainGratitude by remember { mutableStateOf("") }
    var smallAppreciation by remember { mutableStateOf("") }
    var thankfulFor by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val logScrollState = rememberScrollState()
    val isLogScrolled by remember { derivedStateOf { logScrollState.canScrollBackward } }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isCompactHeight = maxHeight < 640.dp
        val waveHeight = if (isCompactHeight) 150.dp else 200.dp
        val jarSize = if (isCompactHeight) 128.dp else 168.dp

        OliveVineWatercolorWaveHeader(
            modifier = Modifier
                .fillMaxWidth()
                .height(waveHeight)
                .align(Alignment.TopCenter),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SereneTopBar(
                title = stringResource(R.string.gratefulness_log_title),
                onBack = onBack,
            )
            SereneScrollAwareTopDivider(scrolled = isLogScrolled)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(logScrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 12.dp))

                // Bespoke Canvas Botanical Glass Jar Filled with Floating Hearts
                GratitudeHeartJarCanvasIllustration(
                    modifier = Modifier.size(jarSize),
                )

                Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 12.dp))

                OliveVineOrnamentalDivider(
                    modifier = Modifier.padding(horizontal = 52.dp),
                )

                Spacer(modifier = Modifier.height(if (isCompactHeight) 12.dp else 16.dp))

                // Editorial Pure Bone White Journal Card (24.dp Olive & Vine card radius) with Subtle Soft Lilac Wash
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(1.dp, colors.warmBorder),
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.12f else 0.22f),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    ) {
                        OliveVineCornerSprigCanvas(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(76.dp),
                            leafColor = colors.sage,
                            stemColor = colors.oliveGreen,
                            accentColor = colors.honeyGold,
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            GratitudePillField(
                                label = stringResource(R.string.gratefulness_field_1),
                                placeholder = stringResource(R.string.gratefulness_hint_1),
                                value = mainGratitude,
                                onValueChange = { mainGratitude = it },
                                testTag = "gratitude_input_main",
                            )
                            GratitudePillField(
                                label = stringResource(R.string.gratefulness_field_2),
                                placeholder = stringResource(R.string.gratefulness_hint_2),
                                value = smallAppreciation,
                                onValueChange = { smallAppreciation = it },
                                testTag = "gratitude_input_small",
                            )
                            GratitudePillField(
                                label = stringResource(R.string.gratefulness_field_3),
                                placeholder = stringResource(R.string.gratefulness_hint_3),
                                value = thankfulFor,
                                onValueChange = { thankfulFor = it },
                                testTag = "gratitude_input_thankful",
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Bottom Centered 56.dp Olive Green '+' Save Button with Honey Gold hairline trim (8.dp grid)
                Surface(
                    shape = CircleShape,
                    color = colors.oliveGreen,
                    shadowElevation = if (colors.isDarkCanvas) 2.dp else 4.dp,
                    border = BorderStroke(1.5.dp, colors.honeyGold.copy(alpha = 0.88f)),
                    modifier = Modifier
                        .size(56.dp)
                        .serenePressClickable(
                            enabled = !isSaving,
                            role = Role.Button,
                            pressedScale = 0.93f,
                            clipShape = CircleShape,
                            onClick = {
                                if (isSaving) return@serenePressClickable
                                isSaving = true
                                haptics.onConfirm()
                                viewModel.logGratitude(
                                    mainGratitude = mainGratitude,
                                    smallAppreciation = smallAppreciation,
                                    thankfulFor = thankfulFor,
                                    onSaved = onBack,
                                )
                            },
                        )
                        .testTag("log_gratitude_save_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(colors.oliveGreen, colors.deepPlum.copy(alpha = 0.65f)),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Save gratitude entry",
                            tint = colors.boneWhite,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun GratitudePillField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    testTag: String,
) {
    val colors = SereneTheme.colors
    var isFocused by remember { mutableStateOf(false) }
    val hasText = value.isNotBlank()
    val pillBorderColor by animateColorAsState(
        targetValue = when {
            isFocused && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.85f)
            isFocused -> colors.oliveGreen
            hasText && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.60f)
            hasText -> colors.oliveGreen.copy(alpha = 0.62f)
            else -> colors.warmBorder
        },
        animationSpec = tween(220),
        label = "gratitude_pill_border_$testTag",
    )
    val pillBgColor by animateColorAsState(
        targetValue = when {
            isFocused && colors.isDarkCanvas -> colors.softSurface
            isFocused -> colors.cardSurface
            else -> colors.canvas
        },
        animationSpec = tween(220),
        label = "gratitude_pill_bg_$testTag",
    )
    val iconTint by animateColorAsState(
        targetValue = when {
            (isFocused || hasText) && colors.isDarkCanvas -> colors.honeyGold
            isFocused || hasText -> colors.oliveGreen
            else -> colors.textSecondary
        },
        animationSpec = tween(220),
        label = "gratitude_pill_icon_$testTag",
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (isFocused) {
                if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep
            } else {
                colors.textSecondary
            },
            textAlign = TextAlign.Center,
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = pillBgColor,
            border = BorderStroke(
                width = when {
                    isFocused -> 1.5.dp
                    hasText -> 1.25.dp
                    else -> 1.dp
                },
                color = pillBorderColor,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Optical balance spacer matching the trailing 18dp edit icon so text stays dead-center
                Spacer(modifier = Modifier.size(18.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FrauncesFontFamily,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 28.sp,
                            textAlign = TextAlign.Center,
                        ),
                        cursorBrush = SolidColor(if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused }
                            .testTag(testTag),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                                if (value.isEmpty()) {
                                    Text(
                                        text = placeholder,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = FrauncesFontFamily,
                                            color = colors.textSubtle,
                                            fontWeight = FontWeight.Normal,
                                            lineHeight = 28.sp,
                                        ),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                inner()
                            }
                        },
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun QuoteDetailsScreen(
    viewModel: SereneViewModel,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val colors = SereneTheme.colors
    val context = LocalContext.current
    val quoteHaptics = LocalSereneHaptics.current
    val shareChooserTitle = stringResource(R.string.quote_share_chooser_title)
    val quotes by viewModel.reflectionQuotes.collectAsStateWithLifecycle()
    val activeIndex by viewModel.activeQuoteIndex.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isQuoteGenerating.collectAsStateWithLifecycle()
    var sharedToast by remember { mutableStateOf(false) }

    val safeIndex = if (quotes.isEmpty()) 0 else activeIndex.coerceIn(0, quotes.lastIndex)
    val activeQuote = quotes.getOrNull(safeIndex)

    // Match status bar icons to light sunlit linen vs. dark nocturnal twilight
    SereneSystemBarsEffect(useDarkIcons = !colors.isDarkCanvas)

    val bgTop = if (colors.isDarkCanvas) colors.nocturnalPlum else colors.boneWhite
    val bgMid = if (colors.isDarkCanvas) colors.espressoSurface else colors.cream
    val bgBottom = if (colors.isDarkCanvas) colors.espressoDark else colors.softSurface
    val crownGlow = if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.20f) else colors.honeyGold.copy(alpha = 0.26f)
    val leftMist = if (colors.isDarkCanvas) colors.lavender.copy(alpha = 0.16f) else colors.softLilac.copy(alpha = 0.42f)
    val rightMist = if (colors.isDarkCanvas) colors.aquaSage.copy(alpha = 0.12f) else colors.aquaSage.copy(alpha = 0.24f)
    val ringStroke = if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.16f) else colors.honeyGold.copy(alpha = 0.28f)
    val navButtonSurface = if (colors.isDarkCanvas) colors.espressoSurface.copy(alpha = 0.88f) else colors.cardSurface.copy(alpha = 0.94f)
    val navButtonBorder = if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.34f) else colors.warmBorder
    val navIconTint = if (colors.isDarkCanvas) colors.warmSandText else colors.oliveGreen
    val titleTextColor = if (colors.isDarkCanvas) colors.warmSandText else colors.textPrimary
    val badgeBg = if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.14f) else colors.oliveGreen.copy(alpha = 0.10f)
    val badgeBorder = if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.36f) else colors.oliveGreen.copy(alpha = 0.24f)
    val badgeTextColor = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
    val quoteTextColor = if (colors.isDarkCanvas) colors.warmSandText else colors.textPrimary
    val authorTextColor = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
    val pillBg = if (colors.isDarkCanvas) colors.espressoSurface.copy(alpha = 0.84f) else colors.cardSurface.copy(alpha = 0.92f)
    val pillBorder = if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.28f) else colors.warmBorder
    val pillTextColor = if (colors.isDarkCanvas) colors.warmSandText else colors.textPrimary
    val statsTintColor = if (colors.isDarkCanvas) colors.warmSandText.copy(alpha = 0.92f) else colors.textSecondary
    val accentTint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed sunlit editorial sanctuary backdrop (light) / velvety nocturnal twilight (dark)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to bgTop,
                        0.48f to bgMid,
                        1.0f to bgBottom,
                    ),
                ),
            )
            val sunCenter = Offset(size.width * 0.5f, size.height * 0.26f)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(crownGlow, Color.Transparent),
                    center = sunCenter,
                    radius = size.width * 0.86f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(leftMist, Color.Transparent),
                    center = Offset(size.width * 0.10f, size.height * 0.72f),
                    radius = size.width * 0.72f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(rightMist, Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.20f),
                    radius = size.width * 0.62f,
                ),
            )
            val strokePx = 1.dp.toPx()
            drawCircle(
                color = ringStroke,
                radius = size.width * 0.44f,
                center = sunCenter,
                style = Stroke(width = strokePx),
            )
            drawCircle(
                color = ringStroke.copy(alpha = ringStroke.alpha * 0.55f),
                radius = size.width * 0.68f,
                center = sunCenter,
                style = Stroke(width = strokePx),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar: Back, Quote Details, + Generate Reflection
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = {
                        quoteHaptics.onSoftTap()
                        onBack()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("quote_back_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = navButtonSurface,
                        border = BorderStroke(1.dp, navButtonBorder),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = stringResource(R.string.action_back),
                                tint = navIconTint,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.quote_details_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = titleTextColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                )

                IconButton(
                    onClick = {
                        quoteHaptics.onConfirm()
                        viewModel.generateNewReflectionQuote()
                    },
                    enabled = !isGenerating,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("quote_generate_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = navButtonSurface,
                        border = BorderStroke(1.dp, navButtonBorder),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedContent(
                                targetState = isGenerating,
                                transitionSpec = {
                                    (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                                        scaleIn(initialScale = 0.86f, animationSpec = tween(200))) togetherWith
                                        fadeOut(tween(150, easing = FastOutSlowInEasing))
                                },
                                label = "quote_generate_icon",
                            ) { generating ->
                                if (generating) {
                                    CircularProgressIndicator(
                                        color = accentTint,
                                        trackColor = accentTint.copy(alpha = 0.20f),
                                        strokeWidth = 2.2.dp,
                                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                                        modifier = Modifier.size(18.dp),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(R.string.quote_new_reflection),
                                        tint = navIconTint,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Center Quote Display (horizontal swipe between quotes + double-tap heart burst to Love)
            val quoteScope = rememberCoroutineScope()
            val swipeOffsetX = remember { Animatable(0f) }
            var lastSlideDirection by remember { mutableIntStateOf(1) }
            val heartBurstProgress = remember { Animatable(1f) }
            var heartBurstNonce by remember { mutableIntStateOf(0) }
            LaunchedEffect(heartBurstNonce) {
                if (heartBurstNonce > 0) {
                    heartBurstProgress.snapTo(0f)
                    heartBurstProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(quotes.size, safeIndex, activeQuote?.id, activeQuote?.isLoved) {
                        detectTapGestures(
                            onDoubleTap = {
                                heartBurstNonce += 1
                                quoteHaptics.onCelebration()
                                activeQuote?.let { quote ->
                                    if (!quote.isLoved) {
                                        viewModel.toggleQuoteLove(quote)
                                    }
                                }
                            },
                        )
                    }
                    .pointerInput(quotes.size, safeIndex) {
                        if (quotes.size <= 1) return@pointerInput
                        var totalDrag = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { totalDrag = 0f },
                            onHorizontalDrag = { _, dragAmount ->
                                totalDrag += dragAmount
                                quoteScope.launch {
                                    swipeOffsetX.snapTo((totalDrag * 0.42f).coerceIn(-120f, 120f))
                                }
                            },
                            onDragCancel = {
                                quoteScope.launch {
                                    swipeOffsetX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium))
                                }
                            },
                            onDragEnd = {
                                val threshold = 76f
                                when {
                                    totalDrag <= -threshold -> {
                                        lastSlideDirection = 1
                                        quoteHaptics.onSegmentSelect()
                                        viewModel.selectQuoteIndex((safeIndex + 1) % quotes.size)
                                    }
                                    totalDrag >= threshold -> {
                                        lastSlideDirection = -1
                                        quoteHaptics.onSegmentSelect()
                                        val prev = if (safeIndex == 0) quotes.lastIndex else safeIndex - 1
                                        viewModel.selectQuoteIndex(prev)
                                    }
                                }
                                quoteScope.launch {
                                    swipeOffsetX.animateTo(0f, spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessMedium))
                                }
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 28.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                AnimatedContent(
                    targetState = activeQuote?.id ?: safeIndex.toLong(),
                    transitionSpec = {
                        val dir = lastSlideDirection
                        (slideInHorizontally(
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                            initialOffsetX = { width -> dir * (width / 3) },
                        ) + fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                            scaleIn(
                                initialScale = 0.96f,
                                animationSpec = tween(260, easing = FastOutSlowInEasing),
                            )).togetherWith(
                            slideOutHorizontally(
                                animationSpec = tween(200, easing = FastOutSlowInEasing),
                                targetOffsetX = { width -> -dir * (width / 3) },
                            ) + fadeOut(tween(180, easing = FastOutSlowInEasing)),
                        )
                    },
                    modifier = Modifier.graphicsLayer {
                        translationX = swipeOffsetX.value
                        rotationZ = (swipeOffsetX.value / 48f).coerceIn(-2.5f, 2.5f)
                    },
                    label = "quote_sanctuary_crossfade",
                ) { _ ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = badgeBg,
                            border = BorderStroke(1.dp, badgeBorder),
                        ) {
                            Text(
                                text = "#${activeQuote?.quoteNumber ?: 99}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                    letterSpacing = 1.sp,
                                ),
                                color = badgeTextColor,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                            )
                        }

                        // Minimal editorial gold-hairline & diamond rule
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth(0.56f)
                                .height(10.dp),
                        ) {
                            val cy = size.height / 2f
                            val cx = size.width / 2f
                            val gap = 12.dp.toPx()
                            val lineColor = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.55f else 0.72f)
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, lineColor),
                                    startX = 0f,
                                    endX = (cx - gap).coerceAtLeast(0f),
                                ),
                                start = Offset(0f, cy),
                                end = Offset((cx - gap).coerceAtLeast(0f), cy),
                                strokeWidth = 1.dp.toPx(),
                            )
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(lineColor, Color.Transparent),
                                    startX = (cx + gap).coerceAtMost(size.width),
                                    endX = size.width,
                                ),
                                start = Offset((cx + gap).coerceAtMost(size.width), cy),
                                end = Offset(size.width, cy),
                                strokeWidth = 1.dp.toPx(),
                            )
                            val r = 3.5.dp.toPx()
                            val diamond = Path().apply {
                                moveTo(cx, cy - r)
                                lineTo(cx + r, cy)
                                lineTo(cx, cy + r)
                                lineTo(cx - r, cy)
                                close()
                            }
                            drawPath(path = diamond, color = colors.honeyGold)
                        }

                        Text(
                            text = "“${activeQuote?.quoteText ?: "Stillness is the quiet courage to meet each hour without losing your center."}”",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 24.sp,
                                lineHeight = 35.sp,
                            ),
                            color = quoteTextColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("quote_body_text"),
                        )

                        Text(
                            text = activeQuote?.author ?: "Olive & Vine Daily Reflection",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = authorTextColor,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Engagement Counters Pill with rolling odometer animations
                Surface(
                    shape = RoundedCornerShape(50),
                    color = pillBg,
                    border = BorderStroke(1.dp, pillBorder),
                    modifier = Modifier.semantics(mergeDescendants = true) {},
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        QuoteStatMini(
                            icon = Icons.Outlined.FavoriteBorder,
                            count = activeQuote?.loveCount ?: 125,
                            suffix = " love",
                            tintColor = statsTintColor,
                        )
                        QuoteStatMini(
                            icon = Icons.Outlined.ThumbUp,
                            count = activeQuote?.likeCount ?: 99,
                            suffix = " likes",
                            tintColor = statsTintColor,
                        )
                        QuoteStatMini(
                            icon = Icons.Outlined.Share,
                            count = activeQuote?.shareCount ?: 7,
                            suffix = " share",
                            tintColor = statsTintColor,
                        )
                    }
                }

                // Switch between saved quotes (48dp accessible touch height)
                if (quotes.size > 1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = pillBg,
                            border = BorderStroke(1.dp, pillBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .serenePressClickable(
                                    pressedScale = 0.95f,
                                    clipShape = RoundedCornerShape(50),
                                    onClick = {
                                        lastSlideDirection = -1
                                        quoteHaptics.onSegmentSelect()
                                        val prev = if (safeIndex == 0) quotes.lastIndex else safeIndex - 1
                                        viewModel.selectQuoteIndex(prev)
                                    },
                                )
                                .testTag("quote_prev_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = null,
                                    tint = accentTint,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Prev",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = pillTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = pillBg,
                            border = BorderStroke(1.dp, pillBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .serenePressClickable(
                                    pressedScale = 0.95f,
                                    clipShape = RoundedCornerShape(50),
                                    onClick = {
                                        lastSlideDirection = 1
                                        quoteHaptics.onSegmentSelect()
                                        val next = (safeIndex + 1) % quotes.size
                                        viewModel.selectQuoteIndex(next)
                                    },
                                )
                                .testTag("quote_next_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Next",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = pillTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = accentTint,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                if (sharedToast) {
                    Text(
                        text = "Reflection shared to your mindfulness log",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentTint,
                    )
                }
            }

            // Double-tap Heart Burst Celebration Overlay
            val burst = heartBurstProgress.value
            if (burst < 0.99f) {
                val burstAlpha = (if (burst < 0.25f) burst / 0.25f else (1f - burst) / 0.75f).coerceIn(0f, 1f)
                val burstScale = 0.55f + 0.72f * (1f - (1f - burst) * (1f - burst))
                Box(
                    modifier = Modifier.size(140.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val r = size.minDimension * (0.28f + 0.22f * burst)
                        drawCircle(
                            color = colors.honeyGold.copy(alpha = 0.55f * burstAlpha),
                            radius = r,
                            style = Stroke(width = (2.5f * burstAlpha + 0.5f).dp.toPx()),
                        )
                        for (i in 0 until 8) {
                            val angle = (i * 45.0) * PI / 180.0
                            val dist = size.minDimension * (0.22f + 0.28f * burst)
                            drawCircle(
                                color = if (i % 2 == 0) colors.honeyGold.copy(alpha = 0.85f * burstAlpha) else colors.lavender.copy(alpha = 0.85f * burstAlpha),
                                radius = (3.2f * burstAlpha + 0.5f).dp.toPx(),
                                center = Offset(
                                    x = center.x + (dist * cos(angle)).toFloat(),
                                    y = center.y + (dist * sin(angle)).toFloat(),
                                ),
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = colors.honeyGold.copy(alpha = burstAlpha),
                        modifier = Modifier
                            .size(64.dp)
                            .graphicsLayer {
                                scaleX = burstScale
                                scaleY = burstScale
                            },
                    )
                }
            }
            }

            // Curved Bone White Bottom Dock with Honey Gold Crest Trim, Share, Central 64.dp Heart Button, and Like Button
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    val edgeY = 56.dp.toPx().coerceAtMost(h * 0.45f)
                    val crestY = 14.dp.toPx().coerceAtMost(h * 0.14f)
                    val curve = Path().apply {
                        moveTo(0f, edgeY)
                        quadraticTo(w * 0.5f, crestY, w, edgeY)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(curve, color = colors.cardSurface)

                    val crestStroke = Path().apply {
                        moveTo(0f, edgeY)
                        quadraticTo(w * 0.5f, crestY, w, edgeY)
                    }
                    drawPath(
                        path = crestStroke,
                        color = colors.honeyGold.copy(alpha = 0.65f),
                        style = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                // Prominent Central 64.dp Olive Green / Deep Plum Heart Button resting cleanly at the curve crest (8.dp grid)
                val isLoved = activeQuote?.isLoved == true
                val loveBg by animateColorAsState(
                    targetValue = if (isLoved) colors.deepPlum else colors.oliveGreen,
                    animationSpec = tween(220),
                    label = "quote_love_bg",
                )
                val loveIconTint by animateColorAsState(
                    targetValue = if (isLoved) colors.honeyGold else colors.boneWhite,
                    animationSpec = tween(220),
                    label = "quote_love_tint",
                )
                Surface(
                    shape = CircleShape,
                    color = loveBg,
                    shadowElevation = 0.dp,
                    border = BorderStroke(2.5.dp, colors.honeyGold.copy(alpha = 0.80f)),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 4.dp)
                        .size(64.dp)
                        .semantics {
                            selected = isLoved
                            stateDescription = if (isLoved) "Loved" else "Not loved"
                        }
                        .serenePressClickable(
                            role = Role.Button,
                            pressedScale = 0.93f,
                            clipShape = CircleShape,
                            onClick = {
                                if (!isLoved) quoteHaptics.onConfirm() else quoteHaptics.onToggle(false)
                                activeQuote?.let { viewModel.toggleQuoteLove(it) }
                            },
                        )
                        .testTag("quote_love_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AnimatedContent(
                            targetState = isLoved,
                            transitionSpec = {
                                (scaleIn(spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium), initialScale = 0.45f) + fadeIn(tween(160)))
                                    .togetherWith(scaleOut(tween(120), targetScale = 0.65f) + fadeOut(tween(120)))
                            },
                            label = "quote_love_icon_bounce",
                        ) { loved ->
                            Icon(
                                imageVector = if (loved) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Love quote",
                                tint = loveIconTint,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .navigationBarsPadding()
                        .padding(start = 32.dp, end = 32.dp, top = 56.dp, bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Share Button (56.dp 8.dp-grid sibling)
                    Surface(
                        shape = CircleShape,
                        color = colors.canvas,
                        border = BorderStroke(1.dp, colors.warmBorder),
                        modifier = Modifier
                            .size(56.dp)
                            .serenePressClickable(
                                role = Role.Button,
                                pressedScale = 0.93f,
                                clipShape = CircleShape,
                                onClick = {
                                    quoteHaptics.onSoftTap()
                                    activeQuote?.let { quote ->
                                        viewModel.incrementQuoteShare(quote)
                                        sharedToast = true
                                        val shareBody = "“${quote.quoteText}” — ${quote.author}\n\nShared from Olive & Vine"
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareBody)
                                        }
                                        runCatching {
                                            context.startActivity(Intent.createChooser(sendIntent, shareChooserTitle))
                                        }
                                    }
                                },
                            )
                            .testTag("quote_share_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share quote",
                                tint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    // Like Button (56.dp 8.dp-grid sibling)
                    val isLiked = activeQuote?.isLiked == true
                    val likeBg by animateColorAsState(
                        targetValue = if (isLiked) colors.oliveGreen else colors.canvas,
                        animationSpec = tween(220),
                        label = "quote_like_bg",
                    )
                    val likeBorder by animateColorAsState(
                        targetValue = if (isLiked) colors.honeyGold.copy(alpha = 0.75f) else colors.warmBorder,
                        animationSpec = tween(220),
                        label = "quote_like_border",
                    )
                    val likeTint by animateColorAsState(
                        targetValue = if (isLiked) {
                            colors.boneWhite
                        } else if (colors.isDarkCanvas) {
                            colors.honeyGold
                        } else {
                            colors.oliveGreen
                        },
                        animationSpec = tween(220),
                        label = "quote_like_tint",
                    )
                    Surface(
                        shape = CircleShape,
                        color = likeBg,
                        border = BorderStroke(width = 1.dp, color = likeBorder),
                        modifier = Modifier
                            .size(56.dp)
                            .semantics {
                                selected = isLiked
                                stateDescription = if (isLiked) "Liked" else "Not liked"
                            }
                            .serenePressClickable(
                                role = Role.Button,
                                pressedScale = 0.93f,
                                clipShape = CircleShape,
                                onClick = {
                                    quoteHaptics.onToggle(isOn = !isLiked)
                                    activeQuote?.let { viewModel.toggleQuoteLike(it) }
                                },
                            )
                            .testTag("quote_like_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedContent(
                                targetState = isLiked,
                                transitionSpec = {
                                    (scaleIn(spring(dampingRatio = 0.44f, stiffness = Spring.StiffnessMedium), initialScale = 0.48f) + fadeIn(tween(150)))
                                        .togetherWith(scaleOut(tween(120), targetScale = 0.65f) + fadeOut(tween(120)))
                                },
                                label = "quote_like_icon_bounce",
                            ) { liked ->
                                Icon(
                                    imageVector = if (liked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                                    contentDescription = "Like quote",
                                    tint = likeTint,
                                    modifier = Modifier.size(22.dp),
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
private fun QuoteStatMini(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    suffix: String,
    tintColor: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tintColor.copy(alpha = 0.88f),
            modifier = Modifier.size(16.dp),
        )
        RollingCounterText(
            count = count,
            suffix = suffix,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = PlusJakartaSansFontFamily,
            ),
            color = tintColor.copy(alpha = 0.94f),
        )
    }
}

@Composable
private fun DailyReflectionQuotesBanner(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.nocturnalPlum,
        border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.56f)),
        modifier = modifier
            .serenePressClickable(
                role = Role.Button,
                pressedScale = 0.98f,
                clipShape = RoundedCornerShape(24.dp),
                onClick = onClick,
            )
            .testTag("resources_open_quote_details"),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            colors.oliveGreen,
                            colors.deepPlum.copy(alpha = 0.94f),
                            colors.nocturnalPlum,
                        ),
                    ),
                ),
        ) {
            // Clean architectural light wash & delicate concentric horizon arcs (no leaves)
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                // Soft Honey Gold dawn glow near top-right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.honeyGold.copy(alpha = 0.24f),
                            colors.honeyGold.copy(alpha = 0.06f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.86f, h * 0.14f),
                        radius = w * 0.42f,
                    ),
                    radius = w * 0.42f,
                    center = Offset(w * 0.86f, h * 0.14f),
                )

                // Soft muted Aqua Sage ambient light near bottom-left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.aquaSage.copy(alpha = 0.16f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.10f, h * 1.05f),
                        radius = w * 0.36f,
                    ),
                    radius = w * 0.36f,
                    center = Offset(w * 0.10f, h * 1.05f),
                )

                // Delicate architectural hairline arcs sweeping gently from the right edge
                val arcCenter = Offset(w * 0.94f, h * 0.5f)
                val ringStroke = 1.dp.toPx()
                drawCircle(
                    color = colors.honeyGold.copy(alpha = 0.18f),
                    radius = h * 0.54f,
                    center = arcCenter,
                    style = Stroke(width = ringStroke),
                )
                drawCircle(
                    color = colors.honeyGold.copy(alpha = 0.11f),
                    radius = h * 0.86f,
                    center = arcCenter,
                    style = Stroke(width = ringStroke),
                )
                drawCircle(
                    color = colors.cream.copy(alpha = 0.06f),
                    radius = h * 1.18f,
                    center = arcCenter,
                    style = Stroke(width = ringStroke),
                )
            }

            // Subtle typographic quotation mark watermark vertically centered without inflating box height
            Text(
                text = "“",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = FrauncesFontFamily,
                    fontSize = 48.sp,
                    lineHeight = 48.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.honeyGold.copy(alpha = 0.14f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 60.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.honeyGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.54f)),
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = colors.honeyGold,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Daily Reflection Quotes",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.cream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Explore Stoic & mindful reflections",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.cream.copy(alpha = 0.84f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = colors.boneWhite.copy(alpha = 0.12f),
                    border = BorderStroke(0.75.dp, colors.honeyGold.copy(alpha = 0.44f)),
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.honeyGold,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}


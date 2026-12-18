package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.AppointmentEntity
import com.example.ui.SERENE_WEEK_DAYS
import com.example.ui.SereneViewModel
import com.example.ui.components.HorizontalWeekStrip
import com.example.ui.components.OliveVineOrnamentalDivider
import com.example.ui.components.OliveVineWatercolorWaveHeader
import com.example.ui.components.SelfViewPiPCanvasIllustration
import com.example.ui.components.SerenePullToRefreshBox
import com.example.ui.components.SereneScrollAwareTopDivider
import com.example.ui.components.SereneSheetDragHandle
import com.example.ui.components.SereneSnackbarHost
import com.example.ui.components.SereneTopBar
import com.example.ui.components.SpecialistPortraitCanvasIllustration
import com.example.ui.components.TherapistEmptyIllustration
import com.example.ui.components.WarmInitialsAvatar
import com.example.ui.components.serenePressClickable
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.KeepScreenOnEffect
import com.example.ui.utils.LocalSereneHaptics
import com.example.ui.utils.SereneSystemBarsEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class SpecialistOption(
    val name: String,
    val specialty: String,
    val rating: Float,
    val defaultTopic: String,
    val avatarColorIndex: Int,
)

private val SPECIALISTS = listOf(
    SpecialistOption("Lalitha Manoharan", "Clinical Therapist", 4.9f, "Mindful Stress & Grounding", 2),
)

@Composable
fun TherapistAppointmentsScreen(
    viewModel: SereneViewModel,
    onBack: () -> Unit,
    onOpenChat: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val colors = SereneTheme.colors
    val snackbarHostState = remember { SnackbarHostState() }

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
        ) {
            SereneTopBar(
                title = stringResource(R.string.appointments_title),
                onBack = onBack,
                onNotificationClick = onOpenChat,
            )

            AppointmentsContent(
                viewModel = viewModel,
                snackbarHostState = snackbarHostState,
                modifier = Modifier.weight(1f),
            )
        }

        SereneSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 8.dp),
        )
    }
}

/**
 * Reusable Appointments timeline & empty state with full 48dp accessible touch targets
 * and Undo Snackbar recovery upon cancellation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentsContent(
    viewModel: SereneViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    bottomInsetPadding: Dp = 0.dp,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val coroutineScope = rememberCoroutineScope()
    val allAppointments by viewModel.activeAppointments.collectAsStateWithLifecycle()
    val selectedDayKey by viewModel.selectedAppointmentDayKey.collectAsStateWithLifecycle()

    var forceEmptyPreview by remember { mutableStateOf(false) }
    var showBookingSheet by remember { mutableStateOf(false) }
    var bookingInitialHour by remember { mutableIntStateOf(10) }
    var reschedulingTarget by remember { mutableStateOf<AppointmentEntity?>(null) }

    val dayAppointments = remember(allAppointments, selectedDayKey) {
        allAppointments.filter { it.dayKey == selectedDayKey }.sortedBy { it.hourOrder }
    }
    val highlightedDayKeys = remember(allAppointments) { allAppointments.map { it.dayKey }.toSet() }
    val showEmptyState = forceEmptyPreview || dayAppointments.isEmpty()
    val timelineListState = rememberLazyListState()
    val emptyScrollState = rememberScrollState()
    val isBodyScrolled by remember(showEmptyState) {
        derivedStateOf {
            if (showEmptyState) emptyScrollState.canScrollBackward else timelineListState.canScrollBackward
        }
    }

    val handleCancelWithUndo: (AppointmentEntity) -> Unit = { appt ->
        haptics.onDestructive()
        viewModel.cancelAppointment(appt.id)
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Cancelled ${appt.doctorName} (${appt.hourLabel})",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) {
                haptics.onConfirm()
                viewModel.restoreAppointment(appt.id)
            }
        }
    }

    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    SerenePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = viewModel::refreshAppData,
        indicatorStatusBarPadding = false,
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
        ) {
            HorizontalWeekStrip(
                days = SERENE_WEEK_DAYS,
                selectedDateKey = selectedDayKey,
                highlightedDateKeys = highlightedDayKeys,
                onSelectDate = { key ->
                    viewModel.selectAppointmentDay(key)
                    forceEmptyPreview = false
                },
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Toggleable View Mode Pill (48dp touch height, animated Olive & Vine states)
            val scheduleBg by animateColorAsState(
                targetValue = if (!forceEmptyPreview) colors.oliveGreen else colors.cardSurface,
                animationSpec = tween(220),
                label = "appt_mode_schedule_bg",
            )
            val scheduleBorder by animateColorAsState(
                targetValue = if (!forceEmptyPreview) colors.honeyGold.copy(alpha = 0.72f) else colors.warmBorder,
                animationSpec = tween(220),
                label = "appt_mode_schedule_border",
            )
            val scheduleText by animateColorAsState(
                targetValue = if (!forceEmptyPreview) colors.boneWhite else colors.textSecondary,
                animationSpec = tween(220),
                label = "appt_mode_schedule_text",
            )
            val exploreBg by animateColorAsState(
                targetValue = if (forceEmptyPreview) colors.oliveGreen else colors.cardSurface,
                animationSpec = tween(220),
                label = "appt_mode_explore_bg",
            )
            val exploreBorder by animateColorAsState(
                targetValue = if (forceEmptyPreview) colors.honeyGold.copy(alpha = 0.72f) else colors.warmBorder,
                animationSpec = tween(220),
                label = "appt_mode_explore_border",
            )
            val exploreText by animateColorAsState(
                targetValue = if (forceEmptyPreview) colors.boneWhite else colors.textSecondary,
                animationSpec = tween(220),
                label = "appt_mode_explore_text",
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = scheduleBg,
                    border = BorderStroke(width = 1.dp, color = scheduleBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .serenePressClickable(
                            pressedScale = 0.96f,
                            clipShape = RoundedCornerShape(50),
                            onClick = {
                                haptics.onSegmentSelect()
                                forceEmptyPreview = false
                            },
                        )
                        .testTag("appointments_mode_timeline"),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Schedule (${dayAppointments.size})",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = scheduleText,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = exploreBg,
                    border = BorderStroke(width = 1.dp, color = exploreBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .serenePressClickable(
                            pressedScale = 0.96f,
                            clipShape = RoundedCornerShape(50),
                            onClick = {
                                haptics.onSegmentSelect()
                                forceEmptyPreview = true
                            },
                        )
                        .testTag("appointments_mode_empty"),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Explore Slots",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = exploreText,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SereneScrollAwareTopDivider(scrolled = isBodyScrolled)

            AnimatedContent(
                targetState = selectedDayKey to showEmptyState,
                transitionSpec = {
                    val dayChanged = initialState.first != targetState.first
                    if (dayChanged) {
                        val direction = if (targetState.first > initialState.first) 1 else -1
                        (slideInHorizontally(
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                        ) { it / 5 * direction } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(tween(180)) { -it / 5 * direction } + fadeOut(tween(160)))
                    } else {
                        (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                            scaleIn(
                                initialScale = 0.98f,
                                animationSpec = tween(260, easing = FastOutSlowInEasing),
                            )) togetherWith fadeOut(tween(180, easing = FastOutSlowInEasing))
                    }
                },
                label = "appointments_empty_or_timeline",
                modifier = Modifier.weight(1f),
            ) { (_, isEmpty) ->
            if (isEmpty) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(emptyScrollState)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .padding(bottom = bottomInsetPadding + 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = colors.cardSurface,
                        border = BorderStroke(1.dp, colors.warmBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 460.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            if (colors.isDarkCanvas) {
                                                colors.softSurface.copy(alpha = 0.45f)
                                            } else {
                                                colors.softLilac.copy(alpha = 0.24f)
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
                            ) {
                                TherapistEmptyIllustration(
                                    modifier = Modifier
                                        .width(220.dp)
                                        .height(182.dp),
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                OliveVineOrnamentalDivider(
                                    modifier = Modifier
                                        .widthIn(max = 220.dp)
                                        .padding(horizontal = 16.dp),
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = stringResource(R.string.appointments_empty_title),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = FrauncesFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.widthIn(max = 340.dp),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.appointments_empty_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.widthIn(max = 340.dp),
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Button(
                                    onClick = {
                                        haptics.onSoftTap()
                                        showBookingSheet = true
                                    },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.oliveGreen,
                                        contentColor = colors.boneWhite,
                                    ),
                                    border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.72f)),
                                    contentPadding = PaddingValues(vertical = 16.dp, horizontal = 28.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 360.dp)
                                        .heightIn(min = 54.dp)
                                        .testTag("appointments_explore_therapist_button"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.appointments_explore_cta),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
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
                }
            } else {
                val hours = listOf(7 to "7 AM", 8 to "8 AM", 9 to "9 AM", 10 to "10 AM", 11 to "11 AM", 12 to "12 PM", 13 to "1 PM")
                val byHour = dayAppointments.groupBy { it.hourOrder }

                LazyColumn(
                    state = timelineListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = bottomInsetPadding + 104.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    hours.forEach { (hourOrder, label) ->
                        val itemsAtHour = byHour[hourOrder].orEmpty()
                        item(key = "hour_$hourOrder") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (itemsAtHour.isNotEmpty()) {
                                        colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.18f else 0.44f)
                                    } else {
                                        colors.cardSurface.copy(alpha = 0.72f)
                                    },
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (itemsAtHour.isNotEmpty()) {
                                            colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.56f else 0.62f)
                                        } else {
                                            colors.warmBorder
                                        },
                                    ),
                                    modifier = Modifier
                                        .widthIn(min = 64.dp)
                                        .padding(top = 8.dp),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = if (itemsAtHour.isNotEmpty()) {
                                            if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
                                        } else {
                                            colors.textSecondary
                                        },
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    )
                                }

                                if (itemsAtHour.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .serenePressClickable(
                                                pressedScale = 0.98f,
                                                clipShape = RoundedCornerShape(16.dp),
                                                onClick = {
                                                    haptics.onSoftTap()
                                                    bookingInitialHour = hourOrder
                                                    showBookingSheet = true
                                                },
                                            )
                                            .padding(horizontal = 4.dp)
                                            .testTag("appointment_empty_slot_$hourOrder"),
                                        contentAlignment = Alignment.CenterStart,
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(1.dp)
                                                    .background(colors.warmBorder.copy(alpha = 0.72f)),
                                            )
                                            Text(
                                                text = "+ Book",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                                color = if (colors.isDarkCanvas) {
                                                    colors.honeyGold.copy(alpha = 0.85f)
                                                } else {
                                                    colors.oliveGreen.copy(alpha = 0.85f)
                                                },
                                            )
                                        }
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        itemsAtHour.forEach { appt ->
                                            AppointmentTimelineCard(
                                                appointment = appt,
                                                onReschedule = {
                                                    haptics.onSoftTap()
                                                    reschedulingTarget = appt
                                                },
                                                onCancel = { handleCancelWithUndo(appt) },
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
        }

        AnimatedVisibility(
            visible = !showEmptyState,
            enter = fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                scaleIn(initialScale = 0.86f, animationSpec = tween(220, easing = FastOutSlowInEasing)),
            exit = fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                scaleOut(targetScale = 0.86f, animationSpec = tween(160, easing = FastOutSlowInEasing)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = bottomInsetPadding + 20.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = colors.oliveGreen,
                border = BorderStroke(1.5.dp, colors.honeyGold.copy(alpha = 0.78f)),
                shadowElevation = if (colors.isDarkCanvas) 2.dp else 4.dp,
                modifier = Modifier
                    .size(56.dp)
                    .serenePressClickable(
                        pressedScale = 0.93f,
                        clipShape = CircleShape,
                        onClick = {
                            haptics.onSoftTap()
                            showBookingSheet = true
                        },
                    )
                    .testTag("appointments_add_fab"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    colors.oliveGreen,
                                    colors.deepPlum.copy(alpha = 0.72f),
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Book appointment",
                        tint = colors.boneWhite,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }

    // Reschedule Dialog
    reschedulingTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { reschedulingTarget = null },
            containerColor = colors.cardSurface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(28.dp),
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Reschedule ${target.doctorName}",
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
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Pick a new available time slot:",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(8 to "8 AM", 10 to "10 AM", 11 to "11 AM", 13 to "1 PM").forEach { (hr, lbl) ->
                            val isCurrent = target.hourOrder == hr
                            val slotBg by animateColorAsState(
                                targetValue = if (isCurrent) colors.oliveGreen else colors.canvas,
                                animationSpec = tween(200),
                                label = "reschedule_slot_bg_$hr",
                            )
                            val slotBorder by animateColorAsState(
                                targetValue = if (isCurrent) colors.honeyGold.copy(alpha = 0.78f) else colors.warmBorder,
                                animationSpec = tween(200),
                                label = "reschedule_slot_border_$hr",
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = slotBg,
                                border = BorderStroke(width = if (isCurrent) 1.25.dp else 1.dp, color = slotBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .semantics(mergeDescendants = true) {
                                        selected = isCurrent
                                        stateDescription = if (isCurrent) "Current slot" else "Available slot"
                                    }
                                    .serenePressClickable(
                                        role = Role.RadioButton,
                                        pressedScale = 0.95f,
                                        clipShape = RoundedCornerShape(50),
                                        onClick = {
                                            haptics.onConfirm()
                                            viewModel.rescheduleAppointment(target, hr)
                                            reschedulingTarget = null
                                        },
                                    ),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = lbl,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = if (isCurrent) colors.boneWhite else colors.textPrimary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        haptics.onSoftTap()
                        reschedulingTarget = null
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

    // Specialist Booking Sheet
    if (showBookingSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val bookingScrollState = rememberScrollState()
        val isBookingScrolled by remember { derivedStateOf { bookingScrollState.canScrollBackward } }
        var chosenSpecialistIndex by remember { mutableIntStateOf(0) }
        var chosenHour by remember(bookingInitialHour) { mutableIntStateOf(bookingInitialHour) }

        ModalBottomSheet(
            onDismissRequest = { showBookingSheet = false },
            sheetState = sheetState,
            containerColor = colors.cardSurface,
            contentColor = colors.textPrimary,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = { SereneSheetDragHandle() },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
            SereneScrollAwareTopDivider(
                scrolled = isBookingScrolled,
                modifier = Modifier.widthIn(max = 560.dp),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(bookingScrollState)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.appointments_book_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.textPrimary,
                )

                SPECIALISTS.forEachIndexed { idx, spec ->
                    val selected = idx == chosenSpecialistIndex
                    val cardBg by animateColorAsState(
                        targetValue = if (selected) {
                            colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.16f else 0.34f)
                        } else {
                            colors.canvas
                        },
                        animationSpec = tween(200),
                        label = "booking_spec_bg_$idx",
                    )
                    val cardBorder by animateColorAsState(
                        targetValue = when {
                            selected && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.78f)
                            selected -> colors.oliveGreen
                            else -> colors.warmBorder
                        },
                        animationSpec = tween(200),
                        label = "booking_spec_border_$idx",
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cardBg,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = cardBorder,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics(mergeDescendants = true) {
                                this.selected = selected
                                stateDescription = if (selected) "Selected" else "Not selected"
                            }
                            .serenePressClickable(
                                role = Role.RadioButton,
                                pressedScale = 0.97f,
                                clipShape = RoundedCornerShape(16.dp),
                                onClick = {
                                    haptics.onSegmentSelect()
                                    chosenSpecialistIndex = idx
                                },
                            )
                            .testTag("booking_specialist_$idx"),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            WarmInitialsAvatar(
                                initials = spec.name.split(" ").takeLast(2).mapNotNull { it.firstOrNull() }.joinToString(""),
                                colorIndex = spec.avatarColorIndex,
                                size = 42.dp,
                                drawableRes = R.drawable.lalitha_manoharan_portrait,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = spec.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = FrauncesFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "${spec.specialty} • ★ ${spec.rating}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val slotOptions = remember(bookingInitialHour) {
                        val base = linkedSetOf(8, 10, 11, 13)
                        if (bookingInitialHour !in base && bookingInitialHour in 7..13) {
                            linkedSetOf(bookingInitialHour, 8, 10, 13)
                        } else {
                            base
                        }
                    }.sorted()
                    slotOptions.forEach { hr ->
                        val lbl = when {
                            hr == 12 -> "12 PM"
                            hr > 12 -> "${hr - 12} PM"
                            else -> "$hr AM"
                        }
                        val selected = chosenHour == hr
                        val chipBg by animateColorAsState(
                            targetValue = if (selected) colors.oliveGreen else colors.canvas,
                            animationSpec = tween(200),
                            label = "booking_slot_bg_$hr",
                        )
                        val chipBorder by animateColorAsState(
                            targetValue = if (selected) colors.honeyGold.copy(alpha = 0.72f) else colors.warmBorder,
                            animationSpec = tween(200),
                            label = "booking_slot_border_$hr",
                        )
                        val chipText by animateColorAsState(
                            targetValue = if (selected) colors.boneWhite else colors.textPrimary,
                            animationSpec = tween(200),
                            label = "booking_slot_text_$hr",
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = chipBg,
                            border = BorderStroke(width = 1.dp, color = chipBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .serenePressClickable(
                                    pressedScale = 0.95f,
                                    clipShape = RoundedCornerShape(50),
                                    onClick = {
                                        haptics.onSegmentSelect()
                                        chosenHour = hr
                                    },
                                ),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = lbl,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = chipText,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        haptics.onConfirm()
                        val spec = SPECIALISTS[chosenSpecialistIndex]
                        viewModel.bookAppointment(
                            dayKey = selectedDayKey,
                            hourOrder = chosenHour,
                            doctorName = spec.name,
                            specialty = spec.specialty,
                            rating = spec.rating,
                            topic = spec.defaultTopic,
                            avatarColorIndex = spec.avatarColorIndex,
                        )
                        forceEmptyPreview = false
                        showBookingSheet = false
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.oliveGreen,
                        contentColor = colors.boneWhite,
                    ),
                    border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.72f)),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("booking_confirm_button"),
                ) {
                    Text(
                        text = "Confirm Appointment",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
            }
        }
    }
}

@Composable
private fun AppointmentTimelineCard(
    appointment: AppointmentEntity,
    onReschedule: () -> Unit,
    onCancel: () -> Unit,
) {
    val colors = SereneTheme.colors
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.warmBorder),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("appointment_card_${appointment.id}"),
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
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    WarmInitialsAvatar(
                        initials = appointment.doctorName.split(" ").takeLast(2).mapNotNull { it.firstOrNull() }.joinToString(""),
                        colorIndex = appointment.avatarColorIndex,
                        size = 42.dp,
                        drawableRes = R.drawable.lalitha_manoharan_portrait,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = appointment.doctorName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = appointment.specialty,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.16f else 0.22f),
                                border = BorderStroke(0.75.dp, colors.honeyGold.copy(alpha = 0.52f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = colors.honeyGold,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = appointment.rating.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.textPrimary,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(16.dp)
                            .clip(RoundedCornerShape(50))
                            .background(colors.sage),
                    )
                    Text(
                        text = appointment.topic,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.14f else 0.28f),
                    border = BorderStroke(0.75.dp, colors.sage.copy(alpha = 0.42f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = null,
                            tint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Lalitha Manoharan will contact you via video call at session time",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Accessible 48dp touch targets for Reschedule and Cancel actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.canvas,
                        border = BorderStroke(1.dp, colors.warmBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .serenePressClickable(
                                pressedScale = 0.96f,
                                clipShape = RoundedCornerShape(50),
                                onClick = onReschedule,
                            )
                            .testTag("appointment_reschedule_${appointment.id}"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.appointments_reschedule),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.18f else 0.44f),
                        border = BorderStroke(1.dp, colors.lavender.copy(alpha = 0.62f)),
                        modifier = Modifier
                            .size(48.dp)
                            .serenePressClickable(
                                pressedScale = 0.93f,
                                clipShape = CircleShape,
                                onClick = onCancel,
                            )
                            .testTag("appointment_delete_${appointment.id}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Cancel appointment",
                                tint = if (colors.isDarkCanvas) colors.lavender else colors.deepPlum,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VideoConsultationScreen(
    onEndCall: () -> Unit,
    onOpenSupportChat: () -> Unit,
    displayName: String = "Friend",
) {
    BackHandler(onBack = onEndCall)
    KeepScreenOnEffect()
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    var elapsedSeconds by remember { mutableIntStateOf(175) } // 02:55 live consultation timer
    var volumeLevel by remember { mutableFloatStateOf(0.68f) }
    var lastVolumeBucket by remember { mutableIntStateOf(6) }
    var micMuted by remember { mutableStateOf(false) }
    var cameraOff by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    // Keep status bar icons luminous over the dark studio top scrim in both Light & Dark themes
    SereneSystemBarsEffect(useDarkIcons = false)

    val liveInfinite = rememberInfiniteTransition(label = "video_live_pulse")
    val liveDotPulse by liveInfinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "video_live_dot_alpha",
    )
    val voiceWavePhase by liveInfinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "video_voice_wave_phase",
    )
    val animatedVolume by animateFloatAsState(
        targetValue = volumeLevel,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
        label = "video_volume_smooth",
    )
    val voiceActivityLevel by animateFloatAsState(
        targetValue = if (micMuted) 0f else (0.35f + animatedVolume * 0.65f),
        animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow),
        label = "video_voice_activity_level",
    )

    val mins = elapsedSeconds / 60
    val secs = elapsedSeconds % 60
    val timerText = "%02d:%02d".format(mins, secs)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompactHeight = maxHeight < 560.dp
        val isExpandedWidth = maxWidth >= 600.dp

        // Full-bleed specialist portrait in video consultation
        Image(
            painter = painterResource(id = R.drawable.lalitha_manoharan_portrait),
            contentDescription = "Lalitha Manoharan",
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isCompactHeight) 144.dp else 210.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        0.0f to colors.nocturnalPlum.copy(alpha = 0.86f),
                        0.55f to colors.nocturnalPlum.copy(alpha = 0.48f),
                        1.0f to Color.Transparent,
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = if (isCompactHeight) 8.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 4.dp else 6.dp),
        ) {
            Text(
                text = "Lalitha Manoharan",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = FrauncesFontFamily,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.cream,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = "Clinical Therapist",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.cream.copy(alpha = 0.88f),
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.nocturnalPlum.copy(alpha = 0.62f),
                border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.52f)),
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
                            .background(colors.aquaSage),
                    )
                    Text(
                        text = "Private Session",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.cream,
                    )
                    // Subtle live voice-activity waveform synced to mic & volume
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        val waveMultipliers = listOf(0.55f, 1.0f, 0.72f)
                        waveMultipliers.forEachIndexed { idx, amp ->
                            val wave = (0.5f + 0.5f * kotlin.math.sin(voiceWavePhase + idx * 1.35f).toFloat())
                            val barHeight = (3.5f + (7.5f * amp * wave * voiceActivityLevel)).dp
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .height(barHeight)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (micMuted) colors.warmStone.copy(alpha = 0.45f) else colors.honeyGold,
                                    ),
                            )
                        }
                    }
                }
            }
        }

        // Left vertical frosted Nocturnal Plum volume slider with Honey Gold trim
        Surface(
            shape = RoundedCornerShape(50),
            color = colors.nocturnalPlum.copy(alpha = 0.64f),
            border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.48f)),
            shadowElevation = 0.dp,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = if (isExpandedWidth) 32.dp else 16.dp)
                .width(48.dp)
                .height(if (isCompactHeight) 136.dp else 196.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Call volume"
                    stateDescription = "${(volumeLevel * 100).toInt()} percent"
                    progressBarRangeInfo = ProgressBarRangeInfo(volumeLevel, 0f..1f)
                }
                .pointerInput(haptics) {
                    detectVerticalDragGestures { change, dragAmount ->
                        change.consume()
                        val nextVol = (volumeLevel - dragAmount / 320f).coerceIn(0f, 1f)
                        volumeLevel = nextVol
                        val nextBucket = (nextVol * 10).toInt()
                        if (nextBucket != lastVolumeBucket) {
                            lastVolumeBucket = nextBucket
                            haptics.onSliderStep()
                        }
                    }
                }
                .testTag("video_volume_slider"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(colors.warmStone.copy(alpha = 0.34f)),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(animatedVolume.coerceIn(0.02f, 1f))
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(colors.honeyGold, colors.sage),
                                ),
                            ),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(colors.boneWhite),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Call volume",
                    tint = colors.cream,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        // Smooth 3-stop bottom Nocturnal Plum gradient scrim for HUD clarity above the curved dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.45f to colors.nocturnalPlum.copy(alpha = 0.24f),
                        1.0f to colors.nocturnalPlum.copy(alpha = 0.56f),
                    ),
                ),
        )

        // Bottom-right PiP self-view card with Honey Gold rim
        val pipBorderColor by animateColorAsState(
            targetValue = if (cameraOff) colors.warmStone.copy(alpha = 0.55f) else colors.honeyGold.copy(alpha = 0.80f),
            animationSpec = tween(220),
            label = "video_pip_border",
        )
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.nocturnalPlum,
            shadowElevation = 0.dp,
            border = BorderStroke(
                width = 1.5.dp,
                color = pipBorderColor,
            ),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(
                    end = if (isExpandedWidth) 32.dp else 20.dp,
                    bottom = if (isCompactHeight) 118.dp else 152.dp,
                )
                .width(if (isCompactHeight) 82.dp else 96.dp)
                .height(if (isCompactHeight) 104.dp else 126.dp)
                .serenePressClickable(
                    pressedScale = 0.96f,
                    clipShape = RoundedCornerShape(24.dp),
                    onClick = {
                        cameraOff = !cameraOff
                        haptics.onToggle(isOn = !cameraOff)
                    },
                )
                .testTag("video_pip_preview"),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = cameraOff,
                    transitionSpec = {
                        (fadeIn(tween(220)) + scaleIn(
                            initialScale = 0.94f,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                        )) togetherWith (fadeOut(tween(160)) + scaleOut(targetScale = 0.94f, animationSpec = tween(160)))
                    },
                    label = "video_pip_camera_transition",
                ) { isCamOff ->
                    if (isCamOff) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(colors.nocturnalPlum),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VideocamOff,
                                contentDescription = "Camera off — tap to enable",
                                tint = colors.cream,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    } else {
                        SelfViewPiPCanvasIllustration(modifier = Modifier.fillMaxSize())
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.nocturnalPlum.copy(alpha = 0.80f),
                    border = BorderStroke(0.75.dp, colors.honeyGold.copy(alpha = 0.48f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 6.dp, end = 6.dp, bottom = 8.dp),
                ) {
                    val pipStatusLabel = when {
                        cameraOff -> "Cam off"
                        micMuted -> "Muted"
                        else -> displayName
                    }
                    AnimatedContent(
                        targetState = pipStatusLabel,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                        label = "video_pip_badge_label",
                    ) { labelText ->
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.cream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }

        // Curved Bone White bottom dock with Honey Gold crest trim, central 64.dp Deep Plum end-call button, unread badge (3), timer, and mute
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val edgeY = 58.dp.toPx().coerceAtMost(h * 0.45f)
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

            // Central 64.dp Deep Plum end-call button resting cleanly at Pure Bone White curve crest
            Surface(
                shape = CircleShape,
                color = colors.deepPlum,
                shadowElevation = 0.dp,
                border = BorderStroke(2.5.dp, colors.honeyGold.copy(alpha = 0.80f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp)
                    .size(64.dp)
                    .serenePressClickable(
                        pressedScale = 0.92f,
                        clipShape = CircleShape,
                        onClick = {
                            haptics.onDestructive()
                            onEndCall()
                        },
                    )
                    .testTag("video_end_call_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.CallEnd,
                        contentDescription = stringResource(R.string.video_call_end),
                        tint = colors.boneWhite,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .navigationBarsPadding()
                    .padding(
                        start = 32.dp,
                        end = 32.dp,
                        top = if (isCompactHeight) 44.dp else 56.dp,
                        bottom = if (isCompactHeight) 12.dp else 16.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Chat button with unread badge (3) — 56.dp 8.dp-grid sibling to Mic toggle
                Box(modifier = Modifier.size(58.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = colors.canvas,
                        border = BorderStroke(1.dp, colors.warmBorder),
                        modifier = Modifier
                            .size(56.dp)
                            .align(Alignment.Center)
                            .serenePressClickable(
                                role = Role.Button,
                                pressedScale = 0.93f,
                                clipShape = CircleShape,
                                onClick = {
                                    haptics.onSoftTap()
                                    onOpenSupportChat()
                                },
                            )
                            .testTag("video_open_chat_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = "Open consultation chat, 3 unread messages",
                                tint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.deepPlum,
                        border = BorderStroke(1.25.dp, colors.honeyGold.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .size(22.dp)
                            .align(Alignment.TopEnd),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "3",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.boneWhite,
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.16f else 0.34f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.45f else 0.52f),
                    ),
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = "Live consultation duration $timerText"
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val liveDotColor = if (colors.isDarkCanvas) colors.aquaSage else colors.oliveGreen
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .graphicsLayer {
                                    alpha = liveDotPulse
                                    scaleX = 0.90f + 0.14f * liveDotPulse
                                    scaleY = 0.90f + 0.14f * liveDotPulse
                                }
                                .clip(CircleShape)
                                .background(liveDotColor.copy(alpha = 0.30f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(liveDotColor),
                            )
                        }
                        Text(
                            text = timerText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.textPrimary,
                            modifier = Modifier.testTag("video_call_timer"),
                        )
                    }
                }

                val micBg by animateColorAsState(
                    targetValue = if (micMuted) {
                        colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.24f else 0.48f)
                    } else {
                        colors.canvas
                    },
                    animationSpec = tween(200),
                    label = "video_mic_bg",
                )
                val micBorder by animateColorAsState(
                    targetValue = if (micMuted) colors.lavender.copy(alpha = 0.72f) else colors.warmBorder,
                    animationSpec = tween(200),
                    label = "video_mic_border",
                )
                val micTint by animateColorAsState(
                    targetValue = if (micMuted) {
                        if (colors.isDarkCanvas) colors.lavender else colors.deepPlum
                    } else if (colors.isDarkCanvas) {
                        colors.honeyGold
                    } else {
                        colors.oliveGreen
                    },
                    animationSpec = tween(200),
                    label = "video_mic_tint",
                )
                Box(
                    modifier = Modifier.size(58.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (voiceActivityLevel > 0.02f) {
                        val pulseScale = 1f + (0.14f * liveDotPulse * voiceActivityLevel)
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .graphicsLayer {
                                    scaleX = pulseScale
                                    scaleY = pulseScale
                                    alpha = (0.32f * voiceActivityLevel * (1.25f - liveDotPulse * 0.5f)).coerceIn(0f, 0.35f)
                                }
                                .clip(CircleShape)
                                .background(colors.sage),
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = micBg,
                        border = BorderStroke(width = 1.dp, color = micBorder),
                        modifier = Modifier
                            .size(56.dp)
                            .semantics {
                                selected = micMuted
                                stateDescription = if (micMuted) "Microphone muted" else "Microphone active"
                            }
                            .serenePressClickable(
                                role = Role.Button,
                                pressedScale = 0.93f,
                                clipShape = CircleShape,
                                onClick = {
                                    val nextMuted = !micMuted
                                    micMuted = nextMuted
                                    haptics.onToggle(isOn = !nextMuted)
                                },
                            )
                            .testTag("video_mic_toggle_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedContent(
                                targetState = micMuted,
                                transitionSpec = {
                                    (fadeIn(tween(180)) + scaleIn(
                                        initialScale = 0.72f,
                                        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium),
                                    )) togetherWith (fadeOut(tween(120)) + scaleOut(targetScale = 0.78f, animationSpec = tween(120)))
                                },
                                label = "video_mic_icon_morph",
                            ) { muted ->
                                Icon(
                                    imageVector = if (muted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                    contentDescription = if (muted) "Unmute microphone" else "Mute microphone",
                                    tint = micTint,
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

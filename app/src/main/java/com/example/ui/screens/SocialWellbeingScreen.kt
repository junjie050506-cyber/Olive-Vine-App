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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.SocialCheckInEntity
import com.example.ui.SereneViewModel
import androidx.compose.ui.graphics.Brush
import com.example.ui.components.OliveVineCornerSprigCanvas
import com.example.ui.components.OliveVineOrnamentalDivider
import com.example.ui.components.RollingCounterText
import com.example.ui.components.SerenePullToRefreshBox
import com.example.ui.components.SereneScrollAwareTopDivider
import com.example.ui.components.SereneSheetDragHandle
import com.example.ui.components.SereneTopBar
import com.example.ui.components.serenePressClickable
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.LocalSereneHaptics
import com.example.ui.utils.SereneDateProvider
import kotlinx.coroutines.launch

private data class MonthOption(
    val yearMonth: String,
    val label: String,
    val daysInMonth: Int,
    val startWeekdayOffset: Int, // 0 = Monday .. 6 = Sunday
)

private val MONTH_OPTIONS: List<MonthOption>
    get() = SereneDateProvider.surroundingMonths().map {
        MonthOption(it.yearMonth, it.label, it.daysInMonth, it.startWeekdayOffset)
    }

private val CHRONOLOGICAL_MONTHS: List<String>
    get() = MONTH_OPTIONS.map { it.yearMonth }

@Composable
fun SocialWellbeingScreen(
    viewModel: SereneViewModel,
    onBack: (() -> Unit)?,
    onOpenAppointments: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    val colors = SereneTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.deepPlum.copy(alpha = 0.56f),
                        colors.nocturnalPlum,
                        colors.nocturnalPlum,
                    ),
                ),
            ),
    ) {
        // Subtle radial Lavender & Sage aura behind the top wellbeing score
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            colors.lavender.copy(alpha = 0.16f),
                            colors.sage.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SereneTopBar(
                title = stringResource(R.string.social_wellbeing_title),
                darkTheme = true,
                onBack = onBack,
                onNotificationClick = onOpenAppointments,
                modifier = Modifier.widthIn(max = 960.dp),
            )
            SocialWellbeingContent(
                viewModel = viewModel,
                contentPadding = contentPadding,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * Reusable Deep Espresso Social Wellbeing content supporting both compact phone scroll
 * and Pixel Fold / Tablet two-pane layout (Hero + Selector on left, 7-column calendar on right).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialWellbeingContent(
    viewModel: SereneViewModel,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val selectedYearMonth by viewModel.selectedYearMonth.collectAsStateWithLifecycle()
    val monthCheckIns by viewModel.monthSocialCheckIns.collectAsStateWithLifecycle()
    val allCheckIns by viewModel.allSocialCheckIns.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    val currentMonth = MONTH_OPTIONS.firstOrNull { it.yearMonth == selectedYearMonth } ?: MONTH_OPTIONS.first()
    val checkInsByDay = remember(monthCheckIns) { monthCheckIns.associateBy { it.dayOfMonth } }
    val hasMonthData = monthCheckIns.isNotEmpty()
    val heroScore = remember(monthCheckIns) {
        if (monthCheckIns.isEmpty()) null else viewModel.computeSocialScore(monthCheckIns)
    }

    var monthDropdownOpen by remember { mutableStateOf(false) }
    var editingDay by remember { mutableStateOf<Int?>(null) }

    val subtitleText = when {
        !hasMonthData -> "No check-ins yet · Tap any day to log"
        (heroScore ?: 0) >= 75 -> "${monthCheckIns.size} days logged · Connected and supported"
        (heroScore ?: 0) >= 55 -> "${monthCheckIns.size} days logged · Steady social balance"
        else -> "${monthCheckIns.size} days logged · Gentle recharge period"
    }

    val compactListState = rememberLazyListState()
    val leftPaneScrollState = rememberScrollState()
    val rightPaneScrollState = rememberScrollState()

    SerenePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = viewModel::refreshAppData,
        indicatorStatusBarPadding = false,
        darkSurface = true,
        modifier = modifier.fillMaxSize(),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent),
            contentAlignment = Alignment.TopCenter,
        ) {
        val isTwoPane = maxWidth >= 680.dp
        val isScrolled by remember(isTwoPane) {
            derivedStateOf {
                if (isTwoPane) {
                    leftPaneScrollState.canScrollBackward || rightPaneScrollState.canScrollBackward
                } else {
                    compactListState.canScrollBackward
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        SereneScrollAwareTopDivider(
            scrolled = isScrolled,
            darkTheme = true,
            modifier = Modifier.widthIn(max = 960.dp),
        )

        if (isTwoPane) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 960.dp)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = contentPadding.calculateBottomPadding()),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.9f)
                        .verticalScroll(leftPaneScrollState)
                        .padding(bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    SocialScoreHero(heroScore = heroScore, subtitleText = subtitleText)
                    MonthSelectorPill(
                        currentMonth = currentMonth,
                        expanded = monthDropdownOpen,
                        onOpen = {
                            haptics.onSoftTap()
                            monthDropdownOpen = true
                        },
                        onDismiss = { monthDropdownOpen = false },
                        onSelect = {
                            haptics.onSegmentSelect()
                            viewModel.selectYearMonth(it)
                            monthDropdownOpen = false
                        },
                    )
                    SocialCalendarLegend()
                }

                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .verticalScroll(rightPaneScrollState)
                        .padding(bottom = 24.dp),
                ) {
                    SocialCalendarGrid(
                        currentMonth = currentMonth,
                        checkInsByDay = checkInsByDay,
                        onDayClick = { day ->
                            haptics.onSoftTap()
                            editingDay = day
                        },
                        onStepMonth = { delta ->
                            val idx = CHRONOLOGICAL_MONTHS.indexOf(currentMonth.yearMonth)
                            if (idx != -1) {
                                val nextIdx = (idx + delta).coerceIn(0, CHRONOLOGICAL_MONTHS.lastIndex)
                                if (nextIdx != idx) {
                                    haptics.onSegmentSelect()
                                    viewModel.selectYearMonth(CHRONOLOGICAL_MONTHS[nextIdx])
                                }
                            }
                        },
                    )
                }
            }
        } else {
            LazyColumn(
                state = compactListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 620.dp),
                contentPadding = PaddingValues(
                    bottom = contentPadding.calculateBottomPadding() + 36.dp,
                ),
            ) {
                item {
                    Column(
                        modifier = Modifier.padding(top = 8.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        SocialScoreHero(heroScore = heroScore, subtitleText = subtitleText)
                        OliveVineOrnamentalDivider(
                            lineColor = colors.honeyGold,
                            leafColor = colors.sage,
                            secondaryLeafColor = colors.lavender,
                            modifier = Modifier.padding(horizontal = 44.dp),
                        )
                    }
                }
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                        MonthSelectorPill(
                            currentMonth = currentMonth,
                            expanded = monthDropdownOpen,
                            onOpen = {
                                haptics.onSoftTap()
                                monthDropdownOpen = true
                            },
                            onDismiss = { monthDropdownOpen = false },
                            onSelect = {
                                haptics.onSegmentSelect()
                                viewModel.selectYearMonth(it)
                                monthDropdownOpen = false
                            },
                        )
                    }
                }
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        SocialCalendarGrid(
                            currentMonth = currentMonth,
                            checkInsByDay = checkInsByDay,
                            onDayClick = { day ->
                                haptics.onSoftTap()
                                editingDay = day
                            },
                            onStepMonth = { delta ->
                                val idx = CHRONOLOGICAL_MONTHS.indexOf(currentMonth.yearMonth)
                                if (idx != -1) {
                                    val nextIdx = (idx + delta).coerceIn(0, CHRONOLOGICAL_MONTHS.lastIndex)
                                    if (nextIdx != idx) {
                                        haptics.onSegmentSelect()
                                        viewModel.selectYearMonth(CHRONOLOGICAL_MONTHS[nextIdx])
                                    }
                                }
                            },
                        )
                        Box(modifier = Modifier.padding(horizontal = 8.dp)) {
                            SocialCalendarLegend()
                        }
                    }
                }
            }
        }
        }
        }
    }

    // Bottom Sheet to log / update social check-in for clicked day
    editingDay?.let { dayNumber ->
        val existing = checkInsByDay[dayNumber]
        var selectedLevel by remember(dayNumber) { mutableIntStateOf(existing?.connectionLevel ?: 3) }
        var noteText by remember(dayNumber) { mutableStateOf(existing?.note ?: "") }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val checkInScrollState = rememberScrollState()
        val isCheckInScrolled by remember { derivedStateOf { checkInScrollState.canScrollBackward } }

        ModalBottomSheet(
            onDismissRequest = { editingDay = null },
            sheetState = sheetState,
            containerColor = colors.espressoSurface,
            contentColor = colors.warmSandText,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = { SereneSheetDragHandle(isDarkSurface = true) },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
            SereneScrollAwareTopDivider(
                scrolled = isCheckInScrolled,
                darkTheme = true,
                modifier = Modifier.widthIn(max = 560.dp),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(checkInScrollState)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "${stringResource(R.string.social_checkin_title)} • ${currentMonth.label.substringBefore(" ")} $dayNumber",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.cream,
                )

                Text(
                    text = "How connected did you feel with others?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.warmSandMuted,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    (0..5).forEach { level ->
                        val isSelected = selectedLevel == level
                        val pillContainer by animateColorAsState(
                            targetValue = if (isSelected) colors.nocturnalPlum else Color.Transparent,
                            animationSpec = tween(200),
                            label = "social_level_bg_$level",
                        )
                        val pillBorder by animateColorAsState(
                            targetValue = when {
                                isSelected && level == 0 -> colors.lavender
                                isSelected && level == 5 -> colors.honeyGold
                                isSelected -> colors.sage
                                else -> colors.espressoBorder
                            },
                            animationSpec = tween(200),
                            label = "social_level_border_$level",
                        )
                        val pillText by animateColorAsState(
                            targetValue = when {
                                isSelected && level == 5 -> colors.honeyGold
                                isSelected -> colors.sage
                                else -> colors.cream
                            },
                            animationSpec = tween(200),
                            label = "social_level_text_$level",
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = pillContainer,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = pillBorder,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .semantics(mergeDescendants = true) {
                                    this.selected = isSelected
                                    stateDescription = if (isSelected) "Selected" else "Not selected"
                                    contentDescription = if (level == 0) {
                                        "Low connection"
                                    } else {
                                        "Connection level $level out of 5"
                                    }
                                }
                                .serenePressClickable(
                                    role = Role.RadioButton,
                                    pressedScale = 0.94f,
                                    clipShape = RoundedCornerShape(16.dp),
                                    onClick = {
                                        haptics.onSegmentSelect()
                                        selectedLevel = level
                                    },
                                )
                                .testTag("social_level_option_$level"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (level == 0) {
                                    Icon(
                                        imageVector = Icons.Rounded.Cancel,
                                        contentDescription = "Low connection",
                                        tint = if (isSelected) colors.lavender else colors.warmSandMuted,
                                        modifier = Modifier.size(20.dp),
                                    )
                                } else {
                                    Text(
                                        text = level.toString(),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = pillText,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = {
                        Text(
                            text = "Quick reflection (optional)",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = PlusJakartaSansFontFamily),
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontFeatureSettings = "tnum",
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = colors.cream,
                        unfocusedTextColor = colors.cream,
                        focusedContainerColor = colors.nocturnalPlum.copy(alpha = 0.72f),
                        unfocusedContainerColor = colors.nocturnalPlum.copy(alpha = 0.44f),
                        focusedBorderColor = colors.honeyGold,
                        unfocusedBorderColor = colors.espressoBorder,
                        focusedLabelColor = colors.honeyGold,
                        unfocusedLabelColor = colors.warmSandMuted,
                        cursorColor = colors.honeyGold,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Button(
                    onClick = {
                        haptics.onConfirm()
                        viewModel.logSocialCheckIn(
                            yearMonth = currentMonth.yearMonth,
                            dayOfMonth = dayNumber,
                            level = selectedLevel,
                            note = noteText,
                        )
                        editingDay = null
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.sage,
                        contentColor = colors.nocturnalPlum,
                    ),
                    border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("social_checkin_save_button"),
                ) {
                    Text(
                        text = "Save Check-In",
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
private fun SocialScoreHero(
    heroScore: Int?,
    subtitleText: String,
) {
    val colors = SereneTheme.colors
    val targetSweep = ((heroScore ?: 0).coerceIn(0, 100) / 100f) * 360f
    val animatedSweep by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessLow),
        label = "social_hero_score_sweep",
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier.size(68.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val strokePx = 4.dp.toPx()
                    val inset = strokePx / 2f + 2.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val topLeft = Offset(inset, inset)
                    // Delicate outer botanical Honey Gold hairline halo
                    drawCircle(
                        color = colors.honeyGold.copy(alpha = 0.24f),
                        radius = size.minDimension / 2f - 0.75.dp.toPx(),
                        style = Stroke(width = 0.75.dp.toPx()),
                    )
                    drawArc(
                        color = colors.warmStone.copy(alpha = 0.22f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                    if (animatedSweep > 0f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(colors.honeyGold, colors.sage, colors.aquaSage, colors.honeyGold),
                            ),
                            startAngle = -90f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )
                        if (animatedSweep > 12f) {
                            val rad = ((-90f + animatedSweep) * PI / 180.0)
                            val radius = arcSize.width / 2f
                            drawCircle(
                                color = colors.cream,
                                radius = 2.dp.toPx(),
                                center = Offset(
                                    center.x + (radius * cos(rad)).toFloat(),
                                    center.y + (radius * sin(rad)).toFloat(),
                                ),
                            )
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = colors.deepPlum.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.48f)),
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubble,
                            contentDescription = null,
                            tint = colors.honeyGold,
                            modifier = Modifier.size(30.dp),
                        )
                        Icon(
                            imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                            contentDescription = null,
                            tint = colors.nocturnalPlum,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            if (heroScore != null) {
                Row(verticalAlignment = Alignment.Bottom) {
                    RollingCounterText(
                        count = heroScore,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 62.sp,
                            lineHeight = 66.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.cream,
                        modifier = Modifier.testTag("social_hero_score_text"),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "pts",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.Normal,
                        ),
                        color = colors.honeyGold,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                }
            } else {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 62.sp,
                        lineHeight = 66.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.cream,
                    modifier = Modifier.testTag("social_hero_score_text"),
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = colors.espressoSurface.copy(alpha = 0.48f),
            border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.24f)),
            modifier = Modifier.padding(horizontal = 20.dp),
        ) {
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.cream.copy(alpha = 0.92f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun MonthSelectorPill(
    currentMonth: MonthOption,
    expanded: Boolean,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    val colors = SereneTheme.colors
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = colors.espressoSurface.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.42f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .serenePressClickable(
                    pressedScale = 0.98f,
                    clipShape = RoundedCornerShape(50),
                    onClick = onOpen,
                )
                .testTag("social_month_dropdown"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = colors.honeyGold,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = currentMonth.label,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.cream,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.honeyGold.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismiss,
            containerColor = colors.espressoSurface,
        ) {
            MONTH_OPTIONS.forEach { option ->
                val isSelected = option.yearMonth == currentMonth.yearMonth
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            color = if (isSelected) colors.honeyGold else colors.cream,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                fontFeatureSettings = "tnum",
                            ),
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected month",
                                tint = colors.honeyGold,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = { onSelect(option.yearMonth) },
                )
            }
        }
    }
}

@Composable
private fun SocialCalendarGrid(
    currentMonth: MonthOption,
    checkInsByDay: Map<Int, SocialCheckInEntity>,
    onDayClick: (Int) -> Unit,
    onStepMonth: (Int) -> Unit = {},
) {
    val colors = SereneTheme.colors
    val scope = rememberCoroutineScope()
    val dragOffsetX = remember { Animatable(0f) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.espressoSurface.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(currentMonth.yearMonth) {
                var totalDrag = 0f
                detectHorizontalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        totalDrag += dragAmount
                        scope.launch {
                            dragOffsetX.snapTo((totalDrag * 0.28f).coerceIn(-68f, 68f))
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dragOffsetX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium))
                        }
                    },
                    onDragEnd = {
                        val threshold = 72f
                        when {
                            totalDrag <= -threshold -> onStepMonth(+1)
                            totalDrag >= threshold -> onStepMonth(-1)
                        }
                        scope.launch {
                            dragOffsetX.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium))
                        }
                    },
                )
            },
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            OliveVineCornerSprigCanvas(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(80.dp),
                leafColor = colors.sage.copy(alpha = 0.14f),
                stemColor = colors.honeyGold.copy(alpha = 0.18f),
                accentColor = colors.honeyGold.copy(alpha = 0.30f),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val weekdays = listOf("M", "T", "W", "T", "F", "S", "S")
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekdays.forEach { wd ->
                        Text(
                            text = wd,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.honeyGold.copy(alpha = 0.90f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                HorizontalDivider(
                    thickness = 1.dp,
                    color = colors.honeyGold.copy(alpha = 0.14f),
                    modifier = Modifier.padding(horizontal = 6.dp),
                )

                AnimatedContent(
                    targetState = currentMonth,
                    transitionSpec = {
                        val oldIdx = CHRONOLOGICAL_MONTHS.indexOf(initialState.yearMonth)
                        val newIdx = CHRONOLOGICAL_MONTHS.indexOf(targetState.yearMonth)
                        val forward = newIdx >= oldIdx
                        (slideInHorizontally(
                            animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow),
                            initialOffsetX = { width -> if (forward) width / 3 else -width / 3 },
                        ) + fadeIn(tween(240, easing = FastOutSlowInEasing))).togetherWith(
                            slideOutHorizontally(
                                animationSpec = tween(200, easing = FastOutSlowInEasing),
                                targetOffsetX = { width -> if (forward) -width / 3 else width / 3 },
                            ) + fadeOut(tween(170)),
                        )
                    },
                    modifier = Modifier.graphicsLayer { translationX = dragOffsetX.value },
                    label = "social_calendar_month_slide",
                ) { month ->
                    val totalCells = month.startWeekdayOffset + month.daysInMonth
                    val rowCount = (totalCells + 6) / 7
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        for (row in 0 until rowCount) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                for (col in 0 until 7) {
                                    val cellIndex = row * 7 + col
                                    val dayNum = cellIndex - month.startWeekdayOffset + 1
                                    if (dayNum in 1..month.daysInMonth) {
                                        val isToday = month.yearMonth == SereneDateProvider.todayYearMonth() &&
                                            dayNum == SereneDateProvider.todayDayOfMonth()
                                        CalendarDayCell(
                                            dayNumber = dayNum,
                                            isToday = isToday,
                                            checkIn = if (month.yearMonth == currentMonth.yearMonth) checkInsByDay[dayNum] else null,
                                            onClick = { onDayClick(dayNum) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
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

@Composable
private fun SocialCalendarLegend() {
    val colors = SereneTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.espressoSurface.copy(alpha = 0.68f),
        border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.24f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(colors.sage),
                )
                Text(
                    text = "1–4",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.cream.copy(alpha = 0.88f),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(colors.honeyGold),
                )
                Text(
                    text = "Peak 5",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.honeyGold,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = null,
                    tint = colors.lavender,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Low",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.cream.copy(alpha = 0.88f),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(colors.honeyGold.copy(alpha = 0.22f))
                        .border(1.dp, colors.honeyGold, RoundedCornerShape(3.dp)),
                )
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.cream.copy(alpha = 0.88f),
                )
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    isToday: Boolean,
    checkIn: SocialCheckInEntity?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val level = checkIn?.connectionLevel ?: -1
    val isPeakConnection = level == 5
    val isHighConnection = level == 4
    val cellBackground by animateColorAsState(
        targetValue = when {
            isToday -> colors.honeyGold.copy(alpha = 0.16f)
            isPeakConnection -> colors.honeyGold.copy(alpha = 0.10f)
            isHighConnection -> colors.sage.copy(alpha = 0.10f)
            else -> Color.Transparent
        },
        animationSpec = tween(220),
        label = "cal_day_bg_$dayNumber",
    )
    val cellBorder by animateColorAsState(
        targetValue = when {
            isToday -> colors.honeyGold
            isPeakConnection -> colors.honeyGold.copy(alpha = 0.36f)
            isHighConnection -> colors.sage.copy(alpha = 0.30f)
            else -> Color.Transparent
        },
        animationSpec = tween(220),
        label = "cal_day_border_$dayNumber",
    )
    var previousLevel by remember(dayNumber) { mutableIntStateOf(level) }
    val popScale = remember(dayNumber) { Animatable(1f) }
    LaunchedEffect(level) {
        if (level != previousLevel && level >= 0) {
            popScale.snapTo(1.18f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium),
            )
        }
        previousLevel = level
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
            }
            .heightIn(min = 58.dp)
            .serenePressClickable(
                pressedScale = 0.93f,
                clipShape = RoundedCornerShape(16.dp),
                onClick = onClick,
            )
            .background(cellBackground, RoundedCornerShape(16.dp))
            .then(
                if (isToday || isPeakConnection || isHighConnection) {
                    Modifier.border(
                        width = if (isToday) 1.25.dp else 0.75.dp,
                        color = cellBorder,
                        shape = RoundedCornerShape(16.dp),
                    )
                } else {
                    Modifier
                },
            )
            .padding(vertical = 6.dp)
            .testTag("calendar_day_$dayNumber"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = dayNumber.toString(),
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = if (isToday || checkIn != null) FontWeight.SemiBold else FontWeight.Normal,
                fontFeatureSettings = "tnum",
            ),
            color = when {
                isToday -> colors.honeyGold
                checkIn != null -> colors.cream
                else -> colors.warmSandMuted.copy(alpha = 0.78f)
            },
            maxLines = 1,
            softWrap = false,
        )

        Box(
            modifier = Modifier.heightIn(min = 22.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            when {
                checkIn == null -> {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(colors.espressoBorder),
                    )
                }

                checkIn.connectionLevel == 0 -> {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(colors.lavender.copy(alpha = 0.14f))
                            .border(1.25.dp, colors.lavender, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "×",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                lineHeight = 12.sp,
                            ),
                            color = colors.lavender,
                        )
                    }
                }

                else -> {
                    val count = checkIn.connectionLevel.coerceIn(1, 5)
                    val topRowCount = minOf(3, count)
                    val bottomRowCount = (count - 3).coerceAtLeast(0)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(topRowCount) {
                                Box(
                                    modifier = Modifier
                                        .size(4.5.dp)
                                        .clip(CircleShape)
                                        .background(colors.sage),
                                )
                            }
                        }
                        if (bottomRowCount > 0) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                repeat(bottomRowCount) { idx ->
                                    val isPeakDot = count == 5 && idx == bottomRowCount - 1
                                    Box(
                                        modifier = Modifier
                                            .size(4.5.dp)
                                            .clip(CircleShape)
                                            .background(if (isPeakDot) colors.honeyGold else colors.aquaSage),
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

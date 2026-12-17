package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.MindfulnessStreakUiState
import com.example.ui.StreakDayStatus
import com.example.ui.theme.BrandOliveInk
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.LocalSereneHaptics
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive Daily Mindfulness Streak Tracker card for the Home Dashboard.
 * Displays consecutive mindful days, animated daily ritual ring, 7-day habit strip with
 * per-day inspection, milestone progress bar, and quick daily habit actions.
 */
@Composable
fun MindfulnessStreakCard(
    streakState: MindfulnessStreakUiState,
    onStartBreathing: () -> Unit,
    onOpenLogGratitude: () -> Unit,
    onToggleMindfulPause: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current

    var inspectedDateKey by remember(streakState.last7Days) {
        mutableStateOf(streakState.last7Days.lastOrNull()?.dateKey ?: "2026-12-14")
    }
    val inspectedDay = streakState.last7Days.firstOrNull { it.dateKey == inspectedDateKey }
        ?: streakState.last7Days.lastOrNull()

    val dailyGoalFraction = streakState.todayHabitsCompleted / 3f
    val animatedRingSweep by animateFloatAsState(
        targetValue = dailyGoalFraction * 360f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "streak_daily_ring_sweep",
    )
    val animatedMilestoneProgress by animateFloatAsState(
        targetValue = streakState.milestoneProgress,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "streak_milestone_progress",
    )

    val allHabitsDone = streakState.todayHabitsCompleted >= 3

    val cardBorderColor by animateColorAsState(
        targetValue = when {
            allHabitsDone && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.68f)
            allHabitsDone -> colors.oliveGreen.copy(alpha = 0.72f)
            else -> colors.warmBorder
        },
        animationSpec = tween(260),
        label = "streak_card_border",
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.cardSurface,
        border = BorderStroke(
            width = if (allHabitsDone) 1.25.dp else 1.dp,
            color = cardBorderColor,
        ),
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_streak_tracker_card"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (colors.isDarkCanvas) {
                        Brush.verticalGradient(
                            colors = listOf(
                                if (allHabitsDone) colors.oliveGreen.copy(alpha = 0.18f) else colors.deepPlum.copy(alpha = 0.22f),
                                colors.cardSurface,
                            ),
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                if (allHabitsDone) colors.aquaSage.copy(alpha = 0.24f) else colors.softLilac.copy(alpha = 0.16f),
                                colors.cardSurface,
                            ),
                        )
                    },
                ),
        ) {
            OliveVineCornerSprigCanvas(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(86.dp),
                leafColor = colors.sage,
                stemColor = colors.oliveGreen,
                accentColor = colors.honeyGold,
            )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Row: Animated Daily Ritual Ring + Streak Count + Best Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    // Animated Streak Flame inside Daily Habit Progress Ring
                    val flameBg by animateColorAsState(
                        targetValue = if (allHabitsDone) colors.oliveGreen else colors.honeyGold,
                        animationSpec = tween(280),
                        label = "streak_flame_bg",
                    )
                    val flameTint by animateColorAsState(
                        targetValue = if (allHabitsDone) colors.honeyGold else BrandOliveInk,
                        animationSpec = tween(280),
                        label = "streak_flame_tint",
                    )
                    val ringInfinite = rememberInfiniteTransition(label = "streak_ring_shimmer")
                    val ringShimmerPhase by ringInfinite.animateFloat(
                        initialValue = 0f,
                        targetValue = (2.0 * PI).toFloat(),
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 5400, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart,
                        ),
                        label = "streak_ring_shimmer_phase",
                    )
                    Box(
                        modifier = Modifier.size(58.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val trackColor = colors.warmBorder.copy(alpha = if (colors.isDarkCanvas) 0.55f else 0.72f)
                        val startColor = colors.honeyGold
                        val midColor = colors.sage
                        val endColor = if (colors.isDarkCanvas) colors.aquaSage else colors.oliveGreen
                        val haloColor = colors.honeyGold.copy(alpha = if (allHabitsDone) 0.48f else 0.24f)
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val strokeWidth = 4.5.dp.toPx()
                            val inset = strokeWidth / 2f + 1.5.dp.toPx()
                            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                            val topLeft = Offset(inset, inset)
                            val pulse = 0.5f + 0.5f * sin(ringShimmerPhase.toDouble()).toFloat()
                            val counterPulse = 0.5f + 0.5f * cos(ringShimmerPhase.toDouble()).toFloat()
                            val outerRadius = size.minDimension / 2f - 0.75.dp.toPx()

                            // Whisper-soft breathing botanical completion aura behind the ring
                            if (allHabitsDone || animatedRingSweep > 0f) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            colors.honeyGold.copy(
                                                alpha = if (allHabitsDone) {
                                                    (if (colors.isDarkCanvas) 0.16f else 0.22f) + 0.08f * pulse
                                                } else {
                                                    (if (colors.isDarkCanvas) 0.06f else 0.09f) + 0.03f * pulse
                                                },
                                            ),
                                            colors.sage.copy(
                                                alpha = if (allHabitsDone) 0.08f + 0.04f * counterPulse else 0.03f,
                                            ),
                                            Color.Transparent,
                                        ),
                                        center = center,
                                        radius = size.minDimension / 2f,
                                    ),
                                    radius = size.minDimension / 2f,
                                    center = center,
                                )
                            }

                            // Delicate outer hairline halo
                            drawCircle(
                                color = haloColor.copy(alpha = (haloColor.alpha + (if (allHabitsDone) 0.14f * pulse else 0.05f * pulse)).coerceIn(0f, 1f)),
                                radius = outerRadius,
                                style = Stroke(width = 0.75.dp.toPx()),
                            )

                            // Four subtle cardinal botanical dew beads on outer halo when all daily habits complete
                            if (allHabitsDone) {
                                for (i in 0 until 4) {
                                    val angleRad = (i * 90.0 - 90.0) * PI / 180.0
                                    val dewAlpha = if (i % 2 == 0) 0.42f + 0.42f * pulse else 0.42f + 0.42f * counterPulse
                                    drawCircle(
                                        color = colors.honeyGold.copy(alpha = dewAlpha),
                                        radius = (1.05f + 0.35f * (if (i % 2 == 0) pulse else counterPulse)).dp.toPx(),
                                        center = Offset(
                                            x = center.x + (outerRadius * cos(angleRad)).toFloat(),
                                            y = center.y + (outerRadius * sin(angleRad)).toFloat(),
                                        ),
                                    )
                                }
                            }

                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            )
                            if (animatedRingSweep > 0f) {
                                // Subtle warm luminous under-bloom along active progress sweep
                                drawArc(
                                    color = colors.honeyGold.copy(
                                        alpha = (if (allHabitsDone) 0.20f else 0.12f) + 0.07f * pulse,
                                    ),
                                    startAngle = -90f,
                                    sweepAngle = animatedRingSweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth + 2.8.dp.toPx(), cap = StrokeCap.Round),
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        listOf(startColor, midColor, endColor, startColor),
                                    ),
                                    startAngle = -90f,
                                    sweepAngle = animatedRingSweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                )
                                val radius = arcSize.width / 2f
                                // Gentle orbiting specular shimmer travelling along the active sweep arc
                                if (animatedRingSweep > 28f) {
                                    val orbitFraction = (ringShimmerPhase / (2.0 * PI)).toFloat().coerceIn(0f, 1f)
                                    val glintAngle = (-90f + animatedRingSweep * orbitFraction) * PI / 180.0
                                    val edgeFade = sin(orbitFraction * PI).toFloat().coerceIn(0f, 1f)
                                    drawCircle(
                                        color = colors.boneWhite.copy(alpha = 0.56f * edgeFade),
                                        radius = 1.65.dp.toPx(),
                                        center = Offset(
                                            x = center.x + (radius * cos(glintAngle)).toFloat(),
                                            y = center.y + (radius * sin(glintAngle)).toFloat(),
                                        ),
                                    )
                                }
                                // Crisp Honey Gold specular bead with soft warm halo at the leading arc tip
                                if (animatedRingSweep > 12f) {
                                    val rad = ((-90f + animatedRingSweep) * PI / 180.0)
                                    val tipCenter = Offset(
                                        x = center.x + (radius * cos(rad)).toFloat(),
                                        y = center.y + (radius * sin(rad)).toFloat(),
                                    )
                                    drawCircle(
                                        color = colors.honeyGold.copy(alpha = 0.36f + 0.22f * pulse),
                                        radius = 3.8.dp.toPx(),
                                        center = tipCenter,
                                    )
                                    drawCircle(
                                        color = colors.boneWhite.copy(alpha = 0.94f),
                                        radius = 2.dp.toPx(),
                                        center = tipCenter,
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = flameBg,
                            border = BorderStroke(
                                1.dp,
                                colors.honeyGold.copy(alpha = if (allHabitsDone) 0.72f else 0.55f),
                            ),
                            modifier = Modifier.size(38.dp),
                        ) {
                            Box(
                                modifier = Modifier.background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            colors.boneWhite.copy(alpha = if (allHabitsDone) 0.16f else 0.22f),
                                            Color.Transparent,
                                        ),
                                    ),
                                ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = stringResource(R.string.streak_title),
                                    tint = flameTint,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "${streakState.currentStreakDays} ${stringResource(R.string.streak_day_plural)}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .testTag("streak_count_text"),
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (colors.isDarkCanvas) colors.sageContainer else colors.aquaSage.copy(alpha = 0.62f),
                                border = BorderStroke(
                                    1.dp,
                                    if (allHabitsDone && colors.isDarkCanvas) {
                                        colors.honeyGold.copy(alpha = 0.56f)
                                    } else {
                                        colors.warmBorder.copy(alpha = 0.72f)
                                    },
                                ),
                            ) {
                                Text(
                                    text = "${streakState.todayHabitsCompleted}/3 today",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        Text(
                            text = if (allHabitsDone) {
                                stringResource(R.string.streak_complete_subtitle)
                            } else if (streakState.daysToMilestone > 0) {
                                "${streakState.daysToMilestone} days to your ${streakState.nextMilestoneDays}-day milestone"
                            } else {
                                stringResource(R.string.streak_keep_going_subtitle)
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Best Streak Trophy Pill
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (colors.isDarkCanvas) colors.softSurface else colors.cream,
                    border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.55f)),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EmojiEvents,
                            contentDescription = stringResource(R.string.streak_best_label),
                            tint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${streakState.bestStreakDays}d",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }

            // 7-Day Interactive Streak Strip
            if (streakState.last7Days.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    streakState.last7Days.forEach { day ->
                        StreakDayBubble(
                            day = day,
                            selected = day.dateKey == inspectedDateKey,
                            onClick = {
                                haptics.onSegmentSelect()
                                inspectedDateKey = day.dateKey
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Selected Day Summary + Next Milestone Progress Track
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (inspectedDay != null) {
                    AnimatedContent(
                        targetState = inspectedDay.summaryText,
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                        label = "streak_day_summary",
                    ) { summary ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${streakState.currentStreakDays}/${streakState.nextMilestoneDays}d",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = if (colors.isDarkCanvas) colors.honeyGold else colors.sageDeep,
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (colors.isDarkCanvas) colors.softSurface else colors.warmStone.copy(alpha = 0.36f),
                    border = BorderStroke(
                        0.75.dp,
                        if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.28f) else colors.warmBorder.copy(alpha = 0.72f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedMilestoneProgress.coerceAtLeast(0.06f))
                                .height(9.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            colors.honeyGold,
                                            colors.sage,
                                            if (colors.isDarkCanvas) colors.aquaSage else colors.oliveGreen,
                                        ),
                                    ),
                                ),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 2.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(colors.boneWhite.copy(alpha = 0.85f)),
                            )
                        }
                    }
                }
            }

            // Quick Daily Habit Chips (48dp accessible touch height)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DailyHabitChip(
                    label = stringResource(R.string.streak_habit_breathe),
                    icon = Icons.Outlined.Spa,
                    completed = streakState.todayHasBreathing,
                    onClick = {
                        haptics.onConfirm()
                        onStartBreathing()
                    },
                    testTag = "streak_habit_breathe",
                    modifier = Modifier.weight(1f),
                )
                DailyHabitChip(
                    label = stringResource(R.string.streak_habit_gratitude),
                    icon = Icons.Outlined.FavoriteBorder,
                    completed = streakState.todayHasGratitude,
                    onClick = {
                        haptics.onConfirm()
                        onOpenLogGratitude()
                    },
                    testTag = "streak_habit_gratitude",
                    modifier = Modifier.weight(1f),
                )
                DailyHabitChip(
                    label = stringResource(R.string.streak_habit_pause),
                    icon = Icons.Outlined.SelfImprovement,
                    completed = streakState.todayPauseCompleted,
                    onClick = {
                        val willCompleteAll = !streakState.todayPauseCompleted &&
                            streakState.todayHasBreathing &&
                            streakState.todayHasGratitude
                        if (willCompleteAll) {
                            haptics.onCelebration()
                        } else {
                            haptics.onToggle(isOn = !streakState.todayPauseCompleted)
                        }
                        onToggleMindfulPause()
                    },
                    testTag = "streak_habit_pause",
                    modifier = Modifier.weight(1f),
                )
            }
        }
        }
    }
}

@Composable
private fun StreakDayBubble(
    day: StreakDayStatus,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val bubbleBg by animateColorAsState(
        targetValue = when {
            day.isCompleted && day.isToday -> colors.deepPlum
            day.isCompleted -> colors.oliveGreen
            else -> colors.warmBorder.copy(alpha = 0.42f)
        },
        animationSpec = tween(260),
        label = "streak_bubble_bg_${day.dateKey}",
    )

    val selectedPillBg by animateColorAsState(
        targetValue = when {
            selected && !colors.isDarkCanvas -> colors.softLilac.copy(alpha = 0.52f)
            selected -> colors.softSurface.copy(alpha = 0.88f)
            else -> Color.Transparent
        },
        animationSpec = tween(220),
        label = "streak_day_sel_bg_${day.dateKey}",
    )
    val indicatorColor by animateColorAsState(
        targetValue = when {
            selected && colors.isDarkCanvas -> colors.honeyGold
            selected -> colors.oliveGreen
            else -> Color.Transparent
        },
        animationSpec = tween(220),
        label = "streak_day_ind_${day.dateKey}",
    )

    Column(
        modifier = modifier
            .heightIn(min = 64.dp)
            .serenePressClickable(
                pressedScale = 0.95f,
                clipShape = RoundedCornerShape(16.dp),
                onClick = onClick,
            )
            .background(selectedPillBg)
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag("streak_day_${day.dateKey}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = day.dayLetter,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (day.isToday || selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (day.isToday || selected) colors.textPrimary else colors.textSecondary,
            maxLines = 1,
            softWrap = false,
        )

        Surface(
            shape = CircleShape,
            color = bubbleBg,
            border = if (day.isToday && day.isCompleted) {
                BorderStroke(1.25.dp, colors.honeyGold)
            } else if (day.isToday) {
                BorderStroke(1.25.dp, if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen)
            } else if (!day.isCompleted) {
                BorderStroke(0.75.dp, colors.warmBorder.copy(alpha = if (colors.isDarkCanvas) 0.85f else 0.75f))
            } else if (colors.isDarkCanvas) {
                BorderStroke(0.75.dp, colors.sage.copy(alpha = 0.50f))
            } else {
                null
            },
            modifier = Modifier.size(32.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (day.isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "${day.shortDateLabel} completed",
                        tint = if (day.isToday) colors.honeyGold else colors.boneWhite,
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    Text(
                        text = day.dayNumber,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.textSecondary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // Crisp 12dp Olive/Gold cadence underline dot for the currently inspected day
        Box(
            modifier = Modifier
                .width(12.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(indicatorColor),
        )
    }
}

@Composable
private fun DailyHabitChip(
    label: String,
    icon: ImageVector,
    completed: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val containerColor by animateColorAsState(
        targetValue = when {
            completed && !colors.isDarkCanvas -> colors.aquaSage.copy(alpha = 0.56f)
            completed -> colors.sageContainer
            else -> colors.cardSurface
        },
        animationSpec = tween(240),
        label = "habit_chip_bg_$testTag",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            completed && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.62f)
            completed -> colors.oliveGreen.copy(alpha = 0.72f)
            else -> colors.warmBorder
        },
        animationSpec = tween(240),
        label = "habit_chip_border_$testTag",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            completed && colors.isDarkCanvas -> colors.honeyGold
            completed -> colors.sageDeep
            else -> colors.textPrimary
        },
        animationSpec = tween(240),
        label = "habit_chip_content_$testTag",
    )

    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(if (completed) 1.25.dp else 1.dp, borderColor),
        modifier = modifier
            .heightIn(min = 48.dp)
            .serenePressClickable(
                pressedScale = 0.96f,
                clipShape = RoundedCornerShape(50),
                onClick = onClick,
            )
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = if (completed) Icons.Rounded.Check else icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

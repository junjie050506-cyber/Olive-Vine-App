package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Brush
import com.example.R
import com.example.ui.WeekDayItem
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.LocalSereneHaptics

/**
 * Tactile Material 3 spring press scale driven by an existing [InteractionSource].
 */
@Composable
fun Modifier.serenePressScale(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "serene_press_scale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Smooth vertical odometer-style rolling counter for live metrics, streaks, and scores.
 */
@Composable
fun RollingCounterText(
    count: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
) {
    AnimatedContent(
        targetState = count,
        transitionSpec = {
            val increasing = targetState >= initialState
            val enterOffset: (Int) -> Int = { height -> if (increasing) height / 2 else -height / 2 }
            val exitOffset: (Int) -> Int = { height -> if (increasing) -height / 2 else height / 2 }
            (slideInVertically(
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = enterOffset,
            ) + fadeIn(tween(180))).togetherWith(
                slideOutVertically(
                    animationSpec = tween(160, easing = FastOutSlowInEasing),
                    targetOffsetY = exitOffset,
                ) + fadeOut(tween(130)),
            ).using(SizeTransform(clip = false))
        },
        modifier = modifier,
        label = "rolling_counter_$prefix$suffix",
    ) { animatedValue ->
        Text(
            text = "$prefix$animatedValue$suffix",
            style = style.copy(fontFeatureSettings = "tnum"),
            color = color,
            maxLines = maxLines,
            overflow = overflow,
        )
    }
}

/**
 * Self-contained clickable modifier with subtle Material 3 spring press scaling
 * and crisp ripple containment.
 */
@Composable
fun Modifier.serenePressClickable(
    enabled: Boolean = true,
    role: Role? = null,
    pressedScale: Float = 0.97f,
    clipShape: Shape? = null,
    onClick: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val scaled = this.serenePressScale(
        interactionSource = interactionSource,
        enabled = enabled,
        pressedScale = pressedScale,
    )
    val clipped = if (clipShape != null) scaled.clip(clipShape) else scaled
    return clipped.clickable(
        interactionSource = interactionSource,
        indication = LocalIndication.current,
        enabled = enabled,
        role = role,
        onClick = onClick,
    )
}

/**
 * Custom 4-petal botanical clover emblem drawn cleanly on Canvas, matching
 * SereneSpace's signature sage-green wellness mark.
 */
@Composable
fun BotanicalFourPetalIcon(
    modifier: Modifier = Modifier,
    color: Color = SereneTheme.colors.warmSandText,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.22f
        val offset = minOf(w, h) * 0.21f
        val stroke = minOf(w, h) * 0.085f

        val centers = listOf(
            Offset(cx, cy - offset),
            Offset(cx, cy + offset),
            Offset(cx - offset, cy),
            Offset(cx + offset, cy),
        )
        centers.forEach { pt ->
            drawCircle(
                color = color,
                radius = r,
                center = pt,
                style = Stroke(width = stroke),
            )
        }
    }
}

/**
 * Editorial circular monogram / warm portrait avatar for Alex and specialists.
 */
@Composable
fun WarmInitialsAvatar(
    initials: String,
    colorIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    photoUrl: String? = null,
    @DrawableRes drawableRes: Int? = null,
) {
    val palette = SereneTheme.colors
    val context = LocalContext.current
    val bg = when (colorIndex % 4) {
        0 -> palette.mochaSoft
        1 -> palette.sageContainer
        2 -> palette.terracottaContainer
        else -> palette.warmBorder
    }
    val fg = when (colorIndex % 4) {
        0 -> palette.mocha
        1 -> palette.sageDeep
        2 -> palette.mochaDark
        else -> palette.textPrimary
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(
                width = 1.25.dp,
                color = if (palette.isDarkCanvas) {
                    palette.honeyGold.copy(alpha = 0.48f)
                } else {
                    palette.warmBorder.copy(alpha = 0.85f)
                },
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (size.value * 0.36f).sp,
            ),
            color = fg,
        )
        if (drawableRes != null) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = "Profile portrait",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        } else if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(photoUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "Google account profile picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        }
    }
}

/**
 * Clean editorial top header with back chevron or avatar, centered title, and bell action.
 */
@Composable
fun SereneTopBar(
    title: String,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = false,
    onBack: (() -> Unit)? = null,
    leadingAvatarInitials: String? = null,
    leadingAvatarPhotoUrl: String? = null,
    onNotificationClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val contentTint = if (darkTheme) colors.warmSandText else colors.textPrimary
    val pillBg = if (darkTheme) {
        colors.nocturnalPlum.copy(alpha = 0.48f)
    } else {
        colors.cardSurface.copy(alpha = if (colors.isDarkCanvas) 0.88f else 0.96f)
    }
    val pillBorder = when {
        darkTheme -> colors.lavender.copy(alpha = 0.28f)
        colors.isDarkCanvas -> colors.lavender.copy(alpha = 0.24f)
        else -> colors.warmBorder.copy(alpha = 0.85f)
    }
    val pillElevation = if (darkTheme || colors.isDarkCanvas) 0.dp else 1.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            when {
                onBack != null -> {
                    IconButton(
                        onClick = {
                            haptics.onSoftTap()
                            onBack()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("top_bar_back"),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = pillBg,
                            border = BorderStroke(1.dp, pillBorder),
                            shadowElevation = pillElevation,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = stringResource(R.string.action_back),
                                    tint = contentTint,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }
                leadingAvatarInitials != null -> {
                    WarmInitialsAvatar(
                        initials = leadingAvatarInitials,
                        colorIndex = 0,
                        size = 40.dp,
                        photoUrl = leadingAvatarPhotoUrl,
                    )
                }
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FrauncesFontFamily,
                fontWeight = FontWeight.SemiBold,
            ),
            color = contentTint,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .semantics { heading() },
        )

        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            when {
                trailingContent != null -> trailingContent()
                onNotificationClick != null -> {
                    IconButton(
                        onClick = {
                            haptics.onSoftTap()
                            onNotificationClick()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("top_bar_notification"),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = pillBg,
                            border = BorderStroke(1.dp, pillBorder),
                            shadowElevation = pillElevation,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = stringResource(R.string.action_notifications),
                                    tint = contentTint,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive 7-day horizontal week strip matching the SereneSpace editorial mockups.
 */
@Composable
fun HorizontalWeekStrip(
    days: List<WeekDayItem>,
    selectedDateKey: String,
    highlightedDateKeys: Set<String>,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val listState = rememberLazyListState()
    val canScrollStart by remember { derivedStateOf { listState.canScrollBackward } }
    val canScrollEnd by remember { derivedStateOf { listState.canScrollForward } }
    Box(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 20.dp),
        ) {
        items(days, key = { it.dateKey }) { day ->
            val isSelected = day.dateKey == selectedDateKey
            val hasActivity = day.dateKey in highlightedDateKeys
            val activeAccent = if (colors.isDarkCanvas) colors.honeyGold else colors.mocha
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) activeAccent else colors.warmBorder,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "week_day_border_${day.dateKey}",
            )
            val cardColor by animateColorAsState(
                targetValue = if (isSelected) colors.cardSurface else colors.cardSurface.copy(alpha = 0.78f),
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "week_day_bg_${day.dateKey}",
            )
            val selectedScale by animateFloatAsState(
                targetValue = if (isSelected) 1.04f else 1f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                label = "week_day_scale_${day.dateKey}",
            )
            val dotWidth by animateDpAsState(
                targetValue = if (isSelected) 14.dp else 5.dp,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium),
                label = "week_day_dot_${day.dateKey}",
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = cardColor,
                border = BorderStroke(
                    width = if (isSelected) 1.25.dp else 0.75.dp,
                    color = borderColor,
                ),
                shadowElevation = if (isSelected && !colors.isDarkCanvas) 2.dp else 0.dp,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = selectedScale
                        scaleY = selectedScale
                    }
                    .widthIn(min = 48.dp)
                    .heightIn(min = 74.dp)
                    .semantics(mergeDescendants = true) {
                        this.selected = isSelected
                        stateDescription = if (hasActivity) "Has entries" else "No entries"
                        contentDescription = "${day.displayDate}, ${if (hasActivity) "has logged entries" else "no entries"}"
                    }
                    .serenePressClickable(
                        role = Role.Tab,
                        pressedScale = 0.95f,
                        clipShape = RoundedCornerShape(20.dp),
                        onClick = {
                            haptics.onSegmentSelect()
                            onSelectDate(day.dateKey)
                        },
                    )
                    .testTag("week_day_${day.dateKey}"),
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .heightIn(min = 74.dp)
                        .background(
                            if (isSelected) {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        if (colors.isDarkCanvas) {
                                            colors.honeyGold.copy(alpha = 0.16f)
                                        } else {
                                            colors.aquaSage.copy(alpha = 0.30f)
                                        },
                                        Color.Transparent,
                                    ),
                                )
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Transparent),
                                )
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                    ) {
                        Text(
                            text = day.dayLetter,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            color = if (isSelected) activeAccent else colors.textSecondary,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Text(
                            text = day.dayNumber,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Box(
                            modifier = Modifier
                                .width(dotWidth)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isSelected && hasActivity -> colors.honeyGold
                                        isSelected -> activeAccent
                                        hasActivity -> colors.sage
                                        else -> Color.Transparent
                                    },
                                )
                                .then(
                                    if (isSelected && hasActivity) {
                                        Modifier.border(1.dp, colors.oliveGreen.copy(alpha = 0.72f), CircleShape)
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
        SereneHorizontalEdgeFadeOverlay(
            canScrollBackward = canScrollStart,
            canScrollForward = canScrollEnd,
            fadeColor = colors.canvas,
            fadeWidth = 20.dp,
            modifier = Modifier.matchParentSize(),
        )
    }
}

/**
 * Scroll-reactive 1.dp hairline separator placed below pinned headers so scrolling content
 * glides cleanly underneath without visual harshness when resting at the top.
 */
@Composable
fun SereneScrollAwareTopDivider(
    scrolled: Boolean,
    darkTheme: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val dividerAlpha by animateFloatAsState(
        targetValue = if (scrolled) 1f else 0f,
        animationSpec = tween(200),
        label = "serene_top_divider_alpha",
    )
    val lineColor = if (darkTheme || colors.isDarkCanvas) {
        colors.honeyGold.copy(alpha = 0.24f)
    } else {
        colors.warmBorder.copy(alpha = 0.90f)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .graphicsLayer { alpha = dividerAlpha }
            .background(lineColor),
    )
}

/**
 * Scroll-reactive top canvas scrim spanning the status-bar safe area on full-bleed
 * scrollable screens so scrolled cards never clash harshly with system status bar icons.
 */
@Composable
fun SereneStatusBarScrollScrim(
    scrolled: Boolean,
    modifier: Modifier = Modifier,
    scrimColor: Color = SereneTheme.colors.canvas,
) {
    val scrimAlpha by animateFloatAsState(
        targetValue = if (scrolled) 1f else 0f,
        animationSpec = tween(220),
        label = "serene_status_scrim_alpha",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = scrimAlpha }
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        scrimColor.copy(alpha = 0.94f),
                        scrimColor.copy(alpha = 0.72f),
                        Color.Transparent,
                    ),
                ),
            )
            .statusBarsPadding()
            .height(16.dp),
    )
}

/**
 * Subtle, RTL-safe horizontal edge-fade overlay that appears only when a horizontal strip
 * or carousel has off-screen content in that direction.
 */
@Composable
fun SereneHorizontalEdgeFadeOverlay(
    canScrollBackward: Boolean,
    canScrollForward: Boolean,
    fadeColor: Color = SereneTheme.colors.canvas,
    fadeWidth: Dp = 24.dp,
    modifier: Modifier = Modifier,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val startAlpha by animateFloatAsState(
        targetValue = if (canScrollBackward) 1f else 0f,
        animationSpec = tween(180),
        label = "edge_fade_start",
    )
    val endAlpha by animateFloatAsState(
        targetValue = if (canScrollForward) 1f else 0f,
        animationSpec = tween(180),
        label = "edge_fade_end",
    )
    val startColors = if (isRtl) {
        listOf(Color.Transparent, fadeColor.copy(alpha = 0.92f))
    } else {
        listOf(fadeColor.copy(alpha = 0.92f), Color.Transparent)
    }
    val endColors = if (isRtl) {
        listOf(fadeColor.copy(alpha = 0.92f), Color.Transparent)
    } else {
        listOf(Color.Transparent, fadeColor.copy(alpha = 0.92f))
    }
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(fadeWidth)
                .graphicsLayer { alpha = startAlpha }
                .background(Brush.horizontalGradient(colors = startColors)),
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(fadeWidth)
                .graphicsLayer { alpha = endAlpha }
                .background(Brush.horizontalGradient(colors = endColors)),
        )
    }
}

/**
 * Subtle, clearly labeled notice shown wherever AI output appears when Firebase AI Logic is not enabled.
 */
@Composable
fun SampleAiNoticeBanner(
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false,
) {
    val colors = SereneTheme.colors
    val useDarkStyling = darkSurface || colors.isDarkCanvas
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (darkSurface) {
            colors.nocturnalPlum.copy(alpha = 0.62f)
        } else if (colors.isDarkCanvas) {
            colors.softSurface.copy(alpha = 0.72f)
        } else {
            colors.softLilac.copy(alpha = 0.38f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (useDarkStyling) colors.honeyGold.copy(alpha = 0.32f) else colors.warmBorder,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = if (useDarkStyling) colors.honeyGold else colors.oliveGreen,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = stringResource(R.string.ai_sample_notice),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = PlusJakartaSansFontFamily),
                color = if (darkSurface) colors.cream.copy(alpha = 0.94f) else colors.textPrimary,
            )
        }
    }
}

/**
 * Custom editorial Olive & Vine Canvas illustration for the Therapist Appointment empty state,
 * depicting a warm serene dialogue between client and clinician beneath an arched botanical halo.
 */
@Composable
fun TherapistEmptyIllustration(modifier: Modifier = Modifier) {
    val colors = SereneTheme.colors
    val infinite = rememberInfiniteTransition(label = "therapist_empty_breath")
    val breath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "therapist_empty_float",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val floatDy = (breath - 0.5f) * h * 0.016f

        // Organic Soft Lilac & Aqua Sage watercolor backdrop blob
        val blobPath = Path().apply {
            moveTo(w * 0.14f, h * 0.64f)
            cubicTo(w * 0.06f, h * 0.28f, w * 0.42f, h * 0.10f, w * 0.74f, h * 0.20f)
            cubicTo(w * 0.96f, h * 0.28f, w * 0.96f, h * 0.78f, w * 0.68f, h * 0.86f)
            cubicTo(w * 0.42f, h * 0.94f, w * 0.18f, h * 0.84f, w * 0.14f, h * 0.64f)
            close()
        }
        drawPath(
            path = blobPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.22f else 0.58f),
                    colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.18f else 0.48f),
                ),
            ),
        )

        // Delicate Honey Gold arched botanical halo behind figures
        val haloArch = Path().apply {
            moveTo(w * 0.18f, h * 0.80f)
            lineTo(w * 0.18f, h * 0.40f)
            cubicTo(w * 0.18f, h * 0.12f, w * 0.82f, h * 0.12f, w * 0.82f, h * 0.40f)
            lineTo(w * 0.82f, h * 0.80f)
        }
        drawPath(
            path = haloArch,
            color = colors.honeyGold.copy(alpha = 0.54f + 0.14f * breath),
            style = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round),
        )

        // Delicate paired olive sprigs hugging the arched Honey Gold halo
        val leftTwig = Path().apply {
            moveTo(w * 0.14f, h * 0.36f)
            cubicTo(w * 0.17f, h * 0.28f, w * 0.22f, h * 0.23f, w * 0.29f, h * 0.21f)
        }
        drawPath(
            path = leftTwig,
            color = colors.oliveGreen.copy(alpha = 0.52f),
            style = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round),
        )
        val leftLeafUpper = Path().apply {
            moveTo(w * 0.20f, h * 0.27f)
            cubicTo(w * 0.17f, h * 0.20f, w * 0.22f, h * 0.16f, w * 0.27f, h * 0.18f)
            cubicTo(w * 0.25f, h * 0.23f, w * 0.22f, h * 0.26f, w * 0.20f, h * 0.27f)
            close()
        }
        val leftLeafLower = Path().apply {
            moveTo(w * 0.16f, h * 0.33f)
            cubicTo(w * 0.11f, h * 0.29f, w * 0.10f, h * 0.24f, w * 0.14f, h * 0.22f)
            cubicTo(w * 0.17f, h * 0.25f, w * 0.17f, h * 0.30f, w * 0.16f, h * 0.33f)
            close()
        }
        drawPath(leftLeafUpper, color = colors.sage.copy(alpha = 0.68f))
        drawPath(leftLeafLower, color = colors.oliveGreen.copy(alpha = 0.46f))
        drawCircle(color = colors.honeyGold.copy(alpha = 0.82f), radius = w * 0.015f, center = Offset(w * 0.25f, h * 0.24f))

        val rightTwig = Path().apply {
            moveTo(w * 0.86f, h * 0.34f)
            cubicTo(w * 0.83f, h * 0.26f, w * 0.78f, h * 0.21f, w * 0.71f, h * 0.19f)
        }
        drawPath(
            path = rightTwig,
            color = colors.oliveGreen.copy(alpha = 0.52f),
            style = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round),
        )
        val rightLeafUpper = Path().apply {
            moveTo(w * 0.80f, h * 0.25f)
            cubicTo(w * 0.83f, h * 0.18f, w * 0.78f, h * 0.14f, w * 0.73f, h * 0.16f)
            cubicTo(w * 0.75f, h * 0.21f, w * 0.78f, h * 0.24f, w * 0.80f, h * 0.25f)
            close()
        }
        val rightLeafLower = Path().apply {
            moveTo(w * 0.84f, h * 0.31f)
            cubicTo(w * 0.89f, h * 0.27f, w * 0.90f, h * 0.22f, w * 0.86f, h * 0.20f)
            cubicTo(w * 0.83f, h * 0.23f, w * 0.83f, h * 0.28f, w * 0.84f, h * 0.31f)
            close()
        }
        drawPath(rightLeafUpper, color = colors.sage.copy(alpha = 0.68f))
        drawPath(rightLeafLower, color = colors.oliveGreen.copy(alpha = 0.46f))
        drawCircle(color = colors.honeyGold.copy(alpha = 0.82f), radius = w * 0.015f, center = Offset(w * 0.75f, h * 0.22f))

        // Left figure (client in tailored Botanical Sage sweater, facing warmly right)
        val clientSweater = Path().apply {
            moveTo(w * 0.14f, h * 0.86f)
            cubicTo(w * 0.13f, h * 0.64f, w * 0.21f, h * 0.545f, w * 0.32f, h * 0.545f)
            cubicTo(w * 0.43f, h * 0.545f, w * 0.48f, h * 0.65f, w * 0.48f, h * 0.86f)
            close()
        }
        drawPath(
            path = clientSweater,
            brush = Brush.verticalGradient(
                colors = listOf(colors.sage, colors.oliveGreen.copy(alpha = 0.84f)),
                startY = h * 0.54f,
                endY = h * 0.86f,
            ),
        )
        // Soft sweater knit fold & cozy Cream collar
        drawOval(
            color = colors.cream.copy(alpha = 0.78f),
            topLeft = Offset(w * 0.265f, h * 0.535f),
            size = Size(w * 0.105f, h * 0.048f),
        )
        drawPath(
            path = Path().apply {
                moveTo(w * 0.23f, h * 0.67f)
                cubicTo(w * 0.25f, h * 0.74f, w * 0.27f, h * 0.79f, w * 0.29f, h * 0.85f)
            },
            color = colors.nocturnalPlum.copy(alpha = 0.14f),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
        )
        // Client neck & chin shadow
        drawRoundRect(
            color = colors.warmStone,
            topLeft = Offset(w * 0.288f, h * 0.495f),
            size = Size(w * 0.056f, h * 0.068f),
            cornerRadius = CornerRadius(12f, 12f),
        )
        drawOval(
            color = colors.nocturnalPlum.copy(alpha = 0.14f),
            topLeft = Offset(w * 0.288f, h * 0.506f),
            size = Size(w * 0.056f, h * 0.025f),
        )
        // Client layered hair bun & sweeping crown
        drawCircle(color = colors.deepPlum, radius = w * 0.048f, center = Offset(w * 0.195f, h * 0.425f))
        val clientHairBack = Path().apply {
            moveTo(w * 0.22f, h * 0.46f)
            cubicTo(w * 0.20f, h * 0.34f, w * 0.34f, h * 0.31f, w * 0.375f, h * 0.40f)
            cubicTo(w * 0.38f, h * 0.48f, w * 0.27f, h * 0.52f, w * 0.22f, h * 0.46f)
            close()
        }
        drawPath(clientHairBack, color = colors.deepPlum)
        // Client sculpted face with warm radial tone
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(colors.cream.copy(alpha = 0.94f), colors.warmStone),
                center = Offset(w * 0.33f, h * 0.42f),
                radius = w * 0.11f,
            ),
            topLeft = Offset(w * 0.252f, h * 0.372f),
            size = Size(w * 0.128f, h * 0.142f),
        )
        // Client parted bangs with soft Lavender sheen
        val clientBangs = Path().apply {
            moveTo(w * 0.248f, h * 0.435f)
            cubicTo(w * 0.245f, h * 0.352f, w * 0.358f, h * 0.348f, w * 0.378f, h * 0.405f)
            cubicTo(w * 0.332f, h * 0.392f, w * 0.286f, h * 0.402f, w * 0.248f, h * 0.435f)
            close()
        }
        drawPath(clientBangs, color = colors.deepPlum)
        // Client serene closed eye & warm smile
        drawArc(
            color = colors.nocturnalPlum,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.312f, h * 0.425f),
            size = Size(w * 0.036f, h * 0.020f),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
        )
        drawArc(
            color = colors.nocturnalPlum,
            startAngle = 15f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.314f, h * 0.456f),
            size = Size(w * 0.044f, h * 0.030f),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
        )

        // Right figure (therapist in sculpted Bone White coat with notched Olive Green lapels, facing gently left)
        val therapistHairBack = Path().apply {
            moveTo(w * 0.56f, h * 0.34f)
            cubicTo(w * 0.64f, h * 0.22f, w * 0.85f, h * 0.25f, w * 0.845f, h * 0.44f)
            cubicTo(w * 0.845f, h * 0.55f, w * 0.72f, h * 0.54f, w * 0.58f, h * 0.48f)
            close()
        }
        drawPath(therapistHairBack, color = colors.nocturnalPlum)
        // Sculpted Bone White blazer shoulders
        val therapistCoat = Path().apply {
            moveTo(w * 0.515f, h * 0.86f)
            cubicTo(w * 0.515f, h * 0.61f, w * 0.575f, h * 0.505f, w * 0.695f, h * 0.505f)
            cubicTo(w * 0.81f, h * 0.505f, w * 0.87f, h * 0.62f, w * 0.875f, h * 0.86f)
            close()
        }
        drawPath(
            path = therapistCoat,
            brush = Brush.horizontalGradient(
                colors = listOf(colors.boneWhite, colors.cream),
                startX = w * 0.51f,
                endX = w * 0.88f,
            ),
        )
        drawPath(
            path = therapistCoat,
            color = colors.warmStone.copy(alpha = 0.72f),
            style = Stroke(width = 1.dp.toPx()),
        )
        // Inner Soft Lavender blouse V-neck & Olive Green tailored lapel
        val blouseV = Path().apply {
            moveTo(w * 0.605f, h * 0.508f)
            lineTo(w * 0.705f, h * 0.508f)
            lineTo(w * 0.645f, h * 0.665f)
            close()
        }
        drawPath(blouseV, color = colors.lavender.copy(alpha = 0.85f))
        val coatLapel = Path().apply {
            moveTo(w * 0.605f, h * 0.508f)
            lineTo(w * 0.562f, h * 0.56f)
            lineTo(w * 0.645f, h * 0.665f)
            close()
        }
        drawPath(coatLapel, color = colors.oliveGreen.copy(alpha = 0.84f))
        // Tiny Honey Gold lapel pin
        drawCircle(color = colors.honeyGold, radius = w * 0.011f, center = Offset(w * 0.596f, h * 0.568f))

        // Therapist neck & chin shadow
        drawRoundRect(
            color = colors.warmStone,
            topLeft = Offset(w * 0.630f, h * 0.455f),
            size = Size(w * 0.058f, h * 0.068f),
            cornerRadius = CornerRadius(12f, 12f),
        )
        drawOval(
            color = colors.nocturnalPlum.copy(alpha = 0.14f),
            topLeft = Offset(w * 0.630f, h * 0.466f),
            size = Size(w * 0.058f, h * 0.025f),
        )
        // Therapist sculpted face with warm sunlit tone
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(colors.cream.copy(alpha = 0.94f), colors.warmStone),
                center = Offset(w * 0.645f, h * 0.385f),
                radius = w * 0.12f,
            ),
            topLeft = Offset(w * 0.585f, h * 0.322f),
            size = Size(w * 0.136f, h * 0.152f),
        )
        // Therapist front hair sweep + sunlit crown highlight
        val therapistBangs = Path().apply {
            moveTo(w * 0.585f, h * 0.365f)
            cubicTo(w * 0.605f, h * 0.295f, w * 0.725f, h * 0.298f, w * 0.732f, h * 0.398f)
            cubicTo(w * 0.698f, h * 0.358f, w * 0.642f, h * 0.348f, w * 0.585f, h * 0.365f)
            close()
        }
        drawPath(therapistBangs, color = colors.nocturnalPlum)
        drawArc(
            color = colors.honeyGold.copy(alpha = 0.32f),
            startAngle = 215f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = Offset(w * 0.605f, h * 0.285f),
            size = Size(w * 0.14f, h * 0.085f),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
        )
        // Delicate Honey Gold glasses & warm listening smile
        drawCircle(
            color = colors.honeyGold,
            radius = w * 0.022f,
            center = Offset(w * 0.628f, h * 0.394f),
            style = Stroke(width = 1.2.dp.toPx()),
        )
        drawCircle(color = colors.nocturnalPlum, radius = w * 0.007f, center = Offset(w * 0.628f, h * 0.394f))
        drawArc(
            color = colors.nocturnalPlum,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.614f, h * 0.424f),
            size = Size(w * 0.044f, h * 0.028f),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
        )

        // Warm living dialogue resonance arcs & editorial 4-point sparkles rising between them
        drawArc(
            color = colors.honeyGold.copy(alpha = 0.48f + 0.24f * breath),
            startAngle = 225f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(w * 0.415f, h * 0.285f - floatDy),
            size = Size(w * 0.12f, h * 0.08f),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
        )
        drawArc(
            color = colors.lavender.copy(alpha = 0.56f + 0.22f * (1f - breath)),
            startAngle = 230f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = Offset(w * 0.440f, h * 0.245f - floatDy * 1.3f),
            size = Size(w * 0.085f, h * 0.06f),
            style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round),
        )
        // Two tiny editorial diamond sparkles floating softly between client & therapist
        fun drawTinyStar(cx: Float, cy: Float, r: Float, starColor: Color) {
            val star = Path().apply {
                moveTo(cx, cy - r)
                quadraticTo(cx, cy, cx + r, cy)
                quadraticTo(cx, cy, cx, cy + r)
                quadraticTo(cx, cy, cx - r, cy)
                quadraticTo(cx, cy, cx, cy - r)
                close()
            }
            drawPath(star, color = starColor)
        }
        drawTinyStar(w * 0.468f, h * 0.345f - floatDy, w * 0.026f, colors.honeyGold.copy(alpha = 0.82f + 0.16f * breath))
        drawTinyStar(w * 0.512f, h * 0.275f + floatDy * 0.7f, w * 0.019f, colors.lavender.copy(alpha = 0.88f))
    }
}

enum class MainNavTab(val route: String) {
    HOME("home"),
    MINDFUL_AI("mindful_ai"),
    RESOURCES("resources"),
    PROFILE("profile"),
}

/**
 * Persistent 5-item warm bottom navigation bar featuring the prominent center Sage Green
 * circular button with the 4-petal botanical emblem. Respects system navigationBarsPadding.
 */
@Composable
fun SereneBottomNavBar(
    currentTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
    onLaunchBreathing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.cardSurface,
        shadowElevation = if (colors.isDarkCanvas) 0.dp else 3.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        border = BorderStroke(
            width = 0.75.dp,
            color = if (colors.isDarkCanvas) colors.warmBorder else colors.warmBorder.copy(alpha = 0.92f),
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NavTabItem(
                    label = stringResource(R.string.nav_home),
                    selected = currentTab == MainNavTab.HOME,
                    selectedIcon = Icons.Rounded.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    testTag = "nav_tab_home",
                    onClick = {
                        haptics.onSegmentSelect()
                        onSelectTab(MainNavTab.HOME)
                    },
                    modifier = Modifier.weight(1f),
                )
                NavTabItem(
                    label = stringResource(R.string.nav_mindful_ai),
                    selected = currentTab == MainNavTab.MINDFUL_AI,
                    selectedIcon = Icons.Rounded.Psychology,
                    unselectedIcon = Icons.Outlined.Psychology,
                    testTag = "nav_tab_mindful_ai",
                    onClick = {
                        haptics.onSegmentSelect()
                        onSelectTab(MainNavTab.MINDFUL_AI)
                    },
                    modifier = Modifier.weight(1f),
                )

                // Center Hero Action: Olive & Vine 58.dp circular Olive Green pill with Honey Gold rim & living breathing halo
                val fabBreathTransition = rememberInfiniteTransition(label = "nav_fab_breath")
                val fabBreath by fabBreathTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                    label = "nav_fab_breath_phase",
                )
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .graphicsLayer {
                                val s = 0.96f + (0.10f * fabBreath)
                                scaleX = s
                                scaleY = s
                                alpha = (0.10f + 0.16f * (1f - fabBreath)).coerceIn(0f, 0.28f)
                            }
                            .clip(CircleShape)
                            .background(colors.sage.copy(alpha = 0.28f)),
                    )
                    Surface(
                        shape = CircleShape,
                        color = colors.oliveGreen,
                        shadowElevation = if (colors.isDarkCanvas) 2.dp else 4.dp,
                        border = BorderStroke(1.25.dp, colors.honeyGold.copy(alpha = 0.78f)),
                        modifier = Modifier
                            .size(56.dp)
                            .semantics { contentDescription = "Start guided breathing session" }
                            .serenePressClickable(
                                role = Role.Button,
                                pressedScale = 0.94f,
                                clipShape = CircleShape,
                                onClick = {
                                    haptics.onConfirm()
                                    onLaunchBreathing()
                                },
                            )
                            .testTag("nav_center_breathe_fab"),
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
                            OliveVineBrandEmblem(
                                size = 46.dp,
                                showMedallion = true,
                            )
                        }
                    }
                }

                NavTabItem(
                    label = stringResource(R.string.nav_resources),
                    selected = currentTab == MainNavTab.RESOURCES,
                    selectedIcon = Icons.Rounded.MenuBook,
                    unselectedIcon = Icons.Outlined.MenuBook,
                    testTag = "nav_tab_resources",
                    onClick = {
                        haptics.onSegmentSelect()
                        onSelectTab(MainNavTab.RESOURCES)
                    },
                    modifier = Modifier.weight(1f),
                )
                NavTabItem(
                    label = stringResource(R.string.nav_profile),
                    selected = currentTab == MainNavTab.PROFILE,
                    selectedIcon = Icons.Rounded.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    testTag = "nav_tab_profile",
                    onClick = {
                        haptics.onSegmentSelect()
                        onSelectTab(MainNavTab.PROFILE)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * Adaptive NavigationRail for Pixel Fold (unfolded), Pixel Tablet, and expanded windows (>= 600.dp).
 * Extends cleanly edge-to-edge behind system bars with an Olive & Vine hairline divider.
 */
@Composable
fun SereneNavigationRail(
    currentTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
    onLaunchBreathing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val activeTint = if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen
    val activeIndicator = if (colors.isDarkCanvas) {
        colors.deepPlum.copy(alpha = 0.92f)
    } else {
        colors.softLilac.copy(alpha = 0.72f)
    }

    Row(modifier = modifier.fillMaxHeight()) {
        androidx.compose.material3.NavigationRail(
            modifier = Modifier
                .fillMaxHeight()
                .background(colors.cardSurface)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            if (colors.isDarkCanvas) {
                                colors.deepPlum.copy(alpha = 0.24f)
                            } else {
                                colors.softLilac.copy(alpha = 0.18f)
                            },
                            Color.Transparent,
                        ),
                    ),
                )
                .statusBarsPadding()
                .navigationBarsPadding(),
            containerColor = Color.Transparent,
            contentColor = colors.textPrimary,
            header = {
                val railBreathTransition = rememberInfiniteTransition(label = "rail_fab_breath")
                val railBreath by railBreathTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                    label = "rail_fab_breath_phase",
                )
                Spacer(modifier = Modifier.height(14.dp))
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .graphicsLayer {
                                val s = 0.94f + (0.14f * railBreath)
                                scaleX = s
                                scaleY = s
                                alpha = (0.16f + 0.24f * (1f - railBreath)).coerceIn(0f, 0.42f)
                            }
                            .clip(CircleShape)
                            .border(1.5.dp, colors.honeyGold, CircleShape)
                            .background(colors.sage.copy(alpha = 0.22f)),
                    )
                    Surface(
                        shape = CircleShape,
                        color = colors.oliveGreen,
                        shadowElevation = if (colors.isDarkCanvas) 2.dp else 4.dp,
                        border = BorderStroke(1.5.dp, colors.honeyGold.copy(alpha = 0.88f)),
                        modifier = Modifier
                            .size(58.dp)
                            .semantics { contentDescription = "Start guided breathing session" }
                            .serenePressClickable(
                                role = Role.Button,
                                pressedScale = 0.94f,
                                clipShape = CircleShape,
                                onClick = {
                                    haptics.onConfirm()
                                    onLaunchBreathing()
                                },
                            )
                            .testTag("rail_breathe_fab"),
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
                            OliveVineBrandEmblem(
                                size = 46.dp,
                                showMedallion = true,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            },
        ) {
            val items = listOf(
                Triple(MainNavTab.HOME, stringResource(R.string.nav_home), Icons.Rounded.Home to Icons.Outlined.Home),
                Triple(MainNavTab.MINDFUL_AI, stringResource(R.string.nav_mindful_ai), Icons.Rounded.Psychology to Icons.Outlined.Psychology),
                Triple(MainNavTab.RESOURCES, stringResource(R.string.nav_resources), Icons.Rounded.MenuBook to Icons.Outlined.MenuBook),
                Triple(MainNavTab.PROFILE, stringResource(R.string.nav_profile), Icons.Rounded.Person to Icons.Outlined.Person),
            )
            items.forEach { (tab, label, icons) ->
                val selected = currentTab == tab
                androidx.compose.material3.NavigationRailItem(
                    selected = selected,
                    onClick = {
                        haptics.onSegmentSelect()
                        onSelectTab(tab)
                    },
                    icon = {
                        Icon(
                            imageVector = if (selected) icons.first else icons.second,
                            contentDescription = label,
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                        selectedIconColor = activeTint,
                        selectedTextColor = activeTint,
                        indicatorColor = activeIndicator,
                        unselectedIconColor = colors.textSecondary,
                        unselectedTextColor = colors.textSecondary,
                    ),
                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                )
            }
        }

        // Crisp 1.dp vertical hairline separating NavigationRail from the main sanctuary canvas
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(
                    if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.32f) else colors.warmBorder,
                ),
        )
    }
}

@Composable
private fun NavTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val targetSelectedTint = if (colors.isDarkCanvas) colors.honeyGold else colors.deepPlum
    val tint by animateColorAsState(
        targetValue = if (selected) targetSelectedTint else colors.textSecondary,
        animationSpec = tween(220),
        label = "nav_tab_tint_$testTag",
    )
    val pillColor by animateColorAsState(
        targetValue = when {
            selected && colors.isDarkCanvas -> colors.deepPlum.copy(alpha = 0.88f)
            selected -> colors.softLilac.copy(alpha = 0.82f)
            else -> Color.Transparent
        },
        animationSpec = tween(220),
        label = "nav_tab_pill_$testTag",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "nav_tab_scale_$testTag",
    )
    val pillScaleX by animateFloatAsState(
        targetValue = if (selected) 1f else 0.70f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "nav_tab_pill_scale_$testTag",
    )
    val pillAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(200),
        label = "nav_tab_pill_alpha_$testTag",
    )

    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .semantics(mergeDescendants = true) {
                this.selected = selected
            }
            .serenePressClickable(
                role = Role.Tab,
                pressedScale = 0.94f,
                clipShape = RoundedCornerShape(16.dp),
                onClick = onClick,
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        scaleX = pillScaleX
                        alpha = pillAlpha
                    }
                    .clip(RoundedCornerShape(50))
                    .background(pillColor),
            )
            Box(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (selected) selectedIcon else unselectedIcon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        },
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Unified Olive & Vine drag handle for all Material 3 ModalBottomSheets.
 */
@Composable
fun SereneSheetDragHandle(
    isDarkSurface: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val handleColor = when {
        isDarkSurface || colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.44f)
        else -> colors.oliveGreen.copy(alpha = 0.28f)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(handleColor),
        )
    }
}

/**
 * Bespoke Olive & Vine SnackbarHost with AA+ Nocturnal Plum / Cream contrast,
 * Honey Gold action text, pill geometry, and crisp 8dp spatial margins.
 */
@Composable
fun SereneSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val containerColor = if (colors.isDarkCanvas) colors.espressoSurface else colors.nocturnalPlum
    val gradientEnd = if (colors.isDarkCanvas) colors.nocturnalPlum else colors.deepPlum.copy(alpha = 0.94f)
    val borderColor = colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.64f else 0.50f)

    SnackbarHost(
        hostState = hostState,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    ) { data ->
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = containerColor,
            border = BorderStroke(1.25.dp, borderColor),
            shadowElevation = if (colors.isDarkCanvas) 2.dp else 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(containerColor, gradientEnd),
                        ),
                    )
                    .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.warmSandText.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.45f)),
                    modifier = Modifier.size(32.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        BotanicalFourPetalIcon(
                            modifier = Modifier.size(16.dp),
                            color = colors.honeyGold,
                        )
                    }
                }
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Normal,
                    ),
                    color = colors.cream,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 6.dp),
                )
                data.visuals.actionLabel?.let { actionLabel ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.honeyGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.38f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .serenePressClickable(
                                role = Role.Button,
                                pressedScale = 0.95f,
                                clipShape = RoundedCornerShape(50),
                                onClick = {
                                    haptics.onSoftTap()
                                    data.performAction()
                                },
                            ),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = actionLabel,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.honeyGold,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}


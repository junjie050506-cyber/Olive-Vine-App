package com.example.ui.screens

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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.ChatMessageEntity
import com.example.ui.SereneViewModel
import com.example.ui.components.OliveVineBrandEmblem
import com.example.ui.components.OliveVineWatercolorWaveHeader
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.components.SereneHorizontalEdgeFadeOverlay
import com.example.ui.components.WarmInitialsAvatar
import com.example.ui.components.serenePressClickable
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.utils.LocalSereneHaptics
import com.example.ui.theme.SereneTheme

@Composable
fun MindfulChatScreen(
    viewModel: SereneViewModel,
    onStartVideoCall: () -> Unit,
    contentPadding: PaddingValues,
) {
    val colors = SereneTheme.colors
    val haptics = LocalSereneHaptics.current
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isSending by viewModel.isChatSending.collectAsStateWithLifecycle()
    val activePersona by viewModel.activeChatPersona.collectAsStateWithLifecycle()
    val displayName by viewModel.displayName.collectAsStateWithLifecycle()
    val userInitials = remember(displayName) { viewModel.initialsFor(displayName) }
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val isFeedScrolled by remember { derivedStateOf { listState.canScrollBackward } }
    val quickPromptsState = rememberLazyListState()
    val promptsCanScrollStart by remember { derivedStateOf { quickPromptsState.canScrollBackward } }
    val promptsCanScrollEnd by remember { derivedStateOf { quickPromptsState.canScrollForward } }

    val quickPrompts = remember {
        listOf(
            "I feel anxious today",
            "Help me unwind for sleep",
            "Reset from work burnout",
            "Share a gratitude prompt",
        )
    }

    LaunchedEffect(messages.size, isSending) {
        val lastItemIndex = if (isSending) messages.size else messages.lastIndex
        if (lastItemIndex >= 0) {
            listState.animateScrollToItem(lastItemIndex)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentAlignment = Alignment.TopCenter,
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .statusBarsPadding()
            .padding(bottom = contentPadding.calculateBottomPadding())
            .consumeWindowInsets(contentPadding)
            .imePadding(),
    ) {
        // Specialist / Mindful AI Header with scroll-aware hairline border
        val headerBorderColor by animateColorAsState(
            targetValue = when {
                isFeedScrolled && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.36f)
                isFeedScrolled -> colors.oliveGreen.copy(alpha = 0.30f)
                else -> colors.warmBorder
            },
            animationSpec = tween(220),
            label = "chat_header_scroll_border",
        )
        Surface(
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, headerBorderColor),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                OliveVineWatercolorWaveHeader(
                    modifier = Modifier
                        .matchParentSize(),
                )
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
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
                        if (activePersona == "Dr. Hannah Lector") {
                            WarmInitialsAvatar(
                                initials = "HL",
                                colorIndex = 2,
                                size = 44.dp,
                            )
                        } else {
                            OliveVineBrandEmblem(
                                size = 44.dp,
                                showMedallion = true,
                                animateFloat = true,
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = activePersona,
                                style = MaterialTheme.typography.titleMedium.copy(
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
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .clip(CircleShape)
                                        .background(colors.sage.copy(alpha = 0.28f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.5.dp)
                                            .clip(CircleShape)
                                            .background(colors.sage),
                                    )
                                }
                                Text(
                                    text = if (activePersona == "Dr. Hannah Lector") "Certified Psychiatrist" else stringResource(R.string.chat_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val isTherapistPersona = activePersona == "Dr. Hannah Lector"
                        val personaPillBg by animateColorAsState(
                            targetValue = if (isTherapistPersona) {
                                colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.18f else 0.38f)
                            } else {
                                colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.18f else 0.38f)
                            },
                            animationSpec = tween(220),
                            label = "chat_persona_pill_bg",
                        )
                        val personaPillBorder by animateColorAsState(
                            targetValue = if (isTherapistPersona) {
                                colors.lavender.copy(alpha = 0.62f)
                            } else {
                                colors.sage.copy(alpha = 0.62f)
                            },
                            animationSpec = tween(220),
                            label = "chat_persona_pill_border",
                        )
                        val personaPillText by animateColorAsState(
                            targetValue = if (isTherapistPersona) {
                                if (colors.isDarkCanvas) colors.lavender else colors.deepPlum
                            } else {
                                if (colors.isDarkCanvas) colors.aquaSage else colors.oliveGreen
                            },
                            animationSpec = tween(220),
                            label = "chat_persona_pill_text",
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = personaPillBg,
                            border = BorderStroke(1.dp, personaPillBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .serenePressClickable(
                                    pressedScale = 0.96f,
                                    clipShape = RoundedCornerShape(50),
                                    onClick = {
                                        haptics.onSegmentSelect()
                                        val next = if (isTherapistPersona) "Mindful AI" else "Dr. Hannah Lector"
                                        viewModel.switchChatPersona(next)
                                    },
                                )
                                .testTag("chat_switch_persona_pill"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (isTherapistPersona) "AI Mode" else "Therapist",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = personaPillText,
                                    maxLines = 1,
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                haptics.onConfirm()
                                onStartVideoCall()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_video_call_button"),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.oliveGreen,
                                border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.72f)),
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Videocam,
                                        contentDescription = "Start video consultation",
                                        tint = colors.boneWhite,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (!viewModel.isLiveAiEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SampleAiNoticeBanner()
                }
            }
            }
        }

        // Messages Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubbleRow(
                    message = msg,
                    userInitials = userInitials,
                    modifier = Modifier.animateItem(),
                )
            }

            if (isSending) {
                item(key = "typing_indicator") {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.cardSurface,
                        border = BorderStroke(
                            1.dp,
                            colors.honeyGold.copy(alpha = if (colors.isDarkCanvas) 0.36f else 0.48f),
                        ),
                        modifier = Modifier
                            .animateItem()
                            .padding(start = 40.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            BotanicalTypingDots()
                            Text(
                                text = "$activePersona is listening...",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Normal,
                                ),
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }

        // Quick Starter Prompts (48dp minimum touch height, edge-faded horizontal framing)
        Box(modifier = Modifier.fillMaxWidth()) {
        LazyRow(
            state = quickPromptsState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(quickPrompts) { idx, prompt ->
                val isLilacPrompt = idx % 2 == 1
                val chipTextColor = if (isLilacPrompt) {
                    if (colors.isDarkCanvas) colors.lavender else colors.deepPlum
                } else {
                    if (colors.isDarkCanvas) colors.aquaSage else colors.oliveGreen
                }
                val chipDotColor = if (isLilacPrompt) colors.lavender else colors.sage
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.cardSurface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isLilacPrompt) {
                            colors.lavender.copy(alpha = 0.55f)
                        } else {
                            colors.sage.copy(alpha = 0.55f)
                        },
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .serenePressClickable(
                            enabled = !isSending,
                            pressedScale = 0.96f,
                            clipShape = RoundedCornerShape(50),
                            onClick = {
                                haptics.onSoftTap()
                                viewModel.sendChatMessage(prompt)
                            },
                        )
                        .testTag("chat_quick_prompt_$idx"),
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                if (isLilacPrompt) {
                                    colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.14f else 0.26f)
                                } else {
                                    colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.12f else 0.24f)
                                },
                            )
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(chipDotColor),
                        )
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = chipTextColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        SereneHorizontalEdgeFadeOverlay(
            canScrollBackward = promptsCanScrollStart,
            canScrollForward = promptsCanScrollEnd,
            fadeColor = colors.canvas,
            fadeWidth = 20.dp,
            modifier = Modifier.matchParentSize(),
        )
        }

        // Floating Olive & Vine Bottom Chat Composer
        val canSend = inputText.isNotBlank() && !isSending
        var isComposerFocused by remember { mutableStateOf(false) }
        val isComposerHighlighted = canSend || isComposerFocused
        val composerBorderColor by animateColorAsState(
            targetValue = when {
                isComposerHighlighted && colors.isDarkCanvas -> colors.honeyGold.copy(alpha = 0.78f)
                isComposerHighlighted -> colors.oliveGreen
                else -> colors.warmBorder
            },
            animationSpec = tween(220),
            label = "chat_composer_border",
        )
        val submitMessage: () -> Unit = {
            if (canSend) {
                haptics.onConfirm()
                viewModel.sendChatMessage(inputText)
                inputText = ""
            }
        }
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = colors.cardSurface,
            border = BorderStroke(if (isComposerHighlighted) 1.5.dp else 1.dp, composerBorderColor),
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                        cursorBrush = SolidColor(if (colors.isDarkCanvas) colors.honeyGold else colors.oliveGreen),
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { submitMessage() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isComposerFocused = it.isFocused }
                            .padding(vertical = 10.dp)
                            .testTag("chat_input_field"),
                        decorationBox = { inner ->
                            if (inputText.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.chat_input_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSubtle,
                                )
                            }
                            inner()
                        },
                    )
                }

                val sendButtonBg by animateColorAsState(
                    targetValue = if (canSend) colors.oliveGreen else colors.softSurface,
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    label = "chat_send_bg",
                )
                val sendButtonBorder by animateColorAsState(
                    targetValue = if (canSend) colors.honeyGold.copy(alpha = 0.72f) else colors.warmBorder.copy(alpha = 0.65f),
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    label = "chat_send_border",
                )
                val sendIconTint by animateColorAsState(
                    targetValue = if (canSend) colors.boneWhite else colors.textSubtle,
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    label = "chat_send_tint",
                )
                val sendButtonScale by animateFloatAsState(
                    targetValue = if (canSend) 1f else 0.94f,
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                    label = "chat_send_scale",
                )
                Surface(
                    shape = CircleShape,
                    color = sendButtonBg,
                    border = BorderStroke(1.dp, sendButtonBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            scaleX = sendButtonScale
                            scaleY = sendButtonScale
                        }
                        .serenePressClickable(
                            enabled = canSend,
                            pressedScale = 0.92f,
                            clipShape = CircleShape,
                            onClick = submitMessage,
                        )
                        .testTag("chat_send_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = sendIconTint,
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
private fun BotanicalTypingDots() {
    val colors = SereneTheme.colors
    val transition = rememberInfiniteTransition(label = "chat_typing_dots")
    val dotColors = listOf(colors.sage, colors.honeyGold, colors.lavender)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        dotColors.forEachIndexed { idx, dotColor ->
            val pulse by transition.animateFloat(
                initialValue = 0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 680,
                        delayMillis = idx * 140,
                        easing = FastOutSlowInEasing,
                    ),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "chat_typing_dot_$idx",
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .graphicsLayer {
                        val s = 0.78f + (pulse * 0.28f)
                        scaleX = s
                        scaleY = s
                        alpha = pulse
                    }
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
    }
}

@Composable
private fun ChatBubbleRow(
    message: ChatMessageEntity,
    userInitials: String,
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors

    if (message.isUser) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.Top,
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 24.dp,
                    topEnd = 8.dp,
                    bottomStart = 24.dp,
                    bottomEnd = 24.dp,
                ),
                color = colors.oliveGreen,
                border = BorderStroke(1.dp, colors.honeyGold.copy(alpha = 0.44f)),
                shadowElevation = 0.dp,
                modifier = Modifier.widthIn(max = 276.dp),
            ) {
                Box(
                    modifier = Modifier.background(
                        Brush.linearGradient(
                            colors = listOf(
                                colors.oliveGreen,
                                colors.deepPlum.copy(alpha = 0.35f),
                            ),
                        ),
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val userTextTint = colors.boneWhite
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = userTextTint,
                        )
                        Row(
                            modifier = Modifier.align(Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = message.timeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = userTextTint.copy(alpha = 0.86f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = "Read",
                                tint = colors.honeyGold,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            WarmInitialsAvatar(initials = userInitials, colorIndex = 0, size = 32.dp)
        }
    } else {
        val isDoctorSender = message.senderName.startsWith("Dr.")
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top,
        ) {
            if (isDoctorSender) {
                WarmInitialsAvatar(
                    initials = message.senderName.split(" ").takeLast(2).mapNotNull { it.firstOrNull() }.joinToString(""),
                    colorIndex = 2,
                    size = 32.dp,
                )
            } else {
                OliveVineBrandEmblem(
                    size = 32.dp,
                    showMedallion = true,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(
                    topStart = 8.dp,
                    topEnd = 24.dp,
                    bottomStart = 24.dp,
                    bottomEnd = 24.dp,
                ),
                color = colors.cardSurface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (colors.isDarkCanvas) colors.honeyGold.copy(alpha = 0.24f) else colors.warmBorder,
                ),
                shadowElevation = 0.dp,
                modifier = Modifier.widthIn(max = 280.dp),
            ) {
                Box(
                    modifier = Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                if (isDoctorSender) {
                                    colors.softLilac.copy(alpha = if (colors.isDarkCanvas) 0.16f else 0.28f)
                                } else {
                                    colors.aquaSage.copy(alpha = if (colors.isDarkCanvas) 0.12f else 0.22f)
                                },
                                Color.Transparent,
                            ),
                        ),
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = message.senderName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = if (isDoctorSender) {
                                if (colors.isDarkCanvas) colors.lavender else colors.deepPlum
                            } else {
                                if (colors.isDarkCanvas) colors.sage else colors.oliveGreen
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = message.timeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.textSecondary,
                            modifier = Modifier.align(Alignment.End),
                        )
                    }
                }
            }
        }
    }
}

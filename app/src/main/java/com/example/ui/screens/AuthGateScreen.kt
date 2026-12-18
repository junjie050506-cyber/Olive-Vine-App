package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.graphics.Bitmap
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import com.example.R
import com.example.auth.AuthSignInOutcome
import com.example.auth.SereneAuthManager
import com.example.ui.components.OliveVineBrandWordmark
import com.example.ui.components.serenePressScale
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.LocalSereneHaptics
import com.example.ui.utils.SereneSystemBarsEffect
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

private enum class AuthStep {
    WELCOME,
    SIGN_IN,
}

/**
 * Two-step organic topographic wave Welcome & Sign-In gate rendered in Olive & Vine's signature
 * green palette with free-tier Firebase Google Sign-In via Jetpack Credential Manager.
 */
@Composable
fun AuthGateScreen(
    onSignedIn: (FirebaseUser) -> Unit,
    onContinueAsGuest: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = SereneTheme.colors
    val context = LocalContext.current
    val haptics = LocalSereneHaptics.current
    val scope = rememberCoroutineScope()

    var currentStep by rememberSaveable { mutableStateOf(AuthStep.WELCOME) }
    var isSigningIn by remember { mutableStateOf(false) }
    var isCheckingSession by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = currentStep == AuthStep.SIGN_IN) {
        errorMessage = null
        currentStep = AuthStep.WELCOME
    }

    // Light status bar icons sit cleanly over the rich Olive Green topographic wave
    SereneSystemBarsEffect(
        useDarkIcons = false,
        useDarkNavIcons = !colors.isDarkCanvas,
    )

    // Attempt silent auto sign-in once for returning authorized Google accounts
    LaunchedEffect(Unit) {
        val autoUser = SereneAuthManager.attemptAutoSignIn(context)
        isCheckingSession = false
        if (autoUser != null) {
            onSignedIn(autoUser)
        }
    }

    val isBusy = isSigningIn || isCheckingSession
    val surfaceCanvas = if (colors.isDarkCanvas) colors.canvas else colors.boneWhite
    val brandGreen = colors.oliveGreen
    val brandGreenLight = colors.sage
    val primaryActionFill = if (colors.isDarkCanvas) colors.sage else colors.oliveGreen
    val primaryActionContent = if (colors.isDarkCanvas) colors.nocturnalPlum else colors.boneWhite

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(surfaceCanvas),
        contentAlignment = Alignment.TopCenter,
    ) {
        val totalHeight = maxHeight
        val targetWaveHeight = remember(totalHeight, currentStep) {
            val fraction = if (currentStep == AuthStep.WELCOME) 0.62f else 0.35f
            (totalHeight * fraction).coerceIn(220.dp, 590.dp)
        }
        val animatedWaveHeight by animateDpAsState(
            targetValue = targetWaveHeight,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
            label = "auth_wave_height",
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Sweeping Olive & Vine Green Topographic Wave Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(animatedWaveHeight),
            ) {
                OliveTopographicWaveHeader(
                    baseGreen = brandGreen,
                    highlightGreen = brandGreenLight,
                    contourTint = colors.cream.copy(alpha = 0.22f),
                    modifier = Modifier.fillMaxSize(),
                )

                // Subtle back button when on the Sign-In step
                androidx.compose.animation.AnimatedVisibility(
                    visible = currentStep == AuthStep.SIGN_IN,
                    enter = fadeIn(tween(220)),
                    exit = fadeOut(tween(160)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(start = 12.dp, top = 8.dp),
                ) {
                    IconButton(
                        onClick = {
                            haptics.onSoftTap()
                            errorMessage = null
                            currentStep = AuthStep.WELCOME
                        },
                        modifier = Modifier.testTag("auth_back_to_welcome_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colors.boneWhite.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                                tint = colors.boneWhite,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // Adaptive content body below the green wave
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .heightIn(min = (totalHeight - animatedWaveHeight).coerceAtLeast(320.dp))
                    .navigationBarsPadding()
                    .padding(horizontal = 28.dp, vertical = 12.dp),
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState == AuthStep.SIGN_IN) {
                            (slideInHorizontally(tween(340, easing = FastOutSlowInEasing)) { it / 5 } +
                                fadeIn(tween(280))) togetherWith
                                (slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { -it / 6 } +
                                    fadeOut(tween(180)))
                        } else {
                            (slideInHorizontally(tween(340, easing = FastOutSlowInEasing)) { -it / 5 } +
                                fadeIn(tween(280))) togetherWith
                                (slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 6 } +
                                    fadeOut(tween(180)))
                        }
                    },
                    label = "auth_step_transition",
                    modifier = Modifier.fillMaxWidth(),
                ) { step ->
                    when (step) {
                        AuthStep.WELCOME -> {
                            WelcomeStepContent(
                                brandGreen = primaryActionFill,
                                arrowTint = primaryActionContent,
                                isCheckingSession = isCheckingSession,
                                onContinue = {
                                    haptics.onConfirm()
                                    currentStep = AuthStep.SIGN_IN
                                },
                                minBodyHeight = (totalHeight - animatedWaveHeight - 40.dp).coerceAtLeast(280.dp),
                            )
                        }

                        AuthStep.SIGN_IN -> {
                            SignInStepContent(
                                primaryActionFill = primaryActionFill,
                                primaryActionContent = primaryActionContent,
                                isBusy = isBusy,
                                errorMessage = errorMessage,
                                onGoogleSignInClick = {
                                    if (isBusy) return@SignInStepContent
                                    haptics.onConfirm()
                                    errorMessage = null
                                    scope.launch {
                                        isSigningIn = true
                                        when (val outcome = SereneAuthManager.signInWithGoogle(context)) {
                                            is AuthSignInOutcome.Success -> {
                                                isSigningIn = false
                                                onSignedIn(outcome.user)
                                            }
                                            AuthSignInOutcome.Cancelled -> {
                                                isSigningIn = false
                                            }
                                            is AuthSignInOutcome.Error -> {
                                                isSigningIn = false
                                                errorMessage = outcome.message
                                            }
                                        }
                                    }
                                },
                                onGuestClick = {
                                    if (isSigningIn) return@SignInStepContent
                                    haptics.onConfirm()
                                    errorMessage = null
                                    onContinueAsGuest()
                                },
                                minBodyHeight = (totalHeight - animatedWaveHeight - 40.dp).coerceAtLeast(360.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeStepContent(
    brandGreen: Color,
    arrowTint: Color,
    isCheckingSession: Boolean,
    onContinue: () -> Unit,
    minBodyHeight: androidx.compose.ui.unit.Dp,
) {
    val colors = SereneTheme.colors
    val continueInteraction = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minBodyHeight),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Official Olive & Vine logo placed directly above Welcome
            OliveVineBrandWordmark(
                height = 60.dp,
                modifier = Modifier.testTag("auth_brand_wordmark"),
            )

            Text(
                text = stringResource(R.string.auth_welcome_title),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = FrauncesFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    lineHeight = 42.sp,
                ),
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )

            Text(
                text = stringResource(R.string.auth_welcome_subtitle),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 23.sp,
                ),
                color = colors.textSecondary,
                modifier = Modifier.widthIn(max = 320.dp),
            )
        }

        // Bottom-right "Continue ──(→)" control matching the reference layout
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 28.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .serenePressScale(continueInteraction, enabled = !isCheckingSession)
                    .clip(RoundedCornerShape(50))
                    .clickable(
                        interactionSource = continueInteraction,
                        indication = null,
                        enabled = !isCheckingSession,
                        role = Role.Button,
                        onClick = onContinue,
                    )
                    .padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp)
                    .testTag("auth_welcome_continue_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (isCheckingSession) {
                        stringResource(R.string.auth_signing_in)
                    } else {
                        stringResource(R.string.auth_continue_cta)
                    },
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                    ),
                    color = colors.textSecondary,
                )

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(brandGreen),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isCheckingSession) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = arrowTint,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = stringResource(R.string.auth_continue_cta),
                            tint = arrowTint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SignInStepContent(
    primaryActionFill: Color,
    primaryActionContent: Color,
    isBusy: Boolean,
    errorMessage: String?,
    onGoogleSignInClick: () -> Unit,
    onGuestClick: () -> Unit,
    minBodyHeight: androidx.compose.ui.unit.Dp,
) {
    val colors = SereneTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minBodyHeight),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Signature "Sign in" headline with Olive Green underline bar
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.auth_sign_in_title),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Box(
                    modifier = Modifier
                        .width(74.dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(primaryActionFill),
                )
            }

            Text(
                text = stringResource(R.string.auth_sign_in_subtitle),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 14.5.sp,
                    lineHeight = 22.sp,
                ),
                color = colors.textSecondary,
            )

            // Clean editorial underline rows inspired by the reference layout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AuthUnderlineDetailRow(
                    icon = Icons.Rounded.AutoAwesome,
                    text = stringResource(R.string.auth_highlight_breathing),
                    accentColor = primaryActionFill,
                )
                AuthUnderlineDetailRow(
                    icon = Icons.Rounded.VerifiedUser,
                    text = stringResource(R.string.auth_highlight_private),
                    accentColor = primaryActionFill,
                )
                AuthUnderlineDetailRow(
                    icon = Icons.Rounded.FavoriteBorder,
                    text = stringResource(R.string.auth_highlight_care),
                    accentColor = primaryActionFill,
                    showBottomDivider = false,
                )
            }

            AnimatedVisibility(
                visible = errorMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                val currentError = errorMessage.orEmpty()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_error_banner"),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.coralContainer.copy(alpha = if (colors.isDarkCanvas) 0.55f else 0.72f),
                    border = BorderStroke(0.75.dp, colors.deepPlum.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = if (colors.isDarkCanvas) colors.cream else colors.deepPlum,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = currentError,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                lineHeight = 18.sp,
                            ),
                            color = if (colors.isDarkCanvas) colors.cream else colors.deepPlum,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Button(
                onClick = onGoogleSignInClick,
                enabled = !isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("auth_google_signin_button"),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryActionFill,
                    contentColor = primaryActionContent,
                    disabledContainerColor = primaryActionFill.copy(alpha = 0.65f),
                    disabledContentColor = primaryActionContent.copy(alpha = 0.85f),
                ),
                contentPadding = PaddingValues(horizontal = 20.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                ),
            ) {
                if (isBusy) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = primaryActionContent,
                        )
                        Text(
                            text = stringResource(R.string.auth_signing_in),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 16.sp,
                            ),
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(colors.boneWhite),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_google_g_logo),
                                contentDescription = null,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.auth_continue_google),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 16.sp,
                                letterSpacing = 0.1.sp,
                            ),
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onGuestClick,
                enabled = !isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("auth_guest_button"),
                shape = RoundedCornerShape(50),
                border = BorderStroke(
                    width = 1.dp,
                    color = primaryActionFill.copy(alpha = if (colors.isDarkCanvas) 0.55f else 0.45f),
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = if (colors.isDarkCanvas) colors.sage else colors.oliveGreen,
                ),
                contentPadding = PaddingValues(horizontal = 20.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonOutline,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                    Text(
                        text = stringResource(R.string.auth_continue_guest),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                        ),
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = colors.textSubtle,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.auth_free_forever_note),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                    ),
                    color = colors.textSubtle,
                )
            }
        }
    }
}

@Composable
private fun AuthUnderlineDetailRow(
    icon: ImageVector,
    text: String,
    accentColor: Color,
    showBottomDivider: Boolean = true,
) {
    val colors = SereneTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(19.dp),
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(16.dp)
                    .background(colors.divider),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                ),
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
        }
        if (showBottomDivider) {
            HorizontalDivider(
                thickness = 1.dp,
                color = accentColor.copy(alpha = 0.24f),
            )
        }
    }
}

/**
 * Draws the sweeping Olive & Vine green wave backdrop with an authentic organic topographic
 * contour flow (nested hill isolines and luminous saddle pinch points) matching the attached
 * reference artwork in Olive & Vine's green palette.
 */
@Composable
private fun OliveTopographicWaveHeader(
    baseGreen: Color,
    highlightGreen: Color,
    contourTint: Color,
    modifier: Modifier = Modifier,
) {
    val topoBitmap = remember(baseGreen, highlightGreen, contourTint) {
        buildOliveTopographicBitmap(
            baseGreen = baseGreen,
            highlightGreen = highlightGreen,
            contourTint = contourTint,
        )
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Exact asymmetrical S-curve wave silhouette matching the reference flow:
        // gentle crest on the left (~22% x), sweeping downward into a deep dip on the right (~78% x)
        val wavePath = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.955f)
            cubicTo(
                w * 0.87f,
                h * 1.015f,
                w * 0.72f,
                h * 1.015f,
                w * 0.57f,
                h * 0.915f,
            )
            cubicTo(
                w * 0.42f,
                h * 0.815f,
                w * 0.24f,
                h * 0.765f,
                0f,
                h * 0.82f,
            )
            close()
        }

        clipPath(wavePath) {
            drawImage(
                image = topoBitmap,
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(
                    width = w.toInt().coerceAtLeast(1),
                    height = h.toInt().coerceAtLeast(1),
                ),
                filterQuality = FilterQuality.High,
            )
        }
    }
}

private data class TopoLobe(
    val cx: Float,
    val cy: Float,
    val sx: Float,
    val sy: Float,
    val amp: Float,
    val cosAngle: Float = 1f,
    val sinAngle: Float = 0f,
) {
    constructor(
        cx: Float,
        cy: Float,
        sx: Float,
        sy: Float,
        amp: Float,
        angleRad: Float,
    ) : this(
        cx = cx,
        cy = cy,
        sx = sx,
        sy = sy,
        amp = amp,
        cosAngle = cos(angleRad),
        sinAngle = sin(angleRad),
    )
}

/**
 * Synthesizes a cached, unbroken C-infinity anti-aliased topographic isoline texture using
 * exact analytical Gaussian gradients so every contour has crisp uniform hairline thickness
 * on slopes while blooming gently into soft luminous diamonds at saddle pinch points.
 */
private fun buildOliveTopographicBitmap(
    baseGreen: Color,
    highlightGreen: Color,
    contourTint: Color,
): ImageBitmap {
    val width = 460
    val height = 560
    val pixels = IntArray(width * height)

    // Smoothly placed hills & ridges matching the exact spatial flow of the reference image:
    // top-left ridge, upper-left oval, top-right teardrop peak, upper-right edge curve,
    // mid-left diagonal kidney lobe, lower-center oval peak, lower-left ridge (forming left saddle),
    // bottom-right hill nestled inside the deep wave dip, and right-side pinched loop.
    val lobes = arrayOf(
        TopoLobe(cx = 0.60f, cy = 0.20f, sx = 0.18f, sy = 0.22f, amp = 3.85f, angleRad = -0.22f),
        TopoLobe(cx = 0.49f, cy = -0.05f, sx = 0.14f, sy = 0.16f, amp = 2.05f, angleRad = -0.18f),
        TopoLobe(cx = 0.08f, cy = 0.25f, sx = 0.125f, sy = 0.145f, amp = 2.95f, angleRad = 0.10f),
        TopoLobe(cx = -0.06f, cy = -0.02f, sx = 0.18f, sy = 0.16f, amp = 1.90f, angleRad = 0.25f),
        TopoLobe(cx = 0.19f, cy = 0.45f, sx = 0.155f, sy = 0.105f, amp = 2.40f, angleRad = -0.45f),
        TopoLobe(cx = 0.34f, cy = 0.37f, sx = 0.145f, sy = 0.10f, amp = 2.30f, angleRad = -0.40f),
        TopoLobe(cx = 1.05f, cy = 0.15f, sx = 0.17f, sy = 0.21f, amp = 2.65f, angleRad = 0.15f),
        TopoLobe(cx = 0.43f, cy = 0.67f, sx = 0.195f, sy = 0.145f, amp = 3.60f, angleRad = 0.10f),
        TopoLobe(cx = -0.05f, cy = 0.72f, sx = 0.17f, sy = 0.165f, amp = 2.45f, angleRad = 0.0f),
        TopoLobe(cx = 0.69f, cy = 0.89f, sx = 0.22f, sy = 0.17f, amp = 4.05f, angleRad = -0.08f),
        TopoLobe(cx = 0.90f, cy = 0.68f, sx = 0.145f, sy = 0.095f, amp = 2.40f, angleRad = 0.46f),
    )

    // Precompute inverse squared radii for fast inner loop (zero discontinuities!)
    val count = lobes.size
    val cxArr = FloatArray(count) { lobes[it].cx }
    val cyArr = FloatArray(count) { lobes[it].cy }
    val invSx2 = FloatArray(count) { 1f / (lobes[it].sx * lobes[it].sx) }
    val invSy2 = FloatArray(count) { 1f / (lobes[it].sy * lobes[it].sy) }
    val ampArr = FloatArray(count) { lobes[it].amp }
    val cosArr = FloatArray(count) { lobes[it].cosAngle }
    val sinArr = FloatArray(count) { lobes[it].sinAngle }

    val topGreen = lerp(baseGreen, highlightGreen, 0.48f)
    val bottomGreen = baseGreen
    val lineColor = lerp(highlightGreen, Color.White, 0.64f)
    val maxContourAlpha = (contourTint.alpha * 1.55f).coerceIn(0.28f, 0.38f)

    // Spacing of isoline levels and hairline pixel width
    val levelScale = 1.90f
    // Half-width in normalized UV units (~1.1px crisp hairline)
    val lineHalfWidthUv = 0.0020f
    val aaFeatherUv = 0.0018f
    // Floor on |grad F| so true saddle points gently bloom into soft 4-point stars
    // without creating thick blobby rings elsewhere
    val saddleGradFloor = 1.65f

    val invW = 1f / (width - 1).toFloat()
    val invH = 1f / (height - 1).toFloat()

    for (py in 0 until height) {
        val v = py * invH
        val rowOffset = py * width
        for (px in 0 until width) {
            val u = px * invW

            var field = 0f
            var dfdu = 0f
            var dfdv = 0f

            for (i in 0 until count) {
                val dx = u - cxArr[i]
                val dy = v - cyArr[i]
                val c = cosArr[i]
                val s = sinArr[i]
                val rx = dx * c - dy * s
                val ry = dx * s + dy * c
                val rxInv = rx * invSx2[i]
                val ryInv = ry * invSy2[i]
                val exponent = -0.5f * (rx * rxInv + ry * ryInv)
                // Always continuous (exp(-18) < 1.5e-8 — completely invisible, zero seams)
                if (exponent > -18f) {
                    val g = ampArr[i] * exp(exponent)
                    field += g
                    // Exact analytical derivative of g(u, v)
                    val dgdrx = -g * rxInv
                    val dgdry = -g * ryInv
                    dfdu += dgdrx * c + dgdry * s
                    dfdv += -dgdrx * s + dgdry * c
                }
            }

            val scaled = field * levelScale
            val distInField = abs(scaled - round(scaled))
            val gradMag = sqrt(dfdu * dfdu + dfdv * dfdv) * levelScale
            val effectiveGrad = if (gradMag > saddleGradFloor) gradMag else saddleGradFloor
            val approxDistUv = distInField / effectiveGrad

            val rawBand = 1f - ((approxDistUv - lineHalfWidthUv) / aaFeatherUv).coerceIn(0f, 1f)
            val smoothBand = rawBand * rawBand * (3f - 2f * rawBand)

            val bgGradT = (u * 0.25f + v * 0.75f).coerceIn(0f, 1f)
            val bgColor = lerp(topGreen, bottomGreen, bgGradT)
            val finalColor = if (smoothBand > 0.002f) {
                lerp(bgColor, lineColor, smoothBand * maxContourAlpha)
            } else {
                bgColor
            }
            pixels[rowOffset + px] = finalColor.toArgb()
        }
    }

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    return bitmap.asImageBitmap()
}

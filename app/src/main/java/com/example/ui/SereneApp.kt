package com.example.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AmbientMiniPlayerBar
import com.example.ui.components.MainNavTab
import com.example.ui.components.SereneBottomNavBar
import com.example.ui.components.SereneNavigationRail
import com.example.ui.screens.AmbientSoundscapesScreen
import com.example.ui.screens.BreathingCountdownScreen
import com.example.ui.screens.GratefulnessHomeScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.ImmersiveBreathingScreen
import com.example.ui.screens.KeyMetricsDetailScreen
import com.example.ui.screens.LogGratitudeScreen
import com.example.ui.screens.MindfulChatScreen
import com.example.ui.screens.ProfileHubScreen
import com.example.ui.screens.QuoteDetailsScreen
import com.example.ui.screens.SessionCompletionScreen
import com.example.ui.screens.SocialWellbeingScreen
import com.example.ui.screens.SoundscapeSetupScreen
import com.example.ui.screens.TherapistAppointmentsScreen
import com.example.ui.screens.VideoConsultationScreen
import com.example.ui.theme.SereneTheme
import com.example.ui.utils.SereneSystemBarsEffect

const val ROUTE_HOME = "home"
const val ROUTE_MINDFUL_AI = "mindful_ai"
const val ROUTE_RESOURCES = "resources"
const val ROUTE_PROFILE = "profile"
const val ROUTE_SOUNDSCAPE_SETUP = "soundscape_setup"
const val ROUTE_SOUNDSCAPE_MIXER = "soundscape_mixer"
const val ROUTE_BREATHING_COUNTDOWN = "breathing_countdown"
const val ROUTE_BREATHING_ACTIVE = "breathing_active"
const val ROUTE_SESSION_COMPLETE = "session_complete"
const val ROUTE_KEY_METRICS = "key_metrics"
const val ROUTE_SOCIAL_WELLBEING = "social_wellbeing"
const val ROUTE_LOG_GRATITUDE = "log_gratitude"
const val ROUTE_QUOTE_DETAILS = "quote_details"
const val ROUTE_APPOINTMENTS = "appointments"
const val ROUTE_VIDEO_CALL = "video_call"

@Composable
fun SereneApp(
    viewModel: SereneViewModel,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME
    val colors = SereneTheme.colors
    val mixerState by viewModel.soundscapeMixer.collectAsStateWithLifecycle()

    val mainTabs = setOf(ROUTE_HOME, ROUTE_MINDFUL_AI, ROUTE_RESOURCES, ROUTE_PROFILE)
    val showPrimaryNav = currentRoute in mainTabs
    val showMiniPlayer = showPrimaryNav && mixerState.isPlaying
    val activeTab = when (currentRoute) {
        ROUTE_MINDFUL_AI -> MainNavTab.MINDFUL_AI
        ROUTE_RESOURCES -> MainNavTab.RESOURCES
        ROUTE_PROFILE -> MainNavTab.PROFILE
        else -> MainNavTab.HOME
    }

    // Dynamic status & navigation bar contrast for every screen
    val isImmersiveDarkStatus = currentRoute in setOf(
        ROUTE_QUOTE_DETAILS,
        ROUTE_VIDEO_CALL,
        ROUTE_SOCIAL_WELLBEING,
    ) || colors.isDarkCanvas
    // Quote Details & Video Call render a light cardSurface curved dock at the bottom in light themes,
    // so only Social Wellbeing (and dark themes) use light navigation bar icons.
    val isDarkNavBar = (currentRoute == ROUTE_SOCIAL_WELLBEING) || colors.isDarkCanvas
    if (currentRoute != ROUTE_BREATHING_ACTIVE) {
        SereneSystemBarsEffect(
            useDarkIcons = !isImmersiveDarkStatus,
            useDarkNavIcons = !isDarkNavBar,
        )
    }

    val navigateToTab: (MainNavTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Adaptive window layout: Pixel Fold (unfolded) & Pixel Tablet switch to NavigationRail
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
    ) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (showPrimaryNav && useNavRail) {
                SereneNavigationRail(
                    currentTab = activeTab,
                    onSelectTab = navigateToTab,
                    onLaunchBreathing = {
                        navController.navigate(ROUTE_SOUNDSCAPE_SETUP)
                    },
                )
            }

            Scaffold(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                containerColor = colors.canvas,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showPrimaryNav && !useNavRail) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            colors.canvas.copy(alpha = 0.62f),
                                            colors.canvas.copy(alpha = 0.92f),
                                            colors.canvas,
                                        ),
                                    ),
                                ),
                        ) {
                            AmbientMiniPlayerBar(
                                visible = showMiniPlayer,
                                mixerState = mixerState,
                                onOpenMixer = { navController.navigate(ROUTE_SOUNDSCAPE_MIXER) },
                                onToggleMute = { viewModel.toggleAmbientMute() },
                                onPausePlayback = { viewModel.toggleAmbientPlayback() },
                            )
                            SereneBottomNavBar(
                                currentTab = activeTab,
                                onSelectTab = navigateToTab,
                                onLaunchBreathing = {
                                    navController.navigate(ROUTE_SOUNDSCAPE_SETUP)
                                },
                            )
                        }
                    } else if (showMiniPlayer && useNavRail) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            colors.canvas.copy(alpha = 0.78f),
                                            colors.canvas,
                                        ),
                                    ),
                                )
                                .navigationBarsPadding(),
                            contentAlignment = Alignment.Center,
                        ) {
                            AmbientMiniPlayerBar(
                                visible = true,
                                mixerState = mixerState,
                                onOpenMixer = { navController.navigate(ROUTE_SOUNDSCAPE_MIXER) },
                                onToggleMute = { viewModel.toggleAmbientMute() },
                                onPausePlayback = { viewModel.toggleAmbientPlayback() },
                            )
                        }
                    }
                },
            ) { innerPadding ->
                val effectivePadding = innerPadding

                val emphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
                val emphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

                val tabEnter = fadeIn(tween(260, easing = emphasizedDecelerate)) +
                    scaleIn(initialScale = 0.988f, animationSpec = tween(260, easing = emphasizedDecelerate))
                val tabExit = fadeOut(tween(170, easing = emphasizedAccelerate))

                val modalEnter = slideInVertically(
                    animationSpec = tween(340, easing = emphasizedDecelerate),
                    initialOffsetY = { it / 14 },
                ) + fadeIn(tween(260, easing = emphasizedDecelerate))
                val modalPopEnter = scaleIn(
                    initialScale = 0.975f,
                    animationSpec = tween(280, easing = emphasizedDecelerate),
                ) + fadeIn(tween(240, easing = emphasizedDecelerate))
                val modalPopExit = slideOutVertically(
                    animationSpec = tween(250, easing = emphasizedAccelerate),
                    targetOffsetY = { it / 14 },
                ) + fadeOut(tween(190, easing = emphasizedAccelerate))

                val sereneCrossFadeIn = fadeIn(tween(420, easing = emphasizedDecelerate)) +
                    scaleIn(initialScale = 0.985f, animationSpec = tween(420, easing = emphasizedDecelerate))
                val sereneCrossFadeOut = fadeOut(tween(260, easing = emphasizedAccelerate)) +
                    scaleOut(targetScale = 0.99f, animationSpec = tween(260, easing = emphasizedAccelerate))

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    enterTransition = { tabEnter },
                    exitTransition = { tabExit },
                    popEnterTransition = { modalPopEnter },
                    popExitTransition = { fadeOut(tween(190, easing = emphasizedAccelerate)) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    composable(ROUTE_HOME) {
                        HomeDashboardScreen(
                            viewModel = viewModel,
                            onStartBreathing = { navController.navigate(ROUTE_SOUNDSCAPE_SETUP) },
                            onOpenSoundscapeMixer = { navController.navigate(ROUTE_SOUNDSCAPE_MIXER) },
                            onOpenMetrics = { navController.navigate(ROUTE_KEY_METRICS) },
                            onOpenSocialWellbeing = { navController.navigate(ROUTE_SOCIAL_WELLBEING) },
                            onOpenGratitude = { navigateToTab(MainNavTab.RESOURCES) },
                            onOpenLogGratitude = { navController.navigate(ROUTE_LOG_GRATITUDE) },
                            onOpenQuoteDetails = { navController.navigate(ROUTE_QUOTE_DETAILS) },
                            onOpenAppointments = { navController.navigate(ROUTE_APPOINTMENTS) },
                            onStartVideoCall = { navController.navigate(ROUTE_VIDEO_CALL) },
                            contentPadding = effectivePadding,
                        )
                    }

                    composable(ROUTE_MINDFUL_AI) {
                        MindfulChatScreen(
                            viewModel = viewModel,
                            onStartVideoCall = { navController.navigate(ROUTE_VIDEO_CALL) },
                            contentPadding = effectivePadding,
                        )
                    }

                    composable(ROUTE_RESOURCES) {
                        GratefulnessHomeScreen(
                            viewModel = viewModel,
                            onOpenLogGratitude = { navController.navigate(ROUTE_LOG_GRATITUDE) },
                            onOpenQuoteDetails = { navController.navigate(ROUTE_QUOTE_DETAILS) },
                            contentPadding = effectivePadding,
                        )
                    }

                    composable(ROUTE_PROFILE) {
                        ProfileHubScreen(
                            viewModel = viewModel,
                            onOpenSocialWellbeing = { navController.navigate(ROUTE_SOCIAL_WELLBEING) },
                            onOpenKeyMetrics = { navController.navigate(ROUTE_KEY_METRICS) },
                            onOpenSoundscapes = { navController.navigate(ROUTE_SOUNDSCAPE_MIXER) },
                            onOpenAppointments = { navController.navigate(ROUTE_APPOINTMENTS) },
                            contentPadding = effectivePadding,
                        )
                    }

                    // Module A: Soundscape & Guided Breathing Flow with serene transitions
                    composable(
                        route = ROUTE_SOUNDSCAPE_SETUP,
                        enterTransition = { modalEnter },
                        popExitTransition = { modalPopExit },
                    ) {
                        SoundscapeSetupScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onNavigateToCountdown = {
                                navController.navigate(ROUTE_BREATHING_COUNTDOWN)
                            },
                        )
                    }

                    composable(
                        route = ROUTE_SOUNDSCAPE_MIXER,
                        enterTransition = { modalEnter },
                        popExitTransition = { modalPopExit },
                    ) {
                        AmbientSoundscapesScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onStartBreathing = {
                                navController.navigate(ROUTE_SOUNDSCAPE_SETUP)
                            },
                        )
                    }

                    composable(
                        route = ROUTE_BREATHING_COUNTDOWN,
                        enterTransition = { sereneCrossFadeIn },
                        exitTransition = { sereneCrossFadeOut },
                        popExitTransition = { sereneCrossFadeOut },
                    ) {
                        BreathingCountdownScreen(
                            viewModel = viewModel,
                            onCancel = { navController.popBackStack() },
                            onCountdownComplete = {
                                navController.navigate(ROUTE_BREATHING_ACTIVE) {
                                    popUpTo(ROUTE_BREATHING_COUNTDOWN) { inclusive = true }
                                }
                            },
                        )
                    }

                    composable(
                        route = ROUTE_BREATHING_ACTIVE,
                        enterTransition = { sereneCrossFadeIn },
                        exitTransition = { sereneCrossFadeOut },
                        popExitTransition = { sereneCrossFadeOut },
                    ) {
                        ImmersiveBreathingScreen(
                            viewModel = viewModel,
                            onSessionCompleted = {
                                navController.navigate(ROUTE_SESSION_COMPLETE) {
                                    popUpTo(ROUTE_SOUNDSCAPE_SETUP) { inclusive = true }
                                }
                            },
                        )
                    }

                    composable(
                        route = ROUTE_SESSION_COMPLETE,
                        enterTransition = { sereneCrossFadeIn },
                        popExitTransition = { modalPopExit },
                    ) {
                        SessionCompletionScreen(
                            viewModel = viewModel,
                            onDoneHome = {
                                navController.navigate(ROUTE_HOME) {
                                    popUpTo(ROUTE_HOME) { inclusive = true }
                                }
                            },
                            onOpenKeyMetrics = {
                                navController.navigate(ROUTE_KEY_METRICS)
                            },
                        )
                    }

                    composable(
                        route = ROUTE_KEY_METRICS,
                        enterTransition = { modalEnter },
                        popExitTransition = { modalPopExit },
                    ) {
                        val sessions by viewModel.breathingSessions.collectAsStateWithLifecycle()
                        KeyMetricsDetailScreen(
                            sessions = sessions,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(
                        route = ROUTE_SOCIAL_WELLBEING,
                        enterTransition = { modalEnter },
                        popExitTransition = { modalPopExit },
                    ) {
                        SocialWellbeingScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onOpenAppointments = { navController.navigate(ROUTE_APPOINTMENTS) },
                        )
                    }

                    // Module B: Log Gratitude & Quote Details
                    composable(
                        route = ROUTE_LOG_GRATITUDE,
                        enterTransition = { modalEnter },
                        popExitTransition = { modalPopExit },
                    ) {
                        LogGratitudeScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(
                        route = ROUTE_QUOTE_DETAILS,
                        enterTransition = { modalEnter },
                        popExitTransition = { modalPopExit },
                    ) {
                        QuoteDetailsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    // Module D: Appointments & Video Consultation
                    composable(
                        route = ROUTE_APPOINTMENTS,
                        enterTransition = { modalEnter },
                        popExitTransition = { modalPopExit },
                    ) {
                        TherapistAppointmentsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onStartVideoCall = { navController.navigate(ROUTE_VIDEO_CALL) },
                            onOpenChat = { navigateToTab(MainNavTab.MINDFUL_AI) },
                        )
                    }

                    composable(
                        route = ROUTE_VIDEO_CALL,
                        enterTransition = { sereneCrossFadeIn },
                        popExitTransition = { sereneCrossFadeOut },
                    ) {
                        val displayName by viewModel.displayName.collectAsStateWithLifecycle()
                        VideoConsultationScreen(
                            onEndCall = { navController.popBackStack() },
                            onOpenSupportChat = {
                                navController.popBackStack()
                                navigateToTab(MainNavTab.MINDFUL_AI)
                            },
                            displayName = displayName,
                        )
                    }
                }
            }
        }
    }
}

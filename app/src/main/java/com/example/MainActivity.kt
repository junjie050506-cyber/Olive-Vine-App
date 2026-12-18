package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.AmbientSoundEngine
import com.example.auth.SereneAuthManager
import com.example.data.ai.SampleWellnessAiRepository
import com.example.data.local.SereneDatabase
import com.example.data.repository.SereneRepository
import com.example.data.repository.UserProfileFirestoreRepository
import com.example.notifications.DailyReminderScheduler
import com.example.ui.SereneApp
import com.example.ui.SereneViewModel
import com.example.ui.screens.AuthGateScreen
import com.example.ui.theme.SereneSpaceTheme
import com.example.ui.theme.SereneThemeMode
import com.example.ui.utils.ProvideSereneHaptics
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
            ),
        )

        val appContext = applicationContext
        val prefs = appContext.getSharedPreferences("serenespace_prefs", MODE_PRIVATE)
        DailyReminderScheduler.ensureChannel(appContext)
        if (prefs.getBoolean("serene_daily_reminder_enabled", false) &&
            DailyReminderScheduler.hasNotificationPermission(appContext)
        ) {
            DailyReminderScheduler.scheduleDailyReminder(appContext)
        }

        val userProfileRepository = UserProfileFirestoreRepository(appContext)
        val viewModelFactory = SereneViewModel.provideFactory(
            repositoryProvider = {
                SereneRepository(SereneDatabase.getInstance(appContext).sereneDao())
            },
            aiRepositoryProvider = { SampleWellnessAiRepository() },
            soundEngineProvider = { AmbientSoundEngine(appContext) },
            prefsProvider = { prefs },
            userProfileRepositoryProvider = { userProfileRepository },
        )

        setContent {
            val auth = remember { Firebase.auth }
            var currentUser by remember { mutableStateOf(auth.currentUser) }
            var isGuestMode by remember {
                mutableStateOf(
                    auth.currentUser == null && prefs.getBoolean(PREF_GUEST_MODE, false),
                )
            }
            val coroutineScope = rememberCoroutineScope()

            DisposableEffect(auth) {
                val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                    val nextUser = firebaseAuth.currentUser
                    currentUser = nextUser
                    if (nextUser != null) {
                        prefs.edit().putBoolean(PREF_GUEST_MODE, false).apply()
                        isGuestMode = false
                    }
                }
                auth.addAuthStateListener(listener)
                onDispose {
                    auth.removeAuthStateListener(listener)
                }
            }

            val signedInUser = currentUser
            if (signedInUser == null && !isGuestMode) {
                val savedThemeMode = remember {
                    prefs.getString("serene_theme_mode_v3", null)?.let { saved ->
                        runCatching { SereneThemeMode.valueOf(saved) }.getOrNull()
                    } ?: SereneThemeMode.WARM_EDITORIAL
                }
                val savedHapticsEnabled = remember {
                    prefs.getBoolean("serene_haptics_enabled", true)
                }
                SereneSpaceTheme(themeMode = savedThemeMode) {
                    ProvideSereneHaptics(enabled = savedHapticsEnabled) {
                        AuthGateScreen(
                            onSignedIn = { user ->
                                prefs.edit().putBoolean(PREF_GUEST_MODE, false).apply()
                                isGuestMode = false
                                currentUser = user
                            },
                            onContinueAsGuest = {
                                prefs.edit().putBoolean(PREF_GUEST_MODE, true).apply()
                                isGuestMode = true
                            },
                        )
                    }
                }
            } else {
                val sessionKey = signedInUser?.uid ?: "guest_session"
                key(sessionKey) {
                    val sereneViewModel: SereneViewModel = viewModel(
                        key = "serene_vm_$sessionKey",
                        factory = viewModelFactory,
                    )
                    LaunchedEffect(sessionKey) {
                        if (signedInUser != null) {
                            sereneViewModel.syncAuthenticatedUser(signedInUser)
                        } else {
                            sereneViewModel.enterGuestSession()
                        }
                    }

                    val themeMode by sereneViewModel.themeMode.collectAsStateWithLifecycle()
                    val hapticsEnabled by sereneViewModel.hapticsEnabled.collectAsStateWithLifecycle()
                    val meditationTickIntensity by sereneViewModel.meditationTickIntensity.collectAsStateWithLifecycle()
                    val buttonPressIntensity by sereneViewModel.buttonPressIntensity.collectAsStateWithLifecycle()

                    SereneSpaceTheme(themeMode = themeMode) {
                        ProvideSereneHaptics(
                            enabled = hapticsEnabled,
                            meditationTickIntensity = meditationTickIntensity,
                            buttonPressIntensity = buttonPressIntensity,
                        ) {
                            SereneApp(
                                viewModel = sereneViewModel,
                                onSignOut = {
                                    sereneViewModel.stopAudioAndTimers()
                                    if (signedInUser != null) {
                                        coroutineScope.launch {
                                            SereneAuthManager.signOut(appContext)
                                        }
                                    } else {
                                        prefs.edit().putBoolean(PREF_GUEST_MODE, false).apply()
                                        isGuestMode = false
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    private companion object {
        const val PREF_GUEST_MODE = "serene_guest_mode_active"
    }
}

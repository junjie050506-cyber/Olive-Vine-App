package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientPreset
import com.example.audio.AmbientSoundEngine
import com.example.audio.AmbientSoundLayer
import com.example.audio.CURATED_SOUNDSCAPE_MIXES
import com.example.audio.CuratedSoundscapeMix
import com.example.audio.toDefaultLayerMix
import com.example.data.ai.BreathingGoal
import com.example.data.ai.SoundscapePlan
import com.example.data.ai.WellnessAiRepository
import com.example.data.local.AppointmentEntity
import com.example.data.local.BreathingSessionEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.GratitudeEntryEntity
import com.example.data.local.ReflectionQuoteEntity
import com.example.data.local.SocialCheckInEntity
import com.example.data.repository.SereneRepository
import com.example.data.repository.UserProfileFirestoreRepository
import com.example.ui.utils.SereneDateProvider
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

enum class BreathPhase(val shortLabel: String) {
    INHALE("Inhale"),
    HOLD("Hold"),
    EXHALE("Exhale"),
    REST("Rest"),
}

enum class HapticTimerMode(
    val label: String,
    val description: String,
) {
    HEARTBEAT_TIMER("1s Pulse", "Gentle pulse every second + phase cues"),
    PHASE_CUES("Phase Cues", "Distinct vibration on each phase change"),
    OFF("Silent", "Visual & audio guidance only"),
}

data class WeekDayItem(
    val dayLetter: String,
    val dayNumber: String,
    val dateKey: String,
    val displayDate: String,
    val fullDateLabel: String,
)

val SERENE_WEEK_DAYS: List<WeekDayItem>
    get() = SereneDateProvider.currentWeekDays()

data class StreakDayStatus(
    val dayLetter: String,
    val dayNumber: String,
    val dateKey: String,
    val shortDateLabel: String,
    val isToday: Boolean,
    val hasBreathing: Boolean,
    val hasGratitude: Boolean,
    val hasPauseCheckIn: Boolean,
    val breathingMinutes: Int,
) {
    val isCompleted: Boolean
        get() = hasBreathing || hasGratitude || hasPauseCheckIn

    val summaryText: String
        get() {
            val parts = buildList {
                if (hasBreathing) {
                    add(if (breathingMinutes > 0) "${breathingMinutes}m breathing" else "Breathing")
                }
                if (hasGratitude) add("Gratitude logged")
                if (hasPauseCheckIn) add("Daily check-in")
            }
            return if (parts.isEmpty()) {
                "$shortDateLabel • Rest day — gentle progress counts"
            } else {
                "$shortDateLabel • ${parts.joinToString(" · ")}"
            }
        }
}

data class MindfulnessStreakUiState(
    val currentStreakDays: Int = 4,
    val bestStreakDays: Int = 7,
    val nextMilestoneDays: Int = 7,
    val last7Days: List<StreakDayStatus> = emptyList(),
    val todayHasBreathing: Boolean = false,
    val todayHasGratitude: Boolean = false,
    val todayPauseCompleted: Boolean = false,
) {
    val todayHabitsCompleted: Int
        get() = listOf(todayHasBreathing, todayHasGratitude, todayPauseCompleted).count { it }

    val milestoneProgress: Float
        get() = (currentStreakDays.toFloat() / nextMilestoneDays.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val daysToMilestone: Int
        get() = (nextMilestoneDays - currentStreakDays).coerceAtLeast(0)
}

data class BreathingSessionUiState(
    val scenePrompt: String = "Gentle sunlight filtering through a quiet forest canopy",
    val selectedGoal: BreathingGoal = BreathingGoal.CALM_ANXIETY,
    val selectedPreset: AmbientPreset = AmbientPreset.CHIRPING_BIRDS,
    val hapticTimerMode: HapticTimerMode = HapticTimerMode.HEARTBEAT_TIMER,
    val targetMinutes: Int = 10,
    val isGeneratingPlan: Boolean = false,
    val plan: SoundscapePlan = SoundscapePlan(
        title = "Chirping Birds",
        techniqueName = "4-4-6 Vagal Calm",
        inhaleSeconds = 4,
        holdSeconds = 4,
        exhaleSeconds = 6,
        restSeconds = 0,
        groundingPhrase = "You are who you are.",
        recommendedPreset = AmbientPreset.CHIRPING_BIRDS,
        isSampleResponse = false,
    ),
    val countdownNumber: Int = 3,
    val remainingTotalSeconds: Int = 600,
    val elapsedSeconds: Int = 0,
    val phase: BreathPhase = BreathPhase.INHALE,
    val phaseRemainingSeconds: Int = 4,
    val phaseTotalSeconds: Int = 4,
    val phaseProgress: Float = 0f,
    val completedCycles: Int = 0,
    val secondTickEpoch: Int = 0,
    val hapticPulseEpoch: Int = 0,
    val isPaused: Boolean = false,
    val pauseEvents: Int = 0,
    val isMuted: Boolean = false,
    val volume: Float = 0.65f,
    val voiceGuideEnabled: Boolean = true,
    val lastCompletedSession: BreathingSessionEntity? = null,
) {
    val activePhaseCue: String
        get() = when (phase) {
            BreathPhase.INHALE -> plan.inhaleCue
            BreathPhase.HOLD -> plan.holdCue
            BreathPhase.EXHALE -> plan.exhaleCue
            BreathPhase.REST -> plan.restCue
        }

    val activeCycleAffirmation: String
        get() = if (plan.cycleAffirmations.isEmpty()) {
            plan.groundingPhrase
        } else {
            plan.cycleAffirmations[completedCycles % plan.cycleAffirmations.size]
        }

    val cadenceLabel: String
        get() = if (plan.restSeconds > 0) {
            "${plan.inhaleSeconds}-${plan.holdSeconds}-${plan.exhaleSeconds}-${plan.restSeconds}"
        } else {
            "${plan.inhaleSeconds}-${plan.holdSeconds}-${plan.exhaleSeconds}"
        }
}

data class SoundscapeMixerUiState(
    val isPlaying: Boolean = false,
    val masterVolume: Float = 0.70f,
    val isMuted: Boolean = false,
    val layerVolumes: Map<AmbientSoundLayer, Float> = mapOf(
        AmbientSoundLayer.BIRDS to 0.42f,
        AmbientSoundLayer.RAIN to 0.72f,
        AmbientSoundLayer.OCEAN to 0f,
        AmbientSoundLayer.BREEZE to 0f,
        AmbientSoundLayer.FIREPLACE to 0f,
        AmbientSoundLayer.CREEK to 0.36f,
    ),
    val activeSceneId: String? = CURATED_SOUNDSCAPE_MIXES.first().id,
    val activeSceneTitle: String = CURATED_SOUNDSCAPE_MIXES.first().title,
    val sleepTimerMinutes: Int? = null,
    val sleepTimerRemainingSeconds: Int? = null,
) {
    val activeLayers: List<AmbientSoundLayer>
        get() = AmbientSoundLayer.entries.filter { (layerVolumes[it] ?: 0f) > 0.01f }

    val activeLayerCount: Int
        get() = activeLayers.size

    val activeMixSummary: String
        get() = if (activeLayers.isEmpty()) {
            "No nature layers active"
        } else {
            activeLayers.take(3).joinToString(" · ") { it.displayName }
        }
}

class SereneViewModel(
    private val repository: SereneRepository,
    private val aiRepository: WellnessAiRepository,
    private val soundEngine: AmbientSoundEngine = AmbientSoundEngine(),
    private val prefs: android.content.SharedPreferences? = null,
    private val userProfileRepository: UserProfileFirestoreRepository? = null,
) : ViewModel() {

    val isLiveAiEnabled: Boolean = aiRepository.isLiveAiEnabled

    val gratitudeEntries: StateFlow<List<GratitudeEntryEntity>> = repository.gratitudeEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val breathingSessions: StateFlow<List<BreathingSessionEntity>> = repository.breathingSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSocialCheckIns: StateFlow<List<SocialCheckInEntity>> = repository.allSocialCheckIns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedYearMonth = MutableStateFlow(SereneDateProvider.todayYearMonth())
    val selectedYearMonth: StateFlow<String> = _selectedYearMonth.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val monthSocialCheckIns: StateFlow<List<SocialCheckInEntity>> = _selectedYearMonth
        .flatMapLatest { ym -> repository.observeSocialCheckInsForMonth(ym) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeAppointments: StateFlow<List<AppointmentEntity>> = repository.activeAppointments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reflectionQuotes: StateFlow<List<ReflectionQuoteEntity>> = repository.reflectionQuotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val initialHapticMode: HapticTimerMode = prefs?.getString(PREF_HAPTIC_TIMER_MODE, null)?.let { saved ->
        runCatching { HapticTimerMode.valueOf(saved) }.getOrNull()
    } ?: HapticTimerMode.HEARTBEAT_TIMER

    private val initialTargetMinutes: Int =
        (prefs?.getInt(PREF_TARGET_MINUTES, 10) ?: 10).coerceIn(1, 60)

    private val initialVoiceGuideEnabled: Boolean =
        prefs?.getBoolean(PREF_VOICE_GUIDE_ENABLED, true) ?: true

    private val _breathingState = MutableStateFlow(
        BreathingSessionUiState(
            hapticTimerMode = initialHapticMode,
            targetMinutes = initialTargetMinutes,
            remainingTotalSeconds = initialTargetMinutes * 60,
            voiceGuideEnabled = initialVoiceGuideEnabled,
        ),
    )
    val breathingState: StateFlow<BreathingSessionUiState> = _breathingState.asStateFlow()

    private val initialMixerLayers: Map<AmbientSoundLayer, Float> = AmbientSoundLayer.entries.associateWith { layer ->
        val defaultVal = CURATED_SOUNDSCAPE_MIXES.first().layers[layer] ?: 0f
        prefs?.getFloat("${PREF_MIXER_LAYER_PREFIX}${layer.name}", defaultVal) ?: defaultVal
    }
    private val initialMasterVol: Float = prefs?.getFloat(PREF_MIXER_MASTER_VOL, 0.70f) ?: 0.70f
    private val initialSceneTitle: String =
        prefs?.getString(PREF_MIXER_SCENE_TITLE, CURATED_SOUNDSCAPE_MIXES.first().title)
            ?: CURATED_SOUNDSCAPE_MIXES.first().title
    private val initialSceneId: String? =
        CURATED_SOUNDSCAPE_MIXES.firstOrNull { it.title == initialSceneTitle }?.id

    private val _soundscapeMixer = MutableStateFlow(
        SoundscapeMixerUiState(
            isPlaying = false,
            masterVolume = initialMasterVol.coerceIn(0f, 1f),
            isMuted = false,
            layerVolumes = initialMixerLayers,
            activeSceneId = initialSceneId,
            activeSceneTitle = initialSceneTitle,
        ),
    )
    val soundscapeMixer: StateFlow<SoundscapeMixerUiState> = _soundscapeMixer.asStateFlow()

    private var sleepTimerJob: Job? = null

    init {
        soundEngine.applyLayerMix(initialMixerLayers)
        soundEngine.setVolume(initialMasterVol)
        soundEngine.onPlaybackStoppedByFocusLoss = {
            viewModelScope.launch {
                sleepTimerJob?.cancel()
                sleepTimerJob = null
                _soundscapeMixer.update {
                    it.copy(isPlaying = false, sleepTimerRemainingSeconds = null)
                }
            }
        }
    }

    private val _selectedGratitudeDayKey = MutableStateFlow(SereneDateProvider.todayDateKey())
    val selectedGratitudeDayKey: StateFlow<String> = _selectedGratitudeDayKey.asStateFlow()

    private val _selectedAppointmentDayKey = MutableStateFlow(SereneDateProvider.todayDateKey())
    val selectedAppointmentDayKey: StateFlow<String> = _selectedAppointmentDayKey.asStateFlow()

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isQuoteGenerating = MutableStateFlow(false)
    val isQuoteGenerating: StateFlow<Boolean> = _isQuoteGenerating.asStateFlow()

    private val _activeQuoteIndex = MutableStateFlow(0)
    val activeQuoteIndex: StateFlow<Int> = _activeQuoteIndex.asStateFlow()

    private val _activeChatPersona = MutableStateFlow("Lalitha Manoharan")
    val activeChatPersona: StateFlow<String> = _activeChatPersona.asStateFlow()

    private val _authenticatedUid = MutableStateFlow<String?>(null)

    private val _isGuestMode = MutableStateFlow(false)
    val isGuestMode: StateFlow<Boolean> = _isGuestMode.asStateFlow()

    private val _userEmail = MutableStateFlow<String?>(null)
    val userEmail: StateFlow<String?> = _userEmail.asStateFlow()

    private val _userPhotoUrl = MutableStateFlow<String?>(null)
    val userPhotoUrl: StateFlow<String?> = _userPhotoUrl.asStateFlow()

    private val _displayName = MutableStateFlow(
        prefs?.getString(PREF_DISPLAY_NAME, null)
            ?.takeIf { it.isNotBlank() && it != "Shinomiya" }
            ?: DEFAULT_DISPLAY_NAME,
    )
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    fun enterGuestSession() {
        _authenticatedUid.value = null
        _isGuestMode.value = true
        _userEmail.value = null
        _userPhotoUrl.value = null
        _displayName.value = "Guest"
    }

    fun syncAuthenticatedUser(user: FirebaseUser) {
        val uid = user.uid
        _authenticatedUid.value = uid
        _isGuestMode.value = false

        val googleProvider = user.providerData.firstOrNull { it.providerId == "google.com" }
        val googleEmail = (user.email ?: googleProvider?.email)
            ?.trim()
            ?.takeIf { it.isNotBlank() }
        _userEmail.value = googleEmail

        val rawPhotoUrl = (user.photoUrl ?: googleProvider?.photoUrl)?.toString()
            ?.trim()
            ?.takeIf { it.isNotBlank() }
        // Upgrade Google's default 96px thumbnail URL to crisp 256px for high-DPI Pixel displays
        _userPhotoUrl.value = rawPhotoUrl?.replace("=s96-c", "=s256-c")

        val previousUid = prefs?.getString(PREF_LAST_AUTH_UID, null)
        val googleName = (user.displayName ?: googleProvider?.displayName)
            ?.trim()
            ?.take(80)
            ?.takeIf { it.isNotBlank() }
        if (googleName != null) {
            _displayName.value = googleName
            prefs?.edit()?.putString(PREF_DISPLAY_NAME, googleName)?.apply()
        } else if (previousUid != uid || _displayName.value == "Guest") {
            _displayName.value = DEFAULT_DISPLAY_NAME
            prefs?.edit()?.remove(PREF_DISPLAY_NAME)?.apply()
        }
        prefs?.edit()?.putString(PREF_LAST_AUTH_UID, uid)?.apply()

        val profileRepo = userProfileRepository ?: return
        viewModelScope.launch {
            val synced = profileRepo.syncSignedInUserProfile(
                user = user,
                fallbackName = googleName ?: _displayName.value,
            )
            synced.onSuccess { doc ->
                val syncedName = googleName ?: doc.displayName.trim().takeIf { it.isNotBlank() }
                if (syncedName != null) {
                    _displayName.value = syncedName
                    prefs?.edit()?.putString(PREF_DISPLAY_NAME, syncedName)?.apply()
                }
                val syncedEmail = googleEmail ?: doc.email?.trim()?.takeIf { it.isNotBlank() }
                if (syncedEmail != null) {
                    _userEmail.value = syncedEmail
                }
            }
        }
    }

    fun updateDisplayName(name: String) {
        val cleaned = name.trim().take(80).ifBlank { DEFAULT_DISPLAY_NAME }
        _displayName.value = cleaned
        prefs?.edit()?.putString(PREF_DISPLAY_NAME, cleaned)?.apply()

        val uid = _authenticatedUid.value
        val profileRepo = userProfileRepository
        if (uid != null && profileRepo != null) {
            viewModelScope.launch {
                profileRepo.updateDisplayName(userId = uid, displayName = cleaned)
            }
        }
    }

    fun initialsFor(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "OV"
            parts.size == 1 -> parts[0].take(2).uppercase(Locale.US)
            else -> "${parts.first().first()}${parts.last().first()}".uppercase(Locale.US)
        }
    }

    private val defaultThemeMode: com.example.ui.theme.SereneThemeMode =
        com.example.ui.theme.SereneThemeMode.WARM_EDITORIAL

    private val _themeMode = MutableStateFlow(
        prefs?.getString(PREF_THEME_MODE, null)?.let { saved ->
            runCatching { com.example.ui.theme.SereneThemeMode.valueOf(saved) }.getOrNull()
        } ?: defaultThemeMode,
    )
    val themeMode: StateFlow<com.example.ui.theme.SereneThemeMode> = _themeMode.asStateFlow()

    private val _lastEarthyMode = MutableStateFlow(
        prefs?.getString(PREF_LAST_EARTHY_MODE, null)?.let { saved ->
            runCatching { com.example.ui.theme.SereneThemeMode.valueOf(saved) }
                .getOrNull()
                ?.takeIf { !it.isDynamic }
        } ?: com.example.ui.theme.SereneThemeMode.WARM_EDITORIAL,
    )

    private val _hapticsEnabled = MutableStateFlow(
        prefs?.getBoolean(PREF_HAPTICS_ENABLED, true) ?: true,
    )
    val hapticsEnabled: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

    private val _meditationTickIntensity = MutableStateFlow(
        (prefs?.getFloat(PREF_MEDITATION_HAPTIC_INTENSITY, 0.70f) ?: 0.70f).coerceIn(0f, 1f),
    )
    val meditationTickIntensity: StateFlow<Float> = _meditationTickIntensity.asStateFlow()

    private val _buttonPressIntensity = MutableStateFlow(
        (prefs?.getFloat(PREF_BUTTON_HAPTIC_INTENSITY, 0.70f) ?: 0.70f).coerceIn(0f, 1f),
    )
    val buttonPressIntensity: StateFlow<Float> = _buttonPressIntensity.asStateFlow()

    private val _dailyReminderEnabled = MutableStateFlow(
        prefs?.getBoolean(PREF_DAILY_REMINDER, false) ?: false,
    )
    val dailyReminderEnabled: StateFlow<Boolean> = _dailyReminderEnabled.asStateFlow()

    private val _todayPauseCompleted = MutableStateFlow(
        prefs?.getBoolean(SereneDateProvider.todayPausePrefKey(), false) ?: false,
    )
    val todayPauseCompleted: StateFlow<Boolean> = _todayPauseCompleted.asStateFlow()

    val mindfulnessStreak: StateFlow<MindfulnessStreakUiState> = combine(
        breathingSessions,
        gratitudeEntries,
        _todayPauseCompleted,
    ) { sessions, gratitudes, todayPause ->
        buildMindfulnessStreak(sessions, gratitudes, todayPause)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MindfulnessStreakUiState())

    private var countdownJob: Job? = null
    private var breathingTimerJob: Job? = null
    private var isFinalizingSession: Boolean = false

    init {
        viewModelScope.launch {
            runCatching { repository.ensureSeeded() }
        }
    }

    fun refreshAppData() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                // Re-sync live Malaysia calendar state, today's pause check-in, and Room records
                val todayKey = SereneDateProvider.todayDateKey()
                val weekKeys = SereneDateProvider.currentWeekDays().map { it.dateKey }.toSet()
                if (_selectedGratitudeDayKey.value !in weekKeys) {
                    _selectedGratitudeDayKey.value = todayKey
                }
                if (_selectedAppointmentDayKey.value !in weekKeys) {
                    _selectedAppointmentDayKey.value = todayKey
                }
                _todayPauseCompleted.value =
                    prefs?.getBoolean(SereneDateProvider.todayPausePrefKey(), false) ?: false
                runCatching { repository.ensureSeeded() }
                delay(850L)
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun toggleTodayMindfulPause(): Boolean {
        val next = !_todayPauseCompleted.value
        _todayPauseCompleted.value = next
        prefs?.edit()?.putBoolean(SereneDateProvider.todayPausePrefKey(), next)?.apply()
        return next
    }

    private fun buildMindfulnessStreak(
        sessions: List<BreathingSessionEntity>,
        gratitudes: List<GratitudeEntryEntity>,
        todayPause: Boolean,
    ): MindfulnessStreakUiState {
        val trailingWindow = SereneDateProvider.trailing7Days()

        val gratitudeDateKeys = gratitudes.map { it.dateKey }.toSet()
        val breathingByDateKey = mutableMapOf<String, Int>()
        sessions.forEach { session ->
            val key = SereneDateProvider.parseDateLabelToKey(session.dateLabel)
            if (key != null) {
                breathingByDateKey[key] = (breathingByDateKey[key] ?: 0) + session.durationMinutes
            }
        }

        val days = trailingWindow.map { dayMeta ->
            val mins = breathingByDateKey[dayMeta.dateKey] ?: 0
            val hasPause = if (dayMeta.isToday) {
                todayPause
            } else {
                prefs?.getBoolean(SereneDateProvider.pausePrefKey(dayMeta.dateKey), false) ?: false
            }
            StreakDayStatus(
                dayLetter = dayMeta.dayLetter,
                dayNumber = dayMeta.dayNumber,
                dateKey = dayMeta.dateKey,
                shortDateLabel = dayMeta.shortDateLabel,
                isToday = dayMeta.isToday,
                hasBreathing = mins > 0,
                hasGratitude = dayMeta.dateKey in gratitudeDateKeys,
                hasPauseCheckIn = hasPause,
                breathingMinutes = mins,
            )
        }

        var currentStreak = 0
        for (day in days.reversed()) {
            if (day.isCompleted) {
                currentStreak++
            } else {
                break
            }
        }

        val bestStreak = maxOf(currentStreak, 7)
        val milestones = listOf(7, 14, 21, 30, 60, 100)
        val nextMilestone = milestones.firstOrNull { it > currentStreak } ?: (currentStreak + 7)
        val todayStatus = days.last()

        return MindfulnessStreakUiState(
            currentStreakDays = currentStreak,
            bestStreakDays = bestStreak,
            nextMilestoneDays = nextMilestone,
            last7Days = days,
            todayHasBreathing = todayStatus.hasBreathing,
            todayHasGratitude = todayStatus.hasGratitude,
            todayPauseCompleted = todayPause,
        )
    }

    fun selectThemeMode(mode: com.example.ui.theme.SereneThemeMode) {
        _themeMode.value = mode
        if (!mode.isDynamic) {
            _lastEarthyMode.value = mode
            prefs?.edit()?.putString(PREF_LAST_EARTHY_MODE, mode.name)?.apply()
        }
        prefs?.edit()?.putString(PREF_THEME_MODE, mode.name)?.apply()
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        if (enabled) {
            selectThemeMode(com.example.ui.theme.SereneThemeMode.PIXEL_MATERIAL_YOU)
        } else {
            selectThemeMode(_lastEarthyMode.value)
        }
    }

    fun cycleThemeMode() {
        val entries = com.example.ui.theme.SereneThemeMode.entries
        val next = entries[(_themeMode.value.ordinal + 1) % entries.size]
        selectThemeMode(next)
    }

    fun toggleHaptics() {
        val next = !_hapticsEnabled.value
        _hapticsEnabled.value = next
        prefs?.edit()?.putBoolean(PREF_HAPTICS_ENABLED, next)?.apply()
    }

    fun setMeditationTickIntensity(intensity: Float) {
        val clamped = intensity.coerceIn(0f, 1f)
        _meditationTickIntensity.value = clamped
        prefs?.edit()?.putFloat(PREF_MEDITATION_HAPTIC_INTENSITY, clamped)?.apply()
    }

    fun setButtonPressIntensity(intensity: Float) {
        val clamped = intensity.coerceIn(0f, 1f)
        _buttonPressIntensity.value = clamped
        prefs?.edit()?.putFloat(PREF_BUTTON_HAPTIC_INTENSITY, clamped)?.apply()
    }

    fun applyHapticIntensityPreset(meditationIntensity: Float, buttonIntensity: Float) {
        val med = meditationIntensity.coerceIn(0f, 1f)
        val btn = buttonIntensity.coerceIn(0f, 1f)
        _meditationTickIntensity.value = med
        _buttonPressIntensity.value = btn
        prefs?.edit()
            ?.putFloat(PREF_MEDITATION_HAPTIC_INTENSITY, med)
            ?.putFloat(PREF_BUTTON_HAPTIC_INTENSITY, btn)
            ?.apply()
    }

    fun setDailyReminderEnabled(enabled: Boolean) {
        _dailyReminderEnabled.value = enabled
        prefs?.edit()?.putBoolean(PREF_DAILY_REMINDER, enabled)?.apply()
    }

    // --- Breathing & Soundscape Flow ---

    fun updateScenePrompt(prompt: String) {
        _breathingState.update { it.copy(scenePrompt = prompt) }
    }

    fun selectPreset(preset: AmbientPreset) {
        val defaultMix = AmbientSoundLayer.entries.associateWith { preset.toDefaultLayerMix()[it] ?: 0f }
        _breathingState.update { it.copy(selectedPreset = preset) }
        _soundscapeMixer.update {
            it.copy(
                layerVolumes = defaultMix,
                activeSceneId = null,
                activeSceneTitle = preset.displayName,
            )
        }
        soundEngine.setPreset(preset)
        persistMixerPrefs(defaultMix, _soundscapeMixer.value.masterVolume, preset.displayName)
    }

    // --- Ambient Soundscapes Player & Multi-Layer Volume Mixer (Breathing Exercise Only) ---

    fun stopAmbientPlayback() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (_soundscapeMixer.value.isPlaying || soundEngine.isPlaying()) {
            soundEngine.stop()
        }
        if (_soundscapeMixer.value.isPlaying || _soundscapeMixer.value.sleepTimerRemainingSeconds != null) {
            _soundscapeMixer.update { it.copy(isPlaying = false, sleepTimerRemainingSeconds = null) }
        }
    }

    fun toggleAmbientPlayback() {
        val current = _soundscapeMixer.value
        if (current.isPlaying) {
            stopAmbientPlayback()
        } else if (breathingTimerJob?.isActive == true && !_breathingState.value.isPaused) {
            // Only start audio while an active breathing exercise is running
            var layers = current.layerVolumes
            var title = current.activeSceneTitle
            var sceneId = current.activeSceneId
            if (layers.values.all { it <= 0.01f }) {
                val defaultScene = CURATED_SOUNDSCAPE_MIXES.first()
                layers = AmbientSoundLayer.entries.associateWith { defaultScene.layers[it] ?: 0f }
                title = defaultScene.title
                sceneId = defaultScene.id
                soundEngine.applyLayerMix(layers)
            } else {
                soundEngine.applyLayerMix(layers)
            }
            val effectiveVol = current.masterVolume.coerceAtLeast(0.25f)
            soundEngine.setVolume(effectiveVol)
            soundEngine.setMuted(false)
            val started = soundEngine.start()
            _soundscapeMixer.update {
                it.copy(
                    isPlaying = started,
                    isMuted = false,
                    masterVolume = effectiveVol,
                    layerVolumes = layers,
                    activeSceneId = sceneId,
                    activeSceneTitle = title,
                )
            }
            _breathingState.update { it.copy(isMuted = false, volume = effectiveVol) }
            if (started) {
                current.sleepTimerMinutes?.let { startSleepTimerCountdown(it) }
            }
        }
    }

    fun setAmbientLayerVolume(layer: AmbientSoundLayer, newVolume: Float) {
        val clamped = newVolume.coerceIn(0f, 1f)
        val updated = _soundscapeMixer.value.layerVolumes.toMutableMap().apply {
            put(layer, clamped)
        }
        soundEngine.setLayerVolume(layer, clamped)
        val matchedScene = CURATED_SOUNDSCAPE_MIXES.firstOrNull { scene ->
            AmbientSoundLayer.entries.all { ch ->
                kotlin.math.abs((scene.layers[ch] ?: 0f) - (updated[ch] ?: 0f)) < 0.04f
            }
        }
        val nextTitle = matchedScene?.title ?: "Custom Nature Mix"
        _soundscapeMixer.update {
            it.copy(
                layerVolumes = updated,
                activeSceneId = matchedScene?.id,
                activeSceneTitle = nextTitle,
            )
        }
        persistMixerPrefs(updated, _soundscapeMixer.value.masterVolume, nextTitle)
    }

    fun toggleAmbientLayer(layer: AmbientSoundLayer) {
        val current = _soundscapeMixer.value.layerVolumes[layer] ?: 0f
        val next = if (current > 0.02f) 0f else 0.62f
        setAmbientLayerVolume(layer, next)
    }

    fun setAmbientMasterVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        val muted = clamped <= 0.01f
        soundEngine.setVolume(clamped)
        soundEngine.setMuted(muted)
        _soundscapeMixer.update { it.copy(masterVolume = clamped, isMuted = muted) }
        _breathingState.update { it.copy(volume = clamped, isMuted = muted) }
        persistMixerPrefs(_soundscapeMixer.value.layerVolumes, clamped, _soundscapeMixer.value.activeSceneTitle)
    }

    fun toggleAmbientMute() {
        val nextMuted = !_soundscapeMixer.value.isMuted
        soundEngine.setMuted(nextMuted)
        _soundscapeMixer.update { it.copy(isMuted = nextMuted) }
        _breathingState.update { it.copy(isMuted = nextMuted) }
    }

    fun applyCuratedMix(scene: CuratedSoundscapeMix, autoPlay: Boolean = false) {
        val fullMap = AmbientSoundLayer.entries.associateWith { scene.layers[it] ?: 0f }
        soundEngine.applyLayerMix(fullMap)
        _soundscapeMixer.update {
            it.copy(
                layerVolumes = fullMap,
                activeSceneId = scene.id,
                activeSceneTitle = scene.title,
                isMuted = false,
            )
        }
        persistMixerPrefs(fullMap, _soundscapeMixer.value.masterVolume, scene.title)
        if (autoPlay && breathingTimerJob?.isActive == true && !_breathingState.value.isPaused && !_soundscapeMixer.value.isPlaying) {
            toggleAmbientPlayback()
        } else {
            soundEngine.setMuted(false)
        }
    }

    fun setAmbientSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        _soundscapeMixer.update {
            it.copy(
                sleepTimerMinutes = minutes,
                sleepTimerRemainingSeconds = minutes?.times(60),
            )
        }
        if (minutes != null && _soundscapeMixer.value.isPlaying) {
            startSleepTimerCountdown(minutes)
        }
    }

    fun resetAmbientMix() {
        applyCuratedMix(CURATED_SOUNDSCAPE_MIXES.first(), autoPlay = _soundscapeMixer.value.isPlaying)
    }

    private fun startSleepTimerCountdown(minutes: Int) {
        sleepTimerJob?.cancel()
        val totalSeconds = (minutes * 60).coerceAtLeast(60)
        sleepTimerJob = viewModelScope.launch {
            var remaining = totalSeconds
            _soundscapeMixer.update { it.copy(sleepTimerRemainingSeconds = remaining) }
            while (isActive && remaining > 0) {
                delay(1000L)
                remaining -= 1
                _soundscapeMixer.update { it.copy(sleepTimerRemainingSeconds = remaining) }
            }
            if (isActive) {
                soundEngine.stop()
                _soundscapeMixer.update {
                    it.copy(
                        isPlaying = false,
                        sleepTimerMinutes = null,
                        sleepTimerRemainingSeconds = null,
                    )
                }
            }
        }
    }

    private fun persistMixerPrefs(
        layers: Map<AmbientSoundLayer, Float>,
        masterVol: Float,
        sceneTitle: String,
    ) {
        val editor = prefs?.edit() ?: return
        layers.forEach { (layer, vol) ->
            editor.putFloat("${PREF_MIXER_LAYER_PREFIX}${layer.name}", vol)
        }
        editor.putFloat(PREF_MIXER_MASTER_VOL, masterVol)
        editor.putString(PREF_MIXER_SCENE_TITLE, sceneTitle)
        editor.apply()
    }

    fun selectBreathingGoal(goal: BreathingGoal) {
        _breathingState.update { it.copy(selectedGoal = goal) }
    }

    fun selectHapticTimerMode(mode: HapticTimerMode) {
        _breathingState.update { it.copy(hapticTimerMode = mode) }
        prefs?.edit()?.putString(PREF_HAPTIC_TIMER_MODE, mode.name)?.apply()
    }

    fun cycleHapticTimerMode(): HapticTimerMode {
        val entries = HapticTimerMode.entries
        val next = entries[(entries.indexOf(_breathingState.value.hapticTimerMode) + 1) % entries.size]
        _breathingState.update { it.copy(hapticTimerMode = next) }
        prefs?.edit()?.putString(PREF_HAPTIC_TIMER_MODE, next.name)?.apply()
        return next
    }

    fun notifyHapticPulseFired() {
        _breathingState.update { it.copy(hapticPulseEpoch = it.hapticPulseEpoch + 1) }
    }

    fun selectTargetMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(1, 60)
        _breathingState.update { it.copy(targetMinutes = clamped) }
        prefs?.edit()?.putInt(PREF_TARGET_MINUTES, clamped)?.apply()
    }

    fun toggleMute() {
        toggleAmbientMute()
    }

    fun setAudioVolume(volume: Float) {
        setAmbientMasterVolume(volume)
    }

    fun toggleVoiceGuide(): Boolean {
        val next = !_breathingState.value.voiceGuideEnabled
        _breathingState.update { it.copy(voiceGuideEnabled = next) }
        prefs?.edit()?.putBoolean(PREF_VOICE_GUIDE_ENABLED, next)?.apply()
        return next
    }

    fun generatePlanAndBeginCountdown(onReadyForCountdown: () -> Unit) {
        if (_breathingState.value.isGeneratingPlan) return
        val current = _breathingState.value
        val prompt = current.scenePrompt.ifBlank {
            "Gentle sunlight filtering through a quiet forest canopy"
        }
        viewModelScope.launch {
            _breathingState.update { it.copy(isGeneratingPlan = true) }
            try {
                val plan = aiRepository.generateSoundscapePlan(
                    scenePrompt = prompt,
                    selectedPreset = current.selectedPreset,
                    goal = current.selectedGoal,
                )
                _breathingState.update {
                    it.copy(
                        plan = plan,
                        selectedPreset = plan.recommendedPreset,
                        countdownNumber = 3,
                        remainingTotalSeconds = it.targetMinutes * 60,
                        elapsedSeconds = 0,
                        phase = BreathPhase.INHALE,
                        phaseRemainingSeconds = plan.inhaleSeconds,
                        phaseTotalSeconds = plan.inhaleSeconds.coerceAtLeast(1),
                        phaseProgress = 0f,
                        completedCycles = 0,
                        secondTickEpoch = 0,
                        hapticPulseEpoch = 0,
                        isPaused = false,
                        pauseEvents = 0,
                    )
                }
                onReadyForCountdown()
            } finally {
                _breathingState.update { it.copy(isGeneratingPlan = false) }
            }
        }
    }

    fun startCountdown(onFinished: () -> Unit) {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (count in 3 downTo 1) {
                _breathingState.update { it.copy(countdownNumber = count) }
                delay(1000L)
            }
            onFinished()
        }
    }

    fun startBreathingSession(onSessionFinished: () -> Unit) {
        breathingTimerJob?.cancel()
        isFinalizingSession = false
        val state = _breathingState.value
        val mixer = _soundscapeMixer.value
        soundEngine.setVolume(mixer.masterVolume)
        soundEngine.setMuted(mixer.isMuted)
        val audioStarted = soundEngine.start(state.selectedPreset)
        _soundscapeMixer.update { it.copy(isPlaying = audioStarted) }

        breathingTimerJob = viewModelScope.launch {
            val pollIntervalMs = 40L
            var sessionElapsedMs = 0L
            val totalSessionMs = (state.targetMinutes * 60L).coerceAtLeast(60L) * 1000L
            var phaseElapsedMs = 0L
            var lastWholeSessionSec = 0L
            var lastWholePhaseSec = 0L
            var lastMonotonicMs = System.nanoTime() / 1_000_000L

            while (isActive) {
                delay(pollIntervalMs)
                val nowMs = System.nanoTime() / 1_000_000L
                val deltaMs = (nowMs - lastMonotonicMs).coerceIn(0L, 250L)
                lastMonotonicMs = nowMs

                val s = _breathingState.value
                if (s.isPaused) continue

                sessionElapsedMs += deltaMs
                phaseElapsedMs += deltaMs

                val currentElapsedSec = (sessionElapsedMs / 1000L).toInt()
                val remainingSec = ((totalSessionMs - sessionElapsedMs + 999L) / 1000L).toInt().coerceAtLeast(0)

                if (sessionElapsedMs >= totalSessionMs) {
                    finalizeSession(earlyEnd = false)
                    onSessionFinished()
                    break
                }

                var phase = s.phase
                var phaseTotalSec = when (phase) {
                    BreathPhase.INHALE -> s.plan.inhaleSeconds
                    BreathPhase.HOLD -> s.plan.holdSeconds
                    BreathPhase.EXHALE -> s.plan.exhaleSeconds
                    BreathPhase.REST -> s.plan.restSeconds
                }.coerceAtLeast(1)
                var phaseTotalMs = phaseTotalSec * 1000L
                var cycles = s.completedCycles
                var phaseChanged = false

                if (phaseElapsedMs >= phaseTotalMs) {
                    phaseElapsedMs = (phaseElapsedMs - phaseTotalMs).coerceAtLeast(0L)
                    lastWholePhaseSec = 0L
                    phaseChanged = true
                    phase = nextPhaseFor(phase, s.plan)
                    if (phase == BreathPhase.INHALE) {
                        cycles += 1
                    }
                    phaseTotalSec = when (phase) {
                        BreathPhase.INHALE -> s.plan.inhaleSeconds
                        BreathPhase.HOLD -> s.plan.holdSeconds
                        BreathPhase.EXHALE -> s.plan.exhaleSeconds
                        BreathPhase.REST -> s.plan.restSeconds
                    }.coerceAtLeast(1)
                    phaseTotalMs = phaseTotalSec * 1000L
                }

                val progress = (phaseElapsedMs.toFloat() / phaseTotalMs.toFloat()).coerceIn(0f, 1f)
                val phaseRemSec = ((phaseTotalMs - phaseElapsedMs + 999L) / 1000L)
                    .toInt()
                    .coerceIn(1, phaseTotalSec)

                val wholePhaseSec = phaseElapsedMs / 1000L
                val isNewSecondTick = !phaseChanged && wholePhaseSec > lastWholePhaseSec
                if (isNewSecondTick) {
                    lastWholePhaseSec = wholePhaseSec
                }
                val newSessionSecond = currentElapsedSec.toLong() > lastWholeSessionSec
                if (newSessionSecond) {
                    lastWholeSessionSec = currentElapsedSec.toLong()
                }

                _breathingState.update {
                    it.copy(
                        remainingTotalSeconds = remainingSec,
                        elapsedSeconds = currentElapsedSec,
                        phase = phase,
                        phaseRemainingSeconds = phaseRemSec,
                        phaseTotalSeconds = phaseTotalSec,
                        phaseProgress = progress,
                        completedCycles = cycles,
                        secondTickEpoch = if (isNewSecondTick) it.secondTickEpoch + 1 else it.secondTickEpoch,
                    )
                }
            }
        }
    }

    private fun nextPhaseFor(current: BreathPhase, plan: SoundscapePlan): BreathPhase = when (current) {
        BreathPhase.INHALE -> when {
            plan.holdSeconds > 0 -> BreathPhase.HOLD
            else -> BreathPhase.EXHALE
        }
        BreathPhase.HOLD -> BreathPhase.EXHALE
        BreathPhase.EXHALE -> when {
            plan.restSeconds > 0 -> BreathPhase.REST
            else -> BreathPhase.INHALE
        }
        BreathPhase.REST -> BreathPhase.INHALE
    }

    fun togglePauseBreathing() {
        val current = _breathingState.value
        val nextPaused = !current.isPaused
        _breathingState.update {
            it.copy(
                isPaused = nextPaused,
                pauseEvents = if (nextPaused) it.pauseEvents + 1 else it.pauseEvents,
            )
        }
        if (nextPaused) {
            soundEngine.stop()
            _soundscapeMixer.update { it.copy(isPlaying = false) }
        } else {
            val started = soundEngine.start(_breathingState.value.selectedPreset)
            _soundscapeMixer.update { it.copy(isPlaying = started) }
        }
    }

    fun completeBreathingEarly(onCompleted: () -> Unit) {
        if (isFinalizingSession) return
        viewModelScope.launch {
            val saved = finalizeSession(earlyEnd = _breathingState.value.remainingTotalSeconds > 30)
            if (saved) {
                onCompleted()
            }
        }
    }

    fun stopAudioAndTimers() {
        countdownJob?.cancel()
        countdownJob = null
        breathingTimerJob?.cancel()
        breathingTimerJob = null
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        soundEngine.stop()
        _soundscapeMixer.update { it.copy(isPlaying = false, sleepTimerRemainingSeconds = null) }
    }

    private suspend fun finalizeSession(earlyEnd: Boolean): Boolean {
        if (isFinalizingSession) return false
        isFinalizingSession = true
        val runningTimer = breathingTimerJob
        if (runningTimer != null && currentCoroutineContext()[Job] != runningTimer) {
            runningTimer.cancel()
        }
        breathingTimerJob = null
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        soundEngine.stop()
        _soundscapeMixer.update { it.copy(isPlaying = false, sleepTimerRemainingSeconds = null) }

        return try {
            withContext(NonCancellable) {
                val s = _breathingState.value
                val activeMixTitle = _soundscapeMixer.value.activeSceneTitle.ifBlank { s.selectedPreset.displayName }
                val completedMinutes = (s.elapsedSeconds / 60).coerceAtLeast(1)
                val entity = BreathingSessionEntity(
                    dateLabel = SereneDateProvider.todayFullDateLabel(),
                    timeLabel = SereneDateProvider.currentTimeLabel(),
                    durationMinutes = if (earlyEnd) completedMinutes else s.targetMinutes,
                    soundscapeName = activeMixTitle,
                    promptText = s.scenePrompt,
                    inhaleSec = s.plan.inhaleSeconds,
                    holdSec = s.plan.holdSeconds,
                    exhaleSec = s.plan.exhaleSeconds,
                    earlyEnd = earlyEnd,
                    pauseEvents = s.pauseEvents,
                    disruptionCount = if (s.pauseEvents > 1) 1 else 0,
                    mindfulScoreDelta = if (earlyEnd) 5 else 8,
                    stressDelta = -1,
                    stressTrendLabel = "-15% vs last month",
                )
                val newId = repository.saveBreathingSession(entity)
                _breathingState.update { it.copy(lastCompletedSession = entity.copy(id = newId)) }
                true
            }
        } catch (e: Exception) {
            isFinalizingSession = false
            throw e
        }
    }

    // --- Gratefulness Journal ---

    fun selectGratitudeDay(dateKey: String) {
        _selectedGratitudeDayKey.value = dateKey
    }

    fun logGratitude(
        mainGratitude: String,
        smallAppreciation: String,
        thankfulFor: String,
        onSaved: () -> Unit,
    ) {
        val dayItem = SERENE_WEEK_DAYS.firstOrNull { it.dateKey == _selectedGratitudeDayKey.value }
            ?: SERENE_WEEK_DAYS.first()
        viewModelScope.launch {
            repository.addGratitude(
                GratitudeEntryEntity(
                    dateKey = dayItem.dateKey,
                    displayDate = dayItem.displayDate,
                    fullDateLabel = dayItem.fullDateLabel,
                    mainGratitude = mainGratitude.trim().ifBlank { "Sunshine" },
                    smallAppreciation = smallAppreciation.trim().ifBlank { "Morning Coffee" },
                    thankfulFor = thankfulFor.trim().ifBlank { "My Best Friend" },
                ),
            )
            onSaved()
        }
    }

    fun deleteGratitude(id: Long) {
        viewModelScope.launch {
            repository.deleteGratitude(id)
        }
    }

    fun restoreGratitude(entry: GratitudeEntryEntity) {
        viewModelScope.launch {
            repository.addGratitude(entry)
        }
    }

    // --- Reflection Quotes ---

    fun selectQuoteIndex(index: Int) {
        _activeQuoteIndex.value = index.coerceAtLeast(0)
    }

    fun toggleQuoteLove(quote: ReflectionQuoteEntity) {
        viewModelScope.launch {
            val nextLoved = !quote.isLoved
            repository.updateQuote(
                quote.copy(
                    isLoved = nextLoved,
                    loveCount = (quote.loveCount + if (nextLoved) 1 else -1).coerceAtLeast(0),
                ),
            )
        }
    }

    fun toggleQuoteLike(quote: ReflectionQuoteEntity) {
        viewModelScope.launch {
            val nextLiked = !quote.isLiked
            repository.updateQuote(
                quote.copy(
                    isLiked = nextLiked,
                    likeCount = (quote.likeCount + if (nextLiked) 1 else -1).coerceAtLeast(0),
                ),
            )
        }
    }

    fun toggleQuoteSaved(quote: ReflectionQuoteEntity) {
        viewModelScope.launch {
            repository.updateQuote(quote.copy(isSaved = !quote.isSaved))
        }
    }

    fun incrementQuoteShare(quote: ReflectionQuoteEntity) {
        viewModelScope.launch {
            repository.updateQuote(quote.copy(shareCount = quote.shareCount + 1))
        }
    }

    fun generateNewReflectionQuote() {
        if (_isQuoteGenerating.value) return
        viewModelScope.launch {
            _isQuoteGenerating.value = true
            try {
                val existing = reflectionQuotes.value
                val generated = aiRepository.generateReflectionQuote(existing.size)
                val nextNumber = (existing.maxOfOrNull { it.quoteNumber } ?: 99) + 1
                repository.addReflectionQuote(
                    ReflectionQuoteEntity(
                        quoteNumber = nextNumber,
                        quoteText = generated.quoteText,
                        author = generated.author,
                        loveCount = 1,
                        likeCount = 1,
                        shareCount = 0,
                        isLoved = false,
                        isLiked = false,
                        isSaved = true,
                    ),
                )
                _activeQuoteIndex.value = 0
            } finally {
                _isQuoteGenerating.value = false
            }
        }
    }

    // --- Social Wellbeing Calendar ---

    fun selectYearMonth(yearMonth: String) {
        _selectedYearMonth.value = yearMonth
    }

    fun logSocialCheckIn(yearMonth: String, dayOfMonth: Int, level: Int, note: String) {
        val dateKey = "$yearMonth-${dayOfMonth.toString().padStart(2, '0')}"
        viewModelScope.launch {
            repository.upsertSocialCheckIn(
                SocialCheckInEntity(
                    dateKey = dateKey,
                    yearMonth = yearMonth,
                    dayOfMonth = dayOfMonth,
                    connectionLevel = level.coerceIn(0, 5),
                    note = note.trim(),
                ),
            )
        }
    }

    fun computeSocialScore(checkIns: List<SocialCheckInEntity>): Int {
        if (checkIns.isEmpty()) return 75
        val positiveTotal = checkIns.sumOf { if (it.connectionLevel == 0) 1 else it.connectionLevel * 20 }
        val avg = positiveTotal.toFloat() / checkIns.size.toFloat()
        return avg.toInt().coerceIn(32, 98)
    }

    // --- Appointments ---

    fun selectAppointmentDay(dayKey: String) {
        _selectedAppointmentDayKey.value = dayKey
    }

    fun bookAppointment(
        dayKey: String,
        hourOrder: Int,
        doctorName: String,
        specialty: String,
        rating: Float,
        topic: String,
        avatarColorIndex: Int,
    ) {
        val hourLabel = when {
            hourOrder == 12 -> "12 PM"
            hourOrder > 12 -> "${hourOrder - 12} PM"
            else -> "$hourOrder AM"
        }
        viewModelScope.launch {
            repository.bookAppointment(
                AppointmentEntity(
                    dayKey = dayKey,
                    hourLabel = hourLabel,
                    hourOrder = hourOrder,
                    doctorName = doctorName,
                    specialty = specialty,
                    rating = rating,
                    topic = topic,
                    avatarColorIndex = avatarColorIndex,
                ),
            )
        }
    }

    fun rescheduleAppointment(appointment: AppointmentEntity, newHourOrder: Int) {
        val hourLabel = when {
            newHourOrder == 12 -> "12 PM"
            newHourOrder > 12 -> "${newHourOrder - 12} PM"
            else -> "$newHourOrder AM"
        }
        viewModelScope.launch {
            repository.rescheduleAppointment(
                appointment.copy(hourOrder = newHourOrder, hourLabel = hourLabel),
            )
        }
    }

    fun cancelAppointment(id: Long) {
        viewModelScope.launch {
            repository.cancelAppointment(id)
        }
    }

    fun restoreAppointment(id: Long) {
        viewModelScope.launch {
            repository.restoreAppointment(id)
        }
    }

    // --- Mindful AI & Therapist Support Chat ---

    fun switchChatPersona(persona: String) {
        _activeChatPersona.value = persona
    }

    fun sendChatMessage(rawText: String) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty() || _isChatSending.value) return
        val persona = _activeChatPersona.value

        viewModelScope.launch {
            _isChatSending.value = true
            try {
                repository.addChatMessage(
                    ChatMessageEntity(
                        isUser = true,
                        senderName = _displayName.value,
                        text = trimmed,
                        timeLabel = SereneDateProvider.currentChatTimeLabel(),
                    ),
                )
                val reply = aiRepository.sendWellnessChatMessage(trimmed, persona)
                repository.addChatMessage(
                    ChatMessageEntity(
                        isUser = false,
                        senderName = persona,
                        text = reply.message,
                        timeLabel = SereneDateProvider.currentChatTimeLabel(),
                        isSampleNotice = reply.isSampleResponse,
                    ),
                )
            } finally {
                _isChatSending.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.onPlaybackStoppedByFocusLoss = null
        sleepTimerJob?.cancel()
        stopAudioAndTimers()
    }

    companion object {
        private const val DEFAULT_DISPLAY_NAME = "Friend"
        private const val PREF_THEME_MODE = "serene_theme_mode_v3"
        private const val PREF_LAST_EARTHY_MODE = "serene_last_earthy_mode"
        private const val PREF_HAPTICS_ENABLED = "serene_haptics_enabled"
        private const val PREF_MEDITATION_HAPTIC_INTENSITY = "serene_meditation_haptic_intensity"
        private const val PREF_BUTTON_HAPTIC_INTENSITY = "serene_button_haptic_intensity"
        private const val PREF_DAILY_REMINDER = "serene_daily_reminder_enabled"
        private const val PREF_HAPTIC_TIMER_MODE = "serene_haptic_timer_mode"
        private const val PREF_TARGET_MINUTES = "serene_target_minutes"
        private const val PREF_VOICE_GUIDE_ENABLED = "serene_voice_guide_enabled"
        private const val PREF_MIXER_MASTER_VOL = "serene_mixer_master_vol"
        private const val PREF_MIXER_SCENE_TITLE = "serene_mixer_scene_title"
        private const val PREF_MIXER_LAYER_PREFIX = "serene_mixer_layer_"
        private const val PREF_DISPLAY_NAME = "serene_display_name"
        private const val PREF_LAST_AUTH_UID = "serene_last_auth_uid"

        fun provideFactory(
            repository: SereneRepository,
            aiRepository: WellnessAiRepository,
            soundEngine: AmbientSoundEngine,
            prefs: android.content.SharedPreferences? = null,
            userProfileRepository: UserProfileFirestoreRepository? = null,
        ): ViewModelProvider.Factory = provideFactory(
            repositoryProvider = { repository },
            aiRepositoryProvider = { aiRepository },
            soundEngineProvider = { soundEngine },
            prefsProvider = { prefs },
            userProfileRepositoryProvider = { userProfileRepository },
        )

        fun provideFactory(
            repositoryProvider: () -> SereneRepository,
            aiRepositoryProvider: () -> WellnessAiRepository,
            soundEngineProvider: () -> AmbientSoundEngine,
            prefsProvider: () -> android.content.SharedPreferences? = { null },
            userProfileRepositoryProvider: () -> UserProfileFirestoreRepository? = { null },
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SereneViewModel(
                    repository = repositoryProvider(),
                    aiRepository = aiRepositoryProvider(),
                    soundEngine = soundEngineProvider(),
                    prefs = prefsProvider(),
                    userProfileRepository = userProfileRepositoryProvider(),
                ) as T
            }
        }
    }
}

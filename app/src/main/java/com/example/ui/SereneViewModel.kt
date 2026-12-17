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
import kotlinx.coroutines.Job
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
import java.text.SimpleDateFormat
import java.util.Date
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

val SERENE_WEEK_DAYS: List<WeekDayItem> = listOf(
    WeekDayItem("M", "20", "2026-06-20", "Jun 20", "Monday, Jun 20, 2026"),
    WeekDayItem("T", "21", "2026-06-21", "Jun 21", "Tuesday, Jun 21, 2026"),
    WeekDayItem("W", "22", "2026-06-22", "Jun 22", "Wednesday, Jun 22, 2026"),
    WeekDayItem("T", "23", "2026-06-23", "Jun 23", "Thursday, Jun 23, 2026"),
    WeekDayItem("F", "24", "2026-06-24", "Jun 24", "Friday, Jun 24, 2026"),
    WeekDayItem("S", "25", "2026-06-25", "Jun 25", "Saturday, Jun 25, 2026"),
    WeekDayItem("S", "26", "2026-06-26", "Jun 26", "Sunday, Jun 26, 2026"),
)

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
                if (hasPauseCheckIn) add("Mindful pause")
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
    val scenePrompt: String = "Butterflies flapping their wings in an abandoned cave",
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
        isSampleResponse = true,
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
) : ViewModel() {

    val isLiveAiEnabled: Boolean = aiRepository.isLiveAiEnabled

    val gratitudeEntries: StateFlow<List<GratitudeEntryEntity>> = repository.gratitudeEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val breathingSessions: StateFlow<List<BreathingSessionEntity>> = repository.breathingSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSocialCheckIns: StateFlow<List<SocialCheckInEntity>> = repository.allSocialCheckIns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedYearMonth = MutableStateFlow("2026-12")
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

    private val _breathingState = MutableStateFlow(
        BreathingSessionUiState(
            hapticTimerMode = initialHapticMode,
            targetMinutes = initialTargetMinutes,
            remainingTotalSeconds = initialTargetMinutes * 60,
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

    private val _selectedGratitudeDayKey = MutableStateFlow(SERENE_WEEK_DAYS[1].dateKey)
    val selectedGratitudeDayKey: StateFlow<String> = _selectedGratitudeDayKey.asStateFlow()

    private val _selectedAppointmentDayKey = MutableStateFlow(SERENE_WEEK_DAYS[1].dateKey)
    val selectedAppointmentDayKey: StateFlow<String> = _selectedAppointmentDayKey.asStateFlow()

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    private val _isQuoteGenerating = MutableStateFlow(false)
    val isQuoteGenerating: StateFlow<Boolean> = _isQuoteGenerating.asStateFlow()

    private val _activeQuoteIndex = MutableStateFlow(0)
    val activeQuoteIndex: StateFlow<Int> = _activeQuoteIndex.asStateFlow()

    private val _activeChatPersona = MutableStateFlow("Dr. Hannah Lector")
    val activeChatPersona: StateFlow<String> = _activeChatPersona.asStateFlow()

    private val _displayName = MutableStateFlow(
        prefs?.getString(PREF_DISPLAY_NAME, null)?.takeIf { it.isNotBlank() } ?: "Shinomiya",
    )
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    fun updateDisplayName(name: String) {
        val cleaned = name.trim().ifBlank { "Shinomiya" }
        _displayName.value = cleaned
        prefs?.edit()?.putString(PREF_DISPLAY_NAME, cleaned)?.apply()
    }

    fun initialsFor(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "SH"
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

    private val _dailyReminderEnabled = MutableStateFlow(
        prefs?.getBoolean(PREF_DAILY_REMINDER, true) ?: true,
    )
    val dailyReminderEnabled: StateFlow<Boolean> = _dailyReminderEnabled.asStateFlow()

    private val _todayPauseCompleted = MutableStateFlow(
        prefs?.getBoolean(PREF_TODAY_PAUSE_DONE, false) ?: false,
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
            repository.ensureSeeded()
        }
    }

    fun toggleTodayMindfulPause(): Boolean {
        val next = !_todayPauseCompleted.value
        _todayPauseCompleted.value = next
        prefs?.edit()?.putBoolean(PREF_TODAY_PAUSE_DONE, next)?.apply()
        return next
    }

    private fun buildMindfulnessStreak(
        sessions: List<BreathingSessionEntity>,
        gratitudes: List<GratitudeEntryEntity>,
        todayPause: Boolean,
    ): MindfulnessStreakUiState {
        // Trailing 7-day mindfulness window ending on today (Tuesday, Jun 21, 2026)
        val trailingWindow = listOf(
            Triple("W", "15", "2026-06-15" to "Wed, Jun 15"),
            Triple("T", "16", "2026-06-16" to "Thu, Jun 16"),
            Triple("F", "17", "2026-06-17" to "Fri, Jun 17"),
            Triple("S", "18", "2026-06-18" to "Sat, Jun 18"),
            Triple("S", "19", "2026-06-19" to "Sun, Jun 19"),
            Triple("M", "20", "2026-06-20" to "Mon, Jun 20"),
            Triple("T", "21", "2026-06-21" to "Tue, Jun 21"),
        )

        val gratitudeDateKeys = gratitudes.map { it.dateKey }.toSet()
        val breathingByDateKey = mutableMapOf<String, Int>()
        sessions.forEach { session ->
            val key = parseDateLabelToKey(session.dateLabel)
            if (key != null) {
                breathingByDateKey[key] = (breathingByDateKey[key] ?: 0) + session.durationMinutes
            }
        }

        val days = trailingWindow.map { (letter, num, keyAndShort) ->
            val (dateKey, shortLabel) = keyAndShort
            val isToday = dateKey == "2026-06-21"
            val mins = breathingByDateKey[dateKey] ?: 0
            StreakDayStatus(
                dayLetter = letter,
                dayNumber = num,
                dateKey = dateKey,
                shortDateLabel = shortLabel,
                isToday = isToday,
                hasBreathing = mins > 0,
                hasGratitude = dateKey in gratitudeDateKeys,
                hasPauseCheckIn = isToday && todayPause,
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

    private fun parseDateLabelToKey(dateLabel: String): String? {
        // Matches labels like "Tuesday, Jun 21, 2026" or "Monday, Jun 20, 2026"
        val dayMatch = Regex("Jun\\s+(\\d{1,2})").find(dateLabel) ?: return null
        val dayInt = dayMatch.groupValues[1].toIntOrNull() ?: return null
        return "2026-06-${dayInt.toString().padStart(2, '0')}"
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

    // --- Ambient Soundscapes Player & Multi-Layer Volume Mixer ---

    fun toggleAmbientPlayback() {
        val current = _soundscapeMixer.value
        if (current.isPlaying) {
            sleepTimerJob?.cancel()
            sleepTimerJob = null
            soundEngine.stop()
            _soundscapeMixer.update { it.copy(isPlaying = false, sleepTimerRemainingSeconds = null) }
        } else {
            // Ensure at least one layer has audible gain before starting playback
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

    fun applyCuratedMix(scene: CuratedSoundscapeMix, autoPlay: Boolean = true) {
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
        if (autoPlay && !_soundscapeMixer.value.isPlaying) {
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

    fun generatePlanAndBeginCountdown(onReadyForCountdown: () -> Unit) {
        val current = _breathingState.value
        val prompt = current.scenePrompt.ifBlank {
            "Butterflies flapping their wings in an abandoned cave"
        }
        viewModelScope.launch {
            _breathingState.update { it.copy(isGeneratingPlan = true) }
            val plan = aiRepository.generateSoundscapePlan(
                scenePrompt = prompt,
                selectedPreset = current.selectedPreset,
                goal = current.selectedGoal,
            )
            _breathingState.update {
                it.copy(
                    isGeneratingPlan = false,
                    plan = plan,
                    selectedPreset = plan.recommendedPreset,
                    countdownNumber = 3,
                    remainingTotalSeconds = current.targetMinutes * 60,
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
        breathingTimerJob?.cancel()
        soundEngine.stop()
        _soundscapeMixer.update { it.copy(isPlaying = false) }
    }

    private suspend fun finalizeSession(earlyEnd: Boolean): Boolean {
        if (isFinalizingSession) return false
        isFinalizingSession = true
        breathingTimerJob?.cancel()
        soundEngine.stop()
        _soundscapeMixer.update { it.copy(isPlaying = false) }

        val s = _breathingState.value
        val activeMixTitle = _soundscapeMixer.value.activeSceneTitle.ifBlank { s.selectedPreset.displayName }
        val completedMinutes = (s.elapsedSeconds / 60).coerceAtLeast(1)
        val timeFmt = SimpleDateFormat("hh:mm a", Locale.US)
        val entity = BreathingSessionEntity(
            dateLabel = "Tuesday, Jun 21, 2026",
            timeLabel = timeFmt.format(Date()),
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
        return true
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
        viewModelScope.launch {
            _isQuoteGenerating.value = true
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
            _isQuoteGenerating.value = false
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
        val timeFmt = SimpleDateFormat("HH:mm", Locale.US)

        viewModelScope.launch {
            _isChatSending.value = true
            repository.addChatMessage(
                ChatMessageEntity(
                    isUser = true,
                    senderName = _displayName.value,
                    text = trimmed,
                    timeLabel = timeFmt.format(Date()),
                ),
            )
            val reply = aiRepository.sendWellnessChatMessage(trimmed, persona)
            repository.addChatMessage(
                ChatMessageEntity(
                    isUser = false,
                    senderName = persona,
                    text = reply.message,
                    timeLabel = timeFmt.format(Date()),
                    isSampleNotice = reply.isSampleResponse,
                ),
            )
            _isChatSending.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.onPlaybackStoppedByFocusLoss = null
        sleepTimerJob?.cancel()
        stopAudioAndTimers()
    }

    companion object {
        private const val PREF_THEME_MODE = "serene_theme_mode_v3"
        private const val PREF_LAST_EARTHY_MODE = "serene_last_earthy_mode"
        private const val PREF_HAPTICS_ENABLED = "serene_haptics_enabled"
        private const val PREF_DAILY_REMINDER = "serene_daily_reminder_enabled"
        private const val PREF_TODAY_PAUSE_DONE = "serene_today_pause_2026_06_21"
        private const val PREF_HAPTIC_TIMER_MODE = "serene_haptic_timer_mode"
        private const val PREF_TARGET_MINUTES = "serene_target_minutes"
        private const val PREF_MIXER_MASTER_VOL = "serene_mixer_master_vol"
        private const val PREF_MIXER_SCENE_TITLE = "serene_mixer_scene_title"
        private const val PREF_MIXER_LAYER_PREFIX = "serene_mixer_layer_"
        private const val PREF_DISPLAY_NAME = "serene_display_name"

        fun provideFactory(
            repository: SereneRepository,
            aiRepository: WellnessAiRepository,
            soundEngine: AmbientSoundEngine,
            prefs: android.content.SharedPreferences? = null,
        ): ViewModelProvider.Factory = provideFactory(
            repositoryProvider = { repository },
            aiRepositoryProvider = { aiRepository },
            soundEngineProvider = { soundEngine },
            prefsProvider = { prefs },
        )

        fun provideFactory(
            repositoryProvider: () -> SereneRepository,
            aiRepositoryProvider: () -> WellnessAiRepository,
            soundEngineProvider: () -> AmbientSoundEngine,
            prefsProvider: () -> android.content.SharedPreferences? = { null },
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SereneViewModel(
                    repository = repositoryProvider(),
                    aiRepository = aiRepositoryProvider(),
                    soundEngine = soundEngineProvider(),
                    prefs = prefsProvider(),
                ) as T
            }
        }
    }
}

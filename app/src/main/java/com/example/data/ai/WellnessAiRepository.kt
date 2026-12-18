package com.example.data.ai

import com.example.audio.AmbientPreset
import kotlinx.coroutines.delay

enum class BreathingGoal(
    val label: String,
    val shortHint: String,
) {
    CALM_ANXIETY("Ease Anxiety", "4-4-6 calm"),
    DEEP_SLEEP("Deep Sleep", "4-7-8 sleep"),
    MINDFUL_FOCUS("Focus", "4-4-4-4 box"),
    QUICK_RESET("Quick Reset", "4-2-6 flow"),
}

data class SoundscapePlan(
    val title: String,
    val techniqueName: String = "4-4-6 Resonant Flow",
    val inhaleSeconds: Int,
    val holdSeconds: Int,
    val exhaleSeconds: Int,
    val restSeconds: Int = 0,
    val groundingPhrase: String,
    val aiGuidanceSummary: String = "Extended exhales gently cue your vagus nerve to settle heart rate and tension.",
    val inhaleCue: String = "Draw cool, unhurried air deep into your belly.",
    val holdCue: String = "Rest gently at the top—let your shoulders soften.",
    val exhaleCue: String = "Release slowly and completely, unclenching your jaw.",
    val restCue: String = "Pause in quiet stillness before the next breath rises.",
    val cycleAffirmations: List<String> = listOf(
        "Notice the steady warmth beneath your hands.",
        "Nothing else requires your attention in this breath.",
        "Each long exhale creates quiet space in the mind.",
    ),
    val recommendedPreset: AmbientPreset,
    val isSampleResponse: Boolean = true,
)

data class GeneratedReflection(
    val quoteText: String,
    val author: String,
    val isSampleResponse: Boolean = true,
)

data class WellnessChatReply(
    val message: String,
    val isSampleResponse: Boolean = true,
)

/**
 * Single AI abstraction boundary for all SereneSpace generative features.
 * Currently backed by [SampleWellnessAiRepository] because Firebase setup was declined.
 * Enabling Firebase AI Logic allows swapping this implementation directly to Firebase.ai.
 */
interface WellnessAiRepository {
    val isLiveAiEnabled: Boolean

    suspend fun generateSoundscapePlan(
        scenePrompt: String,
        selectedPreset: AmbientPreset,
        goal: BreathingGoal = BreathingGoal.CALM_ANXIETY,
    ): SoundscapePlan

    suspend fun generateReflectionQuote(existingCount: Int): GeneratedReflection

    suspend fun sendWellnessChatMessage(
        userMessage: String,
        personaName: String,
    ): WellnessChatReply
}

class SampleWellnessAiRepository : WellnessAiRepository {
    companion object {
        const val DEFAULT_SCENE_PROMPT = "Gentle sunlight filtering through a quiet forest canopy"
    }

    override val isLiveAiEnabled: Boolean = false

    private val sampleReflections = listOf(
        "Notice how your shoulders soften the moment you let the exhale last two counts longer than the inhale." to "Olive & Vine Daily Reflection",
        "Peace is rarely found by finishing every task; it begins when you allow yourself to arrive fully in this single minute." to "Olive & Vine Daily Reflection",
        "Like rain on forest leaves, thoughts pass most cleanly when you listen without trying to hold each drop." to "Olive & Vine Daily Reflection",
        "Strength and gentleness belong together: steady your posture, unclench your jaw, and meet the afternoon kindly." to "Olive & Vine Daily Reflection",
        "What feels urgent in the mind often shrinks to its true size after three unhurried breaths." to "Olive & Vine Daily Reflection",
    )

    override suspend fun generateSoundscapePlan(
        scenePrompt: String,
        selectedPreset: AmbientPreset,
        goal: BreathingGoal,
    ): SoundscapePlan {
        delay(500)
        val trimmedPrompt = scenePrompt.trim()
        val isDefaultPrompt = trimmedPrompt.equals(DEFAULT_SCENE_PROMPT, ignoreCase = true)
        val lower = trimmedPrompt.lowercase()
        val matchedPreset = if (isDefaultPrompt) {
            selectedPreset
        } else {
            when {
                "rain" in lower || "storm" in lower || "forest" in lower || "canopy" in lower -> AmbientPreset.GENTLE_RAIN
                "ocean" in lower || "wave" in lower || "cove" in lower || "sea" in lower || "tide" in lower -> AmbientPreset.OCEAN_WAVES
                "wind" in lower || "bamboo" in lower || "valley" in lower || "breeze" in lower || "mountain" in lower -> AmbientPreset.MORNING_BREEZE
                "bird" in lower || "garden" in lower || "meadow" in lower || "morning" in lower -> AmbientPreset.CHIRPING_BIRDS
                else -> selectedPreset
            }
        }

        val effectiveGoal = when {
            "sleep" in lower || "night" in lower || "bed" in lower || "dream" in lower -> BreathingGoal.DEEP_SLEEP
            "focus" in lower || "work" in lower || "study" in lower || "clarity" in lower -> BreathingGoal.MINDFUL_FOCUS
            "reset" in lower || "energy" in lower || "fresh" in lower -> BreathingGoal.QUICK_RESET
            else -> goal
        }

        return when (effectiveGoal) {
            BreathingGoal.DEEP_SLEEP -> SoundscapePlan(
                title = matchedPreset.displayName,
                techniqueName = "4-7-8 Deep Sleep Release",
                inhaleSeconds = 4,
                holdSeconds = 7,
                exhaleSeconds = 8,
                restSeconds = 0,
                groundingPhrase = "The day is complete. Let every exhale invite quiet rest.",
                aiGuidanceSummary = "A 4-7-8 cadence gently slows your heart rate and eases your nervous system toward sleep.",
                inhaleCue = "Breathe in softly through your nose for four quiet counts.",
                holdCue = "Float effortlessly in stillness—no strain in your chest.",
                exhaleCue = "Let a long, silky exhale carry away the weight of the day.",
                restCue = "Rest softly between breaths.",
                cycleAffirmations = listOf(
                    "Allow your eyelids and forehead to become wonderfully heavy.",
                    "With each 8-second release, your body remembers how to rest.",
                    "You are safe to let tomorrow wait until morning.",
                ),
                recommendedPreset = matchedPreset,
                isSampleResponse = false,
            )

            BreathingGoal.MINDFUL_FOCUS -> SoundscapePlan(
                title = matchedPreset.displayName,
                techniqueName = "4-4-4-4 Box Clarity",
                inhaleSeconds = 4,
                holdSeconds = 4,
                exhaleSeconds = 4,
                restSeconds = 4,
                groundingPhrase = "Four balanced sides. Steady breath, clear mind.",
                aiGuidanceSummary = "Equal 4-4-4-4 Box Breathing sharpens calm focus and steadies mental clarity.",
                inhaleCue = "Inhale steadily, expanding your ribs evenly in all directions.",
                holdCue = "Hold with calm poise—notice clear stillness at the crest.",
                exhaleCue = "Exhale smoothly at the same unhurried pace.",
                restCue = "Pause empty for four serene counts before rising again.",
                cycleAffirmations = listOf(
                    "Trace the four calm sides of your breath without rushing.",
                    "Clarity grows naturally when attention rests on one rhythm.",
                    "Steady inhale, poised hold, clean release, grounded pause.",
                ),
                recommendedPreset = matchedPreset,
                isSampleResponse = false,
            )

            BreathingGoal.QUICK_RESET -> SoundscapePlan(
                title = matchedPreset.displayName,
                techniqueName = "4-2-6 Tidal Reset",
                inhaleSeconds = 4,
                holdSeconds = 2,
                exhaleSeconds = 6,
                restSeconds = 0,
                groundingPhrase = "Rise gently with the tide, and release on the long ebb.",
                aiGuidanceSummary = "A crisp 4-2-6 rhythm helps downshift stress and refresh your energy.",
                inhaleCue = "Draw in fresh air and gently lengthen your spine.",
                holdCue = "A brief, bright pause at the top of the breath.",
                exhaleCue = "Drop your shoulders as you breathe out past six counts.",
                restCue = "Settle lightly before the next wave.",
                cycleAffirmations = listOf(
                    "Notice tension melting from your neck and hands.",
                    "One deliberate reset can shift the rhythm of your whole hour.",
                    "Fresh calm arrives on every inhale.",
                ),
                recommendedPreset = matchedPreset,
                isSampleResponse = false,
            )

            BreathingGoal.CALM_ANXIETY -> SoundscapePlan(
                title = matchedPreset.displayName,
                techniqueName = "4-4-6 Vagal Calm",
                inhaleSeconds = 4,
                holdSeconds = 4,
                exhaleSeconds = 6,
                restSeconds = 0,
                groundingPhrase = "You are who you are.",
                aiGuidanceSummary = "A 4-4-6 parasympathetic cadence paired with ${matchedPreset.displayName.lowercase()} gently quiets anxious loops.",
                inhaleCue = "Inhale gently into your belly—soft, wide, and unforced.",
                holdCue = "Hold softly; let your jaw and hands loosen.",
                exhaleCue = "Breathe out slowly for six counts, releasing tension.",
                restCue = "Rest gently before the next breath.",
                cycleAffirmations = listOf(
                    "Feel the gentle haptic cadence guiding you—no need to watch the clock.",
                    "Your exhale is longer than your inhale, signaling safety to your body.",
                    "Thoughts can drift by like clouds while your breath stays anchored.",
                ),
                recommendedPreset = matchedPreset,
                isSampleResponse = false,
            )
        }
    }

    override suspend fun generateReflectionQuote(existingCount: Int): GeneratedReflection {
        delay(350)
        val (text, author) = sampleReflections[existingCount % sampleReflections.size]
        return GeneratedReflection(
            quoteText = text,
            author = author,
            isSampleResponse = false,
        )
    }

    override suspend fun sendWellnessChatMessage(
        userMessage: String,
        personaName: String,
    ): WellnessChatReply {
        delay(550)
        val lower = userMessage.lowercase()
        val isTherapist = personaName.contains("Lalitha", ignoreCase = true) ||
            personaName.contains("Manoharan", ignoreCase = true) ||
            personaName.startsWith("Dr.")
        val reply = when {
            "anxious" in lower || "stress" in lower || "overwhelm" in lower || "panic" in lower ->
                if (isTherapist) {
                    "Thank you for naming that out loud. When anxiety spikes, your nervous system is trying to keep you safe. Let's anchor first: drop your shoulders, exhale for 6 counts, and name one thought that feels loudest right now so we can gently examine it together."
                } else {
                    "I'm right here with you. Try placing one hand over your chest and letting your next exhale last two counts longer than your inhale. Would you like to open a 5-minute 4-4-6 Vagal Calm session with Gentle Rain?"
                }

            "sleep" in lower || "tired" in lower || "exhaust" in lower || "drain" in lower ->
                if (isTherapist) {
                    "Sustained exhaustion weighs on both mood and clarity, and you deserve unhurried rest without guilt. Before tonight, let's set a gentle boundary—10 screen-free minutes with 4-7-8 breathing. How has your sleep rhythm felt over the past few nights?"
                } else {
                    "Your body is asking for soft restoration tonight. Try layering Midnight Cabin (Cozy Fireplace + Gentle Rain) with a 20-minute sleep timer and a slow 4-7-8 exhale cadence."
                }

            "work" in lower || "burnout" in lower || "focus" in lower || "busy" in lower ->
                if (isTherapist) {
                    "Constant urgency narrows our breathing and drains emotional bandwidth. Even a single deliberate 3-minute transition pause between tasks resets cognitive load. Which boundary would protect your afternoon most?"
                } else {
                    "Let's create a calm pocket of clarity. Four rounds of 4-4-4-4 Box Breathing paired with Forest Creek can quiet mental noise in under two minutes."
                }

            "grateful" in lower || "happy" in lower || "good" in lower || "better" in lower ->
                "I'm so glad a warmer moment came through today. Staying with a pleasant feeling for even ten full seconds helps your nervous system store that calm. Would you like to capture it in your Gratefulness journal too?"

            "lonely" in lower || "alone" in lower || "friend" in lower || "family" in lower ->
                "Feeling disconnected can ache quietly, even during busy weeks. Often a tiny, low-pressure gesture—sending a brief warm message to one trusted person—bridges more than we expect. Who is someone whose presence usually feels safe to you?"

            else ->
                if (isTherapist) {
                    "I hear you, and I appreciate you pausing to check in with yourself. Take one unhurried breath—what feels most important to feel supported with right now?"
                } else {
                    "I'm right here with you. Notice the gentle weight of your hands resting and take one slow exhale. What small kindness would help you feel 10% more grounded today?"
                }
        }

        return WellnessChatReply(
            message = reply,
            isSampleResponse = false,
        )
    }
}

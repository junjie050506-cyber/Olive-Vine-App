package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import com.example.ui.BreathPhase
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

/**
 * 100% on-device, zero-cost lifetime voice guidance for breathing sessions using
 * Android's built-in TextToSpeech engine (offline, no cloud APIs or billing).
 *
 * Tuned specifically for a deeply relaxing meditation tone:
 * - Selects the highest-quality offline neural English voice available on-device.
 * - Uses slow, unhurried breath-paced tempo and warm, softly lowered pitch.
 * - Applies subtle phase-aware intonation (gentle rise on inhale, soft float on hold,
 *   slower warm release on exhale) and whisper-balanced volume so cues blend effortlessly
 *   with ambient nature soundscapes without startling the listener.
 */
class BreathingVoiceGuide(context: Context) {
    private val appContext = context.applicationContext
    private val utteranceCounter = AtomicInteger(0)

    @Volatile
    private var isReady: Boolean = false

    @Volatile
    private var isReleased: Boolean = false

    @Volatile
    private var pendingPhase: Pair<BreathPhase, Float>? = null

    @Volatile
    private var tts: TextToSpeech? = null

    init {
        runCatching {
            val engine = TextToSpeech(appContext) { status ->
                if (isReleased) {
                    runCatching { tts?.shutdown() }
                    return@TextToSpeech
                }
                if (status == TextToSpeech.SUCCESS) {
                    configureRelaxingVoice()
                    isReady = true
                    val queued = pendingPhase
                    pendingPhase = null
                    if (queued != null) {
                        speakPhaseInternal(queued.first, queued.second)
                    }
                }
            }
            tts = engine
            if (isReleased) {
                runCatching { engine.shutdown() }
                tts = null
            }
        }
    }

    private fun configureRelaxingVoice() {
        val engine = tts ?: return
        runCatching {
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            val bestOfflineVoice = pickCalmestOfflineVoice(engine)
            if (bestOfflineVoice != null) {
                engine.voice = bestOfflineVoice
            } else {
                engine.language = Locale.US
            }
            engine.setSpeechRate(0.62f)
            engine.setPitch(0.86f)
        }
    }

    private fun pickCalmestOfflineVoice(engine: TextToSpeech): Voice? {
        val voices = runCatching { engine.voices }.getOrNull().orEmpty()
        if (voices.isEmpty()) return null

        // Preferred calm local neural Google TTS voice identifiers when present on Pixel/Android
        val preferredCalmTokens = listOf("tpf", "sfg", "iob", "gba", "fis", "rjs", "iol", "neural", "wavenet")

        return voices
            .filter { voice ->
                !voice.isNetworkConnectionRequired &&
                    voice.locale.language.equals("en", ignoreCase = true) &&
                    !voice.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
            }
            .maxByOrNull { voice ->
                var score = voice.quality * 2
                val lowerName = voice.name.lowercase(Locale.US)
                if (preferredCalmTokens.any { it in lowerName }) score += 350
                if ("local" in lowerName) score += 120
                if (voice.locale == Locale.US || voice.locale == Locale.UK) score += 80
                if (voice.latency <= Voice.LATENCY_NORMAL) score += 40
                score
            }
    }

    fun speakPhase(phase: BreathPhase, masterVolume: Float = 0.70f) {
        if (isReleased) return
        // Keep spoken voice softly blended inside the ambient soundscape (never loud or startling)
        val softVolume = (masterVolume * 0.78f).coerceIn(0.42f, 0.76f)
        if (!isReady) {
            pendingPhase = phase to softVolume
            return
        }
        speakPhaseInternal(phase, softVolume)
    }

    private fun speakPhaseInternal(phase: BreathPhase, softVolume: Float) {
        val engine = tts ?: return
        val (cueText, rate, pitch) = when (phase) {
            BreathPhase.INHALE -> Triple("Breathe in.", 0.64f, 0.88f)
            BreathPhase.HOLD -> Triple("Hold.", 0.60f, 0.86f)
            BreathPhase.EXHALE -> Triple("Breathe out.", 0.57f, 0.83f)
            BreathPhase.REST -> Triple("Rest.", 0.56f, 0.82f)
        }
        runCatching {
            engine.setSpeechRate(rate)
            engine.setPitch(pitch)

            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, softVolume)
            }
            val silenceId = "serene_breath_pause_${utteranceCounter.incrementAndGet()}"
            val utteranceId = "serene_breath_cue_${utteranceCounter.incrementAndGet()}"

            // Tiny soft breath lead-in prevents abrupt vocal attacks at phase boundaries
            engine.playSilentUtterance(160L, TextToSpeech.QUEUE_FLUSH, silenceId)
            engine.speak(cueText, TextToSpeech.QUEUE_ADD, params, utteranceId)
        }
    }

    fun stop() {
        pendingPhase = null
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        isReleased = true
        isReady = false
        pendingPhase = null
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}

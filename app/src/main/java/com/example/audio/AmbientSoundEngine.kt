package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

enum class AmbientPreset(
    val displayName: String,
    val description: String,
) {
    CHIRPING_BIRDS("Chirping Birds", "Warm sunlit canopy & soft birdsong"),
    GENTLE_RAIN("Gentle Rain", "Soft rain tapping on forest leaves"),
    OCEAN_WAVES("Ocean Waves", "Slow rolling surf in a hidden cove"),
    MORNING_BREEZE("Morning Breeze", "Mountain wind & delicate chimes"),
}

enum class AmbientSoundLayer(
    val displayName: String,
    val subtitle: String,
) {
    BIRDS("Chirping Birds", "Sunlit canopy & gentle birdsong"),
    RAIN("Gentle Rain", "Soft droplets on forest leaves"),
    OCEAN("Ocean Waves", "Rolling surf & rhythmic tide"),
    BREEZE("Morning Breeze", "Mountain wind & warm chimes"),
    FIREPLACE("Cozy Fireplace", "Warm hearth glow & soft crackle"),
    CREEK("Forest Creek", "Babbling stream over river stones"),
}

data class CuratedSoundscapeMix(
    val id: String,
    val title: String,
    val subtitle: String,
    val layers: Map<AmbientSoundLayer, Float>,
)

val CURATED_SOUNDSCAPE_MIXES: List<CuratedSoundscapeMix> = listOf(
    CuratedSoundscapeMix(
        id = "rainforest_sanctuary",
        title = "Rainforest Sanctuary",
        subtitle = "Soft rain, sunlit birds & creek",
        layers = mapOf(
            AmbientSoundLayer.RAIN to 0.72f,
            AmbientSoundLayer.BIRDS to 0.42f,
            AmbientSoundLayer.CREEK to 0.36f,
        ),
    ),
    CuratedSoundscapeMix(
        id = "midnight_cabin",
        title = "Midnight Cabin",
        subtitle = "Crackling hearth & distant rain",
        layers = mapOf(
            AmbientSoundLayer.FIREPLACE to 0.75f,
            AmbientSoundLayer.RAIN to 0.52f,
            AmbientSoundLayer.BREEZE to 0.24f,
        ),
    ),
    CuratedSoundscapeMix(
        id = "coastal_dawn",
        title = "Coastal Dawn",
        subtitle = "Rolling cove surf & morning breeze",
        layers = mapOf(
            AmbientSoundLayer.OCEAN to 0.78f,
            AmbientSoundLayer.BREEZE to 0.44f,
            AmbientSoundLayer.BIRDS to 0.30f,
        ),
    ),
    CuratedSoundscapeMix(
        id = "mountain_valley",
        title = "Mountain Valley",
        subtitle = "Bamboo wind chimes & alpine creek",
        layers = mapOf(
            AmbientSoundLayer.BREEZE to 0.68f,
            AmbientSoundLayer.CREEK to 0.54f,
            AmbientSoundLayer.BIRDS to 0.38f,
        ),
    ),
)

fun AmbientPreset.toDefaultLayerMix(): Map<AmbientSoundLayer, Float> = when (this) {
    AmbientPreset.CHIRPING_BIRDS -> mapOf(
        AmbientSoundLayer.BIRDS to 0.78f,
        AmbientSoundLayer.BREEZE to 0.28f,
    )
    AmbientPreset.GENTLE_RAIN -> mapOf(
        AmbientSoundLayer.RAIN to 0.80f,
        AmbientSoundLayer.CREEK to 0.24f,
    )
    AmbientPreset.OCEAN_WAVES -> mapOf(
        AmbientSoundLayer.OCEAN to 0.82f,
        AmbientSoundLayer.BREEZE to 0.26f,
    )
    AmbientPreset.MORNING_BREEZE -> mapOf(
        AmbientSoundLayer.BREEZE to 0.78f,
        AmbientSoundLayer.BIRDS to 0.25f,
    )
}

/**
 * Multi-channel procedural real-time looping nature soundscape synthesizer & mixer using
 * Android AudioTrack with full Android AudioFocus integration (automatic pause on calls
 * and smooth ducking on system notifications).
 */
class AmbientSoundEngine(
    context: Context? = null,
) {
    private val audioManager: AudioManager? =
        context?.applicationContext?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var synthJob: Job? = null
    private var focusRequest: AudioFocusRequest? = null

    @Volatile
    private var currentPreset: AmbientPreset = AmbientPreset.CHIRPING_BIRDS

    private val layerGains = FloatArray(AmbientSoundLayer.entries.size).apply {
        this[AmbientSoundLayer.RAIN.ordinal] = 0.72f
        this[AmbientSoundLayer.BIRDS.ordinal] = 0.42f
        this[AmbientSoundLayer.CREEK.ordinal] = 0.36f
    }

    @Volatile
    private var volume: Float = 0.70f

    @Volatile
    private var muted: Boolean = false

    @Volatile
    private var focusGainFactor: Float = 1.0f

    /**
     * Invoked when the system permanently revokes audio focus (e.g., incoming call or another
     * media player starts) so UI playback state stays strictly synchronized with the audio engine.
     */
    @Volatile
    var onPlaybackStoppedByFocusLoss: (() -> Unit)? = null

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                focusGainFactor = 0f
                stop()
                onPlaybackStoppedByFocusLoss?.invoke()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                focusGainFactor = 0f
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                focusGainFactor = 0.25f
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                focusGainFactor = 1.0f
            }
        }
    }

    fun isPlaying(): Boolean = synthJob?.isActive == true

    fun setPreset(preset: AmbientPreset) {
        currentPreset = preset
        applyLayerMix(preset.toDefaultLayerMix())
    }

    fun setLayerVolume(layer: AmbientSoundLayer, newVolume: Float) {
        layerGains[layer.ordinal] = newVolume.coerceIn(0f, 1f)
    }

    fun applyLayerMix(mix: Map<AmbientSoundLayer, Float>) {
        AmbientSoundLayer.entries.forEach { layer ->
            layerGains[layer.ordinal] = (mix[layer] ?: 0f).coerceIn(0f, 1f)
        }
    }

    fun setVolume(newVolume: Float) {
        volume = newVolume.coerceIn(0f, 1f)
    }

    fun setMuted(isMuted: Boolean) {
        muted = isMuted
    }

    private fun requestAudioFocus(): Boolean {
        val manager = audioManager ?: return true
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attrs)
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener(focusChangeListener)
                .build()
            focusRequest = req
            manager.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            manager.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN,
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    private fun abandonAudioFocus() {
        val manager = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { manager.abandonAudioFocusRequest(it) }
            focusRequest = null
        } else {
            @Suppress("DEPRECATION")
            manager.abandonAudioFocus(focusChangeListener)
        }
    }

    @Synchronized
    fun start(preset: AmbientPreset? = null): Boolean {
        if (preset != null) {
            currentPreset = preset
            if (layerGains.all { it <= 0.01f }) {
                applyLayerMix(preset.toDefaultLayerMix())
            }
        }
        if (synthJob?.isActive == true) return true

        focusGainFactor = 1.0f
        if (!requestAudioFocus()) {
            return false
        }

        synthJob = scope.launch {
            val sampleRate = 22050
            val minBufferBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(4096)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(minBufferBytes * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull()

            if (track == null || track.state != AudioTrack.STATE_INITIALIZED) {
                runCatching { track?.release() }
                abandonAudioFocus()
                onPlaybackStoppedByFocusLoss?.invoke()
                return@launch
            }

            val chunkSize = 1024
            val buffer = ShortArray(chunkSize)
            val random = Random(42)

            // Shared continuous noise & filter states
            var brown = 0.0
            var lpFast = 0.0
            var lpMed = 0.0
            var lpSlow = 0.0
            var sampleIndex = 0L

            // Independent procedural event states for simultaneous mixing
            var rainEnv = 0.0
            var rainFreq = 860.0
            var rainPhase = 0.0
            var nextRainDrop = (sampleRate * 0.4).toLong()

            var birdEnv = 0.0
            var birdFreq = 1950.0
            var birdSweep = 420.0
            var birdPhase = 0.0
            var nextBirdChirp = (sampleRate * 1.1).toLong()

            val chimeNotes = doubleArrayOf(392.0, 440.0, 523.25, 587.33, 659.25, 783.99)
            var chimeEnv = 0.0
            var chimeFreq = 523.25
            var chimePhase = 0.0
            var nextChime = (sampleRate * 2.2).toLong()

            var fireCrackleEnv = 0.0
            var nextCrackle = (sampleRate * 0.25).toLong()

            var creekBubbleEnv = 0.0
            var creekBubbleFreq = 640.0
            var creekPhase = 0.0
            var nextBubble = (sampleRate * 0.18).toLong()

            var smoothedMaster = 0.0
            val smoothedLayers = DoubleArray(AmbientSoundLayer.entries.size)

            try {
                track.play()
                while (isActive) {
                    val targetMaster = if (muted) 0.0 else volume.toDouble() * focusGainFactor.toDouble() * 0.44

                    for (i in 0 until chunkSize) {
                        smoothedMaster += 0.002 * (targetMaster - smoothedMaster)
                        for (ch in smoothedLayers.indices) {
                            smoothedLayers[ch] += 0.0025 * (layerGains[ch].toDouble() - smoothedLayers[ch])
                        }

                        val t = sampleIndex.toDouble() / sampleRate.toDouble()
                        val white = random.nextDouble(-1.0, 1.0)
                        brown = (brown + 0.02 * white).coerceIn(-1.0, 1.0)
                        lpFast += 0.14 * (white - lpFast)
                        lpMed += 0.065 * (white - lpMed)
                        lpSlow += 0.022 * (lpMed - lpSlow)

                        var mixed = 0.0
                        var activeWeight = 0.0

                        // Layer 0: Chirping Birds
                        val gBirds = smoothedLayers[AmbientSoundLayer.BIRDS.ordinal]
                        if (gBirds > 0.001) {
                            if (sampleIndex >= nextBirdChirp) {
                                birdEnv = 0.34
                                birdFreq = 1650.0 + random.nextDouble() * 950.0
                                birdSweep = if (random.nextBoolean()) 480.0 else -360.0
                                nextBirdChirp = sampleIndex + (sampleRate * (1.2 + random.nextDouble() * 2.4)).toLong()
                            }
                            birdEnv *= 0.9978
                            val vibrato = sin(2.0 * PI * 18.0 * t) * 42.0
                            birdPhase += 2.0 * PI * (birdFreq + birdSweep * (1.0 - birdEnv) + vibrato) / sampleRate
                            val sampleBirds = (lpSlow * 0.34) + (sin(birdPhase) * birdEnv * 0.28)
                            mixed += sampleBirds * gBirds
                            activeWeight += gBirds
                        }

                        // Layer 1: Gentle Rain
                        val gRain = smoothedLayers[AmbientSoundLayer.RAIN.ordinal]
                        if (gRain > 0.001) {
                            if (sampleIndex >= nextRainDrop) {
                                rainEnv = 0.24
                                rainFreq = 720.0 + random.nextDouble() * 680.0
                                nextRainDrop = sampleIndex + (sampleRate * (0.20 + random.nextDouble() * 0.72)).toLong()
                            }
                            rainEnv *= 0.9964
                            rainPhase += 2.0 * PI * (rainFreq - 220.0 * (1.0 - rainEnv)) / sampleRate
                            val sampleRain = (lpMed * 0.56) + (brown * 0.30) + (sin(rainPhase) * rainEnv * 0.18)
                            mixed += sampleRain * gRain
                            activeWeight += gRain
                        }

                        // Layer 2: Ocean Waves
                        val gOcean = smoothedLayers[AmbientSoundLayer.OCEAN.ordinal]
                        if (gOcean > 0.001) {
                            val swell = 0.36 + 0.64 * (0.5 + 0.5 * sin(2.0 * PI * 0.125 * t))
                            val foam = lpMed * swell * 0.50
                            val deepSurf = brown * (0.45 + 0.55 * swell) * 0.75
                            val sampleOcean = (deepSurf + foam) * 0.84
                            mixed += sampleOcean * gOcean
                            activeWeight += gOcean
                        }

                        // Layer 3: Morning Breeze & Chimes
                        val gBreeze = smoothedLayers[AmbientSoundLayer.BREEZE.ordinal]
                        if (gBreeze > 0.001) {
                            val breezeMod = 0.48 + 0.52 * sin(2.0 * PI * 0.17 * t)
                            if (sampleIndex >= nextChime) {
                                chimeEnv = 0.34
                                chimeFreq = chimeNotes[random.nextInt(chimeNotes.size)]
                                nextChime = sampleIndex + (sampleRate * (2.2 + random.nextDouble() * 2.6)).toLong()
                            }
                            chimeEnv *= 0.99965
                            chimePhase += 2.0 * PI * chimeFreq / sampleRate
                            val chime = (sin(chimePhase) + 0.35 * sin(chimePhase * 2.0)) * chimeEnv * 0.30
                            val sampleBreeze = (lpSlow * 0.58 * breezeMod) + chime
                            mixed += sampleBreeze * gBreeze
                            activeWeight += gBreeze
                        }

                        // Layer 4: Cozy Fireplace
                        val gFire = smoothedLayers[AmbientSoundLayer.FIREPLACE.ordinal]
                        if (gFire > 0.001) {
                            if (sampleIndex >= nextCrackle) {
                                fireCrackleEnv = 0.30 + random.nextDouble() * 0.35
                                nextCrackle = sampleIndex + (sampleRate * (0.06 + random.nextDouble() * 0.42)).toLong()
                            }
                            fireCrackleEnv *= 0.988
                            val hearthRumble = brown * (0.68 + 0.16 * sin(2.0 * PI * 0.45 * t))
                            val crackle = (white - lpFast) * fireCrackleEnv * 0.65
                            val sampleFire = hearthRumble * 0.68 + crackle
                            mixed += sampleFire * gFire
                            activeWeight += gFire
                        }

                        // Layer 5: Forest Creek
                        val gCreek = smoothedLayers[AmbientSoundLayer.CREEK.ordinal]
                        if (gCreek > 0.001) {
                            if (sampleIndex >= nextBubble) {
                                creekBubbleEnv = 0.22
                                creekBubbleFreq = 480.0 + random.nextDouble() * 520.0
                                nextBubble = sampleIndex + (sampleRate * (0.09 + random.nextDouble() * 0.28)).toLong()
                            }
                            creekBubbleEnv *= 0.9945
                            creekPhase += 2.0 * PI * (creekBubbleFreq + 260.0 * (1.0 - creekBubbleEnv)) / sampleRate
                            val waterFlow = (lpFast - lpSlow) * 0.72
                            val babble = sin(creekPhase) * creekBubbleEnv * 0.24
                            val sampleCreek = waterFlow * 0.65 + babble
                            mixed += sampleCreek * gCreek
                            activeWeight += gCreek
                        }

                        // Soft normalization so layering multiple nature sounds never clips
                        val normalizer = if (activeWeight > 1.2) 1.2 / activeWeight else 1.0
                        val normalized = (mixed * normalizer).coerceIn(-1.0, 1.0)

                        val scaled = (normalized * smoothedMaster * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buffer[i] = scaled.toShort()
                        sampleIndex++
                    }

                    val written = track.write(buffer, 0, chunkSize)
                    if (written < 0) break
                }
            } catch (_: Exception) {
                // Gracefully stop audio playback if device audio focus is interrupted
            } finally {
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        track.stop()
                    }
                    track.release()
                }
            }
        }
        return true
    }

    @Synchronized
    fun stop() {
        synthJob?.cancel()
        synthJob = null
        abandonAudioFocus()
    }
}

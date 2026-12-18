package com.example.ui.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Dynamically updates system status bar and navigation bar icon contrast per screen so
 * icons remain legible across Material You, Warm Alabaster, Deep Espresso, Sage, and Terracotta views.
 */
@Composable
fun SereneSystemBarsEffect(
    useDarkIcons: Boolean,
    useDarkNavIcons: Boolean = useDarkIcons,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
                window.isStatusBarContrastEnforced = false
            }
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = useDarkIcons
            controller.isAppearanceLightNavigationBars = useDarkNavIcons
        }
    }
}

/**
 * Keeps the screen awake during active breathing sessions and live consultations,
 * releasing FLAG_KEEP_SCREEN_ON immediately when leaving the screen.
 */
@Composable
fun KeepScreenOnEffect(enabled: Boolean = true) {
    val context = LocalContext.current
    DisposableEffect(context, enabled) {
        val window = context.findActivity()?.window
        if (enabled) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

/**
 * Tactile haptic engine tuned for smooth, expressive Android hardware feedback across every
 * touch interaction. Uses Android VibrationEffect.Composition primitives on API 30+/31+ with
 * hardware capability checks and graceful fallbacks on older APIs or devices without actuators.
 */
class SereneHaptics(
    context: Context?,
    private val composeHaptic: HapticFeedback?,
    val enabled: Boolean = true,
    val meditationTickIntensity: Float = 0.70f,
    val buttonPressIntensity: Float = 0.70f,
) {
    private val vibrator: Vibrator? = context?.let { ctx ->
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    private val hasHardwareVibrator: Boolean =
        runCatching { vibrator?.hasVibrator() == true }.getOrDefault(false)

    private val primitiveSupportCache = mutableMapOf<Int, Boolean>()

    private fun supportsPrimitives(vararg primitiveIds: Int): Boolean {
        val vib = vibrator ?: return false
        if (!hasHardwareVibrator || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false
        return primitiveIds.all { id ->
            primitiveSupportCache.getOrPut(id) {
                runCatching { vib.areAllPrimitivesSupported(id) }.getOrDefault(false)
            }
        }
    }

    private fun hasButtonChannel(force: Boolean = false): Boolean =
        (enabled || force) && (buttonPressIntensity > 0.01f || force)

    private fun hasMeditationChannel(): Boolean =
        enabled && meditationTickIntensity > 0.01f

    private fun scaleForIntensity(base: Float, intensity: Float): Float {
        val clamped = intensity.coerceIn(0f, 1f)
        return (base * (0.25f + clamped * 1.15f)).coerceIn(0.08f, 1f)
    }

    private fun scaleAmplitudeForIntensity(base: Int, intensity: Float): Int {
        val clamped = intensity.coerceIn(0f, 1f)
        return (base * (0.25f + clamped * 1.15f)).toInt().coerceIn(18, 255)
    }

    private fun vibrateOneShot(
        durationMs: Long,
        amplitude: Int,
        fallbackType: HapticFeedbackType = HapticFeedbackType.TextHandleMove,
    ) {
        val vib = vibrator
        if (vib == null || !hasHardwareVibrator) {
            composeHaptic?.performHapticFeedback(fallbackType)
            return
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        }.onFailure {
            composeHaptic?.performHapticFeedback(fallbackType)
        }
    }

    /** Gentle micro-tick for cards, links, back navigation, and dropdown opens. */
    fun onSoftTap() {
        if (!hasButtonChannel()) return
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_LOW_TICK)
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                        scaleForIntensity(0.35f, buttonPressIntensity),
                    )
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_TICK)
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_TICK,
                        scaleForIntensity(0.32f, buttonPressIntensity),
                    )
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        vibrateOneShot(
            durationMs = 10L,
            amplitude = scaleAmplitudeForIntensity(52, buttonPressIntensity),
            fallbackType = HapticFeedbackType.TextHandleMove,
        )
    }

    /** Alias for soft tactile taps across existing call sites. */
    fun onLightTap() = onSoftTap()

    /** Crisp mechanical detent for navigation tabs, segmented controls, week days, and filter chips. */
    fun onSegmentSelect() {
        if (!hasButtonChannel()) return
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_CLICK)
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_CLICK,
                        scaleForIntensity(0.45f, buttonPressIntensity),
                    )
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        vibrateOneShot(
            durationMs = 14L,
            amplitude = scaleAmplitudeForIntensity(68, buttonPressIntensity),
        )
    }

    /**
     * Directional toggle feedback: a warm rising two-beat tick when turning ON,
     * or a soft settling low tick when turning OFF.
     */
    fun onToggle(isOn: Boolean, force: Boolean = false) {
        if (!hasButtonChannel(force = force)) return
        val effectiveIntensity = if (force && buttonPressIntensity <= 0.01f) 0.55f else buttonPressIntensity
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            supportsPrimitives(
                VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                VibrationEffect.Composition.PRIMITIVE_TICK,
            )
        ) {
            runCatching {
                val effect = if (isOn) {
                    VibrationEffect.startComposition()
                        .addPrimitive(
                            VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                            scaleForIntensity(0.36f, effectiveIntensity),
                        )
                        .addPrimitive(
                            VibrationEffect.Composition.PRIMITIVE_TICK,
                            scaleForIntensity(0.64f, effectiveIntensity),
                            38,
                        )
                        .compose()
                } else {
                    VibrationEffect.startComposition()
                        .addPrimitive(
                            VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                            scaleForIntensity(0.32f, effectiveIntensity),
                        )
                        .compose()
                }
                vib.vibrate(effect)
                return
            }
        }
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_TICK)
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_TICK,
                        scaleForIntensity(if (isOn) 0.58f else 0.32f, effectiveIntensity),
                    )
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        vibrateOneShot(
            durationMs = if (isOn) 20L else 12L,
            amplitude = scaleAmplitudeForIntensity(if (isOn) 92 else 54, effectiveIntensity),
        )
    }

    /** Warm double-beat confirmation for saving entries, launching sessions, booking, or sending messages. */
    fun onConfirm() {
        if (!hasButtonChannel()) return
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            supportsPrimitives(
                VibrationEffect.Composition.PRIMITIVE_TICK,
                VibrationEffect.Composition.PRIMITIVE_CLICK,
            )
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_TICK,
                        scaleForIntensity(0.50f, buttonPressIntensity),
                    )
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_CLICK,
                        scaleForIntensity(0.72f, buttonPressIntensity),
                        45,
                    )
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        vibrateOneShot(
            durationMs = 24L,
            amplitude = scaleAmplitudeForIntensity(112, buttonPressIntensity),
            fallbackType = HapticFeedbackType.LongPress,
        )
    }

    /** Gentle 3-beat rising crescendo for completing a mindfulness session. */
    fun onCelebration() {
        if (!hasButtonChannel()) return
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            supportsPrimitives(
                VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                VibrationEffect.Composition.PRIMITIVE_TICK,
                VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
            )
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                        scaleForIntensity(0.40f, buttonPressIntensity),
                    )
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_TICK,
                        scaleForIntensity(0.65f, buttonPressIntensity),
                        70,
                    )
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
                        scaleForIntensity(0.78f, buttonPressIntensity),
                        85,
                    )
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            supportsPrimitives(
                VibrationEffect.Composition.PRIMITIVE_TICK,
                VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
            )
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_TICK,
                        scaleForIntensity(0.55f, buttonPressIntensity),
                    )
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
                        scaleForIntensity(0.75f, buttonPressIntensity),
                        80,
                    )
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        vibrateOneShot(
            durationMs = 42L,
            amplitude = scaleAmplitudeForIntensity(120, buttonPressIntensity),
            fallbackType = HapticFeedbackType.LongPress,
        )
    }

    /** Distinct soft thud for destructive actions such as cancelling an appointment or ending a call. */
    fun onDestructive() {
        if (!hasButtonChannel()) return
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_THUD)
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_THUD,
                        scaleForIntensity(0.60f, buttonPressIntensity),
                    )
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_QUICK_FALL)
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_QUICK_FALL,
                        scaleForIntensity(0.62f, buttonPressIntensity),
                    )
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        vibrateOneShot(
            durationMs = 34L,
            amplitude = scaleAmplitudeForIntensity(135, buttonPressIntensity),
            fallbackType = HapticFeedbackType.LongPress,
        )
    }

    /** Crisp micro-detent tick as the user drags a continuous slider across notched intervals. */
    fun onSliderStep() {
        if (!hasButtonChannel()) return
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_LOW_TICK)
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                        scaleForIntensity(0.28f, buttonPressIntensity),
                    )
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        vibrateOneShot(
            durationMs = 9L,
            amplitude = scaleAmplitudeForIntensity(46, buttonPressIntensity),
            fallbackType = HapticFeedbackType.TextHandleMove,
        )
    }

    /** Gentle rising double-pulse cue when Inhale phase begins (eyes-closed friendly). */
    fun onBreathInhale() {
        if (!hasMeditationChannel()) return
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            supportsPrimitives(
                VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                VibrationEffect.Composition.PRIMITIVE_TICK,
            )
        ) {
            runCatching {
                val composition = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                        scaleForIntensity(0.45f, meditationTickIntensity),
                    )
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_TICK,
                        scaleForIntensity(0.72f, meditationTickIntensity),
                        110,
                    )
                    .compose()
                vib.vibrate(composition)
                return
            }
        }
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_TICK)
        ) {
            runCatching {
                val composition = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_TICK,
                        scaleForIntensity(0.50f, meditationTickIntensity),
                    )
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_TICK,
                        scaleForIntensity(0.72f, meditationTickIntensity),
                        110,
                    )
                    .compose()
                vib.vibrate(composition)
                return
            }
        }
        vibrateOneShot(
            durationMs = 32L,
            amplitude = scaleAmplitudeForIntensity(95, meditationTickIntensity),
        )
    }

    /** Subtle poise pulse when Hold phase begins. */
    fun onBreathHold() {
        if (!hasMeditationChannel()) return
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_LOW_TICK)
        ) {
            runCatching {
                val composition = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                        scaleForIntensity(0.35f, meditationTickIntensity),
                    )
                    .compose()
                vib.vibrate(composition)
                return
            }
        }
        vibrateOneShot(
            durationMs = 20L,
            amplitude = scaleAmplitudeForIntensity(60, meditationTickIntensity),
        )
    }

    /** Soft settling release pulse when Exhale phase begins. */
    fun onBreathExhale() {
        if (!hasMeditationChannel()) return
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_SLOW_RISE)
        ) {
            runCatching {
                val composition = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_SLOW_RISE,
                        scaleForIntensity(0.55f, meditationTickIntensity),
                    )
                    .compose()
                vib.vibrate(composition)
                return
            }
        }
        vibrateOneShot(
            durationMs = 48L,
            amplitude = scaleAmplitudeForIntensity(70, meditationTickIntensity),
        )
    }

    /** Ultra-gentle grounding settle cue when the post-exhale Rest phase begins (e.g., Box Breathing). */
    fun onBreathRest() {
        if (!hasMeditationChannel()) return
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_LOW_TICK)
        ) {
            runCatching {
                val composition = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                        scaleForIntensity(0.28f, meditationTickIntensity),
                    )
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                        scaleForIntensity(0.20f, meditationTickIntensity),
                        140,
                    )
                    .compose()
                vib.vibrate(composition)
                return
            }
        }
        vibrateOneShot(
            durationMs = 16L,
            amplitude = scaleAmplitudeForIntensity(42, meditationTickIntensity),
        )
    }

    /**
     * Rhythmic 1-second haptic timer pulse synced to the breathing timer.
     * Gently rises in scale across Inhale, stays whisper-soft during Hold/Rest,
     * and softens across Exhale for eyes-closed tactile pacing.
     */
    fun onBreathTimerSecond(
        isInhale: Boolean,
        isExhale: Boolean,
        normalizedProgress: Float,
    ) {
        if (!hasMeditationChannel()) return
        val p = normalizedProgress.coerceIn(0f, 1f)
        val rawScale = when {
            isInhale -> 0.24f + (p * 0.34f)
            isExhale -> 0.46f - (p * 0.24f)
            else -> 0.22f
        }.coerceIn(0.18f, 0.62f)
        val scale = scaleForIntensity(rawScale, meditationTickIntensity)

        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_LOW_TICK)
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, scale)
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_TICK)
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, scale)
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        vibrateOneShot(
            durationMs = 12L,
            amplitude = scaleAmplitudeForIntensity((rawScale * 130f).toInt(), meditationTickIntensity),
        )
    }

    /** Escalating tactile countdown pulse (3 -> 2 -> 1) before the breathing session starts. */
    fun onCountdownBeat(secondsLeft: Int) {
        if (!hasMeditationChannel()) return
        val baseIntensity = when (secondsLeft) {
            1 -> 0.68f
            2 -> 0.48f
            else -> 0.34f
        }
        val scaled = scaleForIntensity(baseIntensity, meditationTickIntensity)
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_TICK)
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, scaled)
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        vibrateOneShot(
            durationMs = 18L,
            amplitude = scaleAmplitudeForIntensity((baseIntensity * 145f).toInt(), meditationTickIntensity),
        )
    }

    /** Live preview pulse for customizing Meditation Tick vibration intensity. */
    fun onPreviewMeditationTick(customIntensity: Float = meditationTickIntensity) {
        if (!enabled || customIntensity <= 0.01f) return
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            supportsPrimitives(
                VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                VibrationEffect.Composition.PRIMITIVE_TICK,
            )
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                        scaleForIntensity(0.42f, customIntensity),
                    )
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_TICK,
                        scaleForIntensity(0.66f, customIntensity),
                        95,
                    )
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        vibrateOneShot(
            durationMs = 24L,
            amplitude = scaleAmplitudeForIntensity(90, customIntensity),
        )
    }

    /** Live preview click for customizing Button Press vibration intensity. */
    fun onPreviewButtonPress(customIntensity: Float = buttonPressIntensity) {
        if (!enabled || customIntensity <= 0.01f) return
        val vib = vibrator
        if (vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            supportsPrimitives(VibrationEffect.Composition.PRIMITIVE_CLICK)
        ) {
            runCatching {
                val effect = VibrationEffect.startComposition()
                    .addPrimitive(
                        VibrationEffect.Composition.PRIMITIVE_CLICK,
                        scaleForIntensity(0.58f, customIntensity),
                    )
                    .compose()
                vib.vibrate(effect)
                return
            }
        }
        vibrateOneShot(
            durationMs = 16L,
            amplitude = scaleAmplitudeForIntensity(84, customIntensity),
        )
    }
}

val LocalSereneHaptics = staticCompositionLocalOf {
    SereneHaptics(context = null, composeHaptic = null, enabled = false)
}

@Composable
fun rememberSereneHaptics(
    enabled: Boolean = true,
    meditationTickIntensity: Float = 0.70f,
    buttonPressIntensity: Float = 0.70f,
): SereneHaptics {
    val context = LocalContext.current
    val composeHaptic = LocalHapticFeedback.current
    return remember(context, composeHaptic, enabled, meditationTickIntensity, buttonPressIntensity) {
        SereneHaptics(
            context = context.applicationContext,
            composeHaptic = composeHaptic,
            enabled = enabled,
            meditationTickIntensity = meditationTickIntensity,
            buttonPressIntensity = buttonPressIntensity,
        )
    }
}

@Composable
fun ProvideSereneHaptics(
    enabled: Boolean,
    meditationTickIntensity: Float = 0.70f,
    buttonPressIntensity: Float = 0.70f,
    content: @Composable () -> Unit,
) {
    val haptics = rememberSereneHaptics(
        enabled = enabled,
        meditationTickIntensity = meditationTickIntensity,
        buttonPressIntensity = buttonPressIntensity,
    )
    CompositionLocalProvider(LocalSereneHaptics provides haptics, content = content)
}

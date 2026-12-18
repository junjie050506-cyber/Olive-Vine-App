package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Olive & Vine brand presets spanning Warm Cream editorial light themes
 * and Nocturnal Deep Plum dark surfaces.
 */
enum class SereneThemeMode(
    val label: String,
    val subtitle: String,
    val isDynamic: Boolean = false,
    val isDarkPreset: Boolean = false,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    val swatchTertiary: Color,
    val swatchCanvas: Color,
) {
    PIXEL_MATERIAL_YOU(
        label = "Adaptive Brand",
        subtitle = "Follows system light & dark in Plum, Lavender & Olive",
        isDynamic = true,
        isDarkPreset = false,
        swatchPrimary = BrandOliveGreen,
        swatchSecondary = BrandDeepPlum,
        swatchTertiary = BrandLavender,
        swatchCanvas = Color(0xFFF6F1FA),
    ),
    WARM_EDITORIAL(
        label = "Olive & Plum",
        subtitle = "Soft lilac canvas, olive green actions & deep plum accents",
        swatchPrimary = BrandOliveGreen,
        swatchSecondary = BrandDeepPlum,
        swatchTertiary = BrandLavender,
        swatchCanvas = Color(0xFFF6F1FA),
    ),
    BOTANICAL_MOSS(
        label = "Sage Garden",
        subtitle = "Botanical sage washes with olive & honey gold",
        swatchPrimary = BrandSage,
        swatchSecondary = BrandOliveGreen,
        swatchTertiary = BrandAquaSage,
        swatchCanvas = BrandCream,
    ),
    DESERT_CLAY(
        label = "Lavender Calm",
        subtitle = "Rich soft lilac & lavender mist with deep plum",
        swatchPrimary = BrandLavender,
        swatchSecondary = BrandDeepPlum,
        swatchTertiary = BrandSoftLilac,
        swatchCanvas = Color(0xFFF1E8F8),
    ),
    MISTY_EUCALYPTUS(
        label = "Warm Stone",
        subtitle = "Grounded stone backdrop with deep plum & olive",
        swatchPrimary = BrandWarmStone,
        swatchSecondary = BrandDeepPlum,
        swatchTertiary = BrandHoneyGold,
        swatchCanvas = BrandWarmStone,
    ),
    EVENING_ESPRESSO(
        label = "Nocturnal Plum",
        subtitle = "Deep plum sanctuary with lavender, cream & gold",
        isDarkPreset = true,
        swatchPrimary = BrandDeepPlum,
        swatchSecondary = BrandLavender,
        swatchTertiary = BrandHoneyGold,
        swatchCanvas = BrandNocturnalPlum,
    ),
    MIDNIGHT_PINE(
        label = "Olive Sanctuary",
        subtitle = "Deep olive twilight with lavender & honey gold",
        isDarkPreset = true,
        swatchPrimary = BrandOliveGreen,
        swatchSecondary = BrandLavender,
        swatchTertiary = BrandHoneyGold,
        swatchCanvas = BrandOliveInk,
    ),
}

@Immutable
data class SereneExtendedColors(
    val isDarkCanvas: Boolean = false,
    val canvas: Color = Color(0xFFF8F5FB),
    val cardSurface: Color = BrandPureWhite,
    val softSurface: Color = BrandSoftLilac.copy(alpha = 0.54f),
    val warmBorder: Color = Color(0xFFE4DCEF),
    val divider: Color = Color(0xFFEDE6F5),
    val mocha: Color = BrandDeepPlum,
    val mochaDark: Color = BrandDeepPlum,
    val mochaSoft: Color = BrandLavender.copy(alpha = 0.36f),
    val sage: Color = BrandSage,
    val sageLight: Color = BrandAquaSage,
    val sageDeep: Color = BrandDeepPlum,
    val sageContainer: Color = BrandAquaSage.copy(alpha = 0.44f),
    val terracotta: Color = BrandLavender,
    val terracottaLight: Color = BrandSoftLilac,
    val terracottaContainer: Color = BrandSoftLilac.copy(alpha = 0.62f),
    val espressoDark: Color = BrandNocturnalPlum,
    val espressoSurface: Color = BrandPlumSurface,
    val espressoBorder: Color = DeepEspressoBorder,
    val warmSandText: Color = BrandCream,
    val warmSandMuted: Color = BrandWarmStone,
    val warmMochaIcon: Color = BrandHoneyGold,
    val textPrimary: Color = Color(0xFF241729),
    val textSecondary: Color = Color(0xFF5D4B66),
    val textSubtle: Color = Color(0xFF7B6985),
    val coralAlert: Color = BrandDeepPlum,
    val coralContainer: Color = BrandSoftLilac.copy(alpha = 0.65f),
    val amberStar: Color = BrandHoneyGold,
    val sparkleAccent: Color = BrandHoneyGold,
    val quoteScrim: Color = BrandNocturnalPlum,
    val breathingInhale: Color = BrandSage,
    val breathingPaused: Color = BrandNocturnalPlum,
    val breathingExhale: Color = BrandLavender,
    val cream: Color = BrandCream,
    val oliveGreen: Color = BrandOliveGreen,
    val warmStone: Color = BrandWarmStone,
    val lavender: Color = BrandLavender,
    val boneWhite: Color = BrandPureWhite,
    val softLilac: Color = BrandSoftLilac,
    val honeyGold: Color = BrandHoneyGold,
    val deepPlum: Color = BrandDeepPlum,
    val nocturnalPlum: Color = BrandNocturnalPlum,
    val aquaSage: Color = BrandAquaSage,
    val mistyBlue: Color = BrandMistyBlue,
)

val LocalSereneColors = staticCompositionLocalOf { SereneExtendedColors() }

private val OliveCreamColorScheme = lightColorScheme(
    primary = BrandOliveGreen,
    onPrimary = BrandPureWhite,
    primaryContainer = BrandAquaSage.copy(alpha = 0.52f),
    onPrimaryContainer = BrandOliveInk,
    secondary = BrandDeepPlum,
    onSecondary = BrandPureWhite,
    secondaryContainer = BrandSoftLilac.copy(alpha = 0.76f),
    onSecondaryContainer = BrandDeepPlum,
    tertiary = BrandLavender,
    onTertiary = Color(0xFF2B1B30),
    tertiaryContainer = BrandSoftLilac.copy(alpha = 0.65f),
    onTertiaryContainer = BrandDeepPlum,
    background = Color(0xFFF8F5FB),
    onBackground = Color(0xFF241729),
    surface = BrandPureWhite,
    onSurface = Color(0xFF241729),
    surfaceVariant = BrandSoftLilac.copy(alpha = 0.54f),
    onSurfaceVariant = Color(0xFF5D4B66),
    outline = Color(0xFFE4DCEF),
    outlineVariant = Color(0xFFEDE6F5),
    error = BrandDeepPlum,
    onError = BrandPureWhite,
    errorContainer = BrandSoftLilac.copy(alpha = 0.68f),
    onErrorContainer = BrandNocturnalPlum,
)

private val SageGardenColorScheme = OliveCreamColorScheme.copy(
    primary = BrandOliveGreen,
    primaryContainer = BrandSage.copy(alpha = 0.42f),
    onPrimaryContainer = BrandOliveInk,
    background = Color(0xFFF4F7F0),
    surfaceVariant = BrandAquaSage.copy(alpha = 0.50f),
    outline = Color(0xFFBAC8AE),
    outlineVariant = Color(0xFFD2DEC7),
)

private val SageGardenExtendedColors = SereneExtendedColors(
    canvas = Color(0xFFF4F7F0),
    cardSurface = BrandPureWhite,
    softSurface = BrandAquaSage.copy(alpha = 0.42f),
    warmBorder = Color(0xFFBAC8AE),
    divider = Color(0xFFD2DEC7),
    mocha = BrandOliveGreen,
    mochaDark = BrandOliveInk,
    mochaSoft = BrandSage.copy(alpha = 0.30f),
    sageDeep = BrandOliveGreen,
    sageContainer = BotanicalSageContainer,
    oliveGreen = BrandOliveGreen,
    breathingInhale = BrandSage,
    textPrimary = DarkEspressoText,
    textSecondary = MutedTaupeText,
    textSubtle = SubtleTaupeText,
)

private val LavenderCalmColorScheme = OliveCreamColorScheme.copy(
    background = Color(0xFFF0E7F7),
    primary = BrandDeepPlum,
    primaryContainer = BrandLavender.copy(alpha = 0.48f),
    surfaceVariant = BrandSoftLilac.copy(alpha = 0.78f),
    outline = Color(0xFFC5B1D8),
    outlineVariant = Color(0xFFDACCE8),
)

private val LavenderCalmExtendedColors = SereneExtendedColors(
    canvas = Color(0xFFF0E7F7),
    cardSurface = BrandPureWhite,
    softSurface = BrandSoftLilac.copy(alpha = 0.78f),
    warmBorder = Color(0xFFC5B1D8),
    divider = Color(0xFFDACCE8),
    mocha = BrandDeepPlum,
    mochaDark = BrandDeepPlum,
    mochaSoft = BrandLavender.copy(alpha = 0.52f),
    sageDeep = BrandDeepPlum,
    sageContainer = BrandLavender.copy(alpha = 0.36f),
    oliveGreen = BrandDeepPlum,
)

private val WarmStoneColorScheme = OliveCreamColorScheme.copy(
    background = Color(0xFFECE6DA),
    surface = BrandPureWhite,
    surfaceVariant = BrandCream,
    outline = Color(0xFFCBBFA9),
    outlineVariant = Color(0xFFD6CCBA),
)

private val WarmStoneExtendedColors = SereneExtendedColors(
    canvas = Color(0xFFECE6DA),
    cardSurface = BrandPureWhite,
    softSurface = BrandWarmStone.copy(alpha = 0.44f),
    warmBorder = Color(0xFFCBBFA9),
    divider = Color(0xFFD6CCBA),
    mocha = BrandDeepPlum,
    mochaDark = BrandDeepPlum,
    mochaSoft = BrandSoftLilac.copy(alpha = 0.46f),
)

private val NocturnalPlumColorScheme = darkColorScheme(
    primary = BrandSage,
    onPrimary = BrandNocturnalPlum,
    primaryContainer = BrandDeepPlum,
    onPrimaryContainer = BrandCream,
    secondary = BrandLavender,
    onSecondary = BrandNocturnalPlum,
    secondaryContainer = BrandPlumSurface,
    onSecondaryContainer = BrandCream,
    tertiary = BrandHoneyGold,
    onTertiary = BrandNocturnalPlum,
    tertiaryContainer = BrandPlumSurface,
    onTertiaryContainer = BrandHoneyGold,
    background = BrandNocturnalPlum,
    onBackground = BrandCream,
    surface = BrandPlumSurface,
    onSurface = BrandCream,
    surfaceVariant = BrandDeepPlum.copy(alpha = 0.56f),
    onSurfaceVariant = BrandSoftLilac.copy(alpha = 0.82f),
    outline = BrandLavender.copy(alpha = 0.34f),
    outlineVariant = BrandLavender.copy(alpha = 0.22f),
    error = BrandLavender,
    onError = BrandNocturnalPlum,
    errorContainer = BrandDeepPlum,
    onErrorContainer = BrandCream,
)

private val NocturnalPlumExtendedColors = SereneExtendedColors(
    isDarkCanvas = true,
    canvas = BrandNocturnalPlum,
    cardSurface = BrandPlumSurface,
    softSurface = BrandDeepPlum.copy(alpha = 0.54f),
    warmBorder = BrandLavender.copy(alpha = 0.32f),
    divider = BrandLavender.copy(alpha = 0.22f),
    mocha = BrandLavender,
    mochaDark = BrandCream,
    mochaSoft = BrandDeepPlum.copy(alpha = 0.62f),
    sage = BrandSage,
    sageLight = BrandAquaSage,
    sageDeep = BrandSoftLilac,
    sageContainer = BrandSage.copy(alpha = 0.24f),
    terracotta = BrandLavender,
    terracottaLight = BrandSoftLilac,
    terracottaContainer = BrandLavender.copy(alpha = 0.28f),
    espressoDark = BrandNocturnalPlum,
    espressoSurface = BrandPlumSurface,
    espressoBorder = BrandLavender.copy(alpha = 0.32f),
    warmSandText = BrandCream,
    warmSandMuted = BrandSoftLilac.copy(alpha = 0.80f),
    warmMochaIcon = BrandHoneyGold,
    textPrimary = BrandCream,
    textSecondary = BrandSoftLilac.copy(alpha = 0.84f),
    textSubtle = BrandLavender.copy(alpha = 0.82f),
    coralAlert = BrandLavender,
    coralContainer = BrandDeepPlum.copy(alpha = 0.60f),
    amberStar = BrandHoneyGold,
    sparkleAccent = BrandHoneyGold,
    oliveGreen = BrandOliveGreen,
    quoteScrim = BrandNocturnalPlum,
)

private val OliveSanctuaryDeepCanvas = Color(0xFF1F2817)
private val OliveSanctuarySurface = Color(0xFF344128)
private val OliveSanctuaryDeepAccent = Color(0xFF475B35)

private val OliveSanctuaryColorScheme = NocturnalPlumColorScheme.copy(
    background = BrandOliveInk,
    surface = OliveSanctuarySurface,
    surfaceVariant = BrandOliveGreen.copy(alpha = 0.52f),
    primary = BrandSage,
    onPrimary = BrandOliveInk,
    primaryContainer = BrandOliveGreen,
    onPrimaryContainer = BrandCream,
    secondary = BrandLavender,
    onSecondary = BrandOliveInk,
    secondaryContainer = OliveSanctuarySurface,
    onSecondaryContainer = BrandCream,
    tertiary = BrandHoneyGold,
    onTertiary = BrandOliveInk,
    tertiaryContainer = OliveSanctuarySurface,
    onTertiaryContainer = BrandHoneyGold,
    outline = BrandWarmStone.copy(alpha = 0.34f),
    outlineVariant = BrandWarmStone.copy(alpha = 0.24f),
    errorContainer = BrandOliveGreen,
)

private val OliveSanctuaryExtendedColors = NocturnalPlumExtendedColors.copy(
    canvas = BrandOliveInk,
    cardSurface = OliveSanctuarySurface,
    softSurface = BrandOliveGreen.copy(alpha = 0.46f),
    warmBorder = BrandWarmStone.copy(alpha = 0.30f),
    divider = BrandWarmStone.copy(alpha = 0.24f),
    mocha = BrandSage,
    mochaSoft = BrandOliveGreen.copy(alpha = 0.52f),
    espressoDark = OliveSanctuaryDeepCanvas,
    espressoSurface = OliveSanctuarySurface,
    espressoBorder = BrandWarmStone.copy(alpha = 0.30f),
    warmMochaIcon = BrandHoneyGold,
    textSubtle = BrandWarmStone.copy(alpha = 0.88f),
    coralContainer = BrandOliveGreen.copy(alpha = 0.52f),
    deepPlum = OliveSanctuaryDeepAccent,
    nocturnalPlum = OliveSanctuaryDeepCanvas,
    quoteScrim = OliveSanctuaryDeepCanvas,
)

/**
 * Harmoniously blends Android 12+ Material You wallpaper seeds into the Olive & Vine
 * editorial surface hierarchy, preventing harsh neon saturation or muddy mid-tones while
 * preserving WCAG AA+ legibility across both Warm Cream (light) and Nocturnal Plum (dark).
 */
private fun ensureDarkAccentContrast(color: Color, fallback: Color): Color {
    // Keep white text on primary CTAs at >= 4.5:1 (luminance <= 0.18)
    return if (color.luminance() > 0.18f) lerp(color, fallback, 0.55f) else color
}

private fun ensureLightAccentContrast(color: Color, fallback: Color): Color {
    // Keep soft pastel accents clearly legible on dark surfaces (luminance >= 0.36)
    return if (color.luminance() < 0.36f) lerp(color, fallback, 0.55f) else color
}

@Composable
internal fun rememberBlendedDynamicPalette(
    systemDark: Boolean,
): Pair<ColorScheme, SereneExtendedColors>? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val context = LocalContext.current
    val dyn = if (systemDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)

    return if (systemDark) {
        val blendedCanvas = lerp(BrandNocturnalPlum, dyn.background, 0.24f)
        val blendedCard = lerp(BrandPlumSurface, dyn.surfaceContainer, 0.24f)
        val blendedDeep = ensureDarkAccentContrast(
            lerp(BrandDeepPlum, dyn.primaryContainer, 0.36f),
            BrandDeepPlum,
        )
        val blendedPrimary = ensureLightAccentContrast(
            lerp(BrandSage, dyn.primary, 0.44f),
            BrandSage,
        )
        val blendedSecondary = ensureLightAccentContrast(
            lerp(BrandLavender, dyn.secondary, 0.44f),
            BrandLavender,
        )
        val blendedTertiary = ensureLightAccentContrast(
            lerp(BrandHoneyGold, dyn.tertiary, 0.28f),
            BrandHoneyGold,
        )
        val blendedAqua = ensureLightAccentContrast(
            lerp(BrandAquaSage, dyn.primary, 0.26f),
            BrandAquaSage,
        )
        val blendedSoftLilac = ensureLightAccentContrast(
            lerp(BrandSoftLilac, dyn.secondary, 0.30f),
            BrandSoftLilac,
        )
        val blendedBorder = lerp(BrandWarmStone, dyn.outlineVariant, 0.24f).copy(alpha = 0.28f)
        val blendedDivider = lerp(BrandWarmStone, dyn.outlineVariant, 0.20f).copy(alpha = 0.22f)

        val scheme = NocturnalPlumColorScheme.copy(
            primary = blendedPrimary,
            onPrimary = blendedCanvas,
            primaryContainer = blendedDeep,
            onPrimaryContainer = BrandCream,
            secondary = blendedSecondary,
            onSecondary = blendedCanvas,
            secondaryContainer = blendedCard,
            onSecondaryContainer = BrandCream,
            tertiary = blendedTertiary,
            onTertiary = blendedCanvas,
            tertiaryContainer = blendedCard,
            onTertiaryContainer = blendedTertiary,
            background = blendedCanvas,
            onBackground = BrandCream,
            surface = blendedCard,
            onSurface = BrandCream,
            surfaceVariant = blendedDeep.copy(alpha = 0.48f),
            onSurfaceVariant = BrandWarmStone,
            outline = blendedBorder,
            outlineVariant = blendedDivider,
        )
        val extended = NocturnalPlumExtendedColors.copy(
            canvas = blendedCanvas,
            cardSurface = blendedCard,
            softSurface = blendedDeep.copy(alpha = 0.48f),
            warmBorder = blendedBorder,
            divider = blendedDivider,
            mocha = blendedPrimary,
            mochaSoft = blendedDeep.copy(alpha = 0.54f),
            sage = blendedPrimary,
            sageLight = blendedAqua,
            sageContainer = blendedPrimary.copy(alpha = 0.24f),
            terracotta = blendedSecondary,
            terracottaLight = blendedSoftLilac,
            terracottaContainer = blendedSecondary.copy(alpha = 0.24f),
            espressoDark = blendedCanvas,
            espressoSurface = blendedCard,
            espressoBorder = blendedBorder,
            warmMochaIcon = blendedTertiary,
            amberStar = blendedTertiary,
            sparkleAccent = blendedTertiary,
            oliveGreen = ensureDarkAccentContrast(lerp(BrandOliveGreen, dyn.primaryContainer, 0.32f), BrandOliveGreen),
            lavender = blendedSecondary,
            softLilac = blendedSoftLilac,
            honeyGold = blendedTertiary,
            deepPlum = blendedDeep,
            nocturnalPlum = blendedCanvas,
            aquaSage = blendedAqua,
            quoteScrim = blendedCanvas,
        )
        scheme to extended
    } else {
        val blendedCanvas = lerp(Color(0xFFF8F5FB), dyn.background, 0.14f)
        val blendedOlive = ensureDarkAccentContrast(
            lerp(BrandOliveGreen, dyn.primary, 0.34f),
            BrandOliveGreen,
        )
        val blendedPlum = ensureDarkAccentContrast(
            lerp(BrandDeepPlum, dyn.tertiary, 0.30f),
            BrandDeepPlum,
        )
        val blendedSage = lerp(BrandSage, dyn.secondary, 0.30f)
        val blendedLavender = lerp(BrandLavender, dyn.tertiary, 0.32f)
        val blendedSoftLilac = lerp(BrandSoftLilac, dyn.secondaryContainer, 0.28f)
        val blendedAqua = lerp(BrandAquaSage, dyn.primaryContainer, 0.26f)
        val blendedBorder = lerp(Color(0xFFE4DCEF), dyn.outlineVariant, 0.22f)
        val blendedDivider = lerp(Color(0xFFEDE6F5), dyn.outlineVariant, 0.16f)

        val scheme = OliveCreamColorScheme.copy(
            primary = blendedOlive,
            onPrimary = BrandPureWhite,
            primaryContainer = blendedAqua.copy(alpha = 0.48f),
            onPrimaryContainer = BrandOliveInk,
            secondary = blendedPlum,
            onSecondary = BrandPureWhite,
            secondaryContainer = blendedSoftLilac.copy(alpha = 0.66f),
            onSecondaryContainer = blendedPlum,
            tertiary = blendedLavender,
            onTertiary = Color(0xFF241729),
            tertiaryContainer = blendedSoftLilac.copy(alpha = 0.54f),
            onTertiaryContainer = blendedPlum,
            background = blendedCanvas,
            onBackground = Color(0xFF241729),
            surface = BrandPureWhite,
            onSurface = Color(0xFF241729),
            surfaceVariant = blendedSoftLilac.copy(alpha = 0.52f),
            onSurfaceVariant = Color(0xFF5D4B66),
            outline = blendedBorder,
            outlineVariant = blendedDivider,
        )
        val extended = SereneExtendedColors(
            canvas = blendedCanvas,
            cardSurface = BrandPureWhite,
            softSurface = blendedSoftLilac.copy(alpha = 0.54f),
            warmBorder = blendedBorder,
            divider = blendedDivider,
            mocha = blendedPlum,
            mochaDark = blendedPlum,
            mochaSoft = blendedLavender.copy(alpha = 0.36f),
            sage = blendedSage,
            sageLight = blendedAqua,
            sageDeep = blendedPlum,
            sageContainer = blendedAqua.copy(alpha = 0.42f),
            terracotta = blendedLavender,
            terracottaLight = blendedSoftLilac,
            terracottaContainer = blendedSoftLilac.copy(alpha = 0.60f),
            oliveGreen = blendedOlive,
            lavender = blendedLavender,
            softLilac = blendedSoftLilac,
            deepPlum = blendedPlum,
            aquaSage = blendedAqua,
        )
        scheme to extended
    }
}

val SereneShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

object SereneTheme {
    val colors: SereneExtendedColors
        @Composable
        get() = LocalSereneColors.current
}

private const val THEME_ANIM_MS = 340

@Composable
private fun animColor(target: Color, label: String): Color {
    val color by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = THEME_ANIM_MS, easing = FastOutSlowInEasing),
        label = label,
    )
    return color
}

@Composable
private fun animateExtendedColors(target: SereneExtendedColors): SereneExtendedColors =
    SereneExtendedColors(
        isDarkCanvas = target.isDarkCanvas,
        canvas = animColor(target.canvas, "canvas"),
        cardSurface = animColor(target.cardSurface, "cardSurface"),
        softSurface = animColor(target.softSurface, "softSurface"),
        warmBorder = animColor(target.warmBorder, "warmBorder"),
        divider = animColor(target.divider, "divider"),
        mocha = animColor(target.mocha, "mocha"),
        mochaDark = animColor(target.mochaDark, "mochaDark"),
        mochaSoft = animColor(target.mochaSoft, "mochaSoft"),
        sage = animColor(target.sage, "sage"),
        sageLight = animColor(target.sageLight, "sageLight"),
        sageDeep = animColor(target.sageDeep, "sageDeep"),
        sageContainer = animColor(target.sageContainer, "sageContainer"),
        terracotta = animColor(target.terracotta, "terracotta"),
        terracottaLight = animColor(target.terracottaLight, "terracottaLight"),
        terracottaContainer = animColor(target.terracottaContainer, "terracottaContainer"),
        espressoDark = animColor(target.espressoDark, "espressoDark"),
        espressoSurface = animColor(target.espressoSurface, "espressoSurface"),
        espressoBorder = animColor(target.espressoBorder, "espressoBorder"),
        warmSandText = animColor(target.warmSandText, "warmSandText"),
        warmSandMuted = animColor(target.warmSandMuted, "warmSandMuted"),
        warmMochaIcon = animColor(target.warmMochaIcon, "warmMochaIcon"),
        textPrimary = animColor(target.textPrimary, "textPrimary"),
        textSecondary = animColor(target.textSecondary, "textSecondary"),
        textSubtle = animColor(target.textSubtle, "textSubtle"),
        coralAlert = animColor(target.coralAlert, "coralAlert"),
        coralContainer = animColor(target.coralContainer, "coralContainer"),
        amberStar = animColor(target.amberStar, "amberStar"),
        sparkleAccent = animColor(target.sparkleAccent, "sparkleAccent"),
        quoteScrim = animColor(target.quoteScrim, "quoteScrim"),
        breathingInhale = animColor(target.breathingInhale, "breathingInhale"),
        breathingPaused = animColor(target.breathingPaused, "breathingPaused"),
        breathingExhale = animColor(target.breathingExhale, "breathingExhale"),
        cream = animColor(target.cream, "cream"),
        oliveGreen = animColor(target.oliveGreen, "oliveGreen"),
        warmStone = animColor(target.warmStone, "warmStone"),
        lavender = animColor(target.lavender, "lavender"),
        boneWhite = animColor(target.boneWhite, "boneWhite"),
        softLilac = animColor(target.softLilac, "softLilac"),
        honeyGold = animColor(target.honeyGold, "honeyGold"),
        deepPlum = animColor(target.deepPlum, "deepPlum"),
        nocturnalPlum = animColor(target.nocturnalPlum, "nocturnalPlum"),
        aquaSage = animColor(target.aquaSage, "aquaSage"),
        mistyBlue = animColor(target.mistyBlue, "mistyBlue"),
    )

@Composable
private fun animateColorScheme(target: ColorScheme): ColorScheme = target.copy(
    primary = animColor(target.primary, "m3_primary"),
    onPrimary = animColor(target.onPrimary, "m3_onPrimary"),
    primaryContainer = animColor(target.primaryContainer, "m3_primaryContainer"),
    onPrimaryContainer = animColor(target.onPrimaryContainer, "m3_onPrimaryContainer"),
    secondary = animColor(target.secondary, "m3_secondary"),
    onSecondary = animColor(target.onSecondary, "m3_onSecondary"),
    secondaryContainer = animColor(target.secondaryContainer, "m3_secondaryContainer"),
    onSecondaryContainer = animColor(target.onSecondaryContainer, "m3_onSecondaryContainer"),
    tertiary = animColor(target.tertiary, "m3_tertiary"),
    onTertiary = animColor(target.onTertiary, "m3_onTertiary"),
    tertiaryContainer = animColor(target.tertiaryContainer, "m3_tertiaryContainer"),
    onTertiaryContainer = animColor(target.onTertiaryContainer, "m3_onTertiaryContainer"),
    background = animColor(target.background, "m3_background"),
    onBackground = animColor(target.onBackground, "m3_onBackground"),
    surface = animColor(target.surface, "m3_surface"),
    onSurface = animColor(target.onSurface, "m3_onSurface"),
    surfaceVariant = animColor(target.surfaceVariant, "m3_surfaceVariant"),
    onSurfaceVariant = animColor(target.onSurfaceVariant, "m3_onSurfaceVariant"),
    outline = animColor(target.outline, "m3_outline"),
    outlineVariant = animColor(target.outlineVariant, "m3_outlineVariant"),
    error = animColor(target.error, "m3_error"),
    errorContainer = animColor(target.errorContainer, "m3_errorContainer"),
)

@Composable
fun SereneSpaceTheme(
    themeMode: SereneThemeMode = SereneThemeMode.WARM_EDITORIAL,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val dynamicBlended = if (themeMode.isDynamic) {
        rememberBlendedDynamicPalette(systemDark = systemDark)
    } else {
        null
    }

    val (targetColorScheme, targetExtendedColors) = when (themeMode) {
        SereneThemeMode.WARM_EDITORIAL -> OliveCreamColorScheme to SereneExtendedColors()
        SereneThemeMode.BOTANICAL_MOSS -> SageGardenColorScheme to SageGardenExtendedColors
        SereneThemeMode.DESERT_CLAY -> LavenderCalmColorScheme to LavenderCalmExtendedColors
        SereneThemeMode.MISTY_EUCALYPTUS -> WarmStoneColorScheme to WarmStoneExtendedColors
        SereneThemeMode.EVENING_ESPRESSO -> NocturnalPlumColorScheme to NocturnalPlumExtendedColors
        SereneThemeMode.MIDNIGHT_PINE -> OliveSanctuaryColorScheme to OliveSanctuaryExtendedColors
        SereneThemeMode.PIXEL_MATERIAL_YOU -> {
            dynamicBlended ?: if (systemDark) {
                NocturnalPlumColorScheme to NocturnalPlumExtendedColors
            } else {
                OliveCreamColorScheme to SereneExtendedColors()
            }
        }
    }

    val animatedColorScheme = animateColorScheme(targetColorScheme)
    val animatedExtended = animateExtendedColors(targetExtendedColors)

    CompositionLocalProvider(LocalSereneColors provides animatedExtended) {
        MaterialTheme(
            colorScheme = animatedColorScheme,
            typography = SereneTypography,
            shapes = SereneShapes,
            content = content,
        )
    }
}

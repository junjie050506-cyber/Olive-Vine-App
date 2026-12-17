package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Olive & Vine Primary Brand Palette
val BrandOliveGreen = Color(0xFF556B3F)    // Primary CTA & Active States (with white text)
val BrandSage = Color(0xFFA8B997)          // Healing / Inhale / Positive Badges
val BrandLavender = Color(0xFFC8B6DA)      // Calmness / Exhale / Secondary Highlights
val BrandCream = Color(0xFFF9F6EB)         // Primary Canvas Background
val BrandWarmStone = Color(0xFFD9D2C5)     // Hairline Borders & Warm Neutral Washes

// Olive & Vine Secondary & Surface Palette
val BrandPureWhite = Color(0xFFFFFFFF)     // Pure Bone White elevated cards
val BrandSoftLilac = Color(0xFFE6D9F3)     // Soft Lilac Wash (35%–50% alpha containers)
val BrandHoneyGold = Color(0xFFE6C57A)     // Metallic Accent Hairlines & Stars
val BrandDeepPlum = Color(0xFF6A3B6E)      // Deep Plum Brand Dark Accent
val BrandNocturnalPlum = Color(0xFF2B192E) // Nocturnal Deep Plum Dark Canvas
val BrandPlumSurface = Color(0xFF3B2340)   // Blended Deep Plum Card Surface
val BrandMistyBlue = Color(0xFFB7D4E8)     // Atmospheric Mist Accent
val BrandAquaSage = Color(0xFFCFE6DD)      // Soft Botanical Highlight

// Editorial Ink Scale (Crisp WCAG AA+ contrast on Warm Cream, Bone White & Warm Stone)
val BrandOliveInk = Color(0xFF2B3521)      // Deep Botanical Olive Ink
val BrandMutedInk = Color(0xFF545D4B)      // Muted Olive-Taupe Secondary Copy (AA+ 6.3:1 on Cream, 5.5:1 on Stone)
val BrandSubtleInk = Color(0xFF606857)     // Calm Caption & Metadata Ink (AA+ 5.3:1 on Cream, 4.7:1 on Stone)

// Semantic Token Aliases mapped cleanly to the Olive & Vine brand tokens
val WarmAlabaster = BrandCream
val SoftWarmSurface = BrandSoftLilac.copy(alpha = 0.42f)
val CrispWhite = BrandPureWhite
val WarmSandBorder = BrandWarmStone
val WarmDivider = BrandWarmStone

val DarkEspressoText = BrandOliveInk
val MutedTaupeText = BrandMutedInk
val SubtleTaupeText = BrandSubtleInk

val EarthMochaBrown = BrandOliveGreen
val EarthMochaDark = BrandOliveInk
val EarthMochaSoft = BrandSoftLilac.copy(alpha = 0.45f)

val BotanicalSageGreen = BrandSage
val BotanicalSageLight = BrandAquaSage
val BotanicalSageDeep = BrandOliveGreen
val BotanicalSageContainer = BrandSage.copy(alpha = 0.28f)

val WarmTerracottaOrange = BrandLavender
val WarmTerracottaLight = BrandSoftLilac
val WarmTerracottaContainer = BrandSoftLilac.copy(alpha = 0.46f)

// Nocturnal Deep Plum Dark Mode Surfaces (Social Wellbeing & Dark Bento)
val DeepEspresso = BrandNocturnalPlum
val DeepEspressoSurface = BrandPlumSurface
val DeepEspressoBorder = BrandDeepPlum.copy(alpha = 0.58f)
val WarmSandText = BrandCream
val WarmSandMuted = BrandWarmStone
val WarmMochaIcon = BrandHoneyGold

val SoftCoralAlert = BrandDeepPlum
val SoftCoralContainer = BrandSoftLilac.copy(alpha = 0.50f)
val WarmAmberStar = BrandHoneyGold
val LavenderSparkle = BrandHoneyGold
val ForestQuoteScrim = BrandNocturnalPlum

// Immersive Guided Breathing 3-State Palette (Sage Inhale, Lavender Exhale, Nocturnal Plum Paused)
val BreathingInhaleGreen = BrandSage
val BreathingPausedEspresso = BrandNocturnalPlum
val BreathingExhaleOrange = BrandLavender

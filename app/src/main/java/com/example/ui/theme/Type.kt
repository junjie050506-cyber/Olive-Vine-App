package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Olive & Vine unified typography system matching the official brand website:
 * Plus Jakarta Sans across all screens, display headings, editorial quotes,
 * mono/numeric tags (with `tnum`), and UI copy using strictly weights 400 (Normal)
 * and 600 (SemiBold).
 */
val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal, FontStyle.Normal),
)

/**
 * Global editorial/display/serif alias mapped to Plus Jakarta Sans (matching the
 * website's global `--font-display`, `--font-serif`, `--font-editorial`, and
 * `--font-signature` tokens).
 */
val FrauncesFontFamily: FontFamily = PlusJakartaSansFontFamily

@Suppress("DEPRECATION")
private val SerenePlatformTextStyle = PlatformTextStyle(includeFontPadding = false)

private val SereneLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

val SereneTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        fontSize = 44.sp,
        lineHeight = 52.sp,
        letterSpacing = (-0.8).sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    displayMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        fontSize = 34.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.6).sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    displaySmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Normal,
        fontSize = 27.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.4).sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    headlineLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        fontSize = 26.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    headlineSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.20).sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.15).sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.10).sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.05).sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Normal,
        fontSize = 16.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.02.sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.05.sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.10.sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.10.sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.20.sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Normal,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.22.sp,
        platformStyle = SerenePlatformTextStyle,
        lineHeightStyle = SereneLineHeightStyle,
    ),
)

package com.example.languagelearning.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.sp
import com.example.languagelearning.R

/** Offline variable fonts specified by Green Learning V2 (15 October 2026). */
@OptIn(ExperimentalTextApi::class)
val Nunito = FontFamily(*listOf(400, 500, 600, 700, 800).map { weight ->
    Font(R.font.nunito, FontWeight(weight),
        variationSettings = FontVariation.Settings(FontVariation.weight(weight)))
}.toTypedArray())

@OptIn(ExperimentalTextApi::class)
val NotoSans = FontFamily(*listOf(400, 500, 600, 700, 800).map { weight ->
    Font(R.font.noto_sans_sc, FontWeight(weight),
        variationSettings = FontVariation.Settings(FontVariation.weight(weight)))
}.toTypedArray())

// Source compatibility for feature code written before the V2 font migration.
val Quicksand: FontFamily = Nunito

private fun type(size: Int, line: Int, weight: FontWeight = FontWeight.Medium) =
    TextStyle(fontFamily = Nunito, fontWeight = weight, fontSize = size.sp,
        lineHeight = line.sp, letterSpacing = 0.sp)

val StudyTypography = Typography(
    displayLarge = type(48, 60, FontWeight.ExtraBold),
    displayMedium = type(40, 52, FontWeight.ExtraBold),
    displaySmall = type(32, 42, FontWeight.ExtraBold),
    headlineLarge = type(28, 36, FontWeight.ExtraBold),
    headlineMedium = type(24, 32, FontWeight.ExtraBold),
    headlineSmall = type(22, 30, FontWeight.ExtraBold),
    titleLarge = type(20, 28, FontWeight.ExtraBold),
    titleMedium = type(18, 24, FontWeight.ExtraBold),
    titleSmall = type(16, 22, FontWeight.ExtraBold),
    bodyLarge = type(16, 24),
    bodyMedium = type(15, 22),
    bodySmall = type(13, 18),
    labelLarge = type(14, 20, FontWeight.Bold),
    labelMedium = type(13, 18, FontWeight.Bold),
    labelSmall = type(12, 17, FontWeight.Bold),
)

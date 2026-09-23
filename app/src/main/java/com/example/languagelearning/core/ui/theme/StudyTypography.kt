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

@OptIn(ExperimentalTextApi::class)
val NotoSans = FontFamily(
    Font(R.font.noto_sans, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.noto_sans, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.noto_sans, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.noto_sans, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

@OptIn(ExperimentalTextApi::class)
val Quicksand = FontFamily(
    Font(R.font.quicksand, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.quicksand, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.quicksand, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.quicksand, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    // Quicksand's maximum weight is 700; reuse it for existing ExtraBold design roles.
    Font(R.font.quicksand, FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

val StudyTypography = Typography(
    headlineLarge = TextStyle(fontFamily = Quicksand, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 40.sp, letterSpacing = (-0.28).sp),
    titleLarge = TextStyle(fontFamily = Quicksand, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, lineHeight = 28.sp),
    bodyLarge = TextStyle(fontFamily = Quicksand, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp),
    labelLarge = TextStyle(fontFamily = Quicksand, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
    labelSmall = TextStyle(fontFamily = Quicksand, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 17.sp),
)

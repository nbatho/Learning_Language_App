package com.example.languagelearning.core.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Semantic roles from Study Chinese; keep screen-specific hex values out of UI code. */
enum class StudyColor { Primary, OnPrimary, PrimaryEdge, Heading, Outline, Highlight, Background, Surface, Subtle, Text, Muted, Border, Error, Transparent }

data class StudyPalette(
    val primary: Color, val onPrimary: Color, val background: Color, val surface: Color,
    val subtle: Color, val text: Color, val muted: Color, val border: Color, val error: Color,
    val heading: Color, val outline: Color, val highlight: Color, val primaryEdge: Color,
)

val LightPalette = StudyPalette(
    Color(0xFF58CC02), Color(0xFF000437), Color.White, Color.White,
    Color.White, Color(0xFF3C3C3C), Color(0xFF4B4B4B), Color(0xFFD8DCE0), Color(0xFFB3261E),
    Color(0xFF042C60), Color(0xFFA5ED6E), Color(0xFFD7FFB8), Color(0xFF4CAE02),
)

// Semantic dark adaptation; direct comparison with the Figma dark page is still pending.
val DarkPalette = StudyPalette(
    Color(0xFF58CC02), Color(0xFF000437), Color(0xFF101B17), Color(0xFF182720),
    Color(0xFF23382F), Color(0xFFE3F0E9), Color(0xFFADBCB4), Color(0xFF40584B), Color(0xFFFFB4AB),
    Color(0xFFD9E9FF), Color(0xFF6DAD42), Color(0xFF294526), Color(0xFF4CAE02),
)

val LocalStudyPalette = staticCompositionLocalOf { LightPalette }

@Composable
fun StudyColor.resolve(): Color = with(LocalStudyPalette.current) {
    when (this@resolve) {
        StudyColor.Primary -> primary
        StudyColor.OnPrimary -> onPrimary
        StudyColor.PrimaryEdge -> primaryEdge
        StudyColor.Heading -> heading
        StudyColor.Outline -> outline
        StudyColor.Highlight -> highlight
        StudyColor.Background -> background
        StudyColor.Surface -> surface
        StudyColor.Subtle -> subtle
        StudyColor.Text -> text
        StudyColor.Muted -> muted
        StudyColor.Border -> border
        StudyColor.Error -> error
        StudyColor.Transparent -> Color.Transparent
    }
}

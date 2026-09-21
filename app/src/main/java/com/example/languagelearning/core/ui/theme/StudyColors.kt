package com.example.languagelearning.core.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Semantic roles from Study Chinese; keep screen-specific hex values out of UI code. */
enum class StudyColor { Primary, OnPrimary, Background, Surface, Subtle, Text, Muted, Border, Error, Transparent }

data class StudyPalette(
    val primary: Color, val onPrimary: Color, val background: Color, val surface: Color,
    val subtle: Color, val text: Color, val muted: Color, val border: Color, val error: Color,
)

val LightPalette = StudyPalette(
    Color(0xFF147D64), Color.White, Color(0xFFF7FAF9), Color.White,
    Color(0xFFEAF2EF), Color(0xFF172C26), Color(0xFF52675F), Color(0xFFD4E2DB), Color(0xFFB3261E),
)

// Semantic dark adaptation; direct comparison with the Figma dark page is still pending.
val DarkPalette = StudyPalette(
    Color(0xFF76D7B9), Color(0xFF00382B), Color(0xFF101B17), Color(0xFF182720),
    Color(0xFF23382F), Color(0xFFE3F0E9), Color(0xFFADBCB4), Color(0xFF40584B), Color(0xFFFFB4AB),
)

val LocalStudyPalette = staticCompositionLocalOf { LightPalette }

@Composable
fun StudyColor.resolve(): Color = with(LocalStudyPalette.current) {
    when (this@resolve) {
        StudyColor.Primary -> primary
        StudyColor.OnPrimary -> onPrimary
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

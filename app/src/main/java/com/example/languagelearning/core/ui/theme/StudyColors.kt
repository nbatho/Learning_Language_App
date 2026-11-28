package com.example.languagelearning.core.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Semantic roles from Study Chinese; keep screen-specific hex values out of UI code. */
enum class StudyColor { Primary, OnPrimary, PrimaryEdge, Heading, Outline, Highlight, Background, Surface, Subtle, Text, Muted, Border, Error, Transparent,
    Track, Blue, BlueInk, BlueTint, InputBorder, Warning, WarningTint, DangerTint, White, SuccessInk }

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


// Shared tokens in Figma's dark frames. Paper is also the fill for outlined surfaces.
private val DarkPaper = Color(0xFF131F24)
private val DarkTrack = Color(0xFF2A3C44)

val DarkPalette = StudyPalette(
    primary = Color(0xFF58CC02),
    onPrimary = Color(0xFF000437),
    background = DarkPaper,
    surface = DarkPaper,
    subtle = DarkTrack,
    text = Color(0xFFDCE6EA),
    muted = Color(0xFF9DAFB7),
    border = Color(0xFF34474F),
    error = Color(0xFFFFB4AB),
    heading = Color(0xFFF1F7FB),
    outline = Color(0xFF4E9A1F),
    highlight = Color(0xFF203B16),
    primaryEdge = Color(0xFF46A302),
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
        StudyColor.Track -> if (this === LightPalette) Color(0xFFEDF1E9) else subtle
        StudyColor.Blue -> if (this === LightPalette) Color(0xFF1CB0F6) else Color(0xFF71D0FF)
        StudyColor.BlueInk -> if (this === LightPalette) Color(0xFF096695) else Color(0xFF71D0FF)
        StudyColor.InputBorder -> if (this === LightPalette) Color(0xFF818B95) else Color(0xFF5E737C)
        StudyColor.BlueTint -> if (this === LightPalette) Color(0xFFE4F6FE) else Color(0xFF163B4C)
        StudyColor.Warning -> if (this === LightPalette) Color(0xFF8A5700) else Color(0xFFF2C66D)
        StudyColor.WarningTint -> if (this === LightPalette) Color(0xFFFFF3D6) else Color(0xFF3A3015)
        StudyColor.DangerTint -> if (this === LightPalette) Color(0xFFFBEDEC) else Color(0xFF3F2326)
        StudyColor.White -> Color.White
        StudyColor.SuccessInk -> if (this === LightPalette) Color(0xFF147D64) else Color(0xFF6FE0BE)
    }
}

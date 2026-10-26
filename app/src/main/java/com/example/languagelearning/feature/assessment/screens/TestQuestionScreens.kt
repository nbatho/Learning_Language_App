package com.example.languagelearning.feature.assessment.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes

/**
 * TEST-03 / Nghe · Câu 1 / 5 / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-7734
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun TestListeningScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.TestListening, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestListeningScreenPreview() {
    StudyChineseTheme { TestListeningScreen() }
}

/**
 * TEST-04 / Đọc · Câu 1 / 5 / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-7823
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun TestReadingScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.TestReading, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestReadingScreenPreview() {
    StudyChineseTheme { TestReadingScreen() }
}

/**
 * TEST-05 / Viết · Giới thiệu bản thân / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-7890
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun TestWritingScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.TestWriting, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestWritingScreenPreview() {
    StudyChineseTheme { TestWritingScreen() }
}

/**
 * TEST-06 / Nói · Chào và giới thiệu / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-7954
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun TestSpeakingScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.TestSpeaking, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestSpeakingScreenPreview() {
    StudyChineseTheme { TestSpeakingScreen() }
}

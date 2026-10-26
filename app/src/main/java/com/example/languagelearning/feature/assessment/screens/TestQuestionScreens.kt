package com.example.languagelearning.feature.assessment.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes

/** Nghe · Câu 1 */
@Composable
fun TestListeningScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.TestListening, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestListeningScreenPreview() {
    StudyChineseTheme { TestListeningScreen() }
}

/** Đọc · Câu 1 */
@Composable
fun TestReadingScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.TestReading, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestReadingScreenPreview() {
    StudyChineseTheme { TestReadingScreen() }
}

/** Viết · Giới thiệu bản thân */
@Composable
fun TestWritingScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.TestWriting, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestWritingScreenPreview() {
    StudyChineseTheme { TestWritingScreen() }
}

/** Nói · Chào và giới thiệu */
@Composable
fun TestSpeakingScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.TestSpeaking, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestSpeakingScreenPreview() {
    StudyChineseTheme { TestSpeakingScreen() }
}

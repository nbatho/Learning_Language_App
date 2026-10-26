package com.example.languagelearning.feature.practice.speaking

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

/**
 * PRACTICE-04 / Nói lời chào đầu tiên / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6560
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun PronunciationScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.Pronunciation, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PronunciationScreenPreview() {
    StudyChineseTheme { PronunciationScreen() }
}

enum class RecordingState { Recording, Interrupted }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Recording: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6600
 * Interrupted: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6661
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun RecordingScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: RecordingState = RecordingState.Recording,
) {
    V2Screen(if (state == RecordingState.Recording) PracticeRoutes.RecordingRecording else PracticeRoutes.RecordingInterrupted, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RecordingScreenRecordingPreview() {
    StudyChineseTheme { RecordingScreen(state = RecordingState.Recording) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RecordingScreenInterruptedPreview() {
    StudyChineseTheme { RecordingScreen(state = RecordingState.Interrupted) }
}

/**
 * PRACTICE-06 / Nghe lại trước khi gửi / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6661
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun RecordingPreviewScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.RecordingPreview, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RecordingPreviewScreenPreview() {
    StudyChineseTheme { RecordingPreviewScreen() }
}

/**
 * PRACTICE-09 / Talk about your day / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6835
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun SpeakingPracticeScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.SpeakingPractice, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SpeakingPracticeScreenPreview() {
    StudyChineseTheme { SpeakingPracticeScreen() }
}

/**
 * PRACTICE-13 / Micro chưa được cho phép / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6905
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun MicrophonePermissionScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.MicrophonePermission, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun MicrophonePermissionScreenPreview() {
    StudyChineseTheme { MicrophonePermissionScreen() }
}

/**
 * PRACTICE-15 / Luyện thêm, nói rõ hơn / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6969
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun PronunciationResultScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.PronunciationResult, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PronunciationResultScreenPreview() {
    StudyChineseTheme { PronunciationResultScreen() }
}

/**
 * PRACTICE-16 / Chưa phân tích được / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-7049
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun AnalysisErrorScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.AnalysisError, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun AnalysisErrorScreenPreview() {
    StudyChineseTheme { AnalysisErrorScreen() }
}

/**
 * PRACTICE-17 / Tự nhìn lại bài luyện / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-7085
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun SelfAssessmentScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.SelfAssessment, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SelfAssessmentScreenPreview() {
    StudyChineseTheme { SelfAssessmentScreen() }
}

/**
 * PRACTICE-19 / Đã tự luyện / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-7166
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun PracticeSavedScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.PracticeSaved, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PracticeSavedScreenPreview() {
    StudyChineseTheme { PracticeSavedScreen() }
}

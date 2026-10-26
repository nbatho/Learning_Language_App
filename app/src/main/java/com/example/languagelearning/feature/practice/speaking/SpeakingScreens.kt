package com.example.languagelearning.feature.practice.speaking

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

/** Nói lời chào đầu tiên */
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

/** Hiển thị trạng thái ghi âm hoặc bản ghi bị gián đoạn. */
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

/** Nghe lại trước khi gửi */
@Composable
fun RecordingPreviewScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.RecordingPreview, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RecordingPreviewScreenPreview() {
    StudyChineseTheme { RecordingPreviewScreen() }
}

/** Talk about your day */
@Composable
fun SpeakingPracticeScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.SpeakingPractice, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SpeakingPracticeScreenPreview() {
    StudyChineseTheme { SpeakingPracticeScreen() }
}

/** Micro chưa được cho phép */
@Composable
fun MicrophonePermissionScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.MicrophonePermission, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun MicrophonePermissionScreenPreview() {
    StudyChineseTheme { MicrophonePermissionScreen() }
}

/** Luyện thêm, nói rõ hơn */
@Composable
fun PronunciationResultScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.PronunciationResult, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PronunciationResultScreenPreview() {
    StudyChineseTheme { PronunciationResultScreen() }
}

/** Chưa phân tích được */
@Composable
fun AnalysisErrorScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.AnalysisError, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun AnalysisErrorScreenPreview() {
    StudyChineseTheme { AnalysisErrorScreen() }
}

/** Tự nhìn lại bài luyện */
@Composable
fun SelfAssessmentScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.SelfAssessment, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SelfAssessmentScreenPreview() {
    StudyChineseTheme { SelfAssessmentScreen() }
}

/** Đã tự luyện */
@Composable
fun PracticeSavedScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.PracticeSaved, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PracticeSavedScreenPreview() {
    StudyChineseTheme { PracticeSavedScreen() }
}

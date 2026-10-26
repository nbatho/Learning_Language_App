package com.example.languagelearning.feature.assessment.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes

enum class RecordingUploadState { Uploading, Incomplete }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Uploading: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-8026
 * Incomplete: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-8296
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun RecordingUploadScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: RecordingUploadState = RecordingUploadState.Uploading,
) {
    V2Screen(if (state == RecordingUploadState.Uploading) AssessmentRoutes.RecordingUploadUploading else AssessmentRoutes.RecordingUploadIncomplete, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RecordingUploadScreenUploadingPreview() {
    StudyChineseTheme { RecordingUploadScreen(state = RecordingUploadState.Uploading) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RecordingUploadScreenIncompletePreview() {
    StudyChineseTheme { RecordingUploadScreen(state = RecordingUploadState.Incomplete) }
}

/**
 * TEST-08 / Sẵn sàng nộp bài / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-8068
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun SubmitTestScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.SubmitTest, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SubmitTestScreenPreview() {
    StudyChineseTheme { SubmitTestScreen() }
}

/**
 * TEST-11 / Mất kết nối / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-8242
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun TestOfflineScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.TestOffline, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestOfflineScreenPreview() {
    StudyChineseTheme { TestOfflineScreen() }
}

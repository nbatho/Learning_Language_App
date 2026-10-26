package com.example.languagelearning.feature.assessment.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes

enum class RecordingUploadState { Uploading, Incomplete }

/** Hiển thị tiến trình tải bản ghi và trạng thái chưa hoàn tất. */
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

/** Sẵn sàng nộp bài */
@Composable
fun SubmitTestScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.SubmitTest, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SubmitTestScreenPreview() {
    StudyChineseTheme { SubmitTestScreen() }
}

/** Mất kết nối */
@Composable
fun TestOfflineScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.TestOffline, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestOfflineScreenPreview() {
    StudyChineseTheme { TestOfflineScreen() }
}

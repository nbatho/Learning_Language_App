package com.example.languagelearning.feature.assessment.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes

enum class TestResultState { Pending, Complete }

/** Hiển thị kết quả đang chờ chấm hoặc đã chấm đầy đủ. */
@Composable
fun TestResultScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: TestResultState = TestResultState.Pending,
) {
    V2Screen(if (state == TestResultState.Pending) AssessmentRoutes.TestResultPending else AssessmentRoutes.TestResultComplete, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestResultScreenPendingPreview() {
    StudyChineseTheme { TestResultScreen(state = TestResultState.Pending) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestResultScreenCompletePreview() {
    StudyChineseTheme { TestResultScreen(state = TestResultState.Complete) }
}

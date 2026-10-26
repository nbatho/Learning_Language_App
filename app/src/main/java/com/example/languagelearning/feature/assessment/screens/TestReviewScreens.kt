package com.example.languagelearning.feature.assessment.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes

/** Tiêu chí chấm */
@Composable
fun ScoringCriteriaScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.ScoringCriteria, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ScoringCriteriaScreenPreview() {
    StudyChineseTheme { ScoringCriteriaScreen() }
}

/** Yêu cầu xem lại */
@Composable
fun RequestReviewScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.RequestReview, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RequestReviewScreenPreview() {
    StudyChineseTheme { RequestReviewScreen() }
}

/** Đã gửi yêu cầu */
@Composable
fun ReviewRequestedScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.ReviewRequested, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ReviewRequestedScreenPreview() {
    StudyChineseTheme { ReviewRequestedScreen() }
}

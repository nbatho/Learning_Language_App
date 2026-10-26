package com.example.languagelearning.feature.assessment.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes

/**
 * TEST-10 / Tiêu chí chấm / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-8175
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun ScoringCriteriaScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.ScoringCriteria, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ScoringCriteriaScreenPreview() {
    StudyChineseTheme { ScoringCriteriaScreen() }
}

/**
 * TEST-14 / Yêu cầu xem lại / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-8411
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun RequestReviewScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.RequestReview, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RequestReviewScreenPreview() {
    StudyChineseTheme { RequestReviewScreen() }
}

/**
 * TEST-15 / Đã gửi yêu cầu / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-8464
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun ReviewRequestedScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.ReviewRequested, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ReviewRequestedScreenPreview() {
    StudyChineseTheme { ReviewRequestedScreen() }
}

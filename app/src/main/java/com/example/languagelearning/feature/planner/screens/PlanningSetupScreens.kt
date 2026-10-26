package com.example.languagelearning.feature.planner.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.planner.navigation.PlannerRoutes

/** Mục tiêu học tập */
@Composable
fun LearningGoalScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PlannerRoutes.LearningGoal, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LearningGoalScreenPreview() {
    StudyChineseTheme { LearningGoalScreen() }
}

/** Khi nào bạn rảnh? */
@Composable
fun AvailabilityScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PlannerRoutes.Availability, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun AvailabilityScreenPreview() {
    StudyChineseTheme { AvailabilityScreen() }
}

/** Lịch dành cho bạn */
@Composable
fun SuggestedScheduleScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PlannerRoutes.SuggestedSchedule, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SuggestedScheduleScreenPreview() {
    StudyChineseTheme { SuggestedScheduleScreen() }
}

/** Lịch hiện tại chưa đủ */
@Composable
fun InsufficientTimeScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PlannerRoutes.InsufficientTime, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun InsufficientTimeScreenPreview() {
    StudyChineseTheme { InsufficientTimeScreen() }
}

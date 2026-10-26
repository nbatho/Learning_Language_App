package com.example.languagelearning.feature.planner.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.planner.navigation.PlannerRoutes

/**
 * PLAN-02 / Mục tiêu học tập / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8250
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun LearningGoalScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PlannerRoutes.LearningGoal, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LearningGoalScreenPreview() {
    StudyChineseTheme { LearningGoalScreen() }
}

/**
 * PLAN-03 / Khi nào bạn rảnh? / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8296
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun AvailabilityScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PlannerRoutes.Availability, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun AvailabilityScreenPreview() {
    StudyChineseTheme { AvailabilityScreen() }
}

/**
 * PLAN-04 / Lịch dành cho bạn / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8379
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun SuggestedScheduleScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PlannerRoutes.SuggestedSchedule, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SuggestedScheduleScreenPreview() {
    StudyChineseTheme { SuggestedScheduleScreen() }
}

/**
 * PLAN-06 / Lịch hiện tại chưa đủ / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8557
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun InsufficientTimeScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PlannerRoutes.InsufficientTime, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun InsufficientTimeScreenPreview() {
    StudyChineseTheme { InsufficientTimeScreen() }
}

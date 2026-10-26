package com.example.languagelearning.feature.state.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.state.navigation.StateRoutes

/**
 * STATE-01 / Đang tải khóa học / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5586
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun LoadingCoursesScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(StateRoutes.LoadingCourses, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LoadingCoursesScreenPreview() {
    StudyChineseTheme { LoadingCoursesScreen() }
}

/**
 * STATE-02 / Chưa có thẻ ôn / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5643
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun EmptyReviewScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(StateRoutes.EmptyReview, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EmptyReviewScreenPreview() {
    StudyChineseTheme { EmptyReviewScreen() }
}

enum class FailedRequest { Load, Send }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Load: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5698
 * Send: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5816
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun RequestErrorScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: FailedRequest = FailedRequest.Load,
) {
    V2Screen(if (state == FailedRequest.Load) StateRoutes.RequestErrorLoad else StateRoutes.RequestErrorSend, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RequestErrorScreenLoadPreview() {
    StudyChineseTheme { RequestErrorScreen(state = FailedRequest.Load) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RequestErrorScreenSendPreview() {
    StudyChineseTheme { RequestErrorScreen(state = FailedRequest.Send) }
}

/**
 * STATE-04 / Bạn đang ngoại tuyến / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5732
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun OfflineScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(StateRoutes.Offline, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun OfflineScreenPreview() {
    StudyChineseTheme { OfflineScreen() }
}

enum class ConflictTarget { Card, Plan }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Card: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5845
 * Plan: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5876
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun ConflictScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: ConflictTarget = ConflictTarget.Card,
) {
    V2Screen(if (state == ConflictTarget.Card) StateRoutes.ConflictCard else StateRoutes.ConflictPlan, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ConflictScreenCardPreview() {
    StudyChineseTheme { ConflictScreen(state = ConflictTarget.Card) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ConflictScreenPlanPreview() {
    StudyChineseTheme { ConflictScreen(state = ConflictTarget.Plan) }
}

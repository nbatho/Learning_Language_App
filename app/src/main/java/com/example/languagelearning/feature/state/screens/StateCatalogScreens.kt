package com.example.languagelearning.feature.state.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.state.navigation.StateRoutes

/** Đang tải khóa học */
@Composable
fun LoadingCoursesScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(StateRoutes.LoadingCourses, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LoadingCoursesScreenPreview() {
    StudyChineseTheme { LoadingCoursesScreen() }
}

/** Chưa có thẻ ôn */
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

/** Hiển thị lỗi tải hoặc gửi dữ liệu. */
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

/** Bạn đang ngoại tuyến */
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

/** Thông báo dữ liệu đã thay đổi và cần đồng bộ lại. */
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

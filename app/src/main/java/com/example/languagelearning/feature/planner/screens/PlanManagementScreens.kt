package com.example.languagelearning.feature.planner.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.planner.navigation.PlannerRoutes

/** Dời buổi đã bỏ lỡ */
@Composable
fun RescheduleScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PlannerRoutes.Reschedule, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RescheduleScreenPreview() {
    StudyChineseTheme { RescheduleScreen() }
}

enum class PausePlanState { Confirmation, Paused }

/** Xác nhận tạm dừng kế hoạch và hiển thị kết quả xử lý. */
@Composable
fun PausePlanScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: PausePlanState = PausePlanState.Confirmation,
) {
    V2Screen(if (state == PausePlanState.Confirmation) PlannerRoutes.PausePlanConfirmation else PlannerRoutes.PausePlanPaused, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PausePlanScreenConfirmationPreview() {
    StudyChineseTheme { PausePlanScreen(state = PausePlanState.Confirmation) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PausePlanScreenPausedPreview() {
    StudyChineseTheme { PausePlanScreen(state = PausePlanState.Paused) }
}

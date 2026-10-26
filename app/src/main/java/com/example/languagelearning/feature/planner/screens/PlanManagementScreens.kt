package com.example.languagelearning.feature.planner.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.planner.navigation.PlannerRoutes

/**
 * PLAN-07 / Dời buổi đã bỏ lỡ / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8632
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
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

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Confirmation: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8690
 * Paused: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8720
 * TO-DO: Supply real feature state when the data layer is connected.
 */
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

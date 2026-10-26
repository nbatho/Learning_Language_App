package com.example.languagelearning.feature.planner.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.planner.navigation.PlannerRoutes

/**
 * PLAN-01 / Học theo nhịp của bạn / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8166
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun PlannerHomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PlannerRoutes.PlannerHome, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PlannerHomeScreenPreview() {
    StudyChineseTheme { PlannerHomeScreen() }
}

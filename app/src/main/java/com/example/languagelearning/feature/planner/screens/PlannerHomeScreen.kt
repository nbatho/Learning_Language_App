package com.example.languagelearning.feature.planner.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.planner.navigation.PlannerRoutes

/** Học theo nhịp của bạn */
@Composable
fun PlannerHomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PlannerRoutes.PlannerHome, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PlannerHomeScreenPreview() {
    StudyChineseTheme { PlannerHomeScreen() }
}

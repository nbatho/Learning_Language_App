package com.example.languagelearning.feature.assessment.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes

/**
 * TEST-17 / Kết quả kiểm tra tuần / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-8548
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun WeeklyTestResultScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AssessmentRoutes.WeeklyTestResult, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun WeeklyTestResultScreenPreview() {
    StudyChineseTheme { WeeklyTestResultScreen() }
}

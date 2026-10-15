package com.example.languagelearning.feature.state.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

/**
 * STATE-01 / Đang tải khóa học / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5586
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun LoadingCoursesScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen("STATE-01", actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LoadingCoursesScreenPreview() {
    StudyChineseTheme { LoadingCoursesScreen() }
}

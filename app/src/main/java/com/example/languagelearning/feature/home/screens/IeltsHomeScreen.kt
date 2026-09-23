package com.example.languagelearning.feature.home.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.feature.home.components.TodayOverview

/** Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-68 */
@Composable
fun IeltsHomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    TodayOverview(ielts = true, actions = actions)
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun IeltsHomeScreenPreview() {
    StudyChineseTheme { IeltsHomeScreen() }
}

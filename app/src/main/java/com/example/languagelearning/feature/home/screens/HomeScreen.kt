package com.example.languagelearning.feature.home.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.home.navigation.HomeRoutes

/** Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=287-4820 */
@Composable
fun HomeScreen(actions: ScreenActions = ScreenActions.Preview, ielts: Boolean = false) {
    V2Screen(if (ielts) HomeRoutes.HomeIelts else HomeRoutes.Home, actions)
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeScreenPreview() {
    StudyChineseTheme { HomeScreen() }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeScreenIeltsPreview() {
    StudyChineseTheme { HomeScreen(ielts = true) }
}

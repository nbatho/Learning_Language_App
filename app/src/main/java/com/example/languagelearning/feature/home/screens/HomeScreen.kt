package com.example.languagelearning.feature.home.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme

/** Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=287-4820 */
@Composable
fun HomeScreen(actions: ScreenActions = ScreenActions.Preview, ielts: Boolean = false) {
    V2Screen(if (ielts) "HOME-02" else "HOME-01", actions)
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

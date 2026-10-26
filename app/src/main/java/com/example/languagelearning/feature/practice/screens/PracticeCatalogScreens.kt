package com.example.languagelearning.feature.practice.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

/**
 * PRACTICE-01 / Luyện theo cách bạn thích / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6287
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun PracticeHomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.PracticeHome, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PracticeHomeScreenPreview() {
    StudyChineseTheme { PracticeHomeScreen() }
}

/** Figma PRACTICE-07, report 1.6. Writing and self-practice Speaking are separate. */
@Composable
fun IeltsPracticeScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.IeltsPractice, actions)
}

/**
 * PRACTICE-02 / Từ vựng · Chào hỏi / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6404
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun TopicVocabularyScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.TopicVocabulary, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TopicVocabularyScreenPreview() {
    StudyChineseTheme { TopicVocabularyScreen() }
}

/**
 * PRACTICE-03 / Ngữ pháp theo mức / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6499
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun GrammarLevelsScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.GrammarLevels, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GrammarLevelsScreenPreview() {
    StudyChineseTheme { GrammarLevelsScreen() }
}

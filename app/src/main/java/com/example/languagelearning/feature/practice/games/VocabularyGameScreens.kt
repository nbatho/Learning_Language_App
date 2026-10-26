package com.example.languagelearning.feature.practice.games

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

/**
 * PRACTICE-10 / Chơi cùng từ vựng / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=272-3419
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun VocabularyGamesScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.VocabularyGames, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun VocabularyGamesScreenPreview() {
    StudyChineseTheme { VocabularyGamesScreen() }
}

/**
 * PRACTICE-11 / Tìm cặp phù hợp / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=272-3583
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun MatchingGameScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.MatchingGame, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun MatchingGameScreenPreview() {
    StudyChineseTheme { MatchingGameScreen() }
}

/**
 * PRACTICE-12 / Chọn thật nhanh / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=272-3650
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun QuickChoiceGameScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.QuickChoiceGame, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun QuickChoiceGameScreenPreview() {
    StudyChineseTheme { QuickChoiceGameScreen() }
}

/**
 * PRACTICE-18 / Chơi vui, nhớ lâu / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=272-3704
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun GameResultScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.GameResult, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GameResultScreenPreview() {
    StudyChineseTheme { GameResultScreen() }
}

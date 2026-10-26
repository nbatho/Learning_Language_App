package com.example.languagelearning.feature.practice.games

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

/** Chơi cùng từ vựng */
@Composable
fun VocabularyGamesScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.VocabularyGames, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun VocabularyGamesScreenPreview() {
    StudyChineseTheme { VocabularyGamesScreen() }
}

/** Tìm cặp phù hợp */
@Composable
fun MatchingGameScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.MatchingGame, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun MatchingGameScreenPreview() {
    StudyChineseTheme { MatchingGameScreen() }
}

/** Chọn thật nhanh */
@Composable
fun QuickChoiceGameScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.QuickChoiceGame, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun QuickChoiceGameScreenPreview() {
    StudyChineseTheme { QuickChoiceGameScreen() }
}

/** Chơi vui, nhớ lâu */
@Composable
fun GameResultScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.GameResult, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GameResultScreenPreview() {
    StudyChineseTheme { GameResultScreen() }
}

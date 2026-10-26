package com.example.languagelearning.feature.practice.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

/** Luyện theo cách bạn thích */
@Composable
fun PracticeHomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.PracticeHome, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PracticeHomeScreenPreview() {
    StudyChineseTheme { PracticeHomeScreen() }
}


@Composable
fun IeltsPracticeScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.IeltsPractice, actions)
}

/** Từ vựng · Chào hỏi */
@Composable
fun TopicVocabularyScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.TopicVocabulary, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TopicVocabularyScreenPreview() {
    StudyChineseTheme { TopicVocabularyScreen() }
}

/** Ngữ pháp theo mức */
@Composable
fun GrammarLevelsScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(PracticeRoutes.GrammarLevels, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GrammarLevelsScreenPreview() {
    StudyChineseTheme { GrammarLevelsScreen() }
}

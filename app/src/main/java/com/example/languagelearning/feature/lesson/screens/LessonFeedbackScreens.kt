package com.example.languagelearning.feature.lesson.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes

/**
 * LESSON-05 / Bạn đã làm tốt! / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=288-5074
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun LessonResultScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.LessonResult, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LessonResultScreenPreview() {
    StudyChineseTheme { LessonResultScreen() }
}

/**
 * LESSON-06 / Hiểu thêm một chút / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=288-5125
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun GrammarExplanationScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.GrammarExplanation, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GrammarExplanationScreenPreview() {
    StudyChineseTheme { GrammarExplanationScreen() }
}

/**
 * LESSON-09 / Tạm rời bài học? / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=288-5379
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun LeaveLessonScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.LeaveLesson, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LeaveLessonScreenPreview() {
    StudyChineseTheme { LeaveLessonScreen() }
}

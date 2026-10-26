package com.example.languagelearning.feature.lesson.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes

/**
 * LESSON-01 / Lộ trình của bạn / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=288-4693
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun LessonRoadmapScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.LessonRoadmap, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LessonRoadmapScreenPreview() {
    StudyChineseTheme { LessonRoadmapScreen() }
}

/**
 * LESSON-02 / Chào hỏi mỗi ngày / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=288-4796
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun LessonOverviewScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.LessonOverview, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LessonOverviewScreenPreview() {
    StudyChineseTheme { LessonOverviewScreen() }
}

/**
 * LESSON-07 / Everyday conversations / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=288-5207
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun EnglishLessonScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.EnglishLesson, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EnglishLessonScreenPreview() {
    StudyChineseTheme { EnglishLessonScreen() }
}

/**
 * LESSON-08 / Học tiếp mỗi ngày / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=288-5292
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun NextLessonsScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.NextLessons, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun NextLessonsScreenPreview() {
    StudyChineseTheme { NextLessonsScreen() }
}

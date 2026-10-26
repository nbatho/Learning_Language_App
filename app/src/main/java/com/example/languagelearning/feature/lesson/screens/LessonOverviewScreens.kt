package com.example.languagelearning.feature.lesson.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes

/** Lộ trình của bạn */
@Composable
fun LessonRoadmapScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.LessonRoadmap, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LessonRoadmapScreenPreview() {
    StudyChineseTheme { LessonRoadmapScreen() }
}

/** Chào hỏi mỗi ngày */
@Composable
fun LessonOverviewScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.LessonOverview, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LessonOverviewScreenPreview() {
    StudyChineseTheme { LessonOverviewScreen() }
}

/** Everyday conversations */
@Composable
fun EnglishLessonScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.EnglishLesson, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EnglishLessonScreenPreview() {
    StudyChineseTheme { EnglishLessonScreen() }
}

/** Học tiếp mỗi ngày */
@Composable
fun NextLessonsScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.NextLessons, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun NextLessonsScreenPreview() {
    StudyChineseTheme { NextLessonsScreen() }
}

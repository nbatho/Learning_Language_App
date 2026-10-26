package com.example.languagelearning.feature.lesson.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes

/** Bạn đã làm tốt! */
@Composable
fun LessonResultScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.LessonResult, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LessonResultScreenPreview() {
    StudyChineseTheme { LessonResultScreen() }
}

/** Hiểu thêm một chút */
@Composable
fun GrammarExplanationScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.GrammarExplanation, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GrammarExplanationScreenPreview() {
    StudyChineseTheme { GrammarExplanationScreen() }
}

/** Tạm rời bài học? */
@Composable
fun LeaveLessonScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.LeaveLesson, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LeaveLessonScreenPreview() {
    StudyChineseTheme { LeaveLessonScreen() }
}

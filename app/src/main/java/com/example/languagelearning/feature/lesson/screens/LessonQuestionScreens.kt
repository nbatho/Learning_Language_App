package com.example.languagelearning.feature.lesson.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes

enum class ListeningAnswerState { Unselected, Selected }

/** Hiển thị câu hỏi nghe và đáp án đang chọn. */
@Composable
fun ListeningQuestionScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: ListeningAnswerState = ListeningAnswerState.Unselected,
) {
    V2Screen(if (state == ListeningAnswerState.Unselected) LessonRoutes.ListeningQuestionUnselected else LessonRoutes.ListeningQuestionSelected, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ListeningQuestionScreenUnselectedPreview() {
    StudyChineseTheme { ListeningQuestionScreen(state = ListeningAnswerState.Unselected) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ListeningQuestionScreenSelectedPreview() {
    StudyChineseTheme { ListeningQuestionScreen(state = ListeningAnswerState.Selected) }
}

/** Complete the notes */
@Composable
fun NoteCompletionScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.NoteCompletion, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun NoteCompletionScreenPreview() {
    StudyChineseTheme { NoteCompletionScreen() }
}

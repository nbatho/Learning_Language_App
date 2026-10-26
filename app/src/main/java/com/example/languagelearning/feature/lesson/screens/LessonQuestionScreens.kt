package com.example.languagelearning.feature.lesson.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes

enum class ListeningAnswerState { Unselected, Selected }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Unselected: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=288-4900
 * Selected: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=288-4984
 * TO-DO: Supply real feature state when the data layer is connected.
 */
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

/**
 * LESSON-10 / Complete the notes / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=288-5411
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun NoteCompletionScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LessonRoutes.NoteCompletion, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun NoteCompletionScreenPreview() {
    StudyChineseTheme { NoteCompletionScreen() }
}

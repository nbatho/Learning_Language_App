package com.example.languagelearning.feature.lesson.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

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
    V2Screen(if (state == ListeningAnswerState.Unselected) "LESSON-03" else "LESSON-04", actions)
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

package com.example.languagelearning.feature.lesson.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

enum class ListeningAnswerState { Unselected, Selected }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Unselected: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14943
 * Selected: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14958
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun ListeningQuestionScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: ListeningAnswerState = ListeningAnswerState.Unselected,
) {
    val isUnselected = state == ListeningAnswerState.Unselected
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(if (isUnselected) R.string.lesson_03_001 else R.string.lesson_04_001), onClick = { actions.perform(if (isUnselected) "LESSON-03:CTA" else "LESSON-04:CTA") }, background = if (isUnselected) StudyColor.Subtle else StudyColor.Primary, foreground = if (isUnselected) StudyColor.Muted else StudyColor.OnPrimary)
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(if (isUnselected) R.string.lesson_03_002 else R.string.lesson_04_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isUnselected) R.string.lesson_03_003 else R.string.lesson_04_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(if (isUnselected) R.string.lesson_03_004 else R.string.lesson_04_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 12, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(if (isUnselected) R.string.lesson_03_005 else R.string.lesson_04_005), modifier = Modifier.fillMaxWidth(), size = 14, lineHeight = 20, weight = FontWeight.SemiBold)
            StudyAudio(onPlay = { actions.perform(if (isUnselected) "LESSON-03:play_audio" else "LESSON-04:play_audio") })
            StudyText(stringResource(if (isUnselected) R.string.lesson_03_006 else R.string.lesson_04_006), modifier = Modifier.fillMaxWidth())
            StudyText(stringResource(if (isUnselected) R.string.lesson_03_007 else R.string.lesson_04_007), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
        }
        when (state) {
            ListeningAnswerState.Unselected -> {
                StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, border = StudyColor.Muted, onClick = { actions.navigate("LESSON-04") }) {
                    StudyText(stringResource(R.string.lesson_03_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.lesson_03_009), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                }
                StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, border = StudyColor.Muted, onClick = { actions.navigate("LESSON-04") }) {
                    StudyText(stringResource(R.string.lesson_03_010), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.lesson_03_011), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                }
                StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, border = StudyColor.Muted, onClick = { actions.navigate("LESSON-04") }) {
                    StudyText(stringResource(R.string.lesson_03_012), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.lesson_03_013), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                }
                StudyButton(stringResource(R.string.lesson_03_014), onClick = { actions.navigate("LESSON-09") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
            }
            ListeningAnswerState.Selected -> {
                StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, border = StudyColor.Primary, onClick = { actions.perform("LESSON-04:Form/Choice") }) {
                    StudyText(stringResource(R.string.lesson_04_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium)
                    StudyText(stringResource(R.string.lesson_04_009), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                }
                StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, border = StudyColor.Muted, onClick = { actions.perform("LESSON-04:Form/Choice") }) {
                    StudyText(stringResource(R.string.lesson_04_010), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.lesson_04_011), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                }
                StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, border = StudyColor.Muted, onClick = { actions.perform("LESSON-04:Form/Choice") }) {
                    StudyText(stringResource(R.string.lesson_04_012), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.lesson_04_013), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                }
                StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
                    StudyText(stringResource(R.string.lesson_04_014), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium)
                    StudyText(stringResource(R.string.lesson_04_015), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.lesson_04_016), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
            }
        }
    }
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

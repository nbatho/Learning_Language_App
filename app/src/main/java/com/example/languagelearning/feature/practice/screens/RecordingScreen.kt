package com.example.languagelearning.feature.practice.screens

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

enum class RecordingState { Recording, Interrupted }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Recording: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-16148
 * Interrupted: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-16265
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun RecordingScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: RecordingState = RecordingState.Recording,
) {
    val isRecording = state == RecordingState.Recording
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(if (isRecording) R.string.practice_05_001 else R.string.practice_14_001), onClick = { actions.navigate(if (isRecording) "PRACTICE-06" else "PRACTICE-05") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(if (isRecording) R.string.practice_05_002 else R.string.practice_14_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isRecording) R.string.practice_05_003 else R.string.practice_14_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(if (isRecording) R.string.practice_05_004 else R.string.practice_14_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 12, gap = if (isRecording) 12 else 8, horizontalPadding = if (isRecording) 24 else 16, verticalPadding = if (isRecording) 24 else 16) {
            StudyText(stringResource(if (isRecording) R.string.practice_05_005 else R.string.practice_14_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium)
            StudyText(stringResource(if (isRecording) R.string.practice_05_006 else R.string.practice_14_006), modifier = Modifier.fillMaxWidth(), size = if (isRecording) 28 else 20, lineHeight = if (isRecording) 35 else 28, weight = if (isRecording) FontWeight.Bold else FontWeight.SemiBold)
            when (state) {
                RecordingState.Recording -> {
                    StudyText(stringResource(R.string.practice_05_007), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.practice_05_008), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
                RecordingState.Interrupted -> {
                    StudyText(stringResource(R.string.practice_14_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
            }
        }
        StudyButton(stringResource(if (isRecording) R.string.practice_05_009 else R.string.practice_14_008), onClick = { actions.navigate(if (isRecording) "PRACTICE-14" else "PRACTICE-06") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RecordingScreenRecordingPreview() {
    StudyChineseTheme { RecordingScreen(state = RecordingState.Recording) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RecordingScreenInterruptedPreview() {
    StudyChineseTheme { RecordingScreen(state = RecordingState.Interrupted) }
}

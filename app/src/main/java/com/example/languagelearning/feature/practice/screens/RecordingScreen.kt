package com.example.languagelearning.feature.practice.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import com.example.languagelearning.core.ui.v2.V2Screen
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
 * Recording: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6600
 * Interrupted: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6661
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun RecordingScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: RecordingState = RecordingState.Recording,
) {
    V2Screen(if (state == RecordingState.Recording) "PRACTICE-05" else "PRACTICE-14", actions)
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

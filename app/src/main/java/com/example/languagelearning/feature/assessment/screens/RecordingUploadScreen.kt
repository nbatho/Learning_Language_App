package com.example.languagelearning.feature.assessment.screens

import com.example.languagelearning.core.ui.v2.V2Screen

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

enum class RecordingUploadState { Uploading, Incomplete }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Uploading: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-8026
 * Incomplete: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-8296
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun RecordingUploadScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: RecordingUploadState = RecordingUploadState.Uploading,
) {
    V2Screen(if (state == RecordingUploadState.Uploading) "TEST-07" else "TEST-12", actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RecordingUploadScreenUploadingPreview() {
    StudyChineseTheme { RecordingUploadScreen(state = RecordingUploadState.Uploading) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RecordingUploadScreenIncompletePreview() {
    StudyChineseTheme { RecordingUploadScreen(state = RecordingUploadState.Incomplete) }
}

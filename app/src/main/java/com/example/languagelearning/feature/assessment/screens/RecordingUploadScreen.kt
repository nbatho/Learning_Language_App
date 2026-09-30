package com.example.languagelearning.feature.assessment.screens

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
 * Uploading: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-16685
 * Incomplete: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-16747
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun RecordingUploadScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: RecordingUploadState = RecordingUploadState.Uploading,
) {
    val isUploading = state == RecordingUploadState.Uploading
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (state) {
                RecordingUploadState.Uploading -> {
                    StudyButton(stringResource(R.string.test_07_001), onClick = { actions.perform("TEST-07:CTA") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
                }
                RecordingUploadState.Incomplete -> {
                    StudyButton(stringResource(R.string.test_12_001), onClick = { actions.navigate("TEST-07") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
                }
            }
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(if (isUploading) R.string.test_07_002 else R.string.test_12_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isUploading) R.string.test_07_003 else R.string.test_12_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(if (isUploading) R.string.test_07_004 else R.string.test_12_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 12, gap = if (isUploading) 12 else 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(if (isUploading) R.string.test_07_005 else R.string.test_12_005), modifier = Modifier.fillMaxWidth(), size = if (isUploading) 14 else 12, lineHeight = if (isUploading) 20 else 16, weight = if (isUploading) FontWeight.SemiBold else FontWeight.Medium)
            when (state) {
                RecordingUploadState.Uploading -> {
                    StudyProgress(0.64f)
                    StudyText(stringResource(R.string.test_07_006), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
                }
                RecordingUploadState.Incomplete -> {
                    StudyText(stringResource(R.string.test_12_006), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.test_12_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
            }
        }
        when (state) {
            RecordingUploadState.Uploading -> {
                StudyButton(stringResource(R.string.test_07_007), onClick = { actions.navigate("TEST-08") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
                StudyButton(stringResource(R.string.test_07_008), onClick = { actions.navigate("TEST-12") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
            }
            RecordingUploadState.Incomplete -> {

            }
        }
    }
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

package com.example.languagelearning.feature.profile.screens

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
import com.example.languagelearning.feature.profile.ProfileUiState

enum class ClearLocalDataState { Confirmation, Complete }

/**
 * Shared layout for runtime and Preview/catalog states.
 * Confirmation: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17883
 * Complete: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17895
 * The app supplies live feature state; Preview/catalog selects sample states.
 */
@Composable
fun ClearLocalDataScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: ClearLocalDataState = ClearLocalDataState.Confirmation,
    form: ProfileUiState = ProfileUiState(), onClear: () -> Unit = { actions.perform("PROFILE-08:CTA") },
) {
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (state) {
                ClearLocalDataState.Confirmation -> {
                    StudyButton(if (form.busy) "Đang xóa…" else stringResource(R.string.profile_08_001), onClick = onClear, enabled = !form.busy)
                }
                ClearLocalDataState.Complete -> {
                    StudyButton(stringResource(R.string.profile_09_001), onClick = { actions.navigate("PROFILE-01") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
                }
            }
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        OperationStatus(form.error, form.message)
        when (state) {
            ClearLocalDataState.Confirmation -> {
                StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
                    StudyText(stringResource(R.string.profile_08_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.profile_08_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
                    StudyText(stringResource(R.string.profile_08_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
                StudyPanel(color = StudyColor.Surface, radius = 24, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
                    StudyText(stringResource(R.string.profile_08_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText("${form.data.writingSessions} lượt luyện viết · ${form.data.files} tệp", modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.profile_08_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
                StudyButton(stringResource(R.string.profile_08_008), onClick = { actions.navigate("PROFILE-05") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
            }
            ClearLocalDataState.Complete -> {
                StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0) {
                    StudyText(stringResource(R.string.profile_09_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.profile_09_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
                    StudyText(stringResource(R.string.profile_09_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
                StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
                    StudyText(stringResource(R.string.profile_09_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium)
                    StudyText(stringResource(R.string.profile_09_006), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.profile_09_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ClearLocalDataScreenConfirmationPreview() {
    StudyChineseTheme { ClearLocalDataScreen(state = ClearLocalDataState.Confirmation) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ClearLocalDataScreenCompletePreview() {
    StudyChineseTheme { ClearLocalDataScreen(state = ClearLocalDataState.Complete) }
}

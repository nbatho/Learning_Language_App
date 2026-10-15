package com.example.languagelearning.feature.profile.screens

import com.example.languagelearning.core.ui.v2.*

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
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
 * Confirmation: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-9126
 * Complete: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-9085
 * The app supplies live feature state; Preview/catalog selects sample states.
 */
@Composable
fun ClearLocalDataScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: ClearLocalDataState = ClearLocalDataState.Confirmation,
    form: ProfileUiState = ProfileUiState(), onClear: () -> Unit = { actions.perform("PROFILE-08:CTA") },
) {
    V2Screen(if (state == ClearLocalDataState.Complete) "PROFILE-09" else "PROFILE-08", actions, V2Bindings(
        handlers = mapOf("CTA / Xóa các dữ liệu đã nêu" to onClear),
        texts = mapOf("Nháp" to "Lượt luyện viết", "2" to "${form.data.writingSessions}",
            "Bản ghi chưa gửi" to "Tệp cục bộ", "3" to "${form.data.files}", "18" to "0"),
        busy = form.busy, error = form.error, message = form.message,
    ))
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

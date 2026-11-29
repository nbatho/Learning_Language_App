package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.profile.ProfileUiState
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes

enum class ClearLocalDataState { Confirmation, Complete }

/** Xác nhận xóa dữ liệu cục bộ và hiển thị kết quả xử lý. */
@Composable
fun ClearLocalDataScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: ClearLocalDataState = ClearLocalDataState.Confirmation,
    form: ProfileUiState = ProfileUiState(), onClear: () -> Unit = { actions.perform("PROFILE-08:CTA") },
) {
    val complete = state == ClearLocalDataState.Complete
    StudyScreen(footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (complete) StudyButton(stringResource(R.string.v2_profile_09_005), { actions.navigate(ProfileRoutes.ProfileHome) })
            else {
                StudyButton(stringResource(R.string.v2_profile_08_011), onClear, loading = form.busy)
                StudyButton(stringResource(R.string.v2_profile_08_012), actions.back,
                    background = StudyColor.Surface, enabled = !form.busy)
            }
        }
    }) {
        V2TopBar(stringResource(R.string.v2_profile_05_001),
            stringResource(if (complete) R.string.v2_profile_09_001 else R.string.v2_profile_08_001), actions.back)
        StudyText(stringResource(if (complete) R.string.v2_profile_09_002 else R.string.v2_profile_08_002))
        if (!complete) StudyPanel(color = StudyColor.Surface) {
            StudyText(stringResource(R.string.device_clear_counts, form.data.writingSessions, form.data.files))
        }
        StudyText(stringResource(R.string.v2_profile_08_010), color = StudyColor.Muted)
        OperationStatus(form.error, null)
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

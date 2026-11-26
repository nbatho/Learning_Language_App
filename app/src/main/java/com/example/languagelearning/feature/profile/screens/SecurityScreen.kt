package com.example.languagelearning.feature.profile.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.feature.profile.ChangePasswordUiState

/** Cá nhân → Bảo mật: đổi mật khẩu khi đang đăng nhập (POST /auth/password/change). */
@Composable
fun SecurityScreen(state: ChangePasswordUiState, actions: ScreenActions,
    onCurrent: (String) -> Unit, onNew: (String) -> Unit, onConfirmation: (String) -> Unit, onSubmit: () -> Unit) {
    val form = !state.done && !state.passwordless
    StudyScreen(footer = {
        if (form) StudyButton(stringResource(R.string.personal_security), onSubmit, enabled = !state.busy)
        else StudyButton(stringResource(R.string.personal_back_to_profile), actions.back)
    }) {
        V2TopBar(stringResource(R.string.tab_profile), stringResource(R.string.personal_security), actions.back)
        when {
            state.done -> OperationStatus(null, stringResource(R.string.personal_password_changed))
            state.passwordless -> OperationStatus(state.error, stringResource(R.string.personal_passwordless).takeIf { state.error == null })
            else -> {
                OperationStatus(state.error, null)
                StudyText(stringResource(R.string.personal_change_password_note), size = 13, lineHeight = 18, color = StudyColor.Muted)
                StudyField(stringResource(R.string.personal_current_password), "", "", state.current, onCurrent,
                    password = true, error = state.currentError, enabled = !state.busy)
                StudyField(stringResource(R.string.personal_new_password), "", stringResource(R.string.personal_new_password_note),
                    state.new, onNew, password = true, error = state.newError, enabled = !state.busy)
                StudyField(stringResource(R.string.personal_confirm_password), "", "", state.confirmation, onConfirmation,
                    password = true, error = state.confirmationError, enabled = !state.busy)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SecurityScreenPreview() {
    StudyChineseTheme { SecurityScreen(ChangePasswordUiState(), ScreenActions.Preview, {}, {}, {}, {}) }
}

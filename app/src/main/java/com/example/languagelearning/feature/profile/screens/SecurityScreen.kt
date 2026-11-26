package com.example.languagelearning.feature.profile.screens

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.feature.profile.ChangePasswordUiState

/** State of "sign out of every device", owned by the profile ViewModel. */
data class LogoutAllUiState(val busy: Boolean = false, val error: String? = null)

/**
 * Cá nhân → Bảo mật: đổi mật khẩu (POST /auth/password/change, hidden for Google-only accounts) and
 * đăng xuất mọi thiết bị (POST /auth/logout-all, after a confirmation).
 */
@Composable
fun SecurityScreen(state: ChangePasswordUiState, actions: ScreenActions,
    onCurrent: (String) -> Unit, onNew: (String) -> Unit, onConfirmation: (String) -> Unit, onSubmit: () -> Unit,
    logoutAll: LogoutAllUiState = LogoutAllUiState(), onLogoutAll: () -> Unit = {}) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    val busy = state.busy || logoutAll.busy
    StudyScreen {
        V2TopBar(stringResource(R.string.tab_profile), stringResource(R.string.personal_security), actions.back)
        StudyText(stringResource(R.string.personal_change_password), size = 17, lineHeight = 24, weight = FontWeight.ExtraBold)
        when {
            state.done -> OperationStatus(null, stringResource(R.string.personal_password_changed))
            state.passwordless -> OperationStatus(state.error, stringResource(R.string.personal_passwordless).takeIf { state.error == null })
            else -> {
                OperationStatus(state.error, null)
                StudyText(stringResource(R.string.personal_change_password_note), size = 13, lineHeight = 18, color = StudyColor.Muted)
                StudyField(stringResource(R.string.personal_current_password), "", "", state.current, onCurrent,
                    password = true, error = state.currentError, enabled = !busy)
                StudyField(stringResource(R.string.personal_new_password), "", stringResource(R.string.personal_new_password_note),
                    state.new, onNew, password = true, error = state.newError, enabled = !busy)
                StudyField(stringResource(R.string.personal_confirm_password), "", "", state.confirmation, onConfirmation,
                    password = true, error = state.confirmationError, enabled = !busy)
                StudyButton(stringResource(R.string.personal_change_password), onSubmit, enabled = !busy)
            }
        }
        StudyText(stringResource(R.string.personal_logout_all), size = 17, lineHeight = 24, weight = FontWeight.ExtraBold)
        StudyText(stringResource(R.string.personal_logout_all_note), size = 13, lineHeight = 18, color = StudyColor.Muted)
        OperationStatus(logoutAll.error, null)
        StudyButton(stringResource(R.string.personal_logout_all), { confirming = true }, enabled = !busy,
            background = StudyColor.DangerTint, foreground = StudyColor.Error)
    }
    if (confirming) {
        AlertDialog(onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.personal_logout_all_confirm_title)) },
            text = { Text(stringResource(R.string.personal_logout_all_confirm_body)) },
            confirmButton = { TextButton({ confirming = false; onLogoutAll() }) { Text(stringResource(R.string.personal_logout_all)) } },
            dismissButton = { TextButton({ confirming = false }) { Text(stringResource(R.string.personal_cancel)) } })
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SecurityScreenPreview() {
    StudyChineseTheme { SecurityScreen(ChangePasswordUiState(), ScreenActions.Preview, {}, {}, {}, {}) }
}

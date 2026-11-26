package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.feature.profile.ChangePasswordUiState

/** Busy/error of the account-wide actions (sign out everywhere, delete), owned by the profile ViewModel. */
data class AccountActionsUiState(val busy: Boolean = false, val error: String? = null)

/**
 * Cá nhân → Bảo mật: đổi mật khẩu (POST /auth/password/change, hidden for Google-only accounts) and
 * đăng xuất mọi thiết bị (POST /auth/logout-all, after a confirmation).
 */
@Composable
fun SecurityScreen(state: ChangePasswordUiState, actions: ScreenActions,
    onCurrent: (String) -> Unit, onNew: (String) -> Unit, onConfirmation: (String) -> Unit, onSubmit: () -> Unit,
    account: AccountActionsUiState = AccountActionsUiState(), onLogoutAll: () -> Unit = {},
    onDeleteWithPassword: (String) -> Unit = {}, onDeleteWithGoogle: () -> Unit = {}) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    // Deletion asks twice: a warning, then proof of the account. The typed password is never saved to the bundle.
    var deleteStep by rememberSaveable { mutableIntStateOf(0) }
    var deletePassword by remember { mutableStateOf("") }
    val busy = state.busy || account.busy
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
        OperationStatus(account.error, null)
        StudyButton(stringResource(R.string.personal_logout_all), { confirming = true }, enabled = !busy,
            background = StudyColor.DangerTint, foreground = StudyColor.Error)
        StudyText(stringResource(R.string.personal_delete_account), size = 17, lineHeight = 24, weight = FontWeight.ExtraBold)
        StudyText(stringResource(R.string.personal_delete_account_note), size = 13, lineHeight = 18, color = StudyColor.Muted)
        StudyButton(stringResource(R.string.personal_delete_account), { deleteStep = 1 }, enabled = !busy,
            background = StudyColor.DangerTint, foreground = StudyColor.Error)
    }
    if (deleteStep == 1) {
        AlertDialog(onDismissRequest = { deleteStep = 0 },
            title = { Text(stringResource(R.string.personal_delete_warning_title)) },
            text = { Text(stringResource(R.string.personal_delete_warning_body)) },
            confirmButton = { TextButton({ deleteStep = 2 }) { Text(stringResource(R.string.personal_delete_continue)) } },
            dismissButton = { TextButton({ deleteStep = 0 }) { Text(stringResource(R.string.personal_cancel)) } })
    }
    if (deleteStep == 2) {
        fun close() { deleteStep = 0; deletePassword = "" }
        AlertDialog(onDismissRequest = ::close,
            title = { Text(stringResource(R.string.personal_delete_confirm_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(if (state.passwordless) R.string.personal_delete_confirm_google_body else R.string.personal_delete_confirm_body))
                    // Google-only accounts have no password to type.
                    if (!state.passwordless) StudyField(stringResource(R.string.personal_current_password), "", "",
                        deletePassword, { deletePassword = it }, password = true)
                    StudyButton(stringResource(R.string.personal_delete_with_google), { close(); onDeleteWithGoogle() },
                        background = StudyColor.Surface, foreground = StudyColor.Text)
                }
            },
            confirmButton = {
                if (!state.passwordless) TextButton({ val typed = deletePassword; close(); onDeleteWithPassword(typed) },
                    enabled = deletePassword.isNotEmpty()) { Text(stringResource(R.string.personal_delete_with_password)) }
            },
            dismissButton = { TextButton(::close) { Text(stringResource(R.string.personal_cancel)) } })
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

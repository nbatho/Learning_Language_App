package com.example.languagelearning.feature.auth.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.feature.auth.AuthUiState

@Composable
fun NewPasswordScreen(actions: ScreenActions = ScreenActions.Preview, state: AuthUiState = AuthUiState(),
    onPassword: (String) -> Unit = {}, onConfirm: (String) -> Unit = {}, onReset: () -> Unit = {}) {
    StudyScreen(footer = { StudyButton(if (state.busy) "Đang lưu…" else "Đặt mật khẩu mới", onReset, enabled = !state.busy) }) {
        StudyButton("‹  Đăng nhập", { actions.navigate("AUTH-05") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyHeader("Tài khoản", "Đặt mật khẩu mới", "Liên kết có hiệu lực trong 15 phút và chỉ dùng một lần.")
        OperationStatus(state.error, state.message)
        StudyField("Mật khẩu mới", "••••••••", "Ít nhất 8 ký tự, tối đa 72 byte UTF-8", state.password, onPassword,
            password = true, error = state.passwordError, enabled = !state.busy)
        StudyField("Xác nhận mật khẩu", "••••••••", "", state.confirm, onConfirm,
            password = true, error = state.confirmError, enabled = !state.busy)
        StudyButton("Yêu cầu liên kết mới", { actions.navigate("AUTH-06") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true)
@Composable
private fun NewPasswordPreview() { StudyChineseTheme { NewPasswordScreen() } }

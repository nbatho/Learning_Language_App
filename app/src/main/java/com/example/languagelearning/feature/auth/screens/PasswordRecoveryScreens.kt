package com.example.languagelearning.feature.auth.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.auth.AuthUiState
import com.example.languagelearning.feature.auth.navigation.AuthRoutes

/**
 * AUTH-06 / Khôi phục mật khẩu / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=285-4360
 * Presentation state/callbacks are supplied by the app; defaults are for Preview/catalog.
 */
@Composable
fun ResetPasswordScreen(actions: ScreenActions = ScreenActions.Preview, state: AuthUiState = AuthUiState(),
    onEmail: (String) -> Unit = {}, onRequest: () -> Unit = { actions.perform("AUTH-06:CTA") }) {
    V2Screen(AuthRoutes.ResetPassword, actions, V2Bindings(
        fields = mapOf("Email" to V2Input(state.email, onEmail, state.emailError)),
        handlers = mapOf("CTA / Gửi yêu cầu" to onRequest),
        busy = state.busy, error = state.error, message = state.message))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ResetPasswordScreenPreview() {
    StudyChineseTheme { ResetPasswordScreen() }
}

/**
 * AUTH-08 / Kiểm tra email / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=285-4449
 * Presentation state/callbacks are supplied by the app; defaults are for Preview/catalog.
 */
@Composable
fun ResetEmailSentScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AuthRoutes.ResetEmailSent, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ResetEmailSentScreenPreview() {
    StudyChineseTheme { ResetEmailSentScreen() }
}

@Composable
fun NewPasswordScreen(actions: ScreenActions = ScreenActions.Preview, state: AuthUiState = AuthUiState(),
    onPassword: (String) -> Unit = {}, onConfirm: (String) -> Unit = {}, onReset: () -> Unit = {}) {
    StudyScreen(footer = { StudyButton(if (state.busy) "Đang lưu…" else "Đặt mật khẩu mới", onReset, enabled = !state.busy) }) {
        StudyButton("‹  Đăng nhập", { actions.navigate(AuthRoutes.Login) }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyHeader("Tài khoản", "Đặt mật khẩu mới", "Liên kết có hiệu lực trong 15 phút và chỉ dùng một lần.")
        OperationStatus(state.error, state.message)
        StudyField("Mật khẩu mới", "••••••••", "Ít nhất 8 ký tự, tối đa 72 byte UTF-8", state.password, onPassword,
            password = true, error = state.passwordError, enabled = !state.busy)
        StudyField("Xác nhận mật khẩu", "••••••••", "", state.confirm, onConfirm,
            password = true, error = state.confirmError, enabled = !state.busy)
        StudyButton("Yêu cầu liên kết mới", { actions.navigate(AuthRoutes.ResetPassword) }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true)
@Composable
private fun NewPasswordPreview() { StudyChineseTheme { NewPasswordScreen() } }

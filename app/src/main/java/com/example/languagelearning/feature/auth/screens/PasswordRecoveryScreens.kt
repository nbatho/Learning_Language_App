package com.example.languagelearning.feature.auth.screens

import androidx.activity.compose.BackHandler

import androidx.compose.ui.res.stringResource
import com.example.languagelearning.R
import androidx.compose.runtime.Composable
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.auth.AuthUiState
import com.example.languagelearning.feature.auth.navigation.AuthRoutes

/** Khôi phục mật khẩu */
@Composable
fun ResetPasswordScreen(actions: ScreenActions = ScreenActions.Preview, state: AuthUiState = AuthUiState(),
    onEmail: (String) -> Unit = {}, onRequest: () -> Unit = { actions.perform("AUTH-06:CTA") }) {
    V2Screen(AuthRoutes.ResetPassword, actions, V2Bindings(
        fields = mapOf("285:4380" to V2Input(state.email, onEmail, state.emailError, submit = onRequest,
            autofill = ContentType.EmailAddress, keyboardType = KeyboardType.Email)),
        handlers = mapOf("CTA / Gửi yêu cầu" to onRequest),
        busy = state.busy, error = state.error, message = state.message))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ResetPasswordScreenPreview() {
    StudyChineseTheme { ResetPasswordScreen() }
}

/** Kiểm tra email */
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
    BackHandler(onBack = actions.back)
    StudyScreen(footer = { StudyButton(if (state.busy) "Đang lưu…" else "Đặt mật khẩu mới", onReset, enabled = !state.busy) }) {
        V2TopBar(stringResource(R.string.ui_tai_khoan), "Đặt mật khẩu mới", actions.back)
        StudyButton(stringResource(R.string.reset_back_to_login), { actions.navigate(AuthRoutes.Login) }, background = StudyColor.Surface)
        StudyText(stringResource(R.string.ui_lien_ket_co_hieu_luc_trong_15_phut_va_chi_dung_mot_lan), color = StudyColor.Muted)
        OperationStatus(state.error, state.message)
        StudyField(stringResource(R.string.personal_new_password), "", "Dùng ít nhất 8 ký tự.", state.password, onPassword,
            password = true, error = state.passwordError, enabled = !state.busy,
            imeAction = ImeAction.Next, autofill = ContentType.NewPassword)
        StudyField(stringResource(R.string.ui_xac_nhan_mat_khau), "••••••••", "", state.confirm, onConfirm,
            password = true, error = state.confirmError, enabled = !state.busy, onImeAction = onReset)
        StudyButton(stringResource(R.string.ui_yeu_cau_lien_ket_moi), { actions.navigate(AuthRoutes.ResetPassword) }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true)
@Composable
private fun NewPasswordPreview() { StudyChineseTheme { NewPasswordScreen() } }

package com.example.languagelearning.feature.auth.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.auth.AuthUiState
import com.example.languagelearning.feature.auth.navigation.AuthRoutes

enum class EmailVerificationState { AwaitingCode, InvalidCode }

/**
 * Shared layout for runtime and Preview/catalog states.
 * AwaitingCode: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=285-4257
 * InvalidCode: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=285-4399
 * The app supplies live feature state; Preview/catalog selects sample states.
 */
@Composable
fun VerifyEmailScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: EmailVerificationState = EmailVerificationState.AwaitingCode,
    form: AuthUiState = AuthUiState(), onEmail: (String) -> Unit = {}, onCode: (String) -> Unit = {},
    onVerify: () -> Unit = { actions.perform(if (state == EmailVerificationState.AwaitingCode) "AUTH-04:CTA" else "AUTH-07:CTA") },
    onResend: () -> Unit = {},
) {
    val awaiting = state == EmailVerificationState.AwaitingCode
    V2Screen(if (awaiting) AuthRoutes.VerifyEmailAwaitingCode else AuthRoutes.VerifyEmailInvalidCode, actions, V2Bindings(
        fields = mapOf("Mã xác minh" to V2Input(form.code, onCode, form.codeError)),
        handlers = mapOf("CTA / Xác minh" to onVerify, "CTA / Xác minh lại" to onVerify,
            "Secondary / Gửi lại mã · 00:45" to onResend, "Secondary / Gửi mã mới" to onResend),
        texts = mapOf("Nhập mã gồm 6 chữ số đã gửi đến an@example.com." to
            "Nhập mã gồm 6 chữ số đã gửi đến ${form.email.ifBlank { "an@example.com" }}.",
            "Gửi lại mã · 00:45" to "Gửi lại mã"),
        busy = form.busy, error = form.error, message = form.message))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun VerifyEmailScreenAwaitingCodePreview() {
    StudyChineseTheme { VerifyEmailScreen(state = EmailVerificationState.AwaitingCode) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun VerifyEmailScreenInvalidCodePreview() {
    StudyChineseTheme { VerifyEmailScreen(state = EmailVerificationState.InvalidCode) }
}

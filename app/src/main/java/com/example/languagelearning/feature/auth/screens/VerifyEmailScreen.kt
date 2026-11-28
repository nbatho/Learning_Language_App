package com.example.languagelearning.feature.auth.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import com.example.languagelearning.R
import kotlinx.coroutines.delay
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.auth.AuthUiState
import com.example.languagelearning.feature.auth.navigation.AuthRoutes

enum class EmailVerificationState { AwaitingCode, InvalidCode }

/** Xác minh email và hiển thị trạng thái mã xác nhận. */
@Composable
fun VerifyEmailScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: EmailVerificationState = EmailVerificationState.AwaitingCode,
    form: AuthUiState = AuthUiState(), onEmail: (String) -> Unit = {}, onCode: (String) -> Unit = {},
    onVerify: () -> Unit = { actions.perform(if (state == EmailVerificationState.AwaitingCode) "AUTH-04:CTA" else "AUTH-07:CTA") },
    onResend: () -> Unit = {},
) {
    val awaiting = state == EmailVerificationState.AwaitingCode
    var showEmailField by remember { mutableStateOf(form.email.isBlank()) }
    var remaining by remember { mutableLongStateOf(0L) }
    LaunchedEffect(form.resendAvailableAt) {
        do {
            remaining = ((form.resendAvailableAt - System.currentTimeMillis() + 999) / 1000).coerceAtLeast(0)
            if (remaining > 0) delay(250)
        } while (remaining > 0)
    }
    V2Screen(if (awaiting) AuthRoutes.VerifyEmailAwaitingCode else AuthRoutes.VerifyEmailInvalidCode, actions, V2Bindings(
        fields = mapOf("Mã xác minh" to V2Input(form.code, onCode, form.codeError)),
        handlers = mapOf("CTA / Xác minh" to onVerify, "CTA / Xác minh lại" to onVerify),
        slots = buildMap {
            if (showEmailField || form.emailError != null) put("V2/OTP") {
                Column {
                    StudyField(stringResource(R.string.auth_verification_email), "", "", form.email, onEmail,
                        error = form.emailError, enabled = !form.busy, keyboardType = androidx.compose.ui.text.input.KeyboardType.Email)
                    StudyField(stringResource(R.string.auth_verification_code), "", "", form.code, onCode,
                        error = form.codeError, enabled = !form.busy, keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                }
            }
            val resendSlot = if (awaiting) "Secondary / Gửi lại mã · 00:45" else "Secondary / Gửi mã mới"
            put(resendSlot) {
                StudyButton(stringResource(if (remaining > 0) R.string.auth_resend_countdown else R.string.auth_resend_code, remaining),
                    onResend, background = StudyColor.Surface, enabled = !form.busy && remaining == 0L)
            }
        },
        texts = mapOf("Nhập mã gồm 6 chữ số đã gửi đến an@example.com." to
            stringResource(R.string.auth_verify_hint, form.email.ifBlank { stringResource(R.string.auth_registered_email) })),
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

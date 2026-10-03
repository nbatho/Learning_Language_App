package com.example.languagelearning.feature.auth.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.feature.auth.AuthUiState
import androidx.compose.ui.text.input.KeyboardType

enum class EmailVerificationState { AwaitingCode, InvalidCode }

/**
 * Shared layout for runtime and Preview/catalog states.
 * AwaitingCode: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14424
 * InvalidCode: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14467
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
    val isAwaitingCode = state == EmailVerificationState.AwaitingCode
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(if (form.busy) "Đang xác minh…" else stringResource(if (isAwaitingCode) R.string.auth_04_001 else R.string.auth_07_001), onClick = onVerify, enabled = !form.busy)
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(if (isAwaitingCode) R.string.auth_04_002 else R.string.auth_07_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isAwaitingCode) R.string.auth_04_003 else R.string.auth_07_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText("Nhập mã gồm 6 chữ số gửi đến email của bạn.", modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        OperationStatus(form.error, form.message)
        StudyField("Email", "an@example.com", "", form.email, onEmail, error = form.emailError, enabled = !form.busy)
        StudyField("Mã xác minh", "000000", "", form.code, onCode, error = form.codeError, enabled = !form.busy, keyboardType = KeyboardType.NumberPassword)
        StudyPanel(color = if (isAwaitingCode) StudyColor.Surface else StudyColor.Subtle, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            when (state) {
                EmailVerificationState.AwaitingCode -> {
                    StudyText(stringResource(R.string.auth_04_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.auth_04_009), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.auth_04_010), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
                EmailVerificationState.InvalidCode -> {
                    StudyText(stringResource(R.string.auth_07_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium)
                    StudyText(stringResource(R.string.auth_07_009), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.auth_07_010), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
            }
        }
        StudyButton("Gửi lại mã", onClick = onResend, enabled = !form.busy, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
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

package com.example.languagelearning.feature.auth.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.feature.auth.components.GoogleSignInButton
import com.example.languagelearning.feature.auth.AuthUiState

/**
 * AUTH-03 / Tạo tài khoản / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14406
 * Presentation state/callbacks are supplied by the app; defaults are for Preview/catalog.
 */
@Composable
fun RegisterScreen(actions: ScreenActions = ScreenActions.Preview, state: AuthUiState = AuthUiState(),
    onName: (String) -> Unit = {}, onEmail: (String) -> Unit = {}, onPassword: (String) -> Unit = {},
    onRegister: () -> Unit = { actions.perform("AUTH-03:CTA") }, onGoogle: () -> Unit = {}, onResend: () -> Unit = {}) {
    StudyScreen(gap = 12, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(if (state.busy) "Đang gửi…" else stringResource(R.string.auth_03_001), onClick = onRegister, enabled = !state.busy)
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(R.string.auth_03_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.auth_03_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.auth_03_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        OperationStatus(state.error, state.message)
        GoogleSignInButton(stringResource(R.string.auth_03_005), onClick = onGoogle, enabled = !state.busy)
        StudyText(stringResource(R.string.auth_03_006), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted, align = TextAlign.Center)
        StudyField(stringResource(R.string.auth_03_007), stringResource(R.string.auth_03_008), stringResource(R.string.auth_03_009), state.name, onName, error = state.nameError, enabled = !state.busy)
        StudyField(stringResource(R.string.auth_03_010), stringResource(R.string.auth_03_011), stringResource(R.string.auth_03_012), state.email, onEmail, error = state.emailError, enabled = !state.busy)
        StudyField(stringResource(R.string.auth_03_013), stringResource(R.string.auth_03_014), "Ít nhất 8 ký tự, tối đa 72 byte UTF-8", state.password, onPassword, password = true, error = state.passwordError, enabled = !state.busy)
        StudyButton("Đã đăng ký? Gửi lại mã xác minh", onClick = onResend, enabled = !state.busy, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.auth_03_016), onClick = { actions.navigate("AUTH-05") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RegisterScreenPreview() {
    StudyChineseTheme { RegisterScreen() }
}

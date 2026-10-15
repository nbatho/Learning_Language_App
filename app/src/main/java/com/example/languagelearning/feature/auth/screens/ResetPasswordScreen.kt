package com.example.languagelearning.feature.auth.screens

import com.example.languagelearning.core.ui.v2.*

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.feature.auth.AuthUiState

/**
 * AUTH-06 / Khôi phục mật khẩu / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=285-4360
 * Presentation state/callbacks are supplied by the app; defaults are for Preview/catalog.
 */
@Composable
fun ResetPasswordScreen(actions: ScreenActions = ScreenActions.Preview, state: AuthUiState = AuthUiState(),
    onEmail: (String) -> Unit = {}, onRequest: () -> Unit = { actions.perform("AUTH-06:CTA") }) {
    V2Screen("AUTH-06", actions, V2Bindings(
        fields = mapOf("Email" to V2Input(state.email, onEmail, state.emailError)),
        handlers = mapOf("CTA / Gửi yêu cầu" to onRequest),
        busy = state.busy, error = state.error, message = state.message))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ResetPasswordScreenPreview() {
    StudyChineseTheme { ResetPasswordScreen() }
}

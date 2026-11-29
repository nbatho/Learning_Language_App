package com.example.languagelearning.feature.auth.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.auth.AuthUiState
import com.example.languagelearning.feature.auth.navigation.AuthRoutes

/** Tạo tài khoản */
@Composable
fun RegisterScreen(actions: ScreenActions = ScreenActions.Preview, state: AuthUiState = AuthUiState(),
    onName: (String) -> Unit = {}, onEmail: (String) -> Unit = {}, onPassword: (String) -> Unit = {},
    onRegister: () -> Unit = { actions.perform("AUTH-03:CTA") }, onGoogle: () -> Unit = {}, onResend: () -> Unit = {}) {
    V2Screen(AuthRoutes.Register, actions, V2Bindings(
        fields = mapOf(
            "285:4236" to V2Input(state.name, onName, state.nameError, ImeAction.Next, autofill = ContentType.PersonFullName),
            "285:4241" to V2Input(state.email, onEmail, state.emailError, ImeAction.Next, autofill = ContentType.EmailAddress, keyboardType = KeyboardType.Email),
            "285:4246" to V2Input(state.password, onPassword, state.passwordError, submit = onRegister, autofill = ContentType.NewPassword, password = true),
        ),
        handlers = mapOf("CTA / Gửi mã xác minh" to onRegister, "V2/GoogleButton" to onGoogle),
        texts = if (state.busy) mapOf("Gửi mã xác minh" to "Đang gửi…") else emptyMap(),
        busy = state.busy, error = state.error, message = state.message))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RegisterScreenPreview() {
    StudyChineseTheme { RegisterScreen() }
}

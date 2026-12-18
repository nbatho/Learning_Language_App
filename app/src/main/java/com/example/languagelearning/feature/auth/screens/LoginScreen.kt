package com.example.languagelearning.feature.auth.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.auth.AuthUiState
import com.example.languagelearning.feature.auth.navigation.AuthRoutes

/** Chào mừng trở lại */
@Composable
fun LoginScreen(actions: ScreenActions = ScreenActions.Preview, state: AuthUiState = AuthUiState(),
    onEmail: (String) -> Unit = {}, onPassword: (String) -> Unit = {},
    onLogin: () -> Unit = { actions.perform("AUTH-05:CTA") },
    onGoogle: () -> Unit = { actions.perform("AUTH-05:Google") }) {
    V2Screen(AuthRoutes.Login, actions, V2Bindings(
        fields = mapOf(
            "285:4343" to V2Input(state.email, onEmail, state.emailError, ImeAction.Next,
                autofill = ContentType.Username + ContentType.EmailAddress, keyboardType = KeyboardType.Email),
            "285:4348" to V2Input(state.password, onPassword, state.passwordError, submit = onLogin,
                autofill = ContentType.Password, password = true),
        ),
        handlers = mapOf("CTA / Đăng nhập" to onLogin, "V2/GoogleButton" to onGoogle),
        texts = if (state.busy) mapOf("Đăng nhập" to "Đang đăng nhập…") else emptyMap(),
        slots = mapOf("285:4357" to {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                V2Part(AuthRoutes.Login, "285:4357", Modifier.fillMaxWidth(), actions = actions)
                TextButton(
                    onClick = { actions.navigate(AuthRoutes.ExploreCourses) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.busy,
                ) {
                    Text(stringResource(R.string.v2_auth_01_011))
                }
            }
        }),
        busy = state.busy, error = state.error, message = state.message))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LoginScreenPreview() {
    StudyChineseTheme { LoginScreen() }
}

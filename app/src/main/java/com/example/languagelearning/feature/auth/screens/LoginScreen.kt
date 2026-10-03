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
 * AUTH-05 / Chào mừng trở lại / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14437
 * Presentation state/callbacks are supplied by the app; defaults are for Preview/catalog.
 */
@Composable
fun LoginScreen(actions: ScreenActions = ScreenActions.Preview, state: AuthUiState = AuthUiState(),
    onEmail: (String) -> Unit = {}, onPassword: (String) -> Unit = {},
    onLogin: () -> Unit = { actions.perform("AUTH-05:CTA") },
    onGoogle: () -> Unit = { actions.perform("AUTH-05:Google") }) {
    StudyScreen(gap = 12, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(if (state.busy) "Đang đăng nhập…" else stringResource(R.string.auth_05_001), onClick = onLogin, enabled = !state.busy)
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(R.string.auth_05_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.auth_05_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.auth_05_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        OperationStatus(state.error, state.message)
        GoogleSignInButton(stringResource(R.string.auth_05_005), onClick = onGoogle, enabled = !state.busy)
        StudyText(stringResource(R.string.auth_05_006), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted, align = TextAlign.Center)
        StudyField(stringResource(R.string.auth_05_007), stringResource(R.string.auth_05_008), "", state.email, onEmail, error = state.emailError, enabled = !state.busy)
        StudyField(stringResource(R.string.auth_05_010), stringResource(R.string.auth_05_011), "", state.password, onPassword, password = true, error = state.passwordError, enabled = !state.busy)
        StudyButton(stringResource(R.string.auth_05_013), onClick = { actions.navigate("AUTH-06") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.auth_05_014), onClick = { actions.navigate("AUTH-03") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LoginScreenPreview() {
    StudyChineseTheme { LoginScreen() }
}

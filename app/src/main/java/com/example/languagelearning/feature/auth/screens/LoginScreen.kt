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

/**
 * AUTH-05 / Chào mừng trở lại / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14437
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun LoginScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 12, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.auth_05_001), onClick = { /* TO-DO: Đăng nhập */ actions.perform("AUTH-05:CTA") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(R.string.auth_05_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.auth_05_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.auth_05_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        GoogleSignInButton(stringResource(R.string.auth_05_005), onClick = { /* TO-DO: Tiếp tục với Google */ actions.perform("AUTH-05:Auth / Continue with Google") })
        StudyText(stringResource(R.string.auth_05_006), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted, align = TextAlign.Center)
        StudyField(stringResource(R.string.auth_05_007), stringResource(R.string.auth_05_008), stringResource(R.string.auth_05_009))
        StudyField(stringResource(R.string.auth_05_010), stringResource(R.string.auth_05_011), stringResource(R.string.auth_05_012), password = true)
        StudyButton(stringResource(R.string.auth_05_013), onClick = { actions.navigate("AUTH-06") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.auth_05_014), onClick = { actions.navigate("AUTH-03") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LoginScreenPreview() {
    StudyChineseTheme { LoginScreen() }
}

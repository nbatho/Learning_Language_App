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

enum class EmailVerificationState { AwaitingCode, InvalidCode }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * AwaitingCode: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14424
 * InvalidCode: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14467
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun VerifyEmailScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: EmailVerificationState = EmailVerificationState.AwaitingCode,
) {
    val isAwaitingCode = state == EmailVerificationState.AwaitingCode
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(if (isAwaitingCode) R.string.auth_04_001 else R.string.auth_07_001), onClick = { actions.perform(if (isAwaitingCode) "AUTH-04:CTA" else "AUTH-07:CTA") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(if (isAwaitingCode) R.string.auth_04_002 else R.string.auth_07_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isAwaitingCode) R.string.auth_04_003 else R.string.auth_07_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(if (isAwaitingCode) R.string.auth_04_004 else R.string.auth_07_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyField(stringResource(if (isAwaitingCode) R.string.auth_04_005 else R.string.auth_07_005), stringResource(if (isAwaitingCode) R.string.auth_04_006 else R.string.auth_07_006), stringResource(if (isAwaitingCode) R.string.auth_04_007 else R.string.auth_07_007))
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
        StudyButton(stringResource(if (isAwaitingCode) R.string.auth_04_011 else R.string.auth_07_011), onClick = { actions.perform(if (isAwaitingCode) "AUTH-04:link:AUTH-07" else "AUTH-07:link:AUTH-04") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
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

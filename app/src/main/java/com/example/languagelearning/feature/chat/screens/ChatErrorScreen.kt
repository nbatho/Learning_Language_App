package com.example.languagelearning.feature.chat.screens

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
import com.example.languagelearning.feature.chat.components.ChatComposer

/**
 * CHAT-05 / Luyện chào hỏi / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=135-2474
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun ChatErrorScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 12, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChatComposer(stringResource(R.string.chat_05_001), stringResource(R.string.chat_05_002), onSend = { /* TO-DO: Send through the chat repository. */ actions.perform("CHAT-05:send") })
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 16, gap = 12, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.chat_05_003), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.chat_05_004), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 36, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.chat_05_005), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.chat_05_006), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
            StudyText(stringResource(R.string.chat_05_007), modifier = Modifier.fillMaxWidth())
        }
        StudyPanel(color = StudyColor.Primary, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.chat_05_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.OnPrimary)
            StudyText(stringResource(R.string.chat_05_009), modifier = Modifier.fillMaxWidth(), size = 24, lineHeight = 36, weight = FontWeight.Medium, color = StudyColor.OnPrimary)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.chat_05_010), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold, color = StudyColor.Error)
            StudyText(stringResource(R.string.chat_05_011), modifier = Modifier.fillMaxWidth())
        }
        StudyButton(stringResource(R.string.chat_05_012), onClick = { /* TO-DO: Thử gửi lại */ actions.perform("CHAT-05:Chat / Retry send") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ChatErrorScreenPreview() {
    StudyChineseTheme { ChatErrorScreen() }
}

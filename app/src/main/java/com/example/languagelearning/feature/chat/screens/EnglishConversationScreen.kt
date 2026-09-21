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
 * CHAT-03 / Everyday English / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=135-2414
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun EnglishConversationScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 12, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChatComposer(stringResource(R.string.chat_03_001), stringResource(R.string.chat_03_002), onSend = { /* TO-DO: Send through the chat repository. */ actions.perform("CHAT-03:send") })
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 16, gap = 12, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.chat_03_003), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.chat_03_004), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 36, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.chat_03_005), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.chat_03_006), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
            StudyText(stringResource(R.string.chat_03_007), modifier = Modifier.fillMaxWidth())
        }
        StudyPanel(color = StudyColor.Primary, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.chat_03_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.OnPrimary)
            StudyText(stringResource(R.string.chat_03_009), modifier = Modifier.fillMaxWidth(), color = StudyColor.OnPrimary)
        }
        StudyPanel(color = StudyColor.Surface, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.chat_03_010), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
            StudyText(stringResource(R.string.chat_03_011), modifier = Modifier.fillMaxWidth())
        }
        StudyButton(stringResource(R.string.chat_03_012), onClick = { /* TO-DO: Gợi ý câu trả lời tiếp theo */ actions.perform("CHAT-03:Chat / Suggested follow-up") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EnglishConversationScreenPreview() {
    StudyChineseTheme { EnglishConversationScreen() }
}

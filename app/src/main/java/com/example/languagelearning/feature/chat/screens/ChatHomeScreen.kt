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
 * CHAT-01 / Chatbot học tập / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-18231
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun ChatHomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 12, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChatComposer(stringResource(R.string.chat_01_001), stringResource(R.string.chat_01_002), onSend = { /* TO-DO: Send through the chat repository. */ actions.perform("CHAT-01:send") })
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(R.string.chat_01_003), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.chat_01_004), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.chat_01_005), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.chat_01_006), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.chat_01_007), modifier = Modifier.fillMaxWidth())
        }
        StudyButton(stringResource(R.string.chat_01_008), onClick = { actions.navigate("CHAT-02") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.chat_01_009), onClick = { actions.navigate("CHAT-03") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.chat_01_010), onClick = { /* TO-DO: Giải thích một điểm ngữ pháp */ actions.perform("CHAT-01:Chat / Grammar starter") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.chat_01_011), onClick = { actions.navigate("CHAT-06") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ChatHomeScreenPreview() {
    StudyChineseTheme { ChatHomeScreen() }
}

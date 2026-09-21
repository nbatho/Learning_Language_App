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
 * CHAT-06 / Lịch sử trò chuyện / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=135-2504
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun ChatHistoryScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 12, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.chat_06_001), onClick = { /* TO-DO: Trò chuyện mới */ actions.perform("CHAT-06:CTA") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 16, gap = 12, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.chat_06_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.chat_06_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 36, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.chat_06_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyText(stringResource(R.string.chat_06_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
        StudyButton(stringResource(R.string.chat_06_006), onClick = { /* TO-DO: Chào hỏi · HSK 1 */ actions.perform("CHAT-06:Chat / History / HSK") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.chat_06_007), onClick = { /* TO-DO: Everyday English · IELTS */ actions.perform("CHAT-06:Chat / History / IELTS") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.chat_06_008), onClick = { /* TO-DO: Câu hỏi với 吗 · HSK 1 */ actions.perform("CHAT-06:Chat / History / Grammar") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyText(stringResource(R.string.chat_06_009), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ChatHistoryScreenPreview() {
    StudyChineseTheme { ChatHistoryScreen() }
}

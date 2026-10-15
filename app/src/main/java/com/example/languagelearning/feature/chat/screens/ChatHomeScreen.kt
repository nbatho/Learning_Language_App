package com.example.languagelearning.feature.chat.screens

import com.example.languagelearning.core.ui.v2.*

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
 * CHAT-01 / Chatbot học tập / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=298-8742
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun ChatHomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    var draft by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    V2Screen("CHAT-01", actions, V2Bindings(
        fields = mapOf("Tin nhắn" to V2Input(draft, { draft = it; error = null })),
        handlers = mapOf("Send" to { if (draft.isNotBlank()) error = "Chưa kết nối dịch vụ AI. Nội dung đang soạn được giữ lại." }),
        error = error,
    ))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ChatHomeScreenPreview() {
    StudyChineseTheme { ChatHomeScreen() }
}

package com.example.languagelearning.feature.chat.screens

import com.example.languagelearning.core.ui.v2.*

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.feature.chat.components.ChatComposer

enum class ConversationState { Chinese, English, Responding, SendError }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Chinese: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=298-8840
 * English: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=298-8904
 * Responding: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=298-8964
 * SendError: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=298-9025
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun ConversationScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: ConversationState = ConversationState.Chinese,
) {
    var draft by rememberSaveable(state) { mutableStateOf("") }
    var error by rememberSaveable(state) { mutableStateOf<String?>(null) }
    V2Screen(when (state) { ConversationState.Chinese -> "CHAT-02"; ConversationState.English -> "CHAT-03"; ConversationState.Responding -> "CHAT-04"; ConversationState.SendError -> "CHAT-05" }, actions,
        V2Bindings(fields = mapOf("Tin nhắn" to V2Input(draft, { draft = it; error = null })),
            handlers = mapOf("Send" to { if (draft.isNotBlank()) error = "Chưa kết nối dịch vụ AI. Nội dung đang soạn được giữ lại." }),
            error = error))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ConversationScreenChinesePreview() {
    StudyChineseTheme { ConversationScreen(state = ConversationState.Chinese) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ConversationScreenEnglishPreview() {
    StudyChineseTheme { ConversationScreen(state = ConversationState.English) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ConversationScreenRespondingPreview() {
    StudyChineseTheme { ConversationScreen(state = ConversationState.Responding) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ConversationScreenSendErrorPreview() {
    StudyChineseTheme { ConversationScreen(state = ConversationState.SendError) }
}

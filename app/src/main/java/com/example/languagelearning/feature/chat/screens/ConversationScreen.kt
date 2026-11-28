package com.example.languagelearning.feature.chat.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.chat.navigation.ChatRoutes

enum class ConversationState { Chinese, English, Responding, SendError }

/** Hiển thị cuộc hội thoại, nội dung đang soạn và trạng thái gửi tin nhắn. */
@Composable
fun ConversationScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: ConversationState = ConversationState.Chinese,
) {
    var draft by rememberSaveable(state) { mutableStateOf("") }
    var error by rememberSaveable(state) { mutableStateOf<String?>(null) }
    val (route, inputNode) = when (state) {
        ConversationState.Chinese -> ChatRoutes.ConversationChinese to "298:8898"
        ConversationState.English -> ChatRoutes.ConversationEnglish to "298:8958"
        ConversationState.Responding -> ChatRoutes.ConversationResponding to "298:9019"
        ConversationState.SendError -> ChatRoutes.ConversationSendError to null
    }
    V2Screen(route, actions,
        V2Bindings(fields = if (inputNode == null) emptyMap() else mapOf(inputNode to V2Input(draft, { draft = it; error = null })),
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

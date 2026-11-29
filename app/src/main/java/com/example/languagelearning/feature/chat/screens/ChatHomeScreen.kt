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

/** Chatbot học tập */
@Composable
fun ChatHomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    var draft by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    V2Screen(ChatRoutes.ChatHome, actions, V2Bindings(
        fields = mapOf("298:8834" to V2Input(draft, { draft = it; error = null })),
        handlers = mapOf("Send" to { if (draft.isNotBlank()) error = "Chưa kết nối dịch vụ AI. Nội dung đang soạn được giữ lại." }),
        error = error,
    ))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ChatHomeScreenPreview() {
    StudyChineseTheme { ChatHomeScreen() }
}

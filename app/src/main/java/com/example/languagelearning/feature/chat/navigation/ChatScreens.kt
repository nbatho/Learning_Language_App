package com.example.languagelearning.feature.chat.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.chat.screens.*

val chatScreens = listOf(
    ScreenEntry("CHAT-01", "Chatbot học tập", "chat", false) { ChatHomeScreen(it) },
    ScreenEntry("CHAT-02", "Luyện chào hỏi", "chat", false) { ChineseConversationScreen(it) },
    ScreenEntry("CHAT-03", "Everyday English", "chat", false) { EnglishConversationScreen(it) },
    ScreenEntry("CHAT-04", "Luyện chào hỏi", "chat", false) { ChatRespondingScreen(it) },
    ScreenEntry("CHAT-05", "Luyện chào hỏi", "chat", false) { ChatErrorScreen(it) },
    ScreenEntry("CHAT-06", "Lịch sử trò chuyện", "chat", false) { ChatHistoryScreen(it) },
)

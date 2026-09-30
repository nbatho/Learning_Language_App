package com.example.languagelearning.feature.chat.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.chat.screens.*

val chatScreens = listOf(
    ScreenEntry("CHAT-01", "Chatbot học tập", "chat", false) { ChatHomeScreen(it) },
    ScreenEntry("CHAT-02", "Luyện chào hỏi", "chat", false) { ConversationScreen(it, state = ConversationState.Chinese) },
    ScreenEntry("CHAT-03", "Everyday English", "chat", false) { ConversationScreen(it, state = ConversationState.English) },
    ScreenEntry("CHAT-04", "Luyện chào hỏi", "chat", false) { ConversationScreen(it, state = ConversationState.Responding) },
    ScreenEntry("CHAT-05", "Luyện chào hỏi", "chat", false) { ConversationScreen(it, state = ConversationState.SendError) },
    ScreenEntry("CHAT-06", "Lịch sử trò chuyện", "chat", false) { ChatHistoryScreen(it) },
)

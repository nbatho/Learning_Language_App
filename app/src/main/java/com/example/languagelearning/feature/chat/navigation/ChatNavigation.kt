package com.example.languagelearning.feature.chat.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.feature.chat.screens.*

/** Stable Figma IDs, named by destination meaning. */
object ChatRoutes {
    const val ChatHome = "CHAT-01"
    const val ConversationChinese = "CHAT-02"
    const val ConversationEnglish = "CHAT-03"
    const val ConversationResponding = "CHAT-04"
    const val ConversationSendError = "CHAT-05"
    const val ChatHistory = "CHAT-06"
}

val chatScreens = listOf(
    ScreenDefinition(route = ChatRoutes.ChatHome, title = "Chatbot học tập", feature = "chat", showBottomBar = false) { ChatHomeScreen(it) },
    ScreenDefinition(route = ChatRoutes.ConversationChinese, title = "Luyện chào hỏi", feature = "chat", showBottomBar = false) { ConversationScreen(it, state = ConversationState.Chinese) },
    ScreenDefinition(route = ChatRoutes.ConversationEnglish, title = "Everyday English", feature = "chat", showBottomBar = false) { ConversationScreen(it, state = ConversationState.English) },
    ScreenDefinition(route = ChatRoutes.ConversationResponding, title = "Luyện chào hỏi", feature = "chat", showBottomBar = false) { ConversationScreen(it, state = ConversationState.Responding) },
    ScreenDefinition(route = ChatRoutes.ConversationSendError, title = "Luyện chào hỏi", feature = "chat", showBottomBar = false) { ConversationScreen(it, state = ConversationState.SendError) },
    ScreenDefinition(route = ChatRoutes.ChatHistory, title = "Lịch sử trò chuyện", feature = "chat", showBottomBar = false) { ChatHistoryScreen(it) },
)

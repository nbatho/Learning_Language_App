package com.example.languagelearning.feature.chat.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.feature.chat.ChatViewModel
import com.example.languagelearning.feature.chat.screens.ChatHistoryInterface
import com.example.languagelearning.feature.chat.screens.ChatInterface

object ChatRoutes {
    const val ChatHome = "CHAT-01"
    const val ConversationChinese = "CHAT-02"
    const val ConversationEnglish = "CHAT-03"
    const val ChatHistory = "CHAT-06"
}

val chatScreens = listOf(
    ScreenDefinition(route = ChatRoutes.ChatHome, feature = "chat", showBottomBar = false),
    ScreenDefinition(route = ChatRoutes.ConversationChinese, feature = "chat", showBottomBar = false),
    ScreenDefinition(route = ChatRoutes.ConversationEnglish, feature = "chat", showBottomBar = false),
    ScreenDefinition(route = ChatRoutes.ChatHistory, feature = "chat", showBottomBar = false),
)

internal fun chatDestinations(
    chat: ChatViewModel? = null,
    languageCode: String = "zh",
    courseId: String? = null,
) = chatScreens.map { screen ->
    when (screen.route) {
        ChatRoutes.ChatHome, ChatRoutes.ConversationChinese, ChatRoutes.ConversationEnglish ->
            screen.copy(
                destination = { actions, _ ->
                    ChatInterface(screen.route, actions, chat, languageCode, courseId)
                },
            )
        ChatRoutes.ChatHistory ->
            screen.copy(
                destination = { actions, _ ->
                    ChatHistoryInterface(actions, chat, languageCode, courseId)
                },
            )
        else -> screen
    }
}

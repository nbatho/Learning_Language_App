package com.example.languagelearning.feature.chat.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.StudyScreen
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2Bindings
import com.example.languagelearning.core.ui.v2.V2Input
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.feature.chat.navigation.ChatRoutes

@Composable
internal fun ChatInterface(route: String, actions: ScreenActions) {
    var draft by rememberSaveable(route) { mutableStateOf("") }
    var sendAttempted by rememberSaveable(route) { mutableStateOf(false) }
    val home = route == ChatRoutes.ChatHome
    val inputNode = when (route) {
        ChatRoutes.ChatHome -> "298:8834"
        ChatRoutes.ConversationChinese -> "298:8898"
        else -> "298:8958"
    }
    val grammarPrompt = stringResource(R.string.chat_grammar_prompt)
    val editDraft: (String) -> Unit = {
        draft = it
        sendAttempted = false
    }
    val handlers = buildMap<String, () -> Unit> {
        put("Send") { if (draft.isNotBlank()) sendAttempted = true }
        if (home) put("298:8801") {
            if (grammarPrompt !in draft.lines()) {
                editDraft(if (draft.isBlank()) grammarPrompt else "$draft\n$grammarPrompt")
            }
        }
    }

    V2Screen(route, actions, V2Bindings(
        fields = mapOf(inputNode to V2Input(draft, editDraft)),
        handlers = handlers,
        texts = if (home) mapOf(
            "I298:8761;282:4250" to stringResource(R.string.chat_unavailable),
            "I298:8817;263:2770" to stringResource(R.string.chat_history_unavailable),
        ) else emptyMap(),
        message = if (!home && !sendAttempted) stringResource(R.string.chat_unavailable) else null,
        error = if (sendAttempted) stringResource(R.string.chat_send_unavailable) else null,
    ))
}

@Composable
internal fun ChatHistoryInterface(actions: ScreenActions) {
    StudyScreen {
        V2TopBar(stringResource(R.string.v2_chat_01_002), stringResource(R.string.v2_chat_06_002), actions.back)
        StudyText(stringResource(R.string.chat_history_unavailable), color = StudyColor.Muted)
    }
}

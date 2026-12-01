package com.example.languagelearning.feature.chat.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.OperationStatus
import com.example.languagelearning.core.ui.components.RequestStatus
import com.example.languagelearning.core.ui.components.StudyButton
import com.example.languagelearning.core.ui.components.StudyPanel
import com.example.languagelearning.core.ui.components.StudyScreen
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.V2Bindings
import com.example.languagelearning.core.ui.v2.V2Input
import com.example.languagelearning.core.ui.v2.V2Part
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.ChatMessage
import com.example.languagelearning.domain.model.ChatSession
import com.example.languagelearning.feature.chat.ChatViewModel
import com.example.languagelearning.feature.chat.navigation.ChatRoutes

@Composable
internal fun ChatInterface(
    route: String,
    actions: ScreenActions,
    viewModel: ChatViewModel? = null,
    activeLanguageCode: String = "zh",
    activeCourseId: String? = null,
) {
    if (viewModel == null) {
        UnavailableChatFallback(route, actions)
        return
    }
    if (route == ChatRoutes.ChatHome) {
        ChatHomeScreen(actions, viewModel, activeLanguageCode, activeCourseId)
    } else {
        ChatConversationScreen(route, actions, viewModel, activeLanguageCode, activeCourseId)
    }
}

@Composable
private fun ChatHomeScreen(
    actions: ScreenActions,
    viewModel: ChatViewModel,
    activeLanguageCode: String,
    activeCourseId: String?,
) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    var draft by rememberSaveable(ChatRoutes.ChatHome) { mutableStateOf("") }
    val grammarPrompt = stringResource(R.string.chat_grammar_prompt)
    val editDraft: (String) -> Unit = {
        draft = it
        viewModel.clearError()
    }
    val sendFromHome: () -> Unit = {
        if (draft.isNotBlank() && !state.sending) {
            val targetRoute = if (activeLanguageCode == "en") {
                ChatRoutes.ConversationEnglish
            } else {
                ChatRoutes.ConversationChinese
            }
            val text = draft
            viewModel.sendMessage(text, activeLanguageCode, activeCourseId) { draft = "" }
            actions.navigate(targetRoute)
        }
    }
    val handlers = mapOf(
        "Send" to sendFromHome,
        "298:8801" to {
            if (grammarPrompt !in draft.lines()) {
                editDraft(if (draft.isBlank()) grammarPrompt else "$draft\n$grammarPrompt")
            }
        },
    )
    V2Screen(
        ChatRoutes.ChatHome,
        actions,
        V2Bindings(
            fields = mapOf(
                "298:8834" to V2Input(
                    value = draft,
                    change = editDraft,
                    imeAction = ImeAction.Send,
                    submit = sendFromHome,
                ),
            ),
            handlers = handlers,
            busy = state.sending,
            error = state.error,
        ),
    )
}

@Composable
private fun ChatConversationScreen(
    route: String,
    actions: ScreenActions,
    viewModel: ChatViewModel,
    activeLanguageCode: String,
    activeCourseId: String?,
) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    val languageCode = if (route == ChatRoutes.ConversationEnglish) "en" else "zh"
    val courseId = activeCourseId?.takeIf { activeLanguageCode == languageCode }
    val inputNode = if (route == ChatRoutes.ConversationChinese) "298:8898" else "298:8958"
    var draft by rememberSaveable(route) { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(route, state.accountId) {
        viewModel.openLanguage(languageCode, courseId)
    }

    val totalItems = state.messages.size + if (state.pendingMessage != null) 2 else 0
    LaunchedEffect(totalItems) {
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    val editDraft: (String) -> Unit = {
        draft = it
        viewModel.clearError()
    }
    val send: () -> Unit = {
        if (draft.isNotBlank() && !state.sending) {
            viewModel.sendMessage(draft, languageCode, courseId) { draft = "" }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(StudyColor.Background.resolve()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                V2Part(route, "V2/TopBar", Modifier.fillMaxWidth(), actions = actions)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ChatActionPill(
                        label = stringResource(R.string.chat_new_session),
                        enabled = !state.sending && !state.loadingSession,
                        onClick = { viewModel.startNewSession(languageCode, courseId) },
                    )
                    ChatActionPill(
                        label = stringResource(R.string.chat_history_open),
                        enabled = !state.sending,
                        onClick = { actions.navigate(ChatRoutes.ChatHistory) },
                    )
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.loadingSession && state.messages.isEmpty()) {
                    item(key = "loading") {
                        RequestStatus(
                            loading = true,
                            error = null,
                            retryLabel = stringResource(R.string.chat_retry),
                            onRetry = { viewModel.openLanguage(languageCode, courseId, force = true) },
                            loadingMessage = stringResource(R.string.chat_loading_session),
                        )
                    }
                } else if (state.messages.isEmpty() && state.pendingMessage == null && state.error == null) {
                    item(key = "empty") {
                        EmptyChatWelcome(
                            languageCode = languageCode,
                            enabled = !state.sending,
                            onPickPrompt = { suggestion ->
                                viewModel.sendMessage(suggestion, languageCode, courseId)
                            },
                        )
                    }
                }

                items(state.messages, key = { it.id }) { message ->
                    ChatBubble(message)
                }

                if (state.messagesNextCursor != null) {
                    item(key = "load-more") {
                        StudyButton(
                            label = stringResource(R.string.chat_history_load_more),
                            onClick = viewModel::loadMoreMessages,
                            background = StudyColor.Surface,
                            loading = state.loadingMoreMessages,
                        )
                    }
                }

                state.pendingMessage?.let { pending ->
                    item(key = "pending-user") {
                        UserMessageBubble(content = pending, timeLabel = null)
                    }
                    item(key = "pending-ai") {
                        ThinkingBubble(stringResource(R.string.chat_thinking))
                    }
                }
            }

            if (state.error != null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                ) {
                    OperationStatus(state.error, null)
                }
            }

            V2Part(
                route = route,
                name = "Composer",
                modifier = Modifier.fillMaxWidth(),
                actions = actions,
                bindings = V2Bindings(
                    fields = mapOf(
                        inputNode to V2Input(
                            value = draft,
                            change = editDraft,
                            imeAction = ImeAction.Send,
                            submit = send,
                        ),
                    ),
                    handlers = mapOf("Send" to send),
                    busy = state.sending,
                ),
            )
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val timeLabel = remember(message.createdAt) { formatMessageTime(message.createdAt) }
    if (message.role == "user") {
        UserMessageBubble(content = message.content, timeLabel = timeLabel)
    } else {
        AssistantMessageCard(content = message.content, timeLabel = timeLabel)
    }
}

@Composable
private fun UserMessageBubble(content: String, timeLabel: String?) {
    val shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp)
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .widthIn(max = 296.dp)
                .clip(shape)
                .background(StudyColor.Highlight.resolve())
                .border(1.5.dp, StudyColor.PrimaryEdge.resolve(), shape)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            StudyText(
                text = content,
                size = 15,
                lineHeight = 22,
                color = StudyColor.Heading,
            )
        }
        if (timeLabel != null) {
            StudyText(
                text = timeLabel,
                size = 11,
                lineHeight = 14,
                color = StudyColor.Muted,
                modifier = Modifier.padding(end = 4.dp),
            )
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun AssistantMessageCard(content: String, timeLabel: String?) {
    val clipboard = LocalClipboardManager.current
    var copied by remember(content) { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1_800L)
            copied = false
        }
    }
    val shape = RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(StudyColor.Surface.resolve())
            .border(1.5.dp, StudyColor.Border.resolve(), shape)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TutorAvatarBadge()
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    StudyText(
                        text = stringResource(R.string.chat_role_tutor),
                        size = 13,
                        lineHeight = 17,
                        weight = FontWeight.ExtraBold,
                        color = StudyColor.Heading,
                    )
                    if (timeLabel != null) {
                        StudyText(
                            text = timeLabel,
                            size = 11,
                            lineHeight = 14,
                            color = StudyColor.Muted,
                        )
                    }
                }
            }
            val copyShape = RoundedCornerShape(999.dp)
            Box(
                Modifier
                    .heightIn(min = 30.dp)
                    .clip(copyShape)
                    .background(StudyColor.Track.resolve())
                    .clickable(role = Role.Button) {
                        clipboard.setText(AnnotatedString(stripMarkdownForCopy(content)))
                        copied = true
                    }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center,
            ) {
                StudyText(
                    text = stringResource(if (copied) R.string.chat_copied else R.string.chat_copy),
                    size = 12,
                    lineHeight = 16,
                    weight = FontWeight.Bold,
                    color = if (copied) StudyColor.SuccessInk else StudyColor.Muted,
                )
            }
        }
        HorizontalDivider(color = StudyColor.Border.resolve())
        ChatMarkdownContent(content = content)
    }
}

@Composable
private fun TutorAvatarBadge() {
    Box(
        Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(StudyColor.BlueTint.resolve())
            .border(1.dp, StudyColor.Blue.resolve(), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        StudyText(
            text = "AI",
            size = 11,
            lineHeight = 14,
            weight = FontWeight.ExtraBold,
            color = StudyColor.BlueInk,
        )
    }
}

@Composable
private fun ThinkingBubble(label: String) {
    val transition = rememberInfiniteTransition(label = "chat-thinking")
    val dotAlphas = List(3) { index ->
        transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 550),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset(index * 160),
            ),
            label = "dot-$index",
        )
    }
    val shape = RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    Row(
        Modifier
            .clip(shape)
            .background(StudyColor.Surface.resolve())
            .border(1.5.dp, StudyColor.Border.resolve(), shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TutorAvatarBadge()
        StudyText(text = label, size = 14, lineHeight = 20, color = StudyColor.Muted)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            dotAlphas.forEach { alpha ->
                Box(
                    Modifier
                        .size(6.dp)
                        .alpha(alpha.value)
                        .clip(CircleShape)
                        .background(StudyColor.Blue.resolve()),
                )
            }
        }
    }
}

@Composable
private fun EmptyChatWelcome(languageCode: String, enabled: Boolean, onPickPrompt: (String) -> Unit) {
    val starters = if (languageCode == "en") {
        listOf(
            stringResource(R.string.chat_starter_en_1),
            stringResource(R.string.chat_starter_en_2),
            stringResource(R.string.chat_starter_en_3),
        )
    } else {
        listOf(
            stringResource(R.string.chat_starter_zh_1),
            stringResource(R.string.chat_starter_zh_2),
            stringResource(R.string.chat_starter_zh_3),
        )
    }
    StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, gap = 10) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            TutorAvatarBadge()
            StudyText(
                text = stringResource(R.string.chat_welcome_title),
                size = 16,
                lineHeight = 22,
                weight = FontWeight.ExtraBold,
                color = StudyColor.Heading,
            )
        }
        StudyText(
            text = stringResource(if (languageCode == "en") R.string.chat_empty_hint_en else R.string.chat_empty_hint_zh),
            color = StudyColor.Muted,
            size = 14,
            lineHeight = 20,
        )
        HorizontalDivider(color = StudyColor.Border.resolve())
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            starters.forEach { prompt ->
                val chipShape = RoundedCornerShape(12.dp)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(chipShape)
                        .background(StudyColor.Track.resolve())
                        .clickable(enabled = enabled, role = Role.Button) { onPickPrompt(prompt) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    StudyText(
                        text = prompt,
                        size = 14,
                        lineHeight = 20,
                        weight = FontWeight.SemiBold,
                        color = StudyColor.Heading,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatActionPill(label: String, enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        Modifier
            .heightIn(min = 36.dp)
            .clip(shape)
            .background(StudyColor.Surface.resolve())
            .border(1.5.dp, StudyColor.Border.resolve(), shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        StudyText(
            text = label,
            size = 13,
            lineHeight = 18,
            weight = FontWeight.Bold,
            color = if (enabled) StudyColor.Heading else StudyColor.Muted,
        )
    }
}

@Composable
private fun UnavailableChatFallback(route: String, actions: ScreenActions) {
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
        if (home) {
            put("298:8801") {
                if (grammarPrompt !in draft.lines()) {
                    editDraft(if (draft.isBlank()) grammarPrompt else "$draft\n$grammarPrompt")
                }
            }
        }
    }

    V2Screen(
        route,
        actions,
        V2Bindings(
            fields = mapOf(inputNode to V2Input(draft, editDraft)),
            handlers = handlers,
            texts = if (home) {
                mapOf(
                    "I298:8761;282:4250" to stringResource(R.string.chat_unavailable),
                    "I298:8817;263:2770" to stringResource(R.string.chat_history_unavailable),
                )
            } else {
                emptyMap()
            },
            message = if (!home && !sendAttempted) stringResource(R.string.chat_unavailable) else null,
            error = if (sendAttempted) stringResource(R.string.chat_send_unavailable) else null,
        ),
    )
}

@Composable
internal fun ChatHistoryInterface(
    actions: ScreenActions,
    viewModel: ChatViewModel? = null,
    activeLanguageCode: String = "zh",
    activeCourseId: String? = null,
) {
    if (viewModel == null) {
        StudyScreen {
            V2TopBar(stringResource(R.string.v2_chat_01_002), stringResource(R.string.v2_chat_06_002), actions.back)
            StudyText(stringResource(R.string.chat_history_unavailable), color = StudyColor.Muted)
        }
        return
    }

    val state = viewModel.state.collectAsStateWithLifecycle().value
    LaunchedEffect(state.accountId) {
        viewModel.loadHistory(force = true)
    }

    StudyScreen {
        V2TopBar(stringResource(R.string.v2_chat_01_002), stringResource(R.string.v2_chat_06_002), actions.back)
        StudyButton(
            label = stringResource(R.string.chat_new_session),
            onClick = {
                viewModel.startNewSession(activeLanguageCode, activeCourseId) { created ->
                    actions.navigate(
                        if (created.languageCode == "en") ChatRoutes.ConversationEnglish else ChatRoutes.ConversationChinese,
                    )
                }
            },
            loading = state.loadingSession,
        )
        RequestStatus(
            loading = state.loadingSessions && state.sessions.isEmpty(),
            error = state.sessionsError,
            retryLabel = stringResource(R.string.chat_retry),
            onRetry = { viewModel.loadHistory(force = true) },
            loadingMessage = stringResource(R.string.chat_loading_history),
        )
        if (!state.loadingSessions && state.sessionsError == null && state.sessions.isEmpty()) {
            StudyText(stringResource(R.string.chat_history_empty), color = StudyColor.Muted)
        }
        state.sessions.forEach { session ->
            ChatHistorySessionCard(
                session = session,
                deleting = state.deletingSessionId == session.id,
                onOpen = {
                    viewModel.openSession(session)
                    actions.navigate(
                        if (session.languageCode == "en") ChatRoutes.ConversationEnglish else ChatRoutes.ConversationChinese,
                    )
                },
                onDelete = { viewModel.deleteSession(session.id) },
            )
        }
        if (state.sessionsNextCursor != null) {
            StudyButton(
                label = stringResource(R.string.chat_history_load_more),
                onClick = viewModel::loadMoreHistory,
                background = StudyColor.Surface,
                loading = state.loadingSessions,
            )
        }
    }
}

@Composable
private fun ChatHistorySessionCard(
    session: ChatSession,
    deleting: Boolean,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    val languageLabel = stringResource(
        if (session.languageCode == "en") R.string.chat_lang_en else R.string.chat_lang_zh,
    )
    val countLabel = stringResource(R.string.chat_message_count, session.messageCount)
    StudyPanel(
        color = StudyColor.Surface,
        border = StudyColor.Border,
        onClick = onOpen,
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                StudyText(
                    text = session.title.ifBlank { stringResource(R.string.chat_untitled_session) },
                    size = 16,
                    lineHeight = 22,
                    weight = FontWeight.Bold,
                    color = StudyColor.Heading,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                StudyText(
                    text = "$languageLabel · $countLabel",
                    size = 13,
                    lineHeight = 18,
                    color = StudyColor.Muted,
                )
            }
            ChatActionPill(
                label = stringResource(R.string.chat_history_delete),
                enabled = !deleting,
                onClick = onDelete,
            )
        }
    }
}

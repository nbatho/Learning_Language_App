package com.example.languagelearning.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.model.ChatMessage
import com.example.languagelearning.domain.model.ChatSession
import com.example.languagelearning.domain.repository.ChatRepository
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatUiState(
    val accountId: String? = null,
    val activeSession: ChatSession? = null,
    val messages: List<ChatMessage> = emptyList(),
    val messagesNextCursor: String? = null,
    val loadingSession: Boolean = false,
    val loadingMoreMessages: Boolean = false,
    val sending: Boolean = false,
    val pendingMessage: String? = null,
    val error: String? = null,
    val sessions: List<ChatSession> = emptyList(),
    val sessionsNextCursor: String? = null,
    val loadingSessions: Boolean = false,
    val sessionsLoaded: Boolean = false,
    val sessionsError: String? = null,
    val deletingSessionId: String? = null,
)

class ChatViewModel(private val chat: ChatRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(ChatUiState())
    val state = mutableState.asStateFlow()

    private var userId: String? = null
    private var sessionJob: Job? = null
    private var sendJob: Job? = null
    private var historyJob: Job? = null

    private var pendingRetryKey: String? = null
    private var pendingClientRequestId: String? = null

    fun initialize(id: String?) {
        if (userId == id) return
        sessionJob?.cancel()
        sendJob?.cancel()
        historyJob?.cancel()
        userId = id
        pendingRetryKey = null
        pendingClientRequestId = null
        mutableState.value = ChatUiState(accountId = id)
    }

    fun clearError() {
        if (state.value.error != null) {
            mutableState.value = state.value.copy(error = null)
        }
    }

    fun openLanguage(languageCode: String, courseId: String? = null, force: Boolean = false) {
        val account = userId ?: return
        val current = state.value
        if (!force && current.activeSession?.languageCode == languageCode) return
        if (current.loadingSession && !force) return
        sessionJob?.cancel()
        mutableState.value = current.copy(
            activeSession = if (current.activeSession?.languageCode == languageCode) current.activeSession else null,
            messages = if (current.activeSession?.languageCode == languageCode) current.messages else emptyList(),
            messagesNextCursor = null,
            loadingSession = true,
            error = null,
        )
        sessionJob = viewModelScope.launch {
            try {
                val session = chat.getCurrentSession(languageCode, courseId)
                val page = chat.listMessages(session.id, order = "asc", limit = MESSAGE_PAGE_SIZE)
                if (userId != account) return@launch
                mutableState.value = state.value.copy(
                    activeSession = session,
                    messages = page.items,
                    messagesNextCursor = page.nextCursor,
                    sessions = upsertSession(state.value.sessions, session),
                )
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (userId == account) {
                    mutableState.value = state.value.copy(error = errorMessage(error))
                }
            } finally {
                if (userId == account) {
                    mutableState.value = state.value.copy(loadingSession = false)
                }
            }
        }
    }

    fun openSession(session: ChatSession) {
        val account = userId ?: return
        sessionJob?.cancel()
        pendingRetryKey = null
        pendingClientRequestId = null
        mutableState.value = state.value.copy(
            activeSession = session,
            messages = emptyList(),
            messagesNextCursor = null,
            loadingSession = true,
            error = null,
        )
        sessionJob = viewModelScope.launch {
            try {
                val page = chat.listMessages(session.id, order = "asc", limit = MESSAGE_PAGE_SIZE)
                if (userId != account) return@launch
                mutableState.value = state.value.copy(
                    activeSession = session,
                    messages = page.items,
                    messagesNextCursor = page.nextCursor,
                )
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (userId == account) {
                    mutableState.value = state.value.copy(error = errorMessage(error))
                }
            } finally {
                if (userId == account) {
                    mutableState.value = state.value.copy(loadingSession = false)
                }
            }
        }
    }

    fun startNewSession(languageCode: String, courseId: String? = null, onCreated: ((ChatSession) -> Unit)? = null) {
        val account = userId ?: return
        if (state.value.sending || state.value.loadingSession) return
        sessionJob?.cancel()
        pendingRetryKey = null
        pendingClientRequestId = null
        mutableState.value = state.value.copy(
            loadingSession = true,
            error = null,
        )
        sessionJob = viewModelScope.launch {
            try {
                val created = chat.createSession(languageCode, courseId)
                if (userId != account) return@launch
                mutableState.value = state.value.copy(
                    activeSession = created,
                    messages = emptyList(),
                    messagesNextCursor = null,
                    sessions = upsertSession(state.value.sessions, created),
                )
                onCreated?.invoke(created)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (userId == account) {
                    mutableState.value = state.value.copy(error = errorMessage(error))
                }
            } finally {
                if (userId == account) {
                    mutableState.value = state.value.copy(loadingSession = false)
                }
            }
        }
    }

    fun loadMoreMessages() {
        val account = userId ?: return
        val current = state.value
        val sessionId = current.activeSession?.id ?: return
        val cursor = current.messagesNextCursor ?: return
        if (current.loadingMoreMessages || current.loadingSession) return
        mutableState.value = current.copy(loadingMoreMessages = true, error = null)
        viewModelScope.launch {
            try {
                val page = chat.listMessages(sessionId, order = "asc", limit = MESSAGE_PAGE_SIZE, cursor = cursor)
                if (userId != account || state.value.activeSession?.id != sessionId) return@launch
                val merged = (state.value.messages + page.items).distinctBy { it.id }.sortedBy { it.sequenceNo }
                mutableState.value = state.value.copy(
                    messages = merged,
                    messagesNextCursor = page.nextCursor,
                )
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (userId == account) {
                    mutableState.value = state.value.copy(error = errorMessage(error))
                }
            } finally {
                if (userId == account) {
                    mutableState.value = state.value.copy(loadingMoreMessages = false)
                }
            }
        }
    }

    fun sendMessage(
        rawContent: String,
        languageCode: String,
        courseId: String? = null,
        onSent: (() -> Unit)? = null,
    ) {
        val account = userId ?: return
        val content = rawContent.trim()
        if (content.isEmpty() || state.value.sending) return

        val existingSession = state.value.activeSession?.takeIf { it.languageCode == languageCode }
        val retryKey = "${existingSession?.id ?: languageCode}:$content"
        val clientRequestId = if (pendingRetryKey == retryKey && pendingClientRequestId != null) {
            pendingClientRequestId!!
        } else {
            UUID.randomUUID().toString().also {
                pendingRetryKey = retryKey
                pendingClientRequestId = it
            }
        }

        mutableState.value = state.value.copy(
            sending = true,
            pendingMessage = content,
            error = null,
        )
        sendJob = viewModelScope.launch {
            try {
                val session = existingSession ?: chat.getCurrentSession(languageCode, courseId).also { resolved ->
                    if (userId != account) return@launch
                    val history = chat.listMessages(resolved.id, order = "asc", limit = MESSAGE_PAGE_SIZE)
                    if (userId != account) return@launch
                    mutableState.value = state.value.copy(
                        activeSession = resolved,
                        messages = history.items,
                        messagesNextCursor = history.nextCursor,
                    )
                }
                val reply = chat.sendMessage(session.id, content, clientRequestId)
                if (userId != account) return@launch
                pendingRetryKey = null
                pendingClientRequestId = null
                val updatedMessages = (state.value.messages + listOf(reply.userMessage, reply.assistantMessage))
                    .distinctBy { it.id }
                    .sortedBy { it.sequenceNo }
                mutableState.value = state.value.copy(
                    activeSession = reply.session,
                    messages = updatedMessages,
                    pendingMessage = null,
                    error = null,
                    sessions = upsertSession(state.value.sessions, reply.session),
                )
                onSent?.invoke()
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (userId == account) {
                    mutableState.value = state.value.copy(
                        pendingMessage = null,
                        error = errorMessage(error),
                    )
                }
            } finally {
                if (userId == account) {
                    mutableState.value = state.value.copy(sending = false)
                }
            }
        }
    }

    fun loadHistory(force: Boolean = false) {
        val account = userId ?: return
        val current = state.value
        if (current.loadingSessions || (current.sessionsLoaded && !force)) return
        fetchHistory(account, cursor = null)
    }

    fun loadMoreHistory() {
        val account = userId ?: return
        val current = state.value
        if (current.loadingSessions) return
        val cursor = current.sessionsNextCursor ?: return
        fetchHistory(account, cursor = cursor)
    }

    private fun fetchHistory(account: String, cursor: String?) {
        historyJob?.cancel()
        mutableState.value = state.value.copy(loadingSessions = true, sessionsError = null)
        historyJob = viewModelScope.launch {
            try {
                val page = chat.listSessions(limit = SESSION_PAGE_SIZE, cursor = cursor)
                if (userId != account) return@launch
                val base = if (cursor == null) emptyList() else state.value.sessions
                mutableState.value = state.value.copy(
                    sessions = (base + page.items).distinctBy { it.id },
                    sessionsNextCursor = page.nextCursor,
                    sessionsLoaded = true,
                )
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (userId == account) {
                    mutableState.value = state.value.copy(sessionsError = errorMessage(error))
                }
            } finally {
                if (userId == account) {
                    mutableState.value = state.value.copy(loadingSessions = false)
                }
            }
        }
    }

    fun deleteSession(sessionId: String) {
        val account = userId ?: return
        if (state.value.deletingSessionId != null) return
        mutableState.value = state.value.copy(deletingSessionId = sessionId, sessionsError = null)
        viewModelScope.launch {
            try {
                chat.deleteSession(sessionId)
                if (userId != account) return@launch
                val remaining = state.value.sessions.filterNot { it.id == sessionId }
                val clearingActive = state.value.activeSession?.id == sessionId
                mutableState.value = state.value.copy(
                    sessions = remaining,
                    activeSession = if (clearingActive) null else state.value.activeSession,
                    messages = if (clearingActive) emptyList() else state.value.messages,
                    messagesNextCursor = if (clearingActive) null else state.value.messagesNextCursor,
                )
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (userId == account) {
                    mutableState.value = state.value.copy(sessionsError = errorMessage(error))
                }
            } finally {
                if (userId == account) {
                    mutableState.value = state.value.copy(deletingSessionId = null)
                }
            }
        }
    }

    private fun upsertSession(existing: List<ChatSession>, session: ChatSession): List<ChatSession> =
        listOf(session) + existing.filterNot { it.id == session.id }

    companion object {
        private const val MESSAGE_PAGE_SIZE = 50
        private const val SESSION_PAGE_SIZE = 30
    }
}

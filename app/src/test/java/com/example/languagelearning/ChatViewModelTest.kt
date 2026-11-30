package com.example.languagelearning

import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.ChatMessage
import com.example.languagelearning.domain.model.ChatReply
import com.example.languagelearning.domain.model.ChatSession
import com.example.languagelearning.domain.model.Paged
import com.example.languagelearning.domain.repository.ChatRepository
import com.example.languagelearning.feature.chat.ChatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {
    @Before fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private class FakeChatRepository : ChatRepository {
        val sentRequestIds = mutableListOf<String?>()
        var failNextSend: Exception? = null
        private var counter = 0
        val sessions = mutableListOf<ChatSession>()
        val messagesBySession = mutableMapOf<String, MutableList<ChatMessage>>()

        private fun newSession(languageCode: String, courseId: String? = null, title: String = ""): ChatSession {
            val id = "sess-${++counter}"
            return ChatSession(
                id = id,
                languageCode = languageCode,
                courseId = courseId,
                title = title,
                status = "active",
                messageCount = 0,
                lastMessageAt = "2026-11-30T15:00:00Z",
                createdAt = "2026-11-30T15:00:00Z",
                updatedAt = "2026-11-30T15:00:00Z",
            ).also {
                sessions.add(0, it)
                messagesBySession[id] = mutableListOf()
            }
        }

        override suspend fun getCurrentSession(languageCode: String, courseId: String?): ChatSession =
            sessions.firstOrNull { it.languageCode == languageCode && it.status == "active" }
                ?: newSession(languageCode, courseId)

        override suspend fun listSessions(
            languageCode: String?,
            status: String?,
            limit: Int?,
            cursor: String?,
        ): Paged<ChatSession> = Paged(
            sessions.filter {
                (languageCode == null || it.languageCode == languageCode) &&
                    (status == null || it.status == status)
            },
            null,
        )

        override suspend fun createSession(languageCode: String, courseId: String?, title: String?): ChatSession =
            newSession(languageCode, courseId, title.orEmpty())

        override suspend fun listMessages(
            sessionId: String,
            order: String,
            limit: Int?,
            cursor: String?,
        ): Paged<ChatMessage> = Paged(messagesBySession[sessionId].orEmpty().toList(), null)

        override suspend fun sendMessage(
            sessionId: String,
            content: String,
            clientRequestId: String?,
        ): ChatReply {
            sentRequestIds += clientRequestId
            failNextSend?.let {
                failNextSend = null
                throw it
            }
            val list = messagesBySession.getOrPut(sessionId) { mutableListOf() }
            val userMsg = ChatMessage(
                id = "m-${++counter}",
                sessionId = sessionId,
                sequenceNo = list.size + 1,
                role = "user",
                content = content,
                replyToMessageId = null,
                createdAt = "2026-11-30T15:01:00Z",
            )
            val aiMsg = ChatMessage(
                id = "m-${++counter}",
                sessionId = sessionId,
                sequenceNo = list.size + 2,
                role = "assistant",
                content = "AI reply to: $content",
                replyToMessageId = userMsg.id,
                createdAt = "2026-11-30T15:01:01Z",
            )
            list += userMsg
            list += aiMsg
            val index = sessions.indexOfFirst { it.id == sessionId }
            val updated = sessions[index].copy(
                title = sessions[index].title.ifBlank { content },
                messageCount = list.size,
                lastMessageAt = aiMsg.createdAt,
            )
            sessions[index] = updated
            return ChatReply(updated, userMsg, aiMsg)
        }

        override suspend fun updateSession(sessionId: String, title: String?, status: String?): ChatSession {
            val index = sessions.indexOfFirst { it.id == sessionId }
            val updated = sessions[index].copy(
                title = title ?: sessions[index].title,
                status = status ?: sessions[index].status,
            )
            sessions[index] = updated
            return updated
        }

        override suspend fun deleteSession(sessionId: String) {
            sessions.removeAll { it.id == sessionId }
            messagesBySession.remove(sessionId)
        }
    }

    @Test
    fun sendingReusesClientRequestIdOnRetryAndClearsDraftOnlyOnSuccess() = runTest {
        val repo = FakeChatRepository()
        val vm = ChatViewModel(repo)
        vm.initialize("user-1")
        vm.openLanguage("en")
        advanceUntilIdle()

        var clearedCount = 0
        repo.failNextSend = AppException("SERVICE_UNAVAILABLE", "Dịch vụ AI tạm thời chưa sẵn sàng.", status = 503)
        vm.sendMessage("an com trong tieng anh", "en") { clearedCount++ }
        advanceUntilIdle()

        assertEquals(0, clearedCount)
        assertNotNull(vm.state.value.error)
        assertTrue(vm.state.value.messages.isEmpty())

        vm.sendMessage("an com trong tieng anh", "en") { clearedCount++ }
        advanceUntilIdle()

        assertEquals(1, clearedCount)
        assertNull(vm.state.value.error)
        assertEquals(2, vm.state.value.messages.size)
        assertEquals("AI reply to: an com trong tieng anh", vm.state.value.messages[1].content)
        assertEquals(2, repo.sentRequestIds.size)
        assertNotNull(repo.sentRequestIds[0])
        assertEquals(repo.sentRequestIds[0], repo.sentRequestIds[1])
    }

    @Test
    fun historySupportsCreatingSwitchingDeletingAndAccountReset() = runTest {
        val repo = FakeChatRepository()
        val vm = ChatViewModel(repo)
        vm.initialize("user-1")

        vm.startNewSession("zh")
        advanceUntilIdle()
        val zhId = requireNotNull(vm.state.value.activeSession).id
        vm.sendMessage("你好 là gì?", "zh")
        advanceUntilIdle()

        vm.loadHistory(force = true)
        advanceUntilIdle()
        assertEquals(1, vm.state.value.sessions.size)
        assertEquals("你好 là gì?", vm.state.value.sessions[0].title)

        vm.deleteSession(zhId)
        advanceUntilIdle()
        assertTrue(vm.state.value.sessions.isEmpty())
        assertNull(vm.state.value.activeSession)

        vm.initialize("user-2")
        assertEquals("user-2", vm.state.value.accountId)
        assertFalse(vm.state.value.sessionsLoaded)
    }
}

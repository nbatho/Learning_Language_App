package com.example.languagelearning

import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.practice.DefaultPracticeRepository
import com.example.languagelearning.data.practice.PracticeApi
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.PracticeRepository
import com.example.languagelearning.domain.request.ClientRequestIds
import com.example.languagelearning.feature.practice.SelfPracticeViewModel
import com.google.gson.JsonParser
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SelfPracticeTest {
    private fun json(body: String, status: Int = 200) = MockResponse().setResponseCode(status)
        .setHeader("Content-Type", "application/json").setBody(body)
    private fun promptJson(id: String, skill: String = "writing") =
        """{"id":"$id","lessonId":"lesson-1","skill":"$skill","prompt":"Đề $id","guidance":"Gợi ý"}"""

    private fun repository(server: MockWebServer): DefaultPracticeRepository {
        val retrofit = createRetrofit(server.url("/api/v2/").toString())
        val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
            override fun read(): StoredToken? = null
            override fun write(token: StoredToken) = Unit
            override fun clear() = Unit
        })
        session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "An", null)), session.version)
        return DefaultPracticeRepository(retrofit.create(PracticeApi::class.java), session)
    }

    @Test fun promptsArePagedPerSkillAndCheckedAgainstTheRequestedSkill() = runBlocking {
        MockWebServer().use { server ->
            val practice = repository(server)
            server.enqueue(json("""{"data":{"items":[${promptJson("w1")}],"nextCursor":"w1"}}"""))
            val page = practice.listWritingPrompts(" course-a ", 20, null)
            assertEquals("/api/v2/practice/writing-prompts?courseId=course-a&limit=20", server.takeRequest().path)
            assertEquals(listOf("w1"), page.prompts.map { it.id })
            assertEquals("w1", page.nextCursor)

            server.enqueue(json("""{"data":{"items":[${promptJson("s1", "speaking")}],"nextCursor":null}}"""))
            val speaking = practice.listSpeakingPrompts("course-a", 20, "s0")
            assertEquals("/api/v2/practice/speaking-prompts?courseId=course-a&limit=20&cursor=s0", server.takeRequest().path)
            assertNull(speaking.nextCursor)

            server.enqueue(json("""{"data":{"items":[${promptJson("x", "speaking")}],"nextCursor":null}}"""))
            assertEquals("Đề nói trong danh sách viết là dữ liệu hỏng", "INVALID_RESPONSE",
                (runCatching { practice.listWritingPrompts("course-a", 20, null) }.exceptionOrNull() as AppException).code)

            server.enqueue(json("""{"error":{"code":"FORBIDDEN","message":"Writing is disabled.","details":[]}}""", 403))
            val locked = runCatching { practice.listWritingPrompts("course-a", 20, null) }.exceptionOrNull() as AppException
            assertEquals(403, locked.status)
            assertTrue(locked.message.contains("ghi danh"))
        }
    }

    @Test fun completionSendsOnlyTheFactOfPractising() = runBlocking {
        MockWebServer().use { server ->
            val practice = repository(server)
            server.enqueue(json("""{"data":{"id":"rec-1","status":"recorded"}}"""))
            val receipt = practice.recordSelfPractice(RecordSelfPracticeCommand("w1", "writing", "2026-11-26T08:00:00Z", 300, "req-1"))
            assertEquals(Receipt("rec-1", "recorded"), receipt)
            val request = server.takeRequest()
            assertEquals("/api/v2/practice/self-practice", request.path)
            assertEquals(JsonParser.parseString("""{"promptId":"w1","skill":"writing","practicedAt":"2026-11-26T08:00:00Z","durationSeconds":300,"clientRequestId":"req-1"}"""),
                JsonParser.parseString(request.body.readUtf8()))
            assertTrue(runCatching { practice.recordSelfPractice(RecordSelfPracticeCommand("w1", "writing", "2026-11-26T08:00:00Z", 86_401, "req-2")) }
                .exceptionOrNull() is IllegalArgumentException)
            assertEquals(1, server.requestCount)
        }
    }

    private class FakePractice : PracticeRepository {
        val pages = mutableMapOf<Pair<SelfPracticeSkill, String?>, PracticePromptPage>()
        val records = mutableListOf<RecordSelfPracticeCommand>()
        var recordError: Exception? = null
        var listError: Exception? = null
        override suspend fun listWritingPrompts(courseId: String, limit: Int?, cursor: String?) = page(SelfPracticeSkill.WRITING, cursor)
        override suspend fun listSpeakingPrompts(courseId: String, limit: Int?, cursor: String?) = page(SelfPracticeSkill.SPEAKING, cursor)
        private fun page(skill: SelfPracticeSkill, cursor: String?): PracticePromptPage { listError?.let { throw it }; return pages.getValue(skill to cursor) }
        override suspend fun recordSelfPractice(command: RecordSelfPracticeCommand): Receipt {
            records += command
            recordError?.let { throw it }
            return Receipt("rec-${records.size}", "recorded")
        }
        override suspend fun startPracticeSession(lessonId: String, contentVersion: Int, clientRequestId: String): PracticeSession = throw UnsupportedOperationException()
        override suspend fun getPracticeSession(sessionId: String): PracticeSession = throw UnsupportedOperationException()
        override suspend fun abandonPracticeSession(sessionId: String): PracticeSession = throw UnsupportedOperationException()
    }

    private fun prompt(id: String, skill: SelfPracticeSkill = SelfPracticeSkill.WRITING) = PracticePrompt(id, "lesson-1", skill.code, "Đề $id")

    private fun run(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try { block() } finally { Dispatchers.resetMain() }
    }

    @Test fun promptListsLoadPerSkillAndLoadMoreAppends() = run {
        val practice = FakePractice().apply {
            pages[SelfPracticeSkill.WRITING to null] = PracticePromptPage(listOf(prompt("w1")), "w1")
            pages[SelfPracticeSkill.WRITING to "w1"] = PracticePromptPage(listOf(prompt("w1"), prompt("w2")), null)
            pages[SelfPracticeSkill.SPEAKING to null] = PracticePromptPage(listOf(prompt("s1", SelfPracticeSkill.SPEAKING)), null)
        }
        val model = SelfPracticeViewModel(practice, ClientRequestIds()).apply { initialize("user", "course-a") }
        model.load(); advanceUntilIdle()
        assertTrue(model.state.value.list.canLoadMore)
        model.load(more = true); advanceUntilIdle()
        assertEquals("Đề lặp lại ở trang sau không bị nhân đôi", listOf("w1", "w2"), model.state.value.list.prompts.map { it.id })
        assertFalse(model.state.value.list.canLoadMore)
        model.selectSkill(SelfPracticeSkill.SPEAKING); advanceUntilIdle()
        assertEquals(listOf("s1"), model.state.value.list.prompts.map { it.id })
        model.selectSkill(SelfPracticeSkill.WRITING)
        assertEquals("Danh sách từng kỹ năng được giữ lại", 2, model.state.value.list.prompts.size)
    }

    @Test fun completionRecordsTheMeasuredDurationAndTheWritingNeverLeavesTheDevice() = run {
        var now = Instant.parse("2026-11-26T08:00:00.400Z").toEpochMilli()
        val practice = FakePractice()
        val model = SelfPracticeViewModel(practice, ClientRequestIds(), { now }).apply { initialize("user", "course-a") }
        model.open(prompt("w1"))
        model.draft("Bài viết riêng tư")
        now += 7 * 60_000L + 900
        model.complete(); model.complete(); advanceUntilIdle()
        val record = practice.records.single()
        assertEquals(RecordSelfPracticeCommand("w1", "writing", "2026-11-26T08:07:01Z", 420, record.clientRequestId), record)
        assertFalse(record.toString().contains("riêng tư"))
        assertTrue(model.state.value.saved)
        assertEquals("", model.state.value.draft)
    }

    @Test fun aLostResponseIsReplayedWithTheSamePayloadAndId() = run {
        var now = 1_800_000_000_000L
        val practice = FakePractice().apply { recordError = IOException("offline") }
        val model = SelfPracticeViewModel(practice, ClientRequestIds(), { now }).apply { initialize("user", "course-a") }
        model.open(prompt("s1", SelfPracticeSkill.SPEAKING))
        now += 60_000
        model.complete(); advanceUntilIdle()
        assertNotNull(model.state.value.error)
        now += 30_000
        practice.recordError = null
        model.complete(); advanceUntilIdle()
        assertEquals(2, practice.records.size)
        assertEquals("Gửi lại đúng payload và clientRequestId", practice.records[0], practice.records[1])
        assertEquals(60, practice.records[1].durationSeconds)
        assertTrue(model.state.value.saved)

        // A new prompt starts a new record with a new ID.
        model.open(prompt("s2", SelfPracticeSkill.SPEAKING))
        model.complete(); advanceUntilIdle()
        assertNotEquals(practice.records[1].clientRequestId, practice.records[2].clientRequestId)
    }

    @Test fun aDefinitiveRejectionMeasuresAgainOnTheNextAttempt() = run {
        var now = 1_800_000_000_000L
        val practice = FakePractice().apply { recordError = AppException("FORBIDDEN", "Chưa mở.", status = 403) }
        val model = SelfPracticeViewModel(practice, ClientRequestIds(), { now }).apply { initialize("user", "course-a") }
        model.open(prompt("w1"))
        now += 10_000
        model.complete(); advanceUntilIdle()
        assertEquals("Chưa mở.", model.state.value.error)
        practice.recordError = null
        now += 10_000
        model.complete(); advanceUntilIdle()
        assertEquals(20, practice.records.last().durationSeconds)
        assertNotEquals(practice.records[0].clientRequestId, practice.records[1].clientRequestId)
    }

    @Test fun changingCourseOrAccountStartsOver() = run {
        val practice = FakePractice().apply { pages[SelfPracticeSkill.WRITING to null] = PracticePromptPage(listOf(prompt("w1")), null) }
        val model = SelfPracticeViewModel(practice, ClientRequestIds()).apply { initialize("user", "course-a") }
        model.load(); advanceUntilIdle()
        model.open(prompt("w1"))
        model.initialize("user", "course-b")
        assertFalse(model.state.value.list.loaded)
        assertNull(model.state.value.current)
        model.initialize("user", null)
        model.load(); advanceUntilIdle()
        assertFalse("Không có khóa thì không tải đề", model.state.value.list.loaded)
    }
}

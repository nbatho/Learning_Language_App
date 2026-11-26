package com.example.languagelearning

import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.assessment.AssessmentApi
import com.example.languagelearning.data.assessment.DefaultAssessmentRepository
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.*
import com.example.languagelearning.domain.request.ClientRequestIds
import com.example.languagelearning.feature.assessment.AttemptViewModel
import com.example.languagelearning.feature.assessment.SHORT_ANSWER_MAX
import com.example.languagelearning.feature.assessment.SaveState
import com.google.gson.JsonParser
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AssessmentAttemptTest {
    private fun json(body: String, status: Int = 200) = MockResponse().setResponseCode(status)
        .setHeader("Content-Type", "application/json").setBody(body)

    private fun repository(server: MockWebServer): DefaultAssessmentRepository {
        val retrofit = createRetrofit(server.url("/api/v2/").toString())
        val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
            override fun read(): StoredToken? = null
            override fun write(token: StoredToken) = Unit
            override fun clear() = Unit
        })
        session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "An", null)), session.version)
        return DefaultAssessmentRepository(retrofit.create(AssessmentApi::class.java), session)
    }

    @Test fun contentSaveAndSubmitMatchTheContract() = runBlocking {
        MockWebServer().use { server ->
            val repo = repository(server)
            server.enqueue(json("""{"data":{"attemptId":"t1","assessmentId":"x1","expiresAt":"2026-11-26T09:00:00Z","listeningMaxPlays":2,"sections":[
                {"id":"s1","skill":"listening","durationMinutes":8,"items":[
                  {"id":"i1","type":"multiple_choice","skill":"listening","points":1,"answerable":true,"prompt":"Nghe và chọn","options":[{"id":"o1","text":"你好","pinyin":"nǐ hǎo"},{"id":"o2","text":"谢谢"}],
                   "stimulus":{"type":"audio","mediaUrl":"https://cdn/a.mp3"},"response":{"value":"o2","version":3}},
                  {"id":"i2","type":"matching","skill":"reading","points":2,"answerable":false,"prompt":"Nối","options":[],"response":null}]}]}}"""))
            val content = repo.getAttemptContent("t1")
            assertEquals("/api/v2/assessments/attempts/t1/content", server.takeRequest().path)
            assertEquals(2, content.listeningMaxPlays)
            assertEquals(SavedResponse(AnswerValue.Text("o2"), null, 3), content.items[0].response)
            assertEquals("nǐ hǎo", content.items[0].options[0].pinyin)
            assertFalse(content.items[1].answerable)
            assertNull(content.items[1].response)

            val saved = """{"data":{"attemptId":"t1","itemId":"i1","version":4,"savedAt":"2026-11-26T08:10:00Z"}}"""
            server.enqueue(json(saved)); server.enqueue(json(saved)); server.enqueue(json(saved))
            repo.saveResponse("t1", "i1", SaveResponseCommand(AnswerValue.Text("o1"), expectedVersion = 3, clientRequestId = "r1"))
            repo.saveResponse("t1", "i3", SaveResponseCommand(AnswerValue.Options(listOf("b", "a")), expectedVersion = 0, clientRequestId = "r2"))
            assertEquals(4, repo.saveResponse("t1", "i4", SaveResponseCommand(mediaId = "m1", expectedVersion = 1, clientRequestId = "r3")).version)
            val bodies = List(3) { server.takeRequest() }
            assertEquals("PUT", bodies[0].method)
            assertEquals("/api/v2/assessments/attempts/t1/responses/i1", bodies[0].path)
            assertEquals(listOf(
                """{"value":"o1","expectedVersion":3,"clientRequestId":"r1"}""",
                """{"value":["b","a"],"expectedVersion":0,"clientRequestId":"r2"}""",
                """{"mediaId":"m1","expectedVersion":1,"clientRequestId":"r3"}""",
            ).map(JsonParser::parseString), bodies.map { JsonParser.parseString(it.body.readUtf8()) })

            server.enqueue(json("""{"data":{"id":"t1","assignmentId":"g1","status":"submitted","expiresAt":"2026-11-26T09:00:00Z","version":9}}"""))
            assertEquals("submitted", repo.submitAttempt("t1", SubmitAttemptCommand("s1")).status)
            val submit = server.takeRequest()
            assertEquals("/api/v2/assessments/attempts/t1/submit", submit.path)
            assertEquals(JsonParser.parseString("""{"clientRequestId":"s1"}"""), JsonParser.parseString(submit.body.readUtf8()))

            assertTrue(runCatching { repo.saveResponse("t1", "i1", SaveResponseCommand(AnswerValue.Text("o1"), "m1", 0, "x")) }
                .exceptionOrNull() is IllegalArgumentException)
            assertEquals("Câu trả lời gửi cả value lẫn mediaId bị chặn trước khi gửi", 5, server.requestCount)
        }
    }

    @Test fun newItemTypesMatchTheContract() = runBlocking {
        MockWebServer().use { server ->
            val repo = repository(server)
            server.enqueue(json("""{"data":{"attemptId":"t1","assessmentId":"x1","expiresAt":"2026-11-26T09:00:00Z","listeningMaxPlays":null,"sections":[
                {"id":"s1","skill":"reading","durationMinutes":8,"items":[
                  {"id":"i1","type":"true_false_not_given","skill":"reading","points":1,"answerable":true,"prompt":"Đúng hay sai?",
                   "options":[{"id":"true","text":"True"},{"id":"false","text":"False"},{"id":"not_given","text":"Not Given"}],"response":null},
                  {"id":"i2","type":"matching","skill":"reading","points":2,"answerable":true,"prompt":"Nối",
                   "prompts":[{"id":"l1","text":"cat"},{"id":"l2","text":"dog"}],"options":[{"id":"r1","text":"mèo"},{"id":"r2","text":"chó"}],
                   "response":{"value":{"l1":"r1"},"version":2}},
                  {"id":"i3","type":"short_answer","skill":"reading","points":1,"answerable":true,"prompt":"Thủ đô Pháp?","options":[],
                   "response":{"value":"Paris","version":1}}]}]}}"""))
            val items = repo.getAttemptContent("t1").items
            server.takeRequest()
            assertEquals(listOf("true", "false", "not_given"), items[0].options.map { it.id })
            assertEquals(listOf("l1", "l2"), items[1].prompts.map { it.id })
            assertEquals(SavedResponse(AnswerValue.Pairs(mapOf("l1" to "r1")), null, 2), items[1].response)
            assertEquals(AnswerValue.Text("Paris"), items[2].response?.value)
            assertTrue(items[2].prompts.isEmpty())

            server.enqueue(json("""{"data":{"attemptId":"t1","itemId":"i2","version":3,"savedAt":"2026-11-26T08:10:00Z"}}"""))
            repo.saveResponse("t1", "i2", SaveResponseCommand(AnswerValue.Pairs(mapOf("l1" to "r1", "l2" to "r2")), expectedVersion = 2, clientRequestId = "r1"))
            assertEquals(JsonParser.parseString("""{"value":{"l1":"r1","l2":"r2"},"expectedVersion":2,"clientRequestId":"r1"}"""),
                JsonParser.parseString(server.takeRequest().body.readUtf8()))
        }
    }

    // ---- ViewModel ----

    private val start = Instant.parse("2026-11-26T08:00:00Z").toEpochMilli()
    private fun item(id: String, type: String, response: SavedResponse? = null, answerable: Boolean = true) =
        ContentItem(id, type, "reading", 1.0, answerable, "Câu $id", listOf(ContentOption("a", "A"), ContentOption("b", "B"), ContentOption("c", "C")), null, response)
    private fun content(items: List<ContentItem>, maxPlays: Int? = null) =
        AssessmentContent("t1", "x1", "2026-11-26T09:00:00Z", maxPlays, listOf(ContentSection("s1", "reading", 30, items)))

    private class FakeAssessments(var content: AssessmentContent) : AssessmentRepository {
        val saves = mutableListOf<Pair<String, SaveResponseCommand>>()
        val submits = mutableListOf<SubmitAttemptCommand>()
        var saveError: ((Int) -> Exception?) = { null }
        var gate: CompletableDeferred<Unit>? = null
        private val versions = mutableMapOf<String, Int>()
        override suspend fun getAttemptContent(attemptId: String) = content
        override suspend fun saveResponse(attemptId: String, itemId: String, command: SaveResponseCommand): AssessmentResponseSaved {
            saves += itemId to command
            gate?.await()
            saveError(saves.size)?.let { throw it }
            val next = command.expectedVersion + 1
            versions[itemId] = next
            return AssessmentResponseSaved(attemptId, itemId, next, "2026-11-26T08:10:00Z")
        }
        override suspend fun submitAttempt(attemptId: String, command: SubmitAttemptCommand): AssessmentAttempt {
            submits += command; return AssessmentAttempt(attemptId, "g1", "submitted", "2026-11-26T09:00:00Z", 1)
        }
        override suspend fun listAssignments() = throw UnsupportedOperationException()
        override suspend fun listAssessments(courseId: String) = throw UnsupportedOperationException()
        override suspend fun getAssessment(assessmentId: String) = throw UnsupportedOperationException()
        override suspend fun startAttempt(assignmentId: String, command: StartAttemptCommand) = throw UnsupportedOperationException()
        override suspend fun getResult(attemptId: String) = throw UnsupportedOperationException()
        override suspend fun requestReview(attemptId: String, command: RequestReviewCommand) = throw UnsupportedOperationException()
    }

    private class FakeUploads(val result: MediaUploadStatus) : MediaUploadQueue {
        val enqueued = mutableListOf<MediaPurpose>()
        override fun enqueue(userId: String, filePath: String, durationMs: Long, purpose: MediaPurpose): String { enqueued += purpose; return "u1" }
        override fun status(uploadId: String) = MutableStateFlow(result)
        override fun cancel(uploadId: String) = Unit
    }

    private class MemoryStore : AssessmentAttemptStore {
        val values = mutableMapOf<String, StoredAttempt>("g1" to StoredAttempt("req-start", "t1", "in_progress"))
        override suspend fun read(userId: String, assignmentId: String) = values[assignmentId]
        override suspend fun write(userId: String, assignmentId: String, attempt: StoredAttempt) { values[assignmentId] = attempt }
    }

    private fun TestScope.model(repo: FakeAssessments, uploads: MediaUploadQueue = FakeUploads(MediaUploadStatus.Ready("m1")),
        store: AssessmentAttemptStore = MemoryStore(), now: () -> Long = { start + testScheduler.currentTime }) =
        AttemptViewModel(repo, uploads, ClientRequestIds(), store, now).apply { open("user", "t1", "g1") }

    private fun run(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try { block() } finally { Dispatchers.resetMain() }
    }

    @Test fun choicesSaveAtOnceOnTopOfTheVersionTheLastSaveReturned() = run {
        val repo = FakeAssessments(content(listOf(item("i1", "multiple_choice", SavedResponse(AnswerValue.Text("a"), null, 3)))))
        val vm = model(repo); runCurrent()
        assertEquals(AnswerValue.Text("a"), vm.state.value.answers["i1"]?.value)
        vm.choose("i1", "b"); runCurrent()
        vm.choose("i1", "c"); runCurrent()
        assertEquals(listOf(3, 4), repo.saves.map { it.second.expectedVersion })
        assertEquals(AnswerValue.Text("c"), repo.saves.last().second.value)
        assertEquals(SaveState.SAVED, vm.state.value.answers["i1"]?.state)
        assertEquals(5, vm.state.value.answers["i1"]?.version)
    }

    @Test fun orderingSendsTheTappedOrderAndNeverAnEmptyList() = run {
        val repo = FakeAssessments(content(listOf(item("i1", "ordering"))))
        val vm = model(repo); runCurrent()
        vm.toggleOrder("i1", "c"); runCurrent()
        vm.toggleOrder("i1", "a"); runCurrent()
        vm.toggleOrder("i1", "a"); runCurrent()
        vm.toggleOrder("i1", "c"); runCurrent()
        assertEquals(listOf(AnswerValue.Options(listOf("c")), AnswerValue.Options(listOf("c", "a")), AnswerValue.Options(listOf("c"))),
            repo.saves.map { it.second.value })
    }

    @Test fun trueFalseNotGivenIsAChoiceSavedAtOnce() = run {
        val tfng = item("i1", "true_false_not_given").copy(options = listOf(ContentOption("true", "True"), ContentOption("false", "False"),
            ContentOption("not_given", "Not Given")))
        val repo = FakeAssessments(content(listOf(tfng)))
        val vm = model(repo); runCurrent()
        vm.choose("i1", "maybe"); runCurrent()
        vm.choose("i1", "not_given"); runCurrent()
        assertEquals(listOf(AnswerValue.Text("not_given")), repo.saves.map { it.second.value })
    }

    @Test fun matchingMovesAnOptionUsedElsewhereAndNeverSendsAnEmptyObject() = run {
        val matching = item("i1", "matching").copy(prompts = listOf(ContentOption("l1", "cat"), ContentOption("l2", "dog")))
        val repo = FakeAssessments(content(listOf(matching)))
        val vm = model(repo); runCurrent()
        vm.match("i1", "l1", "a"); runCurrent()
        vm.match("i1", "l2", "b"); runCurrent()
        vm.match("i1", "l2", "a"); runCurrent()
        vm.match("i1", "x9", "a"); runCurrent()
        vm.match("i1", "l2", "a"); runCurrent()
        assertEquals(listOf(
            AnswerValue.Pairs(mapOf("l1" to "a")),
            AnswerValue.Pairs(mapOf("l1" to "a", "l2" to "b")),
            AnswerValue.Pairs(mapOf("l2" to "a")),
        ), repo.saves.map { it.second.value })
        assertNull("Bỏ cặp cuối cùng chỉ đổi trên máy", vm.state.value.answers["i1"]?.value)
    }

    @Test fun shortAnswersAreSavedAfterThePauseWithinTheBackendLimit() = run {
        val repo = FakeAssessments(content(listOf(item("i1", "short_answer"))))
        val vm = model(repo); runCurrent()
        vm.write("i1", "x".repeat(SHORT_ANSWER_MAX + 20)); runCurrent()
        assertTrue(repo.saves.isEmpty())
        advanceTimeBy(AttemptViewModel.WRITING_DEBOUNCE_MILLIS + 1); runCurrent()
        assertEquals(SHORT_ANSWER_MAX, (repo.saves.single().second.value as AnswerValue.Text).text.length)
    }

    @Test fun blankEssaySectionsAreCountedBeforeSubmitting() = run {
        val sections = listOf(
            ContentSection("s1", "reading", 10, listOf(item("i1", "multiple_choice"))),
            ContentSection("s2", "writing", 10, listOf(item("i2", "writing"))),
            ContentSection("s3", "speaking", 10, listOf(item("i3", "speaking"))),
        )
        val repo = FakeAssessments(AssessmentContent("t1", "x1", "2026-11-26T09:00:00Z", null, sections))
        val vm = model(repo); runCurrent()
        assertEquals(2, vm.state.value.blankEssaySections)
        vm.write("i2", "Một câu"); runCurrent()
        assertEquals(1, vm.state.value.blankEssaySections)
        advanceTimeBy(AttemptViewModel.WRITING_DEBOUNCE_MILLIS + 1); runCurrent()
    }

    @Test fun writingIsSavedOnceAfterThePause() = run {
        val repo = FakeAssessments(content(listOf(item("i1", "writing"))))
        val vm = model(repo); runCurrent()
        vm.write("i1", "Xin"); advanceTimeBy(500)
        vm.write("i1", "Xin chào"); advanceTimeBy(500)
        vm.write("i1", "Xin chào cô"); runCurrent()
        assertEquals(SaveState.WAITING, vm.state.value.answers["i1"]?.state)
        assertTrue(repo.saves.isEmpty())
        advanceTimeBy(AttemptViewModel.WRITING_DEBOUNCE_MILLIS + 1); runCurrent()
        assertEquals(listOf(AnswerValue.Text("Xin chào cô")), repo.saves.map { it.second.value })
    }

    @Test fun anEditDuringASaveIsSentAfterItWithTheNewVersion() = run {
        val repo = FakeAssessments(content(listOf(item("i1", "multiple_choice")))).apply { gate = CompletableDeferred() }
        val vm = model(repo); runCurrent()
        vm.choose("i1", "a"); runCurrent()
        vm.choose("i1", "b"); runCurrent()
        assertEquals("Một câu chỉ một request tại một thời điểm", 1, repo.saves.size)
        repo.gate!!.complete(Unit); runCurrent()
        assertEquals(listOf("a" to 0, "b" to 1), repo.saves.map { (it.second.value as AnswerValue.Text).text to it.second.expectedVersion })
    }

    @Test fun aConflictReloadsThatItemFromTheBackend() = run {
        val repo = FakeAssessments(content(listOf(item("i1", "multiple_choice"))))
        repo.saveError = { AppException("CONFLICT", "stale", status = 409) }
        val vm = model(repo); runCurrent()
        repo.content = content(listOf(item("i1", "multiple_choice", SavedResponse(AnswerValue.Text("c"), null, 7))))
        vm.choose("i1", "a"); runCurrent()
        val answer = vm.state.value.answers.getValue("i1")
        assertEquals(AnswerValue.Text("c"), answer.value)
        assertEquals(7, answer.version)
        assertEquals(AttemptViewModel.CHANGED_ELSEWHERE, answer.error)
    }

    @Test fun aLostSaveIsRetriedWithTheSameRequestId() = run {
        val repo = FakeAssessments(content(listOf(item("i1", "multiple_choice"))))
        repo.saveError = { if (it == 1) IOException("offline") else null }
        val vm = model(repo); runCurrent()
        vm.choose("i1", "a"); runCurrent()
        assertEquals(SaveState.FAILED, vm.state.value.answers["i1"]?.state)
        vm.retry("i1"); runCurrent()
        assertEquals(repo.saves[0].second, repo.saves[1].second)
        assertEquals(SaveState.SAVED, vm.state.value.answers["i1"]?.state)
    }

    @Test fun speakingUploadsForTheAssessmentThenSavesTheMediaId() = run {
        val repo = FakeAssessments(content(listOf(item("i1", "speaking"))))
        val uploads = FakeUploads(MediaUploadStatus.Ready("m9"))
        val vm = model(repo, uploads); runCurrent()
        vm.recorded("i1", "/rec/a.wav", 40_000); runCurrent()
        assertEquals(listOf(MediaPurpose.ASSESSMENT), uploads.enqueued)
        assertEquals(SaveResponseCommand(null, "m9", 0, repo.saves.single().second.clientRequestId), repo.saves.single().second)

        val failing = model(FakeAssessments(content(listOf(item("i1", "speaking")))), FakeUploads(MediaUploadStatus.Failed(MediaUploadFailure.REJECTED))); runCurrent()
        failing.recorded("i1", "/rec/a.wav", 40_000); runCurrent()
        assertEquals(SaveState.FAILED, failing.state.value.answers["i1"]?.state)
        assertEquals(AttemptViewModel.UPLOAD_FAILED, failing.state.value.answers["i1"]?.error)
    }

    @Test fun unsupportedItemsAndAnExpiredAttemptAcceptNoAnswer() = run {
        val repo = FakeAssessments(content(listOf(item("i1", "multiple_choice"), item("i2", "matching", answerable = false))))
        var now = start
        val vm = model(repo, now = { now }); runCurrent()
        vm.choose("i2", "a"); runCurrent()
        assertTrue(repo.saves.isEmpty())
        now = Instant.parse("2026-11-26T09:00:01Z").toEpochMilli()
        vm.tick()
        assertTrue(vm.state.value.timeUp)
        vm.choose("i1", "a"); runCurrent()
        assertTrue("Hết giờ thì không lưu nữa", repo.saves.isEmpty())
        vm.submit(); runCurrent()
        assertEquals("Hết giờ vẫn nộp được", 1, repo.submits.size)
    }

    @Test fun submittingWaitsForPendingAnswersAndRecordsTheResultLocally() = run {
        val repo = FakeAssessments(content(listOf(item("i1", "writing"))))
        val store = MemoryStore()
        val vm = model(repo, store = store); runCurrent()
        vm.write("i1", "Bài viết"); runCurrent()
        vm.submit(); runCurrent()
        assertTrue("Còn câu chờ lưu thì chưa nộp", repo.submits.isEmpty())
        advanceTimeBy(AttemptViewModel.WRITING_DEBOUNCE_MILLIS + 1); runCurrent()
        vm.submit(); runCurrent()
        assertEquals(1, repo.submits.size)
        assertEquals("submitted", vm.state.value.submitted?.status)
        assertEquals(StoredAttempt("req-start", "t1", "submitted"), store.values["g1"])
    }

    @Test fun listeningPlaysAreLimited() = run {
        val vm = model(FakeAssessments(content(listOf(item("i1", "multiple_choice")), maxPlays = 2))); runCurrent()
        assertEquals(listOf(true, true, false), List(3) { vm.play("i1") })
        val unlimited = model(FakeAssessments(content(listOf(item("i1", "multiple_choice")), maxPlays = null))); runCurrent()
        assertTrue(List(5) { unlimited.play("i1") }.all { it })
    }
}

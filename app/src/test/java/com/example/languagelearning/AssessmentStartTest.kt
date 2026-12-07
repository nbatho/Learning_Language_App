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
import com.example.languagelearning.domain.error.FieldViolation
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.AssessmentAttemptStore
import com.example.languagelearning.domain.repository.AssessmentRepository
import com.example.languagelearning.feature.assessment.AssessmentViewModel
import com.example.languagelearning.feature.assessment.AssignmentAvailability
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
class AssessmentStartTest {
    private fun json(body: String, status: Int = 200) = MockResponse().setResponseCode(status)
        .setHeader("Content-Type", "application/json").setBody(body)
    private val assessmentJson = """{"id":"x1","courseId":"c1","title":"Kiểm tra mô-đun 1","type":"module","durationMinutes":40,"sectionCount":4,"status":"published"}"""
    private val assignmentJson = """{"id":"g1","assessmentId":"x1","opensAt":"2026-11-01T00:00:00Z","dueAt":"2026-12-01T00:00:00Z","status":"assigned",
        "kind":"module_final","attemptCount":1,"maxAttempts":2,"latestAttemptId":"t1","latestAttemptStatus":"graded","canRetake":true}"""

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

    @Test fun listsAndStartMatchTheContract() = runBlocking {
        MockWebServer().use { server ->
            val repo = repository(server)
            server.enqueue(json("""{"data":[$assignmentJson]}"""))
            val listed = repo.listAssignments().single()
            assertEquals(Assignment("g1", "x1", "2026-11-01T00:00:00Z", "2026-12-01T00:00:00Z", "assigned", "module_final", 1, 2, "t1", "graded", true), listed)
            assertEquals("/api/v2/assessments/assignments/me", server.takeRequest().path)

            server.enqueue(json("""{"data":{"items":[$assessmentJson],"nextCursor":"n2"}}"""))
            server.enqueue(json("""{"data":{"items":[],"nextCursor":null}}"""))
            assertEquals(40, repo.listAssessments(" c1 ").single().durationMinutes)
            assertEquals("/api/v2/assessments?courseId=c1&limit=100", server.takeRequest().path)
            assertTrue(server.takeRequest().path!!.endsWith("cursor=n2"))

            server.enqueue(json("""{"data":{"id":"t1","assignmentId":"g1","status":"in_progress","expiresAt":"2026-11-26T09:00:00Z","version":3,
                "responses":[{"itemId":"i1","value":"o2"},{"itemId":"i2","value":["o3","o1"]},{"itemId":"i3","mediaId":"m1"}]}}"""))
            val attempt = repo.startAttempt("g1", StartAttemptCommand("req-1"))
            val start = server.takeRequest()
            assertEquals("/api/v2/assessments/assignments/g1/attempts", start.path)
            assertEquals(JsonParser.parseString("""{"clientRequestId":"req-1"}"""), JsonParser.parseString(start.body.readUtf8()))
            assertTrue(attempt.inProgress)
            assertEquals(listOf(AssessmentResponse("i1", AnswerValue.Text("o2")), AssessmentResponse("i2", AnswerValue.Options(listOf("o3", "o1"))),
                AssessmentResponse("i3", mediaId = "m1")), attempt.responses)

            server.enqueue(json("""{"error":{"code":"CONFLICT","message":"This assignment has already been attempted.","details":[]}}""", 409))
            assertEquals(409, (runCatching { repo.startAttempt("g1", StartAttemptCommand("req-2")) }.exceptionOrNull() as AppException).status)
        }
    }

    // ---- ViewModel ----

    private val assessment = Assessment("x1", "c1", "Kiểm tra mô-đun 1", "module", 40, 4, "published")
    private fun assignment(id: String = "g1", opens: String = "2026-11-01T00:00:00Z", due: String = "2026-12-01T00:00:00Z", status: String = "assigned") =
        Assignment(id, "x1", opens, due, status)
    private val now = Instant.parse("2026-11-26T08:00:00Z").toEpochMilli()

    private class FakeAssessments(val assignments: List<Assignment>, val catalog: List<Assessment>, val others: Map<String, Assessment> = emptyMap()) : AssessmentRepository {
        val starts = mutableListOf<Pair<String, String>>()
        var startResult: (String) -> AssessmentAttempt = { throw IllegalStateException() }
        override suspend fun listAssignments() = assignments
        override suspend fun listAssessments(courseId: String) = catalog
        override suspend fun getAssessment(assessmentId: String) = others[assessmentId] ?: throw AppException("NOT_FOUND", "gone", status = 404)
        override suspend fun startAttempt(assignmentId: String, command: StartAttemptCommand): AssessmentAttempt {
            starts += assignmentId to command.clientRequestId; return startResult(command.clientRequestId)
        }
        override suspend fun getAttemptContent(attemptId: String) = throw UnsupportedOperationException()
        override suspend fun saveResponse(attemptId: String, itemId: String, command: SaveResponseCommand) = throw UnsupportedOperationException()
        override suspend fun submitAttempt(attemptId: String, command: SubmitAttemptCommand) = throw UnsupportedOperationException()
        override suspend fun getResult(attemptId: String) = throw UnsupportedOperationException()
        override suspend fun requestReview(attemptId: String, command: RequestReviewCommand) = throw UnsupportedOperationException()
    }

    private class MemoryStore : AssessmentAttemptStore {
        val values = mutableMapOf<Pair<String, String>, StoredAttempt>()
        val writes = mutableListOf<StoredAttempt>()
        override suspend fun read(userId: String, assignmentId: String) = values[userId to assignmentId]
        override suspend fun write(userId: String, assignmentId: String, attempt: StoredAttempt) { writes += attempt; values[userId to assignmentId] = attempt }
    }

    private fun run(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try { block() } finally { Dispatchers.resetMain() }
    }

    private fun attempt(status: String) = AssessmentAttempt("t1", "g1", status, "2026-11-26T09:00:00Z", 0, emptyList())

    @Test fun onlyAssignmentsOfTheStudiedCourseAreListedWithTheirAvailability() = run {
        val otherCourse = assessment.copy(id = "x9", courseId = "c2")
        val repo = FakeAssessments(listOf(
            assignment("g1"), assignment("g2", opens = "2026-12-01T00:00:00Z", due = "2026-12-10T00:00:00Z"),
            assignment("g3", due = "2026-11-20T00:00:00Z"), assignment("g4", status = "completed"),
            Assignment("g5", "x9", "2026-11-01T00:00:00Z", "2026-12-01T00:00:00Z", "assigned"),
            Assignment("g6", "gone", "2026-11-01T00:00:00Z", "2026-12-01T00:00:00Z", "assigned"),
        ), listOf(assessment, assessment.copy(id = "x2", title = "Đề luyện")), mapOf("x9" to otherCourse))
        val model = AssessmentViewModel(repo, MemoryStore()) { now }.apply { initialize("user", "c1") }
        model.load(); advanceUntilIdle()
        val byId = model.state.value.assignments.associate { it.assignment.id to it.availability }
        assertEquals(mapOf("g3" to AssignmentAvailability.PAST_DUE, "g1" to AssignmentAvailability.OPEN, "g4" to AssignmentAvailability.CLOSED,
            "g2" to AssignmentAvailability.NOT_YET_OPEN), byId)
        assertEquals("Đề chưa được giao chỉ để xem", listOf("x2"), model.state.value.unassigned.map { it.id })
    }

    @Test fun theStartRequestIdIsStoredBeforeSendingAndReplayedAfterALostResponse() = run {
        val repo = FakeAssessments(listOf(assignment()), listOf(assessment))
        val store = MemoryStore()
        var fail = true
        repo.startResult = { if (fail) throw IOException("offline") else attempt("in_progress") }
        val model = AssessmentViewModel(repo, store) { now }.apply { initialize("user", "c1") }
        model.load(); advanceUntilIdle()
        model.select("g1"); model.start(); advanceUntilIdle()
        assertNotNull(model.state.value.startError)
        assertEquals("ID được ghi xuống trước khi gửi", repo.starts.single().second, store.writes.first().clientRequestId)
        fail = false
        // A new ViewModel (e.g. after the app was killed) reads the same ID back.
        val restarted = AssessmentViewModel(repo, store) { now }.apply { initialize("user", "c1") }
        restarted.load(); advanceUntilIdle()
        restarted.select("g1"); restarted.start(); advanceUntilIdle()
        assertEquals(repo.starts[0].second, repo.starts[1].second)
        assertEquals("t1", restarted.state.value.opened?.id)
        assertEquals(StoredAttempt(repo.starts[0].second, "t1", "in_progress", attempt("in_progress").expiresAt), store.values["user" to "g1"])
        assertEquals(AssignmentAvailability.IN_PROGRESS, restarted.state.value.selected?.availability)
    }

    @Test fun aSubmittedAttemptOpensItsResultInsteadOfStarting() = run {
        val repo = FakeAssessments(listOf(assignment(status = "completed")), listOf(assessment)).apply { startResult = { attempt("submitted") } }
        val store = MemoryStore().apply { values["user" to "g1"] = StoredAttempt("req-old", "t1", "submitted") }
        val model = AssessmentViewModel(repo, store) { now }.apply { initialize("user", "c1") }
        model.load(); advanceUntilIdle()
        assertEquals(AssignmentAvailability.DONE, model.state.value.assignments.single().availability)
        model.select("g1"); model.start(); advanceUntilIdle()
        assertEquals("Gửi lại đúng ID cũ để lấy lượt đã nộp", "req-old", repo.starts.single().second)
        assertEquals("t1", model.state.value.resultAttemptId)
        assertNull(model.state.value.opened)
    }

    @Test fun anAttemptMadeElsewhereIsExplainedInsteadOfAGenericError() = run {
        val repo = FakeAssessments(listOf(assignment()), listOf(assessment)).apply {
            startResult = { throw AppException("CONFLICT", "Chưa thể bắt đầu", status = 409) }
        }
        val model = AssessmentViewModel(repo, MemoryStore()) { now }.apply { initialize("user", "c1") }
        model.load(); advanceUntilIdle()
        model.select("g1"); model.start(); advanceUntilIdle()
        assertEquals(AssignmentAvailability.DONE_ELSEWHERE, model.state.value.selected?.availability)
        assertEquals(AssessmentViewModel.DONE_ELSEWHERE_MESSAGE, model.state.value.startError)
        model.start(); advanceUntilIdle()
        assertEquals("Không thử lại khi đã biết bài đã làm", 1, repo.starts.size)
    }

    @Test fun aFailedAttemptIsRetakenWithANewRequestId() = run {
        val failed = assignment().copy(attemptCount = 1, maxAttempts = 2, latestAttemptId = "t1", latestAttemptStatus = "graded", canRetake = true)
        val repo = FakeAssessments(listOf(failed), listOf(assessment)).apply {
            startResult = { AssessmentAttempt("t2", "g1", "in_progress", "2026-11-26T09:00:00Z", 0, emptyList()) }
        }
        val store = MemoryStore().apply { values["user" to "g1"] = StoredAttempt("req-old", "t1", "graded") }
        val model = AssessmentViewModel(repo, store) { now }.apply { initialize("user", "c1") }
        model.load(); advanceUntilIdle()
        assertEquals(AssignmentAvailability.RETAKE, model.state.value.assignments.single().availability)
        model.select("g1"); model.start(); advanceUntilIdle()
        val sent = repo.starts.single().second
        assertNotEquals("Gửi lại ID cũ sẽ trả về lượt đã trượt", "req-old", sent)
        assertEquals(sent, store.writes.first().clientRequestId)
        assertEquals("t2", model.state.value.opened?.id)
        assertEquals(StoredAttempt(sent, "t2", "in_progress", attempt("in_progress").expiresAt), store.values["user" to "g1"])
    }

    @Test fun theLatestAttemptIsKnownFromAnyDevice() = run {
        val done = assignment(status = "completed").copy(attemptCount = 2, maxAttempts = 2, latestAttemptId = "t9", latestAttemptStatus = "graded")
        val elsewhere = assignment("g2").copy(attemptCount = 2, latestAttemptId = "t8", latestAttemptStatus = "in_progress",
            latestAttemptExpiresAt = "2026-11-26T09:00:00Z")
        val repo = FakeAssessments(listOf(done, elsewhere), listOf(assessment)).apply {
            startResult = { AssessmentAttempt("t8", "g2", "in_progress", "2026-11-26T09:00:00Z", 0, emptyList()) }
        }
        // This device only knows the first, failed attempt of g2.
        val store = MemoryStore().apply { values["user" to "g2"] = StoredAttempt("req-first", "t7", "graded") }
        val model = AssessmentViewModel(repo, store) { now }.apply { initialize("user", "c1") }
        model.load(); advanceUntilIdle()
        val byId = model.state.value.assignments.associate { it.assignment.id to it.availability }
        assertEquals(AssignmentAvailability.DONE, byId["g1"])
        assertEquals(AssignmentAvailability.IN_PROGRESS, byId["g2"])

        model.select("g1"); model.start(); advanceUntilIdle()
        assertEquals("Kết quả mở thẳng theo latestAttemptId, không cần gọi lại", "t9", model.state.value.resultAttemptId)
        assertTrue(repo.starts.isEmpty())
        model.navigated()

        model.select("g2"); model.start(); advanceUntilIdle()
        assertNotEquals("ID của lượt cũ sẽ trả lượt cũ thay vì lượt đang làm", "req-first", repo.starts.single().second)
        assertEquals("t8", model.state.value.opened?.id)
    }

    @Test fun aTimedOutAttemptCannotBeResumedAndAnOpenAttemptExpiresInPlace() = run {
        var currentTime = now
        val active = assignment("g2").copy(latestAttemptId = "t2", latestAttemptStatus = "in_progress",
            latestAttemptExpiresAt = Instant.ofEpochMilli(now + 5_000).toString())
        val expired = active.copy(id = "g1", latestAttemptId = "t1", latestAttemptTimedOut = true)
        val repo = FakeAssessments(listOf(expired, active), listOf(assessment))
        val model = AssessmentViewModel(repo, MemoryStore()) { currentTime }.apply { initialize("user", "c1") }
        model.load(); advanceUntilIdle()

        model.select("g1"); model.start(); advanceUntilIdle()
        assertEquals(AssignmentAvailability.ATTEMPT_EXPIRED, model.state.value.selected?.availability)
        assertTrue(repo.starts.isEmpty())

        model.select("g2")
        assertEquals(AssignmentAvailability.IN_PROGRESS, model.state.value.selected?.availability)
        currentTime += 5_000
        model.refreshAttemptDeadlines()
        model.start(); advanceUntilIdle()
        assertEquals(AssignmentAvailability.ATTEMPT_EXPIRED, model.state.value.selected?.availability)
        assertTrue(repo.starts.isEmpty())
    }

    @Test fun timeoutFromTheServerDuringResumeClosesTheAction() = run {
        val active = assignment().copy(latestAttemptId = "t1", latestAttemptStatus = "in_progress",
            latestAttemptExpiresAt = "2026-11-26T09:00:00Z")
        val repo = FakeAssessments(listOf(active), listOf(assessment)).apply {
            startResult = {
                throw AppException("CONFLICT", "Lỗi chung", status = 409,
                    details = listOf(FieldViolation("attempt.expiresAt", "The attempt has reached its deadline.")))
            }
        }
        val model = AssessmentViewModel(repo, MemoryStore()) { now }.apply { initialize("user", "c1") }
        model.load(); advanceUntilIdle()
        model.select("g1"); model.start(); advanceUntilIdle()
        assertEquals(AssignmentAvailability.ATTEMPT_EXPIRED, model.state.value.selected?.availability)
        assertNull(model.state.value.startError)
        assertNull(model.state.value.opened)
        model.start(); advanceUntilIdle()
        assertEquals(1, repo.starts.size)
    }

    @Test fun closedOrNotYetOpenAssignmentsCannotBeStarted() = run {
        val repo = FakeAssessments(listOf(assignment(opens = "2026-12-01T00:00:00Z", due = "2026-12-10T00:00:00Z")), listOf(assessment))
        val model = AssessmentViewModel(repo, MemoryStore()) { now }.apply { initialize("user", "c1") }
        model.load(); advanceUntilIdle()
        model.select("g1"); model.start(); advanceUntilIdle()
        assertTrue(repo.starts.isEmpty())
    }
}

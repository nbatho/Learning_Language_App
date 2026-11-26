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
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.AssessmentRepository
import com.example.languagelearning.feature.assessment.ResultViewModel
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
class AssessmentResultTest {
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

    @Test fun resultAndReviewRequestMatchTheContract() = runBlocking {
        MockWebServer().use { server ->
            val repo = repository(server)
            server.enqueue(json("""{"data":{"attemptId":"t1","assignmentId":"g1","status":"pending_review","scoresHidden":false,"canRetake":false,
                "totalScore":null,"passed":null,"sections":[{"skill":"listening","score":90},{"skill":"writing","score":null}]}}"""))
            val pending = repo.getResult("t1")
            assertEquals("/api/v2/assessments/attempts/t1/result", server.takeRequest().path)
            assertNull(pending.totalScore); assertNull(pending.passed)
            assertEquals(listOf(false, true), pending.sections.map { it.pending })

            server.enqueue(json("""{"data":{"attemptId":"t1","assignmentId":"g1","status":"graded","scoresHidden":false,"canRetake":false,
                "totalScore":82.5,"passed":true,"sections":[{"skill":"listening","score":90},{"skill":"writing","score":75}]}}"""))
            val graded = repo.getResult("t1"); server.takeRequest()
            assertEquals(82.5, graded.totalScore!!, 0.0); assertEquals(true, graded.passed)
            assertEquals("g1", graded.assignmentId)

            // A module final withholds every score until its final result; a failed latest attempt may be retaken.
            server.enqueue(json("""{"data":{"attemptId":"t1","assignmentId":"g1","status":"pending_review","scoresHidden":true,"canRetake":false,
                "totalScore":null,"passed":null,"sections":[{"skill":"listening","score":null},{"skill":"writing","score":null}]}}"""))
            val hidden = repo.getResult("t1"); server.takeRequest()
            assertTrue(hidden.scoresHidden)
            server.enqueue(json("""{"data":{"attemptId":"t1","assignmentId":"g1","status":"pending_review","scoresHidden":true,"canRetake":false,
                "totalScore":null,"passed":null,"sections":[{"skill":"listening","score":90}]}}"""))
            assertTrue("Điểm đi kèm cờ ẩn là dữ liệu sai", runCatching { repo.getResult("t1") }.isFailure); server.takeRequest()
            server.enqueue(json("""{"data":{"attemptId":"t1","assignmentId":"g1","status":"graded","scoresHidden":false,"canRetake":true,
                "totalScore":40,"passed":false,"sections":[{"skill":"listening","score":40}]}}"""))
            assertTrue(repo.getResult("t1").canRetake); server.takeRequest()

            // A total on an attempt that is not graded yet would show a provisional score as final.
            server.enqueue(json("""{"data":{"attemptId":"t1","status":"pending_review","totalScore":50,"passed":false,"sections":[]}}"""))
            assertTrue(runCatching { repo.getResult("t1") }.isFailure); server.takeRequest()

            server.enqueue(json("""{"data":{"id":"q1","status":"pending"}}"""))
            assertEquals(Receipt("q1", "pending"), repo.requestReview("t1", RequestReviewCommand("  Phần viết chấm thiếu ý  ")))
            val review = server.takeRequest()
            assertEquals("POST", review.method)
            assertEquals("/api/v2/assessments/attempts/t1/review-requests", review.path)
            assertEquals(JsonParser.parseString("""{"reason":"Phần viết chấm thiếu ý"}"""), JsonParser.parseString(review.body.readUtf8()))

            server.enqueue(json("""{"error":{"code":"CONFLICT","message":"The review request period for this result has ended."}}""", 409))
            val conflict = runCatching { repo.requestReview("t1", RequestReviewCommand("khác")) }.exceptionOrNull() as AppException
            assertEquals(ErrorKind.CONFLICT, conflict.kind)
            assertTrue(conflict.message!!.contains("7 ngày"))
            assertEquals(8, server.requestCount)
        }
    }

    @Test fun pendingResultCannotBeReviewedAndReloadShowsNewScores() = run {
        val repo = FakeAssessments()
        repo.result = AssessmentResult("t1", "pending_review", null, null, listOf(AssessmentSectionResult("listening", 90.0), AssessmentSectionResult("writing", null)))
        val vm = ResultViewModel(repo)
        vm.open("t1", "Kiểm tra mô-đun 1"); runCurrent()
        assertEquals("Kiểm tra mô-đun 1", vm.state.value.title)
        assertFalse(vm.state.value.canRequestReview)
        vm.reason("Xin xem lại"); vm.requestReview(); runCurrent()
        assertTrue("A result still being graded is never sent for review", repo.reviews.isEmpty())

        repo.result = AssessmentResult("t1", "graded", 80.0, true, listOf(AssessmentSectionResult("listening", 90.0), AssessmentSectionResult("writing", 70.0)))
        vm.reload(); runCurrent()
        assertTrue(vm.state.value.graded)
        assertEquals(80.0, vm.state.value.result!!.totalScore!!, 0.0)
        assertTrue(vm.state.value.canRequestReview)
    }

    @Test fun reviewRetryResendsTheSameReasonAndOnlyOnceSent() = run {
        val repo = FakeAssessments()
        val vm = ResultViewModel(repo)
        vm.open("t1"); runCurrent()
        vm.reason("   "); vm.requestReview(); runCurrent()
        assertTrue("Blank reasons are not sent", repo.reviews.isEmpty())

        vm.reason("  Câu nói 2 bị chấm thiếu "); repo.reviewError = IOException("offline")
        vm.requestReview(); runCurrent()
        assertNotNull(vm.state.value.reviewError)
        assertNull(vm.state.value.review)
        assertEquals("  Câu nói 2 bị chấm thiếu ", vm.state.value.reason)

        repo.reviewError = null
        vm.requestReview(); runCurrent()
        // Same trimmed reason: the backend answers an open request with that reason as a retry.
        assertEquals(listOf("Câu nói 2 bị chấm thiếu", "Câu nói 2 bị chấm thiếu"), repo.reviews)
        assertEquals(Receipt("q1", "pending"), vm.state.value.review)
        assertTrue(vm.state.value.reviewSent)
        assertFalse(vm.state.value.canRequestReview)
        vm.reviewSentHandled()
        vm.requestReview(); runCurrent()
        assertEquals(2, repo.reviews.size)
    }

    @Test fun openingAnotherAttemptStartsClean() = run {
        val repo = FakeAssessments()
        val vm = ResultViewModel(repo)
        vm.open("t1"); runCurrent()
        vm.reason("Lý do"); vm.requestReview(); runCurrent()
        vm.open("t1"); runCurrent()
        assertNotNull("Reopening the same attempt keeps the sent request", vm.state.value.review)

        repo.result = repo.result.copy(attemptId = "t2")
        vm.open("t2"); runCurrent()
        assertEquals("t2", vm.state.value.result!!.attemptId)
        assertNull(vm.state.value.review); assertEquals("", vm.state.value.reason)
        assertEquals(listOf("t1", "t1", "t2"), repo.reads)

        repo.result = repo.result.copy(attemptId = "other")
        vm.open("t3"); runCurrent()
        assertNull("A result for another attempt is rejected", vm.state.value.result)
        assertNotNull(vm.state.value.error)
    }

    private fun run(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try { block() } finally { Dispatchers.resetMain() }
    }

    private class FakeAssessments : AssessmentRepository {
        var result = AssessmentResult("t1", "graded", 70.0, true, listOf(AssessmentSectionResult("reading", 70.0)))
        val reads = mutableListOf<String>()
        val reviews = mutableListOf<String>()
        var reviewError: Exception? = null
        override suspend fun getResult(attemptId: String): AssessmentResult { reads += attemptId; return result }
        override suspend fun requestReview(attemptId: String, command: RequestReviewCommand): Receipt {
            reviews += command.reason
            reviewError?.let { throw it }
            return Receipt("q1", "pending")
        }
        override suspend fun listAssignments() = throw UnsupportedOperationException()
        override suspend fun listAssessments(courseId: String) = throw UnsupportedOperationException()
        override suspend fun getAssessment(assessmentId: String) = throw UnsupportedOperationException()
        override suspend fun startAttempt(assignmentId: String, command: StartAttemptCommand) = throw UnsupportedOperationException()
        override suspend fun getAttemptContent(attemptId: String) = throw UnsupportedOperationException()
        override suspend fun saveResponse(attemptId: String, itemId: String, command: SaveResponseCommand) = throw UnsupportedOperationException()
        override suspend fun submitAttempt(attemptId: String, command: SubmitAttemptCommand) = throw UnsupportedOperationException()
    }
}

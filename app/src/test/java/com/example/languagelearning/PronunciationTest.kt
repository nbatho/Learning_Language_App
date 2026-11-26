package com.example.languagelearning

import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.data.pronunciation.DefaultPronunciationRepository
import com.example.languagelearning.data.pronunciation.PronunciationApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.*
import com.example.languagelearning.domain.request.ClientRequestIds
import com.example.languagelearning.feature.practice.*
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
class PronunciationTest {
    private fun json(body: String, status: Int = 200) = MockResponse().setResponseCode(status)
        .setHeader("Content-Type", "application/json").setBody(body)
    private val taskJson = """{"id":"t1","exerciseId":"e1","lessonId":"l1","courseId":"c1","languageCode":"zh","referenceText":"你好","sampleAudioUrl":"https://cdn/t1.wav"}"""
    private fun attemptJson(status: String, extra: String = """"transcript":null,"score":null,"metrics":null,"wordFeedback":null,"errorCode":null""") =
        """{"id":"a1","taskId":"t1","mediaId":"m1","status":"$status",$extra,"createdAt":"2026-11-26T08:00:00Z","completedAt":null}"""
    private val graded = """"transcript":"Nǐ hǎo","score":82,"metrics":{"overall":82,"accuracy":80,"fluency":90,"completeness":100},"wordFeedback":[{"word":"你","accuracy":95,"errorType":"none"},{"word":"好","accuracy":60,"errorType":"mispronunciation"}],"errorCode":null"""

    private fun repository(server: MockWebServer): DefaultPronunciationRepository {
        val retrofit = createRetrofit(server.url("/api/v2/").toString())
        val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
            override fun read(): StoredToken? = null
            override fun write(token: StoredToken) = Unit
            override fun clear() = Unit
        })
        session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "An", null)), session.version)
        return DefaultPronunciationRepository(retrofit.create(PronunciationApi::class.java), session)
    }

    @Test fun tasksAttemptsAndGradesMatchTheContract() = runBlocking {
        MockWebServer().use { server ->
            val repo = repository(server)
            server.enqueue(json("""{"data":{"items":[$taskJson],"nextCursor":"p2"}}"""))
            server.enqueue(json("""{"data":{"items":[${taskJson.replace("t1", "t2")}],"nextCursor":null}}"""))
            assertEquals(listOf("t1", "t2"), repo.listTasks(" l1 ").map { it.id })
            assertEquals("/api/v2/pronunciation/tasks?lessonId=l1&limit=100", server.takeRequest().path)
            assertTrue(server.takeRequest().path!!.endsWith("cursor=p2"))

            server.enqueue(json("""{"data":${attemptJson("pending")}}""", 202))
            assertEquals("pending", repo.createAttempt(CreateAttemptCommand("t1", "m1", "req-1")).status)
            assertEquals(JsonParser.parseString("""{"taskId":"t1","mediaId":"m1","clientRequestId":"req-1"}"""),
                JsonParser.parseString(server.takeRequest().body.readUtf8()))

            server.enqueue(json("""{"data":${attemptJson("completed", graded)}}"""))
            val done = repo.getAttempt("a1")
            assertEquals(82.0, done.score)
            assertEquals(PronunciationMetrics(82.0, 80.0, 90.0, 100.0), done.metrics)
            assertEquals(listOf("none", "mispronunciation"), done.wordFeedback!!.map { it.errorType })

            server.enqueue(json("""{"data":{"items":[${attemptJson("failed", """"transcript":null,"score":null,"metrics":null,"wordFeedback":null,"errorCode":"NO_SPEECH"""")}],"nextCursor":null}}"""))
            assertEquals("NO_SPEECH", repo.listAttempts("t1", 10, null).attempts.single().errorCode)
            assertEquals("/api/v2/pronunciation/attempts?taskId=t1&limit=10", server.takeRequest().let { server.takeRequest().path })
        }
    }

    @Test fun aGradeThatCannotBeShownHonestlyIsRejected() = runBlocking {
        MockWebServer().use { server ->
            val repo = repository(server)
            server.enqueue(json("""{"data":${attemptJson("completed")}}"""))
            assertEquals("Hoàn tất mà không có điểm", "INVALID_RESPONSE", (runCatching { repo.getAttempt("a1") }.exceptionOrNull() as AppException).code)
            server.enqueue(json("""{"data":${attemptJson("failed")}}"""))
            assertEquals("Thất bại mà không có errorCode", "INVALID_RESPONSE", (runCatching { repo.getAttempt("a1") }.exceptionOrNull() as AppException).code)
        }
    }

    @Test fun everyErrorCodeHasGuidance() {
        assertEquals(PronunciationNextStep.RECORD_AGAIN, pronunciationGuide("NO_SPEECH").next)
        assertEquals(PronunciationNextStep.RECORD_SHORTER, pronunciationGuide("AUDIO_TOO_LONG").next)
        listOf("AUDIO_REJECTED", "AUDIO_FORMAT_UNSUPPORTED", "MEDIA_EXPIRED", "MEDIA_MISSING").forEach {
            assertEquals(it, PronunciationNextStep.RECORD_AGAIN, pronunciationGuide(it).next)
        }
        listOf("GRADER_UNAVAILABLE", "EVALUATION_TIMEOUT", "INVALID_EVALUATION").forEach {
            assertEquals(it, PronunciationNextStep.TRY_LATER, pronunciationGuide(it).next)
        }
        assertEquals(PronunciationNextStep.RECORD_AGAIN, pronunciationGuide("SOMETHING_NEW").next)
    }

    // ---- ViewModel ----

    private val task = PronunciationTask("t1", "e1", "l1", "c1", "zh", "你好", "https://cdn/t1.wav")
    private fun attempt(status: String, score: Double? = null, errorCode: String? = null) = PronunciationAttempt("a1", "t1", "m1", status, null,
        score, score?.let { PronunciationMetrics(it, it, it, it) }, emptyList(), errorCode, "2026-11-26T08:00:00Z", null)

    private class FakePronunciation(var tasksByLesson: Map<String, List<PronunciationTask>>) : PronunciationRepository {
        val creates = mutableListOf<CreateAttemptCommand>()
        val reads = mutableListOf<String>()
        var createError: Exception? = null
        var grades = ArrayDeque<PronunciationAttempt>()
        var pending: PronunciationAttempt? = null
        override suspend fun listTasks(lessonId: String) = tasksByLesson[lessonId].orEmpty()
        override suspend fun getTask(taskId: String) = throw UnsupportedOperationException()
        override suspend fun listAttempts(taskId: String?, limit: Int?, cursor: String?) = PronunciationAttemptPage(emptyList(), null)
        override suspend fun createAttempt(command: CreateAttemptCommand): PronunciationAttempt {
            creates += command; createError?.let { throw it }; return requireNotNull(pending)
        }
        override suspend fun getAttempt(attemptId: String): PronunciationAttempt { reads += attemptId; return grades.removeFirstOrNull() ?: requireNotNull(pending) }
        override suspend fun createMedia(command: CreateMediaCommand) = throw UnsupportedOperationException()
        override suspend fun completeMedia(mediaId: String) = throw UnsupportedOperationException()
    }

    private class FakeLessons(private val ids: List<String>) : LessonRepository {
        override suspend fun listLessons(courseId: String, unitId: String?) = ids.map { Lesson(it, courseId, "u", it, 1, "published", null) }
        override suspend fun getLesson(lessonId: String) = throw UnsupportedOperationException()
        override suspend fun getLessonProgress(lessonId: String) = throw UnsupportedOperationException()
        override suspend fun publishLesson(lessonId: String, command: PublishLessonCommand) = throw UnsupportedOperationException()
    }

    private class FakeUploads(var result: MediaUploadStatus = MediaUploadStatus.Ready("m1")) : MediaUploadQueue {
        val enqueued = mutableListOf<Pair<String, MediaPurpose>>()
        override fun enqueue(userId: String, filePath: String, durationMs: Long, purpose: MediaPurpose): String {
            enqueued += filePath to purpose; return "u${enqueued.size}"
        }
        override fun status(uploadId: String) = MutableStateFlow(result)
        override fun cancel(uploadId: String) = Unit
    }

    private fun run(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try { block() } finally { Dispatchers.resetMain() }
    }

    @Test fun withoutAChosenLessonTheFirstLessonWithTasksIsUsed() = run {
        val repo = FakePronunciation(mapOf("l2" to listOf(task.copy(lessonId = "l2"))))
        val model = PronunciationViewModel(repo, FakeLessons(listOf("l1", "l2", "l3")), FakeUploads(), ClientRequestIds())
        model.initialize("user", "c1", null); advanceUntilIdle()
        assertEquals("l2", model.state.value.lessonId)
        assertEquals("t1", model.state.value.task?.id)
        val none = PronunciationViewModel(FakePronunciation(emptyMap()), FakeLessons(listOf("l1")), FakeUploads(), ClientRequestIds())
        none.initialize("user", "c1", null); advanceUntilIdle()
        assertTrue(none.state.value.empty)
    }

    @Test fun aTakeIsUploadedAttemptedOnceAndPolledUntilGraded() = run {
        val repo = FakePronunciation(mapOf("l1" to listOf(task))).apply {
            pending = attempt("pending")
            grades = ArrayDeque(listOf(attempt("processing"), attempt("completed", 82.0)))
        }
        val uploads = FakeUploads()
        val model = PronunciationViewModel(repo, FakeLessons(emptyList()), uploads, ClientRequestIds())
        model.initialize("user", "c1", "l1"); advanceUntilIdle()
        model.submit("/rec/pronunciation.wav", 2_000)
        assertEquals(SubmissionStage.UPLOADING, model.state.value.stage)
        runCurrent()
        assertEquals(SubmissionStage.GRADING, model.state.value.stage)
        assertEquals("Không có điểm khi đang chấm", null, model.state.value.attempt?.score)
        advanceUntilIdle()
        assertEquals(listOf("/rec/pronunciation.wav" to MediaPurpose.PRONUNCIATION), uploads.enqueued)
        assertEquals(CreateAttemptCommand("t1", "m1", repo.creates.single().clientRequestId), repo.creates.single())
        assertEquals(SubmissionStage.DONE, model.state.value.stage)
        assertEquals(82.0, model.state.value.attempt?.score)
        assertEquals(2, repo.reads.size)
    }

    @Test fun aFailedGradeLeadsToItsGuidance() = run {
        val repo = FakePronunciation(mapOf("l1" to listOf(task))).apply {
            pending = attempt("pending"); grades = ArrayDeque(listOf(attempt("failed", errorCode = "NO_SPEECH")))
        }
        val model = PronunciationViewModel(repo, FakeLessons(emptyList()), FakeUploads(), ClientRequestIds())
        model.initialize("user", "c1", "l1"); advanceUntilIdle()
        model.submit("/rec/a.wav", 2_000); advanceUntilIdle()
        assertEquals(SubmissionStage.FAILED, model.state.value.stage)
        assertEquals(PronunciationNextStep.RECORD_AGAIN, model.state.value.guide?.next)
    }

    @Test fun gradingThatNeverFinishesStopsPollingAndCanBeCheckedAgain() = run {
        val repo = FakePronunciation(mapOf("l1" to listOf(task))).apply { pending = attempt("pending") }
        val model = PronunciationViewModel(repo, FakeLessons(emptyList()), FakeUploads(), ClientRequestIds())
        model.initialize("user", "c1", "l1"); advanceUntilIdle()
        model.submit("/rec/a.wav", 2_000); advanceUntilIdle()
        assertTrue(model.state.value.gradingSlow)
        assertNull(model.state.value.attempt?.score)
        assertTrue("Backoff giãn dần, không dội máy chủ", repo.reads.size < 20)
        repo.grades = ArrayDeque(listOf(attempt("completed", 70.0)))
        model.refreshAttempt(); advanceUntilIdle()
        assertEquals(SubmissionStage.DONE, model.state.value.stage)
    }

    @Test fun aLostAttemptRequestIsResentForTheSameRecordingWithTheSameId() = run {
        val repo = FakePronunciation(mapOf("l1" to listOf(task))).apply {
            pending = attempt("pending"); grades = ArrayDeque(listOf(attempt("completed", 90.0))); createError = IOException("offline")
        }
        val uploads = FakeUploads()
        val model = PronunciationViewModel(repo, FakeLessons(emptyList()), uploads, ClientRequestIds())
        model.initialize("user", "c1", "l1"); advanceUntilIdle()
        model.submit("/rec/a.wav", 2_000); advanceUntilIdle()
        assertEquals(SubmissionStage.FAILED, model.state.value.stage)
        assertNotNull(model.state.value.submitError)
        repo.createError = null
        model.retrySubmit(); advanceUntilIdle()
        assertEquals("Không tải bản ghi lên lần nữa", 1, uploads.enqueued.size)
        assertEquals(repo.creates[0], repo.creates[1])
        assertEquals(SubmissionStage.DONE, model.state.value.stage)
    }

    @Test fun aFailedUploadIsReportedWithoutCreatingAnAttempt() = run {
        val repo = FakePronunciation(mapOf("l1" to listOf(task)))
        val model = PronunciationViewModel(repo, FakeLessons(emptyList()), FakeUploads(MediaUploadStatus.Failed(MediaUploadFailure.REJECTED)), ClientRequestIds())
        model.initialize("user", "c1", "l1"); advanceUntilIdle()
        model.submit("/rec/a.wav", 2_000); advanceUntilIdle()
        assertEquals(SubmissionStage.FAILED, model.state.value.stage)
        assertTrue(model.state.value.submitError!!.contains("ghi âm lại"))
        assertTrue(repo.creates.isEmpty())
    }
}

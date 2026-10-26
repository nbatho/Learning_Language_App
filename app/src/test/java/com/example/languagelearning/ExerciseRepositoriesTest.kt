package com.example.languagelearning

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.*
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.exercise.DefaultExerciseRepository
import com.example.languagelearning.data.exercise.ExerciseApi
import com.example.languagelearning.data.practice.DefaultPracticeRepository
import com.example.languagelearning.data.practice.PracticeApi
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.google.gson.JsonParser
import java.time.Instant
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.*
import org.junit.Assert.*
import org.junit.Test

class ExerciseRepositoriesTest {
    private val question = """{"id":"e1","lessonId":"lesson","type":"multiple_choice","skill":"reading","prompt":"Chọn từ"}"""
    private val sessionJson = """{"id":"session","lessonId":"lesson","contentVersion":2,"status":"in_progress","exerciseIds":["e1","e2"],"answeredExerciseIds":[],"correctCount":0,"totalCount":2}"""
    private val feedback = """{"answerId":"answer","sessionId":"session","exerciseId":"e1","correct":false,"completedSentence":null,"explanation":null,"answeredCount":1,"totalCount":2,"sessionStatus":"in_progress"}"""
    private fun json(data: String, status: Int = 200) = MockResponse().setResponseCode(status)
        .setHeader("Content-Type", "application/json").setBody(data)
    private fun setup(server: MockWebServer): Pair<DefaultExerciseRepository, DefaultPracticeRepository> {
        val retrofit = createRetrofit(server.url("/api/v2/").toString())
        val manager = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
            override fun read(): StoredToken? = null
            override fun write(token: StoredToken) = Unit
            override fun clear() = Unit
        })
        manager.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "An", null)), manager.version)
        return DefaultExerciseRepository(retrofit.create(ExerciseApi::class.java), manager) to
            DefaultPracticeRepository(retrofit.create(PracticeApi::class.java), manager)
    }
    @Test fun questionAndSessionReadsMatchContractAndKeepOptionalFieldsNull() = runBlocking {
        MockWebServer().use { server ->
            val (exercises, practice) = setup(server)
            server.enqueue(json("""{"data":[$question]}"""))
            val q = exercises.listLessonExercises("lesson").single()
            assertNull(q.options); assertNull(q.guidance)
            assertEquals("/api/v2/exercises/lessons/lesson", server.takeRequest().path)
            server.enqueue(json("""{"data":$question}"""))
            assertEquals("e1", exercises.getExercise("e1").id)
            assertEquals("/api/v2/exercises/e1", server.takeRequest().path)
            server.enqueue(json("""{"data":$sessionJson}"""))
            practice.startPracticeSession("lesson", 2, "stable-start")
            val start = server.takeRequest()
            assertEquals("POST", start.method)
            assertEquals("/api/v2/practice/sessions", start.path)
            assertEquals("Bearer access", start.getHeader("Authorization"))
            val startBody = JsonParser.parseString(start.body.readUtf8()).asJsonObject
            assertEquals(setOf("lessonId", "contentVersion", "clientRequestId"), startBody.keySet())
            server.enqueue(json("""{"data":$sessionJson}"""))
            assertEquals(2, practice.getPracticeSession("session").totalCount)
            assertEquals("/api/v2/practice/sessions/session", server.takeRequest().path)
            server.enqueue(json("""{"data":${sessionJson.replace("in_progress", "abandoned")}}"""))
            assertEquals("abandoned", practice.abandonPracticeSession("session").status)
            val abandon = server.takeRequest()
            assertEquals("POST", abandon.method)
            assertEquals("/api/v2/practice/sessions/session/abandon", abandon.path)
            assertEquals(0L, abandon.bodySize)
        }
    }
    @Test fun answersSerializeStableIdsInCorrectShapeAndNetworkRetryKeepsExactBody() = runBlocking {
        MockWebServer().use { server ->
            val (exercises, _) = setup(server)
            val submission = AnswerSubmission("session", 2, ExerciseAnswer("e1", "multiple_choice", listOf("option-id")), "stable-request")
            repeat(2) { server.enqueue(json("""{"data":$feedback}""")); exercises.submitAnswer(submission) }
            val first = server.takeRequest()
            val firstBody = first.body.readUtf8()
            assertEquals(firstBody, server.takeRequest().body.readUtf8())
            val choice = JsonParser.parseString(firstBody).asJsonObject
            assertEquals("option-id", choice["value"].asString)
            assertFalse(choice.has("retryOfAnswerId")); assertFalse(choice.has("score")); assertFalse(choice.has("correct")); assertFalse(choice.has("userId"))
            assertEquals("/api/v2/exercises/e1/attempts", first.path)
            server.enqueue(json("""{"data":$feedback}"""))
            exercises.submitAnswer(submission.copy(answer = ExerciseAnswer("e1", "ordering", listOf("t2", "t1")), clientRequestId = "retry-id", retryOfAnswerId = "previous-answer"))
            val retry = JsonParser.parseString(server.takeRequest().body.readUtf8()).asJsonObject
            assertEquals(listOf("t2", "t1"), retry["value"].asJsonArray.map { it.asString })
            assertEquals("previous-answer", retry["retryOfAnswerId"].asString)
        }
    }
    @Test fun batchSubmissionAndAttemptReadUseServerScores() = runBlocking {
        MockWebServer().use { server ->
            val (exercises, _) = setup(server)
            server.enqueue(json("""{"data":{"attemptId":"attempt","correctItems":1,"totalItems":2,"score":50.0,"completedAt":"2026-10-17T00:00:00Z"}}"""))
            val result = exercises.submitLessonAttempt("lesson", 2, "batch-id", listOf(ExerciseAnswer("e1", "multiple_choice", listOf("a"))))
            assertEquals(50.0, result.score, 0.0)
            val batch = server.takeRequest()
            assertEquals("/api/v2/exercises/lessons/lesson/attempts", batch.path)
            assertEquals("a", JsonParser.parseString(batch.body.readUtf8()).asJsonObject["answers"].asJsonArray[0].asJsonObject["value"].asString)
            server.enqueue(json("""{"data":{"id":"attempt","lessonId":"lesson","correctItems":1,"totalItems":2,"score":50.0,"submittedAt":"2026-10-17T00:00:00Z"}}"""))
            assertEquals("attempt", exercises.getAttempt("attempt").id)
            assertEquals("/api/v2/exercises/attempts/attempt", server.takeRequest().path)
        }
    }
    @Test fun failuresNeverTurnIntoSampleQuestionsOrFakeGrades() = runBlocking {
        MockWebServer().use { server ->
            val (exercises, practice) = setup(server)
            for (status in listOf(403, 404, 409, 422)) {
                server.enqueue(json("""{"error":{"code":"FAIL"}}""", status))
                val error = runCatching { exercises.getExercise("e1") }.exceptionOrNull() as AppException
                assertEquals(status, error.status); assertFalse(error.message.contains("FAIL"))
                server.enqueue(json("""{"error":{"code":"FAIL"}}""", status))
                assertEquals(status, (runCatching { practice.startPracticeSession("lesson", 2, "id") }.exceptionOrNull() as AppException).status)
            }
            server.enqueue(json("{}"))
            assertEquals("INVALID_RESPONSE", (runCatching { exercises.getExercise("e1") }.exceptionOrNull() as AppException).code)
            server.enqueue(json("{}"))
            assertEquals("INVALID_RESPONSE", (runCatching { practice.getPracticeSession("session") }.exceptionOrNull() as AppException).code)
        }
    }
}

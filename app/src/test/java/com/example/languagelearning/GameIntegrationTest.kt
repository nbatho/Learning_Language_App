package com.example.languagelearning

import androidx.lifecycle.SavedStateHandle
import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.game.*
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.GameRepository
import com.example.languagelearning.domain.request.ClientRequestIds
import com.example.languagelearning.feature.practice.GameViewModel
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
class GameIntegrationTest {
    private val now = Instant.parse("2026-11-26T08:00:00Z").toEpochMilli()
    private fun response(data: String, status: Int = 200) = MockResponse().setResponseCode(status)
        .setHeader("Content-Type", "application/json").setBody(data)
    private fun sessionJson(mode: String, prompt: String, closed: Boolean = false) = """{"data":{
        "id":"game-1","mode":"$mode","status":"${if (closed) "completed" else "in_progress"}",
        "expiresAt":"2026-11-26T08:00:30Z","score":${if (closed) 50 else 0},"questions":[
        {"id":"q1","prompt":"$prompt","options":[{"id":"a","text":"xin chào"},{"id":"b","text":"tạm biệt"}],
         "answer":${if (closed) "{\"selectedId\":\"a\",\"correct\":true},\"correctId\":\"a\"" else "null"}},
        {"id":"q2","prompt":"bye","options":[{"id":"a","text":"xin chào"},{"id":"b","text":"tạm biệt"}],
         "answer":null${if (closed) ",\"correctId\":\"b\"" else ""}}]}}"""

    private fun repository(server: MockWebServer): GameRepository {
        val retrofit = createRetrofit(server.url("/api/v2/").toString())
        val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
            override fun read(): StoredToken? = null
            override fun write(token: StoredToken) = Unit
            override fun clear() = Unit
        })
        session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "An", null)), session.version)
        return DefaultGameRepository(retrofit.create(GameApi::class.java), session)
    }

    @Test fun bothLanguagesAndModesUseAllFourEndpointsAndPreserveServerAnswers() = runBlocking {
        listOf("matching" to "你好", "quiz" to "hello").forEach { (mode, prompt) ->
            MockWebServer().use { server ->
                val games = repository(server)
                server.enqueue(response(sessionJson(mode, prompt), 201))
                val started = games.startSession(StartSessionCommand(" course-1 ", mode, "start-1"))
                assertEquals(prompt, started.questions.first().prompt)
                val start = server.takeRequest()
                assertEquals("POST", start.method)
                assertEquals("/api/v2/games/sessions", start.path)
                assertEquals("Bearer access", start.getHeader("Authorization"))
                assertEquals(JsonParser.parseString("""{"courseId":"course-1","mode":"$mode","clientRequestId":"start-1"}"""), JsonParser.parseString(start.body.readUtf8()))
                server.enqueue(response(sessionJson(mode, prompt)))
                assertTrue(games.getSession(" game-1 ").open)
                assertEquals("/api/v2/games/sessions/game-1", server.takeRequest().path)
                server.enqueue(response("""{"data":{"questionId":"q1","correct":true,"score":50,"remainingQuestions":1}}"""))
                assertEquals(50, games.submitAnswer("game-1", SubmitGameAnswerCommand("q1", "a", "answer-1")).score)
                val answer = server.takeRequest()
                assertEquals("/api/v2/games/sessions/game-1/answers", answer.path)
                assertEquals(JsonParser.parseString("""{"questionId":"q1","selectedId":"a","clientRequestId":"answer-1"}"""), JsonParser.parseString(answer.body.readUtf8()))
                server.enqueue(response(sessionJson(mode, prompt, closed = true)))
                val finished = games.finishSession("game-1")
                val finish = server.takeRequest()
                assertEquals("POST", finish.method)
                assertEquals("/api/v2/games/sessions/game-1/finish", finish.path)
                assertEquals(50, finished.score)
                assertEquals(GameAnswer("a", true), finished.questions.first().answer)
                assertEquals("b", finished.questions.last().correctId)
                assertFalse(finished.open)
            }
        }
    }

    @Test fun repositoryPreservesErrorStatusAndRejectsInvalidSessionData() = runBlocking {
        MockWebServer().use { server ->
            val games = repository(server)
            listOf(403 to "FORBIDDEN", 404 to "NOT_FOUND", 409 to "CONFLICT", 422 to "VALIDATION_ERROR", 429 to "TOO_MANY_REQUESTS", 503 to "SERVICE_UNAVAILABLE").forEach { (status, code) ->
                server.enqueue(response("""{"error":{"code":"$code","message":"server message","details":[]}}""", status))
                val error = runCatching { games.getSession("game-1") }.exceptionOrNull() as AppException
                assertEquals(status, error.status)
                assertEquals(code, error.code)
            }
            server.enqueue(response(sessionJson("quiz", "hello").replace("\"score\":0", "\"score\":101")))
            assertEquals("INVALID_RESPONSE", (runCatching { games.getSession("game-1") }.exceptionOrNull() as AppException).code)
        }
    }

    private fun game(mode: String = "quiz") = GameSession("game-1", mode, "in_progress", "2026-11-26T08:00:30Z", 0,
        listOf(GameQuestion("q1", "hello", listOf(GameOption("a", "xin chào"), GameOption("b", "tạm biệt"))),
            GameQuestion("q2", "bye", listOf(GameOption("a", "xin chào"), GameOption("b", "tạm biệt")))))

    private class FakeGames(var session: GameSession) : GameRepository {
        val starts = mutableListOf<StartSessionCommand>()
        val answers = mutableListOf<SubmitGameAnswerCommand>()
        var reads = 0
        var finishes = 0
        var startError: Exception? = null
        var answerError: Exception? = null
        var readError: Exception? = null
        override suspend fun startSession(command: StartSessionCommand): GameSession {
            starts += command
            startError?.let { throw it }
            session = session.copy(mode = command.mode)
            return session
        }
        override suspend fun getSession(sessionId: String): GameSession { reads++; readError?.let { throw it }; return session }
        override suspend fun submitAnswer(sessionId: String, command: SubmitGameAnswerCommand): SubmitAnswerResult {
            answers += command
            answerError?.let { throw it }
            session = session.copy(score = 37, questions = session.questions.map {
                if (it.id == command.questionId) it.copy(answer = GameAnswer(command.selectedId, true)) else it
            })
            if (session.answered == session.questions.size) session = session.copy(status = "completed")
            return SubmitAnswerResult(command.questionId, true, session.score, session.questions.size - session.answered)
        }
        override suspend fun finishSession(sessionId: String): GameSession { finishes++; session = session.copy(status = "completed"); return session }
    }

    private fun run(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try { block() } finally { Dispatchers.resetMain() }
    }
    private fun snapshot(saved: SavedStateHandle) = SavedStateHandle(saved.keys().associateWith { saved.get<Any?>(it) })

    @Test fun startRetriesUnchangedAfterProcessRestorationAndPreventsDoubleTap() = run {
        val games = FakeGames(game()).apply { startError = IOException("lost response") }
        val saved = SavedStateHandle()
        val model = GameViewModel(games, ClientRequestIds(), { now }, saved).apply { initialize("user", "course-1") }
        model.start(GameMode.QUIZ); model.start(GameMode.QUIZ); advanceUntilIdle()
        assertEquals(1, games.starts.size)
        val restored = GameViewModel(games, ClientRequestIds(), { now }, snapshot(saved)).apply { initialize("user", "course-1") }
        restored.start(GameMode.MATCHING); advanceUntilIdle()
        assertEquals("Cannot change an uncertain start's payload", 1, games.starts.size)
        games.startError = null
        restored.start(GameMode.QUIZ); advanceUntilIdle()
        assertEquals(games.starts[0], games.starts[1])
        assertEquals("game-1", restored.state.value.session?.id)
        assertNull(restored.state.value.pendingMode)
    }

    @Test fun uncertainAnswerRestoresAndRetriesSamePayloadBeforeAcceptingAnotherChoice() = run {
        val games = FakeGames(game()).apply { answerError = IOException("offline") }
        val saved = SavedStateHandle()
        val model = GameViewModel(games, ClientRequestIds(), { now }, saved).apply { initialize("user", "course-1") }
        model.start(GameMode.QUIZ); advanceUntilIdle()
        model.answer("q1", "a"); model.answer("q1", "b"); advanceUntilIdle()
        assertNotNull(model.state.value.unsent)
        val restored = GameViewModel(games, ClientRequestIds(), { now }, snapshot(saved)).apply { initialize("user", "course-1") }
        advanceUntilIdle()
        restored.answer("q1", "b"); advanceUntilIdle()
        assertEquals(1, games.answers.size)
        games.answerError = null
        restored.retryAnswer(); advanceUntilIdle()
        assertEquals(games.answers[0], games.answers[1])
        assertEquals(37, restored.state.value.session?.score)
        assertNull(restored.state.value.unsent)
        restored.answer("q2", "b"); advanceUntilIdle()
        assertFalse(restored.state.value.session!!.open)
        assertEquals("Reads server's result rather than computing score locally", 37, restored.state.value.session!!.score)
    }

    @Test fun reloadReconcilesAnAnswerAcceptedWhileItsResponseWasLost() = run {
        val games = FakeGames(game()).apply { answerError = IOException("lost") }
        val model = GameViewModel(games, ClientRequestIds(), { now }).apply { initialize("user", "course-1") }
        model.start(GameMode.MATCHING); advanceUntilIdle()
        model.answer("q1", "a"); advanceUntilIdle()
        games.session = games.session.copy(questions = games.session.questions.map { if (it.id == "q1") it.copy(answer = GameAnswer("a", false)) else it })
        model.refresh(); advanceUntilIdle()
        assertNull(model.state.value.unsent)
        assertEquals(GameAnswer("a", false), model.state.value.session!!.questions.first().answer)
        model.retryAnswer(); advanceUntilIdle()
        assertEquals(1, games.answers.size)
    }

    @Test fun missingOrConflictingRestoredSessionInvitesANewRound() = run {
        listOf(404 to "NOT_FOUND", 409 to "CONFLICT").forEach { (status, code) ->
            val saved = SavedStateHandle(mapOf("user" to "user", "course" to "course-1", "session" to "old-game"))
            val games = FakeGames(game()).apply { readError = AppException(code, "closed", status = status) }
            val model = GameViewModel(games, ClientRequestIds(), { now }, saved).apply { initialize("user", "course-1") }
            advanceUntilIdle()
            assertTrue(model.state.value.sessionGone)
            assertNull(saved.get<String>("session"))
            games.readError = null
            model.start(GameMode.QUIZ); advanceUntilIdle()
            assertNotNull(model.state.value.session)
        }
    }

    @Test fun expiryAndAnswerConflictReloadServerState() = run {
        var clock = now
        val games = FakeGames(game())
        val model = GameViewModel(games, ClientRequestIds(), { clock }).apply { initialize("user", "course-1") }
        model.start(GameMode.QUIZ); advanceUntilIdle()
        games.answerError = AppException("CONFLICT", "ended", status = 409)
        games.session = games.session.copy(status = "expired", score = 17)
        model.answer("q1", "a"); advanceUntilIdle()
        assertEquals("expired", model.state.value.session?.status)
        assertEquals(17, model.state.value.session?.score)
        model.reset()
        games.session = game()
        model.start(GameMode.MATCHING); advanceUntilIdle()
        clock += 31_000
        games.session = games.session.copy(status = "expired")
        model.tick(); model.tick(); advanceUntilIdle()
        assertEquals("expired", model.state.value.session?.status)
        model.answer("q1", "a"); advanceUntilIdle()
        assertEquals(1, games.answers.size)
    }

    @Test fun failedReconciliationBlocksNewWritesUntilReloadAndFinishIsIdempotentlyGuarded() = run {
        val games = FakeGames(game())
        val model = GameViewModel(games, ClientRequestIds(), { now }).apply { initialize("user", "course-1") }
        model.start(GameMode.QUIZ); advanceUntilIdle()
        games.answerError = AppException("CONFLICT", "answered elsewhere", status = 409)
        games.readError = IOException("offline")
        model.answer("q1", "a"); advanceUntilIdle()
        assertTrue(model.state.value.needsRefresh)
        model.answer("q2", "b"); model.finish(); advanceUntilIdle()
        assertEquals(1, games.answers.size)
        assertEquals(0, games.finishes)
        games.readError = null
        model.refresh(); advanceUntilIdle()
        model.finish(); model.finish(); advanceUntilIdle()
        assertEquals(1, games.finishes)
        assertFalse(model.state.value.session!!.open)
    }

    @Test fun courseOrAccountChangeDiscardsSessionAndInsufficientWordsAreAnExplicitState() = run {
        val games = FakeGames(game()).apply { startError = AppException("CONFLICT", "few words", status = 409) }
        val saved = SavedStateHandle()
        val model = GameViewModel(games, ClientRequestIds(), { now }, saved).apply { initialize("user", "course-1") }
        model.start(GameMode.QUIZ); advanceUntilIdle()
        assertTrue(model.state.value.notEnough)
        games.startError = null
        model.start(GameMode.QUIZ); advanceUntilIdle()
        model.initialize("user", "course-2")
        assertNull(model.state.value.session)
        val otherAccount = GameViewModel(games, ClientRequestIds(), { now }, snapshot(saved)).apply { initialize("other-user", "course-2") }
        advanceUntilIdle()
        assertNull(otherAccount.state.value.session)
        assertEquals(0, games.reads)
    }
}

package com.example.languagelearning

import com.example.languagelearning.app.navigation.studyResourceKind
import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.data.progress.DefaultProgressRepository
import com.example.languagelearning.data.progress.ProgressApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.ProgressRepository
import com.example.languagelearning.domain.request.ClientRequestIds
import com.example.languagelearning.feature.progress.StudyActivity
import com.example.languagelearning.feature.progress.StudySessionTracker
import com.google.gson.JsonParser
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.*
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StudySessionTrackerTest {
    private val lesson = StudyActivity("course-a", StudyResourceKind.LESSON)

    /** Backend rules: credit ≤ time since the last heartbeat; 120 s of silence ends the session; ended → 409. */
    private class Backend(private val now: () -> Long) : ProgressRepository {
        data class Open(val session: StudySession, var lastHeartbeat: Long, var credited: Int = 0, var ended: Boolean = false)
        val sessions = mutableListOf<Open>()
        val starts = mutableListOf<StartStudySessionCommand>()
        val heartbeats = mutableListOf<Pair<String, Int>>()
        val ends = mutableListOf<String>()
        var startError: Exception? = null
        var startFailures = 0
        var heartbeatError: Exception? = null
        val credited get() = sessions.sumOf { it.credited }

        override suspend fun startStudySession(command: StartStudySessionCommand): StudySession {
            starts += command
            if (startFailures > 0) { startFailures--; throw IOException("offline") }
            startError?.let { throw it }
            sessions.filterNot { it.ended }.forEach { it.ended = true }
            val session = StudySession("s${sessions.size + 1}", command.courseId, "active", "2026-11-26T00:00:00Z", 0)
            sessions += Open(session, now())
            return session
        }
        override suspend fun heartbeatStudySession(sessionId: String, command: HeartbeatStudySessionCommand): StudySession {
            heartbeats += sessionId to command.activeSeconds
            heartbeatError?.let { throw it }
            assertTrue("activeSeconds ≤ 120", command.activeSeconds in 0..120)
            val open = sessions.single { it.session.id == sessionId }
            if (open.ended) throw AppException("CONFLICT", "ended", status = 409)
            val idle = ((now() - open.lastHeartbeat) / 1000).toInt()
            if (idle > 120) { open.ended = true; return open.session.copy(status = "ended", activeSeconds = open.credited) }
            open.credited += minOf(command.activeSeconds, idle)
            open.lastHeartbeat = now()
            return open.session.copy(activeSeconds = open.credited)
        }
        override suspend fun endStudySession(sessionId: String): StudySession {
            ends += sessionId
            val open = sessions.single { it.session.id == sessionId }
            open.ended = true
            return open.session.copy(status = "ended", activeSeconds = open.credited)
        }
        override suspend fun stats(monthly: Boolean, from: String, timezone: String): PersonalStats = throw UnsupportedOperationException()
        override suspend fun getCourseProgress(courseId: String): CourseProgress = throw UnsupportedOperationException()
    }

    private fun run(block: suspend TestScope.(Backend, StudySessionTracker) -> Unit) = runTest {
        val backend = Backend { testScheduler.currentTime }
        val tracker = StudySessionTracker(backend, ClientRequestIds(), backgroundScope, { testScheduler.currentTime })
        block(backend, tracker)
    }

    private fun TestScope.wait(millis: Long) { advanceTimeBy(millis); runCurrent() }

    @Test fun fiveMinutesInTheForegroundAreCreditedAndClosedOnLeave() = run { backend, tracker ->
        tracker.foreground(); tracker.enter(lesson); runCurrent()
        val start = backend.starts.single()
        assertEquals("course-a", start.courseId)
        assertEquals("lesson", start.resourceKind)
        assertTrue(start.clientRequestId.isNotBlank())
        wait(5 * 60_000L + 10_000)
        assertTrue("Heartbeat ít nhất mỗi 60 giây", backend.heartbeats.size >= 5)
        tracker.leave(); runCurrent()
        assertEquals(310, backend.credited)
        assertEquals(listOf("s1"), backend.ends)
        assertNull(tracker.session.value)
        wait(120_000)
        // 10 periodic heartbeats plus the closing one that credits the last 10 s before /end.
        assertEquals("Không heartbeat sau khi rời màn", 11, backend.heartbeats.size)
    }

    @Test fun backgroundStopsHeartbeatsAndOnlyVisibleTimeCounts() = run { backend, tracker ->
        tracker.foreground(); tracker.enter(lesson); runCurrent()
        wait(45_000)
        tracker.background(); runCurrent()
        assertEquals(45, backend.credited)
        val sent = backend.heartbeats.size
        wait(60_000)
        assertEquals("Không heartbeat ở background", sent, backend.heartbeats.size)
        tracker.foreground(); runCurrent()
        wait(30_000)
        assertEquals("Phiên vẫn mở sau 60 giây ở background", 1, backend.starts.size)
        assertEquals(75, backend.credited)
    }

    @Test fun aSessionEndedWhileAwayIsReplacedOnReturn() = run { backend, tracker ->
        tracker.foreground(); tracker.enter(lesson); runCurrent()
        wait(30_000)
        tracker.background(); runCurrent()
        wait(10 * 60_000L)
        tracker.foreground(); runCurrent()
        assertEquals("Phiên bị backend đóng thì mở phiên mới", 2, backend.starts.size)
        assertNotEquals(backend.starts[0].clientRequestId, backend.starts[1].clientRequestId)
        wait(30_000)
        assertEquals(60, backend.credited)
        assertEquals("s2", tracker.session.value?.id)
    }

    @Test fun heartbeatConflictOpensANewSession() = run { backend, tracker ->
        tracker.foreground(); tracker.enter(lesson); runCurrent()
        backend.sessions.single().ended = true
        wait(30_000)
        assertEquals(2, backend.starts.size)
        wait(30_000)
        assertEquals("s2" to 30, backend.heartbeats.last())
    }

    @Test fun lostRequestsRetryWithTheSameIdAndKeepUnsentSeconds() = run { backend, tracker ->
        backend.startFailures = 2
        tracker.foreground(); tracker.enter(lesson); runCurrent()
        wait(30_000); wait(30_000)
        assertEquals(3, backend.starts.size)
        assertEquals("Thử lại dùng cùng clientRequestId", 1, backend.starts.map { it.clientRequestId }.toSet().size)
        backend.heartbeatError = IOException("offline")
        wait(30_000); wait(30_000)
        backend.heartbeatError = null
        wait(30_000)
        assertEquals(listOf(30, 60, 90), backend.heartbeats.map { it.second })
        wait(30_000 * 4)
        assertTrue(backend.heartbeats.all { it.second <= 120 })
    }

    @Test fun switchingActivityClosesThePreviousSessionAndTheSameActivityKeepsIt() = run { backend, tracker ->
        tracker.foreground(); tracker.enter(lesson); runCurrent()
        tracker.enter(lesson); runCurrent()
        assertEquals(1, backend.starts.size)
        wait(20_000)
        tracker.enter(StudyActivity("course-a", StudyResourceKind.REVIEW)); runCurrent()
        assertEquals(listOf("s1"), backend.ends)
        assertEquals(20, backend.sessions[0].credited)
        assertEquals("review", backend.starts.last().resourceKind)
    }

    @Test fun refusedStartIsNotRetried() = run { backend, tracker ->
        backend.startError = AppException("FORBIDDEN", "Ghi danh khóa học để ghi nhận thời gian học.", status = 403)
        tracker.foreground(); tracker.enter(lesson); runCurrent()
        wait(5 * 60_000L)
        assertEquals(1, backend.starts.size)
        assertTrue(backend.heartbeats.isEmpty())
    }

    @Test fun nothingIsSentWhileTheAppStartsInTheBackground() = run { backend, tracker ->
        tracker.enter(lesson); runCurrent()
        wait(60_000)
        assertTrue(backend.starts.isEmpty())
        tracker.foreground(); runCurrent()
        assertEquals(1, backend.starts.size)
    }

    @Test fun repositorySendsTheContractBodiesAndMapsSessions() = runBlocking {
        MockWebServer().use { server ->
            val retrofit = createRetrofit(server.url("/api/v2/").toString())
            val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
                override fun read(): StoredToken? = null
                override fun write(token: StoredToken) = Unit
                override fun clear() = Unit
            })
            session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "An", null)), session.version)
            val progress = DefaultProgressRepository(retrofit.create(ProgressApi::class.java), session)
            fun json(body: String, status: Int = 200) = MockResponse().setResponseCode(status).setHeader("Content-Type", "application/json").setBody(body)
            val dto = """{"id":"s1","courseId":"course-a","status":"active","startedAt":"2026-11-26T01:00:00Z","activeSeconds":30}"""

            server.enqueue(json("""{"data":$dto}"""))
            val started = progress.startStudySession(StartStudySessionCommand(" course-a ", "review", "req-1"))
            assertEquals(StudySession("s1", "course-a", "active", "2026-11-26T01:00:00Z", 30), started)
            val start = server.takeRequest()
            assertEquals("/api/v2/progress/study-sessions", start.path)
            assertEquals(JsonParser.parseString("""{"courseId":"course-a","resourceKind":"review","clientRequestId":"req-1"}"""),
                JsonParser.parseString(start.body.readUtf8()))

            server.enqueue(json("""{"data":${dto.replace("\"status\":\"active\"", "\"status\":\"ended\"")}}"""))
            assertTrue(progress.heartbeatStudySession("s1", HeartbeatStudySessionCommand(45)).ended)
            val heartbeat = server.takeRequest()
            assertEquals("/api/v2/progress/study-sessions/s1/heartbeat", heartbeat.path)
            assertEquals("""{"activeSeconds":45}""", heartbeat.body.readUtf8())

            server.enqueue(json("""{"data":$dto}"""))
            progress.endStudySession("s1")
            val end = server.takeRequest()
            assertEquals("POST", end.method)
            assertEquals("/api/v2/progress/study-sessions/s1/end", end.path)

            server.enqueue(json("""{"error":{"code":"CONFLICT","message":"This study session has ended.","details":[]}}""", 409))
            val conflict = runCatching { progress.heartbeatStudySession("s1", HeartbeatStudySessionCommand(10)) }.exceptionOrNull() as AppException
            assertEquals(ErrorKind.CONFLICT, conflict.kind)
            assertTrue(runCatching { progress.heartbeatStudySession("s1", HeartbeatStudySessionCommand(121)) }.exceptionOrNull() is IllegalArgumentException)
            assertEquals("Không gửi heartbeat vượt 120 giây", 4, server.requestCount)
        }
    }

    @Test fun routesMapToTheirStudyKind() {
        assertEquals(StudyResourceKind.LESSON, studyResourceKind("LESSON-02", null))
        assertEquals(StudyResourceKind.LESSON, studyResourceKind("WRITING-ZH-Q3", null))
        assertEquals(StudyResourceKind.LESSON, studyResourceKind("PRACTICE-21", null))
        assertEquals(StudyResourceKind.REVIEW, studyResourceKind("REVIEW-02", null))
        assertEquals(StudyResourceKind.PRONUNCIATION, studyResourceKind("PRACTICE-04", null))
        assertEquals(StudyResourceKind.GAME, studyResourceKind("PRACTICE-11", null))
        assertEquals(StudyResourceKind.GAME, studyResourceKind("GAME-TIME-UP", null))
        assertEquals(StudyResourceKind.ASSESSMENT, studyResourceKind("TEST-03", null))
        assertEquals(StudyResourceKind.SELF_PRACTICE, studyResourceKind("PRACTICE-09", null))
        // Recording steps continue the activity that opened them.
        assertEquals(StudyResourceKind.PRONUNCIATION, studyResourceKind("PRACTICE-05", StudyResourceKind.PRONUNCIATION))
        assertEquals(StudyResourceKind.SELF_PRACTICE, studyResourceKind("PRACTICE-06", StudyResourceKind.SELF_PRACTICE))
        assertNull(studyResourceKind("PRACTICE-05", StudyResourceKind.LESSON))
        listOf("HOME-01", "COURSE-04", "LESSON-01", "LESSON-08", "REVIEW-01", "REVIEW-09", "TEST-01", "PRACTICE-01", "PRACTICE-10", "LOOKUP-01", "PROFILE-01", "PLAN-01")
            .forEach { assertNull(it, studyResourceKind(it, StudyResourceKind.LESSON)) }
    }
}

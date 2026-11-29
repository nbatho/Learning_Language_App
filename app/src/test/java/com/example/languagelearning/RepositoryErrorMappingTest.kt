package com.example.languagelearning

import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.course.CourseApi
import com.example.languagelearning.data.course.DefaultCourseRepository
import com.example.languagelearning.data.practice.DefaultPracticeRepository
import com.example.languagelearning.data.practice.PracticeApi
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.data.planner.DefaultPlannerRepository
import com.example.languagelearning.data.planner.PlannerApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.error.errorKind
import com.example.languagelearning.domain.model.AuthSession
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.domain.request.ClientRequestIds
import com.google.gson.JsonParser
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.Assert.*
import org.junit.Test

/** Repository-level error handling against the backend error envelope (docs/api-guide.md). */
class RepositoryErrorMappingTest {
    private val sessionJson = """{"id":"session","lessonId":"lesson","contentVersion":2,"status":"in_progress","exerciseIds":["e1"],"answeredExerciseIds":[],"correctCount":0,"totalCount":1}"""

    private class Repositories(val server: MockWebServer) {
        private val retrofit = createRetrofit(server.url("/api/v2/").toString())
        val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
            override fun read(): StoredToken? = null
            override fun write(token: StoredToken) = Unit
            override fun clear() = Unit
        }).apply { accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "An", null)), version) }
        val courses = DefaultCourseRepository(retrofit.create(CourseApi::class.java), session)
        val practice = DefaultPracticeRepository(retrofit.create(PracticeApi::class.java), session)
        val planner = DefaultPlannerRepository(retrofit.create(PlannerApi::class.java), session)
    }

    private fun withServer(block: suspend Repositories.() -> Unit) = runBlocking {
        MockWebServer().use { server -> Repositories(server).block() }
    }

    private fun failure(status: Int, code: String, message: String, details: String = "[]") = MockResponse()
        .setResponseCode(status).setHeader("Content-Type", "application/json")
        .setBody("""{"error":{"code":"$code","message":"$message","details":$details},"requestId":"req-$status"}""")

    private fun ok(data: String) = MockResponse().setHeader("Content-Type", "application/json").setBody("""{"data":$data}""")

    private suspend fun caught(block: suspend () -> Unit): Throwable {
        try { block() } catch (error: Throwable) { return error }
        throw AssertionError("Expected a failure")
    }

    private suspend fun appError(block: suspend () -> Unit) = caught(block) as AppException

    @Test fun eachStatusMapsToOneKindAndCodeWhateverTheBackendMessageSays() = withServer {
        // Messages deliberately describe a different situation: only status/code may decide the outcome.
        val cases = listOf(
            Triple(403, "FORBIDDEN", ErrorKind.FORBIDDEN),
            Triple(409, "CONFLICT", ErrorKind.CONFLICT),
            Triple(422, "VALIDATION_ERROR", ErrorKind.VALIDATION),
            Triple(429, "TOO_MANY_REQUESTS", ErrorKind.RATE_LIMITED),
            Triple(503, "SERVICE_UNAVAILABLE", ErrorKind.UNAVAILABLE),
            Triple(500, "INTERNAL_ERROR", ErrorKind.SERVER),
        )
        for ((status, code, kind) in cases) {
            server.enqueue(failure(status, code, "Course not found"))
            val error = appError { courses.getCourse("course-a") }
            assertEquals(status, error.status)
            assertEquals(code, error.code)
            assertEquals(kind, error.kind)
            assertEquals("req-$status", error.requestId)
            assertFalse("Không hiển thị message của backend", error.message.contains("Course not found"))
        }
        assertEquals(listOf(false, false, false, true, true, true), cases.map { it.third.retryable })
    }

    @Test fun forbiddenTakesItsMeaningFromTheCalledRoute() = withServer {
        server.enqueue(failure(403, "FORBIDDEN", "Forbidden."))
        assertEquals("Bạn chưa có quyền thực hiện thao tác này.", appError { courses.getCourse("course-a") }.message)
        server.enqueue(failure(403, "FORBIDDEN", "Forbidden."))
        val practiceError = appError { practice.startPracticeSession("lesson", 2, "request-1") }
        assertEquals(ErrorKind.FORBIDDEN, practiceError.kind)
        assertEquals("Bạn chưa có quyền luyện bài học này. Kiểm tra ghi danh, bài tiên quyết và kỹ năng được mở.", practiceError.message)
    }

    @Test fun conflictIsReportedForVersionAndDuplicateRequestAlike() = withServer {
        server.enqueue(failure(409, "CONFLICT", "Content version changed."))
        server.enqueue(failure(409, "CONFLICT", "clientRequestId was already used with a different payload."))
        val version = appError { practice.startPracticeSession("lesson", 1, "request-1") }
        val duplicate = appError { practice.startPracticeSession("lesson", 2, "request-1") }
        assertEquals(ErrorKind.CONFLICT, version.kind)
        assertEquals(version.kind, duplicate.kind)
        assertEquals(version.message, duplicate.message)
    }

    @Test fun validationErrorLocalizesKnownFieldsAndKeepsRawDetailsForForms() = withServer {
        val details = """[{"field":"body.lessonId","message":"Invalid UUID"},{"field":"body.contentVersion","message":"Expected integer"},{"field":"body.lessonId","message":"Required"},{"field":"query.limit","message":"Too big"},{"field":"params.courseId","message":"Invalid UUID"}]"""
        server.enqueue(failure(422, "VALIDATION_ERROR", "Invalid request data.", details))
        val error = appError { courses.getCourse("course-a") }
        assertEquals(ErrorKind.VALIDATION, error.kind)
        assertEquals("Thông tin chưa hợp lệ. Kiểm tra các trường đã nhập.", error.message)
        assertEquals("body.lessonId", error.details.first().field)
        assertEquals(mapOf("lessonId" to "Invalid UUID", "contentVersion" to "Expected integer", "limit" to "Too big", "courseId" to "Invalid UUID"), error.fieldErrors)

        val plannerDetails = """[{"field":"body.weeklyMinutes","message":"Out of range"},{"field":"body.targetDate","message":"Invalid date"}]"""
        server.enqueue(failure(422, "VALIDATION_ERROR", "Invalid request data.", plannerDetails))
        assertEquals("Thông tin chưa hợp lệ: phút học mỗi tuần, ngày mục tiêu.", appError { courses.getCourse("course-a") }.message)

        // A route-specific 422 text wins, but the fields stay available to the form.
        server.enqueue(failure(422, "VALIDATION_ERROR", "Invalid request data.", """[{"field":"body.contentVersion","message":"Expected integer"}]"""))
        val practiceError = appError { practice.startPracticeSession("lesson", 2, "request-1") }
        assertEquals("Bài học chưa có bài tập khách quan phù hợp để mở phiên luyện.", practiceError.message)
        assertEquals(setOf("contentVersion"), practiceError.fieldErrors.keys)
    }

    @Test fun rateLimitAndUnavailableCarryRetryAfter() = withServer {
        server.enqueue(failure(429, "TOO_MANY_REQUESTS", "Too many requests.").setHeader("Retry-After", "30"))
        val limited = appError { courses.getCourse("course-a") }
        assertEquals(30L, limited.retryAfterSeconds)
        assertEquals("Bạn thao tác quá nhanh. Hãy thử lại sau 30 giây.", limited.message)
        server.enqueue(failure(503, "SERVICE_UNAVAILABLE", "Database unavailable.").setHeader("Retry-After", "5"))
        assertEquals(5L, appError { courses.getCourse("course-a") }.retryAfterSeconds)
        server.enqueue(failure(503, "SERVICE_UNAVAILABLE", "Database unavailable."))
        val unavailable = appError { courses.getCourse("course-a") }
        assertNull(unavailable.retryAfterSeconds)
        assertEquals("Dịch vụ tạm thời chưa sẵn sàng. Hãy thử lại sau.", unavailable.message)
    }

    @Test fun lostResponseStaysAnIOExceptionClassifiedAsNetwork() = withServer {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))
        val error = caught { practice.startPracticeSession("lesson", 2, "request-1") }
        assertTrue(error is IOException)
        assertEquals(ErrorKind.NETWORK, error.errorKind)
        assertTrue(error.errorKind.retryable)
    }

    @Test fun retriedWriteReusesItsClientRequestIdUntilTheBackendAnswersDefinitively() = withServer {
        val ids = ClientRequestIds()
        val key = "practice.start:lesson"
        suspend fun start() = ids.run(key) { practice.startPracticeSession("lesson", 2, it) }
        fun sentId() = JsonParser.parseString(server.takeRequest().body.readUtf8()).asJsonObject.get("clientRequestId").asString

        server.enqueue(failure(503, "SERVICE_UNAVAILABLE", "Unavailable."))
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))
        server.enqueue(failure(429, "TOO_MANY_REQUESTS", "Slow down."))
        server.enqueue(ok(sessionJson))
        caught { start() }
        caught { start() }
        caught { start() }
        assertEquals("session", start().id)
        val retried = List(4) { sentId() }
        assertEquals("Mọi lần thử lại dùng chung một ID", 1, retried.toSet().size)

        // After success, and after a definitive 409/422, the next write starts with a fresh ID.
        server.enqueue(failure(409, "CONFLICT", "Conflict."))
        server.enqueue(failure(422, "VALIDATION_ERROR", "Invalid."))
        server.enqueue(ok(sessionJson))
        caught { start() }
        caught { start() }
        start()
        val fresh = List(3) { sentId() }
        assertEquals(3, fresh.toSet().size)
        assertTrue(fresh.none { it in retried })
    }

    @Test fun plannerConflictsPreserveTheServerStatusAndRequestId() = withServer {
        server.enqueue(failure(409, "CONFLICT", "Version changed."))
        val error = appError { planner.skipTask("task", 4) }
        assertEquals(ErrorKind.CONFLICT, error.kind)
        assertEquals("req-409", error.requestId)
        assertEquals(4, JsonParser.parseString(server.takeRequest().body.readUtf8()).asJsonObject["expectedVersion"].asInt)
    }
}

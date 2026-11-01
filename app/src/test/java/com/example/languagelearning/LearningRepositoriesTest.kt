package com.example.languagelearning

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.*
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.course.CourseApi
import com.example.languagelearning.data.course.DefaultCourseRepository
import com.example.languagelearning.data.lesson.DefaultLessonRepository
import com.example.languagelearning.data.lesson.LessonApi
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import java.time.Instant
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.*
import org.junit.Assert.*
import org.junit.Test

class LearningRepositoriesTest {
    private val courseJson = """{"id":"course-a","languageCode":"zh","title":"Khóa từ server","level":"HSK 2","status":"published","featureFlags":{}}"""
    private val lessonJson = """{"id":"lesson-a","courseId":"course-a","unitId":"unit-a","title":"Bài từ server","contentVersion":3,"status":"published"}"""
    private fun response(data: String, status: Int = 200) = MockResponse().setResponseCode(status)
        .setHeader("Content-Type", "application/json").setBody(data)
    private fun setup(server: MockWebServer): Pair<DefaultCourseRepository, DefaultLessonRepository> {
        val retrofit = createRetrofit(server.url("/api/v2/").toString())
        val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
            override fun read(): StoredToken? = null
            override fun write(token: StoredToken) = Unit
            override fun clear() = Unit
        })
        session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "An", null)), session.version)
        return DefaultCourseRepository(retrofit.create(CourseApi::class.java), session) to
            DefaultLessonRepository(retrofit.create(LessonApi::class.java), session)
    }
    @Test fun catalogAndLessonPaginationFollowCursorAndBearerWithoutInventingOptionalContent() = runBlocking {
        MockWebServer().use { server ->
            val (courses, lessons) = setup(server)
            server.enqueue(response("""{"data":{"items":[$courseJson],"nextCursor":"next-course"}}"""))
            server.enqueue(response("""{"data":{"items":[],"nextCursor":null}}"""))
            assertEquals("Khóa từ server", courses.listCourses("zh").single().title)
            val first = server.takeRequest()
            assertEquals("Bearer access", first.getHeader("Authorization"))
            assertEquals("/api/v2/courses?languageCode=zh&limit=100", first.path)
            assertTrue(server.takeRequest().path!!.contains("cursor=next-course"))
            server.enqueue(response("""{"data":{"items":[$lessonJson],"nextCursor":"next-lesson"}}"""))
            server.enqueue(response("""{"data":{"items":[],"nextCursor":null}}"""))
            val lesson = lessons.listLessons("course-a", "unit-a").single()
            assertNull(lesson.content)
            assertEquals(3, lesson.contentVersion)
            assertTrue(server.takeRequest().path!!.contains("unitId=unit-a"))
            assertTrue(server.takeRequest().path!!.contains("cursor=next-lesson"))
        }
    }
    @Test fun learnerEndpointsMatchContractIncludingEnrollmentWithoutUserIdOrBody() = runBlocking {
        MockWebServer().use { server ->
            val (courses, lessons) = setup(server)
            server.enqueue(response("""{"data":[{"code":"zh","name":"中文","capabilities":{}}]}"""))
            assertEquals("zh", courses.listLanguages().single().code)
            assertEquals("/api/v2/courses/languages", server.takeRequest().path)
            server.enqueue(response("""{"data":[$courseJson]}"""))
            assertEquals("course-a", courses.listEnrollments().single().id)
            assertEquals("/api/v2/courses/me/enrollments", server.takeRequest().path)
            server.enqueue(response("""{"data":$courseJson}"""))
            assertEquals("course-a", courses.getCourse(" course-a ").id)
            assertEquals("/api/v2/courses/course-a", server.takeRequest().path)
            server.enqueue(response("""{"data":[{"id":"u2","courseId":"course-a","title":"Hai","order":2},{"id":"u1","courseId":"course-a","title":"Một","order":1}]}"""))
            assertEquals(listOf(1, 2), courses.listUnits("course-a").map { it.order })
            assertEquals("/api/v2/courses/course-a/units", server.takeRequest().path)
            server.enqueue(response("""{"data":{"courseId":"course-a","enrolledAt":"2026-10-17T00:00:00Z","status":"enrolled"}}"""))
            assertEquals("enrolled", courses.enrollCourse("course-a").status)
            val enrollment = server.takeRequest()
            assertEquals("POST", enrollment.method)
            assertEquals("/api/v2/courses/course-a/enrollments", enrollment.path)
            assertEquals(0L, enrollment.bodySize)
            server.enqueue(response("""{"data":$lessonJson}"""))
            assertEquals("lesson-a", lessons.getLesson("lesson-a").id)
            assertEquals("/api/v2/lessons/lesson-a", server.takeRequest().path)
            server.enqueue(response("""{"data":{"lessonId":"lesson-a","completedAt":null,"attemptCount":0,"bestScore":null,"status":"not_started"}}"""))
            val progress = lessons.getLessonProgress("lesson-a")
            assertNull(progress.bestScore); assertNull(progress.completedAt)
            assertEquals("/api/v2/lessons/lesson-a/progress", server.takeRequest().path)
        }
    }
    @Test fun errorsAndMissingDataRemainErrorsInsteadOfFallingBackToSamples() = runBlocking {
        MockWebServer().use { server ->
            val (courses, lessons) = setup(server)
            suspend fun check(status: Int, call: suspend () -> Any, message: String) {
                server.enqueue(response("""{"error":{"code":"FAIL"}}""", status))
                val error = runCatching { call() }.exceptionOrNull() as AppException
                assertEquals(status, error.status)
                assertEquals(message, error.message)
            }
            check(404, { courses.getCourse("gone") }, "Không tìm thấy khóa học đã phát hành.")
            check(404, { courses.listUnits("gone") }, "Không tìm thấy khóa học đã phát hành.")
            check(404, { courses.enrollCourse("gone") }, "Khóa học không còn khả dụng để ghi danh.")
            check(404, { lessons.listLessons("gone") }, "Không tìm thấy khóa học đã phát hành.")
            check(403, { lessons.getLesson("locked") }, "Bạn cần ghi danh, hoàn thành bài tiên quyết hoặc chờ chức năng được mở để học bài này.")
            check(404, { lessons.getLesson("gone") }, "Không tìm thấy bài học đã phát hành.")
            check(403, { lessons.getLessonProgress("locked") }, "Bạn chưa có quyền xem tiến độ bài học này.")
            check(404, { lessons.getLessonProgress("gone") }, "Không tìm thấy tiến độ bài học.")
            server.enqueue(response("{}"))
            assertEquals("INVALID_RESPONSE", (runCatching { courses.listCourses() }.exceptionOrNull() as AppException).code)
            server.enqueue(response("{}"))
            assertEquals("INVALID_RESPONSE", (runCatching { lessons.getLesson("bad") }.exceptionOrNull() as AppException).code)
            server.enqueue(response("""{"data":{"items":[],"nextCursor":"repeated"}}"""))
            server.enqueue(response("""{"data":{"items":[],"nextCursor":"repeated"}}"""))
            assertEquals("INVALID_RESPONSE", (runCatching { courses.listCourses() }.exceptionOrNull() as AppException).code)
        }
    }

    @Test fun publicationSendsExpectedVersionAndKeepsServerRejections() = runBlocking {
        MockWebServer().use { server ->
            val (_, lessons) = setup(server)
            server.enqueue(response("""{"data":$lessonJson}"""))
            assertEquals("published", lessons.publishLesson(" lesson-a ", PublishLessonCommand(3)).status)
            val request = server.takeRequest()
            assertEquals("POST", request.method)
            assertEquals("/api/v2/lessons/lesson-a/publish", request.path)
            assertEquals("Bearer access", request.getHeader("Authorization"))
            assertEquals("""{"expectedVersion":3}""", request.body.readUtf8())
            for (status in listOf(403, 404, 409, 422)) {
                server.enqueue(response("""{"error":{"code":"REJECTED"},"requestId":"publish-error"}""", status))
                val error = runCatching { lessons.publishLesson("lesson-a", PublishLessonCommand(3)) }.exceptionOrNull() as AppException
                assertEquals(status, error.status)
                assertEquals("publish-error", error.requestId)
            }
        }
    }
}

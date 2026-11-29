package com.example.languagelearning

import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.health.DefaultHealthRepository
import com.example.languagelearning.data.health.HealthApi
import com.example.languagelearning.data.planner.DefaultPlannerRepository
import com.example.languagelearning.data.planner.PlannerApi
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.data.progress.DefaultProgressRepository
import com.example.languagelearning.data.progress.ProgressApi
import com.example.languagelearning.data.review.DefaultReviewRepository
import com.example.languagelearning.data.review.ReviewApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.feature.home.HomeDashboardLoader
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.Assert.*
import org.junit.Test

class DashboardIntegrationTest {
    @Test fun dashboardUsesRealResponsesAndCalendarDatesForBothLanguages() = runBlocking {
        for (language in listOf("zh", "en")) MockWebServer().use { server ->
            val course = Course("course-$language", language, "Course", "1", "published", emptyMap())
            val user = User("user", "An", null, preferredLanguage = language)
            val retrofit = createRetrofit(server.url("/api/v2/").toString())
            val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
                override fun read(): StoredToken? = null
                override fun write(token: StoredToken) = Unit
                override fun clear() = Unit
            })
            session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(600).toString(), user), session.version)
            val reviewFails = language == "en"
            server.dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    val url = requireNotNull(request.requestUrl)
                    if (request.getHeader("Authorization") != "Bearer access") return MockResponse().setResponseCode(401)
                    return when (url.encodedPath.removePrefix("/api/v2/")) {
                        "progress/courses/${course.id}" -> response("""{"courseId":"${course.id}","completedLessons":2,"totalLessons":5,"percent":40}""")
                        "progress/stats/weekly" -> if (url.queryParameter("from") == "2026-11-30") response("""{"from":"2026-11-30","to":"2026-12-07","timezone":"Asia/Ho_Chi_Minh","activeSeconds":600,"completedLessons":2,"reviewedLexemes":4}""") else MockResponse().setResponseCode(422)
                        "reviews/schedule" -> if (url.queryParameter("languageCode") == language && url.queryParameter("courseId") == null && !reviewFails)
                            response("""{"dueCount":9,"nextDueAt":null,"cards":[]}""") else MockResponse().setResponseCode(503)
                        "planner/plans/${course.id}" -> response("""{"id":"plan","courseId":"${course.id}","status":"active","timezone":"America/Los_Angeles","weeklyMinutes":30,"targetDate":"2026-12-07","progress":{"completedTasks":0,"totalTasks":0},"availability":[],"version":1}""")
                        "planner/tasks" -> if (url.queryParameter("from") == "2026-11-29" && url.queryParameter("to") == "2026-11-29") response("[]") else MockResponse().setResponseCode(422)
                        else -> MockResponse().setResponseCode(404)
                    }
                }
            }
            val dashboard = HomeDashboardLoader(
                DefaultProgressRepository(retrofit.create(ProgressApi::class.java), session),
                DefaultReviewRepository(retrofit.create(ReviewApi::class.java), session),
                DefaultPlannerRepository(retrofit.create(PlannerApi::class.java), session),
                Clock.fixed(Instant.parse("2026-11-29T20:00:00Z"), ZoneOffset.UTC),
            ).load(course, user, reviewEnabled = true, plannerEnabled = true)
            assertEquals(40.0, dashboard.progress.value!!.percent, 0.0)
            assertEquals("America/Los_Angeles", dashboard.schedule.value!!.timezone)
            assertTrue(dashboard.schedule.value!!.tasks.isEmpty())
            assertEquals(600, dashboard.today!!.value!!.activeSeconds)
            if (reviewFails) assertNotNull(dashboard.review.error) else assertEquals(9, dashboard.review.value!!.dueCount)
            assertEquals(5, server.requestCount)
        }
    }

    @Test fun readinessReports503AndRecoversWithoutAnAccount() = runBlocking {
        MockWebServer().use { server ->
            val retrofit = createRetrofit(server.url("/api/v2/").toString())
            val health = DefaultHealthRepository(retrofit.create(HealthApi::class.java))
            server.enqueue(MockResponse().setResponseCode(503).setHeader("Retry-After", "15"))
            val error = runCatching { health.ready() }.exceptionOrNull() as AppException
            assertEquals(503, error.status)
            assertEquals(15L, error.retryAfterSeconds)
            val first = server.takeRequest()
            assertEquals("/health/ready", first.path)
            assertNull(first.getHeader("Authorization"))
            server.enqueue(response("""{"status":"ready","database":"up"}"""))
            assertEquals("up", health.ready().database)
            server.enqueue(response("""{"status":"ok"}"""))
            assertEquals("ok", health.live().status)
        }
    }

    private fun response(data: String) = MockResponse().setHeader("Content-Type", "application/json")
        .setBody("""{"data":$data}""")
}

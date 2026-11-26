package com.example.languagelearning

import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.planner.DefaultPlannerRepository
import com.example.languagelearning.data.planner.PlannerApi
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.model.*
import com.google.gson.JsonParser
import java.time.Instant
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

class PlannerIntegrationTest {
    @Test fun createsSchedulesMovesSkipsAndPausesForBothLanguages() = runBlocking {
        for (language in listOf("zh", "en")) MockWebServer().use { server ->
            val retrofit = createRetrofit(server.url("/api/v2/").toString())
            val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
                override fun read(): StoredToken? = null
                override fun write(token: StoredToken) = Unit
                override fun clear() = Unit
            })
            session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(600).toString(),
                User("user", "An", null, preferredLanguage = language)), session.version)
            val repository = DefaultPlannerRepository(retrofit.create(PlannerApi::class.java), session)
            val course = "course-$language"
            fun enqueue(data: String) = server.enqueue(MockResponse().setHeader("Content-Type", "application/json")
                .setBody("""{"data":$data}"""))
            fun plan(status: String, version: Int, windows: String = "[]") = """{"id":"plan","courseId":"$course","status":"$status","timezone":"Asia/Ho_Chi_Minh","weeklyMinutes":60,"targetDate":"2027-01-01","progress":{"completedTasks":0,"totalTasks":1},"availability":$windows,"version":$version}"""
            fun task(status: String, version: Int) = """{"id":"task","planId":"plan","kind":"lesson","lessonId":"lesson","title":"$language lesson","estimatedMinutes":10,"startsAt":"2026-12-01T13:00:00Z","endsAt":"2026-12-01T13:10:00Z","status":"$status","scheduleVersion":$version}"""
            enqueue(plan("draft", 1))
            val draft = repository.saveGoals(course, SaveGoalsCommand(60, "2027-01-01"))
            val goals = server.takeRequest()
            assertEquals("/api/v2/planner/plans/$course/goals", goals.path)
            assertFalse(JsonParser.parseString(goals.body.readUtf8()).asJsonObject.has("expectedVersion"))

            enqueue(plan("draft", 2, """[{"weekday":2,"start":"19:00","end":"21:00"}]"""))
            val available = repository.updateAvailability(course, UpdateAvailabilityCommand(draft.timezone,
                listOf(ScheduleWindow(2, "19:00", "21:00")), draft.version))
            assertEquals(1, JsonParser.parseString(server.takeRequest().body.readUtf8()).asJsonObject["expectedVersion"].asInt)
            val exam = """{"id":"exam-task","planId":"plan","kind":"assessment","lessonId":null,"assessmentId":"exam","pronunciationTaskId":null,"title":"Kiểm tra","estimatedMinutes":20,"startsAt":"2026-12-01T12:00:00Z","endsAt":"2026-12-01T12:20:00Z","status":"scheduled","scheduleVersion":1}"""
            val speech = """{"id":"speech-task","planId":"plan","kind":"pronunciation","lessonId":null,"assessmentId":null,"pronunciationTaskId":"speech","title":"Luyện phát âm","estimatedMinutes":5,"startsAt":"2026-12-01T13:10:00Z","endsAt":"2026-12-01T13:15:00Z","status":"scheduled","scheduleVersion":1}"""
            enqueue("[$exam,${task("scheduled", 1)},$speech]")
            val generated = repository.generateTasks(course, GenerateTasksCommand("2026-12-01", "2026-12-07", available.version))
            assertEquals(listOf("assessment", "lesson", "pronunciation"), generated.map { it.kind })
            assertEquals("exam", generated[0].assessmentId)
            assertTrue("Bài kiểm tra theo hạn nộp, không dời/bỏ qua", generated[0].fixed)
            assertEquals("speech", generated[2].pronunciationTaskId)
            val scheduled = generated[1]
            assertFalse(scheduled.fixed)
            assertEquals("lesson", scheduled.lessonId)
            assertEquals(2, JsonParser.parseString(server.takeRequest().body.readUtf8()).asJsonObject["expectedVersion"].asInt)

            enqueue(task("scheduled", 2))
            val moved = repository.rescheduleTask(scheduled.id, RescheduleTaskCommand(scheduled.startsAt, scheduled.endsAt, scheduled.scheduleVersion))
            assertEquals("/api/v2/planner/tasks/task/reschedule", server.takeRequest().path)
            enqueue(task("skipped", 3))
            assertEquals("skipped", repository.skipTask(moved.id, moved.scheduleVersion).status)
            assertEquals(2, JsonParser.parseString(server.takeRequest().body.readUtf8()).asJsonObject["expectedVersion"].asInt)

            enqueue(plan("paused", 4))
            assertEquals("paused", repository.pausePlan(course).status)
            assertEquals(0L, server.takeRequest().bodySize)
            enqueue(plan("active", 5))
            assertEquals("active", repository.resumePlan(course).status)
            assertEquals("/api/v2/planner/plans/$course/resume", server.takeRequest().path)
            enqueue("[${task("skipped", 3)}]")
            assertEquals("skipped", repository.listTasks(course, "2026-12-01", "2026-12-07").single().status)
        }
    }
}

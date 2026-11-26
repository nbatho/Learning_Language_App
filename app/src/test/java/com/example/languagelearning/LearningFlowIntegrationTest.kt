package com.example.languagelearning

import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.*
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.course.CourseApi
import com.example.languagelearning.data.course.DefaultCourseRepository
import com.example.languagelearning.data.exercise.DefaultExerciseRepository
import com.example.languagelearning.data.exercise.ExerciseApi
import com.example.languagelearning.data.lesson.DefaultLessonRepository
import com.example.languagelearning.data.lesson.LessonApi
import com.example.languagelearning.data.practice.DefaultPracticeRepository
import com.example.languagelearning.data.practice.PracticeApi
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.exercise.ExerciseViewModel
import com.example.languagelearning.feature.lesson.LessonViewModel
import com.google.gson.JsonParser
import java.time.Instant
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import okhttp3.mockwebserver.*
import org.junit.Assert.*
import org.junit.Test

/** Runs the learner flow through the real Retrofit/repository/ViewModel stack for both languages. */
@OptIn(ExperimentalCoroutinesApi::class)
class LearningFlowIntegrationTest {
    @Test fun enrollOpenLessonCompleteExercisesAndReloadProgress() = runBlocking {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        try {
            for (language in listOf("zh", "en")) verifyFlow(language)
        } finally { Dispatchers.resetMain() }
    }

    private suspend fun verifyFlow(language: String) {
        MockWebServer().use { server ->
            val courseJson = """{"id":"course","languageCode":"$language","title":"Server course","level":"Level 1","status":"published","featureFlags":{}}"""
            val lessonJson = """{"id":"lesson","courseId":"course","unitId":"unit","title":"Server lesson","contentVersion":1,"status":"published","content":{"stimuli":[{"type":"text","text":"Server content"}]}}"""
            val questions = listOf(
                """{"id":"e1","lessonId":"lesson","type":"multiple_choice","skill":"reading","prompt":"Choose","options":[{"id":"a","text":"A"},{"id":"b","text":"B"}]}""",
                """{"id":"e2","lessonId":"lesson","type":"ordering","skill":"writing","prompt":"Arrange","options":[{"id":"t1","text":"One"},{"id":"t2","text":"Two"}]}""",
            )
            val answers = linkedSetOf<String>()
            var enrolled = false
            fun sessionJson(): String = """{"id":"session","lessonId":"lesson","contentVersion":1,"status":"${if (answers.size == 2) "completed" else "in_progress"}","exerciseIds":["e1","e2"],"answeredExerciseIds":[${answers.joinToString(",") { "\"$it\"" }}],"correctCount":${answers.size},"totalCount":2}"""
            fun response(data: String) = MockResponse().setHeader("Content-Type", "application/json").setBody("""{"data":$data,"requestId":"flow"}""")
            server.dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    if (request.getHeader("Authorization") != "Bearer access") return MockResponse().setResponseCode(401)
                    val route = request.method + " " + request.path!!.substringBefore('?')
                    return when (route) {
                        "GET /api/v2/courses/languages" -> response("""[{"code":"$language","name":"Language","capabilities":{}}]""")
                        "GET /api/v2/courses" -> response("""{"items":[$courseJson],"nextCursor":null}""")
                        "GET /api/v2/courses/me/enrollments" -> response(if (enrolled) "[$courseJson]" else "[]")
                        "GET /api/v2/courses/course" -> response(courseJson)
                        "GET /api/v2/courses/course/units" -> response("""[{"id":"unit","courseId":"course","title":"Server unit","order":1}]""")
                        "POST /api/v2/courses/course/enrollments" -> {
                            enrolled = true
                            response("""{"courseId":"course","enrolledAt":"2026-11-01T00:00:00Z","status":"enrolled"}""")
                        }
                        "GET /api/v2/lessons" -> response("""{"items":[$lessonJson],"nextCursor":null}""")
                        "GET /api/v2/lessons/lesson" -> response(lessonJson)
                        "GET /api/v2/lessons/lesson/progress" -> response("""{"lessonId":"lesson","completedAt":null,"attemptCount":0,"bestScore":null,"status":"${if (answers.size == 2) "completed" else "not_started"}"}""")
                        "GET /api/v2/exercises/lessons/lesson" -> response(questions.joinToString(",", "[", "]"))
                        "GET /api/v2/exercises/e1" -> response(questions[0])
                        "GET /api/v2/exercises/e2" -> response(questions[1])
                        "POST /api/v2/practice/sessions", "GET /api/v2/practice/sessions/session" -> response(sessionJson())
                        "POST /api/v2/exercises/e1/attempts", "POST /api/v2/exercises/e2/attempts" -> {
                            val id = if (route.contains("/e1/")) "e1" else "e2"
                            val body = JsonParser.parseString(request.body.clone().readUtf8()).asJsonObject
                            val expected = JsonParser.parseString(if (id == "e1") "\"b\"" else "[\"t1\",\"t2\"]")
                            if (body["value"] != expected || body["sessionId"].asString != "session" ||
                                body["contentVersion"].asInt != 1 || body["clientRequestId"].asString.isBlank()) {
                                return MockResponse().setResponseCode(422)
                            }
                            answers += id
                            response("""{"answerId":"answer-$id","sessionId":"session","exerciseId":"$id","correct":true,"completedSentence":"Server answer","explanation":"Server explanation","answeredCount":${answers.size},"totalCount":2,"sessionStatus":"${if (answers.size == 2) "completed" else "in_progress"}"}""")
                        }
                        else -> MockResponse().setResponseCode(404)
                    }
                }
            }
            val retrofit = createRetrofit(server.url("/api/v2/").toString())
            val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
                override fun read(): StoredToken? = null
                override fun write(token: StoredToken) = Unit
                override fun clear() = Unit
            })
            session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "Learner", null)), session.version)
            val lessons = DefaultLessonRepository(retrofit.create(LessonApi::class.java), session)
            val course = CourseViewModel(DefaultCourseRepository(retrofit.create(CourseApi::class.java), session))
            val lesson = LessonViewModel(lessons)
            val exercise = ExerciseViewModel(DefaultExerciseRepository(retrofit.create(ExerciseApi::class.java), session),
                DefaultPracticeRepository(retrofit.create(PracticeApi::class.java), session), lessons, TestExerciseDrafts())
            try {
                course.initialize("user"); lesson.initialize("user"); exercise.initialize("user")
                course.load()
                withTimeout(5_000) { course.state.first { !it.loading } }
                assertNull(course.state.value.error)
                assertEquals(language, course.state.value.courses.single().languageCode)
                course.select("course")
                withTimeout(5_000) { course.state.first { !it.detailLoading } }
                assertNull(course.state.value.detailError)
                assertEquals("unit", course.state.value.units.single().id)
                course.enroll()
                withTimeout(5_000) { course.state.first { !it.enrolling } }
                assertEquals("${if (language == "en") "COURSE-07" else "LESSON-01"}?courseId=course", course.state.value.destination)
                lesson.list("course", "unit")
                withTimeout(5_000) { lesson.state.first { !it.loading } }
                assertEquals("lesson", lesson.state.value.lessons.single().id)
                lesson.open("lesson")
                withTimeout(5_000) { lesson.state.first { !it.detailLoading && !it.progressLoading } }
                assertEquals("Server content", lesson.state.value.lesson?.content?.stimuli?.single()?.text)
                exercise.open("lesson")
                withTimeout(5_000) { exercise.state.first { !it.loading } }
                assertNull(exercise.state.value.error)
                exercise.select("b"); exercise.submit()
                withTimeout(5_000) { exercise.state.first { !it.busy } }
                assertEquals("Server explanation", exercise.state.value.feedback?.explanation)
                exercise.next()
                withTimeout(5_000) { exercise.state.first { !it.busy } }
                exercise.select("t1"); exercise.select("t2"); exercise.submit()
                withTimeout(5_000) { exercise.state.first { !it.busy } }
                exercise.next()
                withTimeout(5_000) { exercise.state.first { !it.busy } }
                assertNull(exercise.state.value.error)
                assertTrue(exercise.state.value.finished)
                assertEquals(2, exercise.state.value.session?.correctCount)
                lesson.open("lesson", force = true)
                withTimeout(5_000) { lesson.state.first { !it.detailLoading && !it.progressLoading } }
                assertEquals("completed", lesson.state.value.progress?.status)
                val requests = List(server.requestCount) { server.takeRequest() }
                assertEquals(2, requests.count { it.method == "POST" && it.path!!.matches(Regex("/api/v2/exercises/e[12]/attempts")) })
                assertFalse(requests.any { it.path == "/api/v2/exercises/lessons/lesson/attempts" })
            } finally {
                course.initialize(null); lesson.initialize(null); exercise.initialize(null)
            }
        }
    }
}

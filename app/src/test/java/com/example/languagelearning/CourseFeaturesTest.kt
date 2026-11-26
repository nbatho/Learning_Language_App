package com.example.languagelearning

import com.example.languagelearning.app.navigation.requiredFeature
import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.core.ui.error.featureLockedMessage
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.features.DefaultFeatureRepository
import com.example.languagelearning.data.features.FeatureApi
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.FeatureRepository
import com.example.languagelearning.feature.course.CourseFeaturesViewModel
import com.example.languagelearning.feature.exercise.ExerciseViewModel
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CourseFeaturesTest {
    private val allOn = """{"vocabulary":true,"srs":true,"grammar":true,"listening":true,"reading":true,"writing":true,"speaking":true,"pronunciation":true,"ocr":true,"assessment":true,"games":true,"planner":true}"""

    private fun json(body: String, status: Int = 200) = MockResponse().setResponseCode(status)
        .setHeader("Content-Type", "application/json").setBody(body)

    private fun repository(server: MockWebServer): DefaultFeatureRepository {
        val retrofit = createRetrofit(server.url("/api/v2/").toString())
        val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
            override fun read(): StoredToken? = null
            override fun write(token: StoredToken) = Unit
            override fun clear() = Unit
        })
        session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "An", null)), session.version)
        return DefaultFeatureRepository(retrofit.create(FeatureApi::class.java), session)
    }

    @Test fun flagsAreReadPerCourseCachedAndRefreshedOnRequest() = runBlocking {
        MockWebServer().use { server ->
            val features = repository(server)
            server.enqueue(json("""{"data":${allOn.replace("\"srs\":true", "\"srs\":false").replace(",\"planner\":true", "")}}"""))
            val first = features.getAvailableFeatures(" course-a ")
            val request = server.takeRequest()
            assertEquals("/api/v2/features/courses/course-a", request.path)
            assertEquals("Bearer access", request.getHeader("Authorization"))
            assertFalse(first.isEnabled(LearningFeature.SRS))
            assertFalse("Cờ vắng mặt là tắt, như backend", first.isEnabled(LearningFeature.PLANNER))
            assertTrue(first.isEnabled(LearningFeature.VOCABULARY))
            assertEquals(10, first.enabled.size)

            assertSame(first, features.getAvailableFeatures("course-a"))
            assertSame(first, features.cachedFeatures("course-a"))
            assertEquals(1, server.requestCount)

            server.enqueue(json("""{"data":$allOn}"""))
            assertTrue(features.getAvailableFeatures("course-a", refresh = true).isEnabled(LearningFeature.SRS))
            assertTrue(features.cachedFeatures("course-a")!!.isEnabled(LearningFeature.SRS))
            assertNull(features.cachedFeatures("course-b"))
            assertEquals(2, server.requestCount)
        }
    }

    @Test fun missingCourseIsReportedAndNotCached() = runBlocking {
        MockWebServer().use { server ->
            val features = repository(server)
            server.enqueue(json("""{"error":{"code":"NOT_FOUND","message":"Published course was not found.","details":[]}}""", 404))
            val error = runCatching { features.getAvailableFeatures("gone") }.exceptionOrNull() as AppException
            assertEquals(404, error.status)
            assertEquals("Không tìm thấy khóa học đã phát hành.", error.message)
            assertNull(features.cachedFeatures("gone"))
        }
    }

    private class FakeFeatures : FeatureRepository {
        val flags = mutableMapOf<String, FeatureFlags>()
        val cached = mutableMapOf<String, FeatureFlags>()
        var gate: CompletableDeferred<Unit>? = null
        var error: Exception? = null
        var calls = 0
        override suspend fun getAvailableFeatures(courseId: String, refresh: Boolean): FeatureFlags {
            calls++
            gate?.await()
            error?.let { throw it }
            return flags.getValue(courseId).also { cached[courseId] = it }
        }
        override fun cachedFeatures(courseId: String) = cached[courseId]
        override suspend fun updateLanguageFeatures(languageCode: String, command: UpdateLanguageFeaturesCommand): FeatureFlags =
            throw UnsupportedOperationException("content_admin only")
        override suspend fun updateCourseFeatures(courseId: String, command: UpdateCourseFeaturesCommand): FeatureFlags =
            throw UnsupportedOperationException("content_admin only")
    }

    private fun flags(courseId: String, vararg disabled: LearningFeature) =
        FeatureFlags(courseId, LearningFeature.entries.toSet() - disabled.toSet())

    private fun run(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try { block() } finally { Dispatchers.resetMain() }
    }

    @Test fun reloadingTheCoursePicksUpAFlagSwitchedOffInTheDatabase() = run {
        val repository = FakeFeatures().apply { flags["a"] = flags("a") }
        val model = CourseFeaturesViewModel(repository)
        model.use("a", refresh = true); advanceUntilIdle()
        assertFalse(model.state.value.isLocked(LearningFeature.SRS))
        repository.flags["a"] = flags("a", LearningFeature.SRS)
        model.use("a"); advanceUntilIdle()
        assertEquals("Không tải lại khi khóa không đổi", 1, repository.calls)
        model.use("a", refresh = true); advanceUntilIdle()
        assertTrue(model.state.value.isLocked(LearningFeature.SRS))
        assertFalse(model.state.value.isLocked(LearningFeature.VOCABULARY))
    }

    @Test fun switchingCourseShowsItsCachedFlagsAtOnceThenRefreshes() = run {
        val repository = FakeFeatures().apply {
            flags["a"] = flags("a", LearningFeature.GAMES)
            flags["b"] = flags("b", LearningFeature.PLANNER)
            cached["b"] = flags("b")
        }
        val model = CourseFeaturesViewModel(repository)
        model.use("a"); advanceUntilIdle()
        assertTrue(model.state.value.isLocked(LearningFeature.GAMES))
        repository.gate = CompletableDeferred()
        model.use("b")
        assertFalse("Cờ của khóa cũ không áp vào khóa mới", model.state.value.isLocked(LearningFeature.GAMES))
        assertFalse(model.state.value.isLocked(LearningFeature.PLANNER))
        repository.gate!!.complete(Unit); advanceUntilIdle()
        assertTrue(model.state.value.isLocked(LearningFeature.PLANNER))
        model.use(null)
        assertFalse(model.state.value.isLocked(LearningFeature.PLANNER))
    }

    @Test fun unknownFlagsLockNothingAndAFailedRefreshKeepsTheLastKnownFlags() = run {
        val repository = FakeFeatures().apply { error = IOException("offline") }
        val model = CourseFeaturesViewModel(repository)
        model.use("a"); advanceUntilIdle()
        assertTrue(model.state.value.failed)
        assertTrue(LearningFeature.entries.none { model.state.value.isLocked(it) })
        repository.error = null
        repository.flags["a"] = flags("a", LearningFeature.OCR)
        model.use("a", refresh = true); advanceUntilIdle()
        repository.error = IOException("offline")
        model.use("a", refresh = true); advanceUntilIdle()
        assertTrue(model.state.value.isLocked(LearningFeature.OCR))
    }

    @Test fun entryRoutesMapToTheFlagTheyNeed() {
        assertEquals(LearningFeature.SRS, requiredFeature("REVIEW-01"))
        assertEquals(LearningFeature.SRS, requiredFeature("REVIEW-09"))
        assertEquals(LearningFeature.VOCABULARY, requiredFeature("LOOKUP-01"))
        assertEquals(LearningFeature.VOCABULARY, requiredFeature("LOOKUP-11"))
        assertEquals(LearningFeature.OCR, requiredFeature("LOOKUP-04"))
        assertEquals(LearningFeature.VOCABULARY, requiredFeature("PRACTICE-02"))
        assertEquals(LearningFeature.GRAMMAR, requiredFeature("PRACTICE-03"))
        assertEquals(LearningFeature.PRONUNCIATION, requiredFeature("PRACTICE-04"))
        assertEquals(LearningFeature.SPEAKING, requiredFeature("PRACTICE-09"))
        assertEquals(LearningFeature.GAMES, requiredFeature("PRACTICE-10"))
        assertEquals(LearningFeature.GAMES, requiredFeature("GAME-TIME-UP"))
        assertEquals(LearningFeature.ASSESSMENT, requiredFeature("TEST-01"))
        assertEquals(LearningFeature.PLANNER, requiredFeature("PLAN-01"))
        // Course, lesson and objective exercise routes stay open; the backend gates exercises per skill.
        listOf("HOME-01", "COURSE-04", "LESSON-01", "PRACTICE-01", "PRACTICE-07", "PRACTICE-08", "WRITING-ZH-Q3", "PROFILE-01", "HANZI-01")
            .forEach { assertNull(it, requiredFeature(it)) }
    }

    @Test fun forbiddenExerciseOfADisabledSkillSaysTheFeatureIsNotOpen() = run {
        val server = TestExerciseServer()
        val features = FakeFeatures().apply { flags["course"] = flags("course", LearningFeature.READING) }
        val model = ExerciseViewModel(server, server, server, TestExerciseDrafts(), features).apply { initialize("user") }
        model.open("lesson"); advanceUntilIdle()
        assertEquals("reading", model.state.value.exercise?.skill)
        server.submitError = AppException("FORBIDDEN", "Bạn cần ghi danh, hoàn thành bài tiên quyết hoặc chờ kỹ năng được mở để làm bài tập.", status = 403)
        model.select("a"); model.submit(); advanceUntilIdle()
        assertEquals(403, model.state.value.errorStatus)
        assertEquals(featureLockedMessage(LearningFeature.READING), model.state.value.error)
        assertEquals("Chức năng Đọc chưa mở cho khóa học này.", model.state.value.error)
    }

    @Test fun forbiddenExerciseOfAnOpenSkillKeepsTheRouteMessage() = run {
        val server = TestExerciseServer()
        val features = FakeFeatures().apply { flags["course"] = flags("course") }
        val model = ExerciseViewModel(server, server, server, TestExerciseDrafts(), features).apply { initialize("user") }
        model.open("lesson"); advanceUntilIdle()
        val routeMessage = "Bạn cần ghi danh, hoàn thành bài tiên quyết hoặc chờ kỹ năng được mở để làm bài tập."
        server.submitError = AppException("FORBIDDEN", routeMessage, status = 403)
        model.select("a"); model.submit(); advanceUntilIdle()
        assertEquals(routeMessage, model.state.value.error)
        assertEquals(1, features.calls)
    }
}

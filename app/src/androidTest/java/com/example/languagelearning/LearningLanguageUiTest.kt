package com.example.languagelearning

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.espresso.Espresso.pressBack
import com.example.languagelearning.app.di.AppContainer
import com.example.languagelearning.app.di.DefaultAppContainer
import com.example.languagelearning.app.navigation.AccountApp
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.*
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals

class LearningLanguageUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun settingsSwitchLanguageAndDiscardOldHomeAndCatalogStacks() {
        val chinese = Course("zh", "zh", "Khóa Trung kiểm thử", "HSK 1", "published", emptyMap())
        val english = Course("en", "en", "Khóa Anh kiểm thử", "IELTS", "published", emptyMap())
        val account = MutableStateFlow(SessionState(loading = false,
            user = User("language-test", "Learner", null, preferredLanguage = "zh")))
        val fakeSession = object : SessionRepository {
            override fun requireSignIn() = clear()
            override val state = account
            override suspend fun restore() = Unit
            override fun clear() { account.value = SessionState(loading = false) }
            override suspend fun logout(): Boolean { clear(); return true }
            override suspend fun logoutAll() = clear()
        }
        val courses = object : CourseRepository {
            override suspend fun listLanguages() = listOf(LearningLanguage("zh", "Tiếng Trung", emptyMap()), LearningLanguage("en", "Tiếng Anh", emptyMap()))
            override suspend fun listCourses(languageCode: String?) = listOf(chinese, english)
            override suspend fun listEnrollments() = listOf(chinese, english)
            override suspend fun getCourse(courseId: String) = if (courseId == "en") english else chinese
            override suspend fun listUnits(courseId: String) = emptyList<CourseUnit>()
            override suspend fun enrollCourse(courseId: String) = error("Already enrolled")
        }
        compose.setContent {
            val context = LocalContext.current
            val base = androidx.compose.runtime.remember { DefaultAppContainer(context) }
            val container = androidx.compose.runtime.remember {
                object : AppContainer by base {
                    override val session = fakeSession
                    override val course = courses
                    override val lesson = object : LessonRepository by base.lesson {
                        override suspend fun listLessons(courseId: String, unitId: String?) =
                            listOf(lessonFor(courseId).copy(content = null))
                        override suspend fun getLesson(lessonId: String) = lessonFor(lessonId)
                        override suspend fun getLessonProgress(lessonId: String) =
                            LessonProgress(lessonId, null, 0, null, "not_started")

                        private fun lessonFor(language: String): Lesson {
                            val stimulus = if (language == "en")
                                LessonStimulus("audio", "Audio từ bài IELTS", "https://example.test/clip.mp3")
                            else LessonStimulus("text", "Nội dung từ bài HSK", null)
                            return Lesson(language, language, "unit", "Bài học $language", 1, "published",
                                LessonContent(listOf(stimulus)))
                        }
                    }
                    override val profile = object : ProfileRepository by base.profile {
                        override suspend fun load() = requireNotNull(account.value.user)
                        override suspend fun savePreferences(preferences: LearningPreferences): User {
                            val user = load().copy(preferredLanguage = preferences.preferredLanguage,
                                timezone = preferences.timezone, uiLocale = preferences.uiLocale,
                                explanationLocale = preferences.explanationLocale)
                            account.value = account.value.copy(user = user)
                            return user
                        }
                    }
                    override val progress = object : ProgressRepository by base.progress {
                        override suspend fun stats(monthly: Boolean, from: String, timezone: String) =
                            PersonalStats(from, from, timezone, 0, 0, 0, null)
                    }
                }
            }
            AccountApp(container, null) {}
        }
        assertOnlyCourse(chinese.title, english.title)
        openNextLesson("Bài học zh", "Nội dung từ bài HSK", "Bắt đầu bài học")
        tab("Học tập")
        assertOnlyCourse(chinese.title, english.title)
        compose.onNodeWithText("Tất cả").assertDoesNotExist()
        tab("Cá nhân")
        compose.onNodeWithText("Tùy chọn học").performScrollTo().performClick()
        compose.onAllNodesWithText("Tiếng Anh").onFirst().performClick()
        compose.onNodeWithText("Lưu tùy chọn học").performClick()
        compose.onNodeWithText("Chuyển sang Tiếng Anh?").assertExists()
        compose.onNodeWithText("Chuyển ngôn ngữ").performClick()
        waitForProfile()
        compose.runOnIdle { assertEquals("en", account.value.user?.preferredLanguage) }
        pressBack()
        assertOnlyCourse(english.title, chinese.title)
        openNextLesson("Bài học en", "Audio từ bài IELTS", "Bắt đầu luyện nghe")
        tab("Học tập")
        assertOnlyCourse(english.title, chinese.title)
        compose.onNodeWithText("Khóa học của bạn").performScrollTo().performClick()
        compose.onNodeWithText("Chuyển khóa học").assertIsDisplayed()
        compose.onNodeWithText(chinese.title).assertIsDisplayed().performClick()
        compose.onNodeWithText("Chuyển sang ${chinese.title}").performClick()
        assertOnlyCourse(chinese.title, english.title)
        compose.runOnIdle { assertEquals("zh", account.value.user?.preferredLanguage) }
        tab("Hôm nay")
        assertOnlyCourse(chinese.title, english.title)
        tab("Học tập")
        assertOnlyCourse(chinese.title, english.title)
    }

    private fun openNextLesson(title: String, content: String, action: String) {
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Bắt đầu học").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText(title).assertIsDisplayed()
        compose.onNodeWithText("Bắt đầu học").performClick()
        compose.waitUntil(10_000) { compose.onAllNodesWithText(content).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText(content).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(action).assertIsDisplayed()
        compose.onNodeWithContentDescription("Quay lại").performClick()
    }

    private fun tab(label: String) {
        compose.onNode(hasText(label) and hasClickAction()).performClick()
    }

    private fun waitForProfile() {
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Hồ sơ của bạn").fetchSemanticsNodes().isNotEmpty() }
    }

    private fun assertOnlyCourse(expected: String, excluded: String) {
        try {
            compose.waitUntil(10_000) { compose.onAllNodesWithText(expected).fetchSemanticsNodes().isNotEmpty() }
        } catch (error: ComposeTimeoutException) {
            throw AssertionError("Expected $expected. Current screen:\n${compose.onRoot().printToString()}", error)
        }
        compose.onAllNodesWithText(excluded).assertCountEquals(0)
    }
}

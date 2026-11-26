package com.example.languagelearning

import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.CourseRepository
import com.example.languagelearning.feature.course.CourseUiState
import com.example.languagelearning.feature.course.CourseViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LearningLanguageTest {
    private val chinese = Course("zh-course", "zh", "HSK", "1", "published", emptyMap())
    private val english = Course("en-course", "en", "IELTS", "B1", "published", emptyMap())
    private val courses = listOf(chinese, english)

    @Test fun catalogAndHomeOnlyUseTheChosenLanguageEvenWithAnOldCourseId() {
        for ((language, expected, oldCourse) in listOf(Triple("en", english, chinese), Triple("zh", chinese, english))) {
            val state = CourseUiState(courses = courses, enrollments = courses, selected = oldCourse, learningLanguage = language)
            assertEquals(listOf(expected), state.visibleCourses(enrolledOnly = false))
            assertEquals(listOf(expected), state.visibleCourses(enrolledOnly = true))
            assertEquals(expected, state.homeCourse(language, oldCourse.id))
            assertEquals(expected, state.homeCourse(language, null))
        }
    }

    @Test fun homeKeepsSelectedCourseWithinLanguageAndNeverFallsBackToTheOtherLanguage() {
        val secondEnglish = english.copy(id = "en-second")
        val state = CourseUiState(enrollments = courses + secondEnglish)
        assertEquals(secondEnglish, state.homeCourse("en", secondEnglish.id))
        assertNull(state.copy(enrollments = listOf(chinese)).homeCourse("en", chinese.id))
    }

    @Test fun changingLanguageClearsOldDetailsAndCancelsTheirPendingRequest() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val pending = CompletableDeferred<Course>()
            val repository = object : CourseRepository {
                override suspend fun listLanguages() = emptyList<LearningLanguage>()
                override suspend fun listCourses(languageCode: String?) = courses
                override suspend fun listEnrollments() = courses
                override suspend fun getCourse(courseId: String) = pending.await()
                override suspend fun listUnits(courseId: String) = listOf(CourseUnit("unit", courseId, "Unit", 1))
                override suspend fun enrollCourse(courseId: String) = error("Not used")
            }
            val vm = CourseViewModel(repository)
            vm.initialize("user")
            vm.load(); advanceUntilIdle()
            vm.select(chinese.id); runCurrent()
            assertTrue(vm.state.value.detailLoading)
            vm.useLanguage("en")
            pending.complete(chinese); advanceUntilIdle()
            assertEquals("en", vm.state.value.learningLanguage)
            assertNull(vm.state.value.selected)
            assertTrue(vm.state.value.units.isEmpty())
            assertFalse(vm.state.value.detailLoading)
            assertFalse(vm.state.value.detailLoaded)
            assertNull(vm.state.value.destination)
            assertEquals(listOf(english), vm.state.value.visibleCourses(true))
            vm.useLanguage("zh")
            assertEquals(listOf(chinese), vm.state.value.visibleCourses(true))
            vm.initialize(null)
        } finally { Dispatchers.resetMain() }
    }
}

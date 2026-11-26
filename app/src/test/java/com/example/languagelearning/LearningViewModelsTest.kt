package com.example.languagelearning

import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.*
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.lesson.LessonViewModel
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LearningViewModelsTest {
    private val course = Course("a", "zh", "Khóa thật", "HSK 2", "published", emptyMap())
    private val lesson = Lesson("lesson", "a", "unit", "Bài thật", 1, "published", null)
    private inner class Courses : CourseRepository {
        var enrollError: Exception? = null
        var enrollCalls = 0
        var enrollment = Enrollment("a", "2026-10-17T00:00:00Z", "enrolled")
        var detailCalls = 0
        var detailGate: CompletableDeferred<Unit>? = null
        override suspend fun listLanguages() = emptyList<LearningLanguage>()
        override suspend fun listCourses(languageCode: String?) = emptyList<Course>()
        override suspend fun listEnrollments() = emptyList<Course>()
        override suspend fun getCourse(courseId: String): Course {
            detailCalls++
            detailGate?.await()
            return course.copy(id = courseId)
        }
        override suspend fun listUnits(courseId: String) = emptyList<CourseUnit>()
        override suspend fun enrollCourse(courseId: String): Enrollment {
            enrollCalls++
            enrollError?.let { throw it }
            return enrollment
        }
    }
    private open inner class Lessons : LessonRepository {

    override suspend fun publishLesson(lessonId: String, command: com.example.languagelearning.domain.model.PublishLessonCommand): com.example.languagelearning.domain.model.Lesson =
        com.example.languagelearning.data.pendingIntegration("/api/v2/lessons/:lessonId/publish")

        override suspend fun listLessons(courseId: String, unitId: String?) = listOf(lesson.copy(courseId = courseId))
        override suspend fun getLesson(lessonId: String) = lesson.copy(id = lessonId)
        override suspend fun getLessonProgress(lessonId: String) = LessonProgress(lessonId, null, 0, null, "not_started")
    }
    @Test fun enrollmentNavigatesOnlyAfterSuccessAndEmptyCatalogStaysEmpty() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = Courses()
            val vm = CourseViewModel(repo)
            vm.initialize("user"); vm.load(); advanceUntilIdle()
            assertTrue(vm.state.value.loaded); assertTrue(vm.state.value.courses.isEmpty())
            vm.select("a"); advanceUntilIdle()
            repo.enrollError = IOException()
            vm.enroll(); vm.enroll(); advanceUntilIdle()
            assertEquals(1, repo.enrollCalls)
            assertNull(vm.state.value.destination); assertTrue(vm.state.value.enrollments.isEmpty())
            repo.enrollError = null
            vm.enroll(); advanceUntilIdle()
            assertEquals("LESSON-01?courseId=a", vm.state.value.destination)
            assertEquals("a", vm.state.value.enrollments.single().id)
            vm.initialize("different-user")
            assertTrue(vm.state.value.enrollments.isEmpty()); assertNull(vm.state.value.selected)
        } finally { Dispatchers.resetMain() }
    }
    @Test fun switchingCourseCancelsOldLessonListAndKeepsNewLoadingState() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val slow = CompletableDeferred<List<Lesson>>()
            val vm = LessonViewModel(object : Lessons() {
                override suspend fun listLessons(courseId: String, unitId: String?): List<Lesson> =
                    if (courseId == "a") slow.await() else { delay(100); listOf(lesson.copy(courseId = courseId)) }
            })
            vm.initialize("user"); vm.list("a"); runCurrent()
            vm.list("b"); runCurrent()
            assertTrue(vm.state.value.loading)
            slow.complete(listOf(lesson)); advanceUntilIdle()
            assertEquals("b", vm.state.value.lessons.single().courseId)
            assertEquals("b", vm.state.value.courseId)
        } finally { Dispatchers.resetMain() }
    }
    @Test fun progressFailureKeepsRealLessonButContentFailureNeverShowsPreviousLesson() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val vm = LessonViewModel(object : Lessons() {
                override suspend fun getLesson(lessonId: String): Lesson {
                    if (lessonId == "denied") throw IOException()
                    return lesson.copy(id = lessonId)
                }
                override suspend fun getLessonProgress(lessonId: String): LessonProgress = throw IOException()
            })
            vm.open("allowed"); advanceUntilIdle()
            assertEquals("allowed", vm.state.value.lesson?.id)
            assertNull(vm.state.value.progress); assertNotNull(vm.state.value.progressError)
            vm.open("denied"); advanceUntilIdle()
            assertNull(vm.state.value.lesson); assertNotNull(vm.state.value.detailError)
        } finally { Dispatchers.resetMain() }
    }
    @Test fun logoutDuringLoadCancelsRequestAndClearsCourseAndLessonData() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val pending = CompletableDeferred<Lesson>()
            val vm = LessonViewModel(object : Lessons() {
                override suspend fun getLesson(lessonId: String) = pending.await()
            })
            vm.initialize("user"); vm.open("lesson"); runCurrent()
            vm.initialize(null)
            pending.complete(lesson); advanceUntilIdle()
            assertNull(vm.state.value.lesson); assertFalse(vm.state.value.detailLoading)
            assertTrue(vm.state.value.lessons.isEmpty())
        } finally { Dispatchers.resetMain() }
    }

    @Test fun openingSameCourseWhileLoadingDoesNotCancelAndRepeatTheRequest() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val gate = CompletableDeferred<Unit>()
            val repo = Courses().apply { detailGate = gate }
            val vm = CourseViewModel(repo)
            vm.initialize("user")
            vm.select("a"); runCurrent()
            vm.select("a"); runCurrent()
            assertEquals(1, repo.detailCalls)
            gate.complete(Unit); advanceUntilIdle()
            assertEquals("a", vm.state.value.selected?.id)
            assertTrue(vm.state.value.detailLoaded)
        } finally { Dispatchers.resetMain() }
    }

    @Test fun enrollmentWaitsForCatalogAndRequiresConfirmationForTheSelectedCourse() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = Courses()
            val vm = CourseViewModel(repo)
            vm.initialize("user"); vm.select("a"); advanceUntilIdle()
            vm.enroll(); advanceUntilIdle()
            assertEquals(0, repo.enrollCalls)
            vm.load(); advanceUntilIdle()
            repo.enrollment = repo.enrollment.copy(courseId = "different")
            vm.enroll(); advanceUntilIdle()
            assertNull(vm.state.value.destination)
            assertTrue(vm.state.value.enrollments.isEmpty())
            assertNotNull(vm.state.value.detailError)
            repo.enrollment = repo.enrollment.copy(courseId = "a")
            vm.enroll(); advanceUntilIdle()
            vm.enroll(); advanceUntilIdle()
            assertEquals(2, repo.enrollCalls)
            assertEquals("a", vm.state.value.enrollments.single().id)
        } finally { Dispatchers.resetMain() }
    }
}

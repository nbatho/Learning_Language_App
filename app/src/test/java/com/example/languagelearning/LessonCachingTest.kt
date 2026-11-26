package com.example.languagelearning

import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.LessonRepository
import com.example.languagelearning.feature.lesson.LessonViewModel
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LessonCachingTest {
    private class Lessons : LessonRepository {
        var contentCalls = 0
        var progressCalls = 0
        var listCalls = 0
        var version = 1
        var completed = false
        var contentDelay = 0L
        var progressDelay = 0L
        var contentError: Exception? = null
        var progressError: Exception? = null
        private fun lesson(id: String, course: String = "course", unit: String = "unit") =
            Lesson(id, course, unit, "Lesson $id", version, "published", null)
        var listDelay = 0L
        override suspend fun listLessons(courseId: String, unitId: String?): List<Lesson> {
            listCalls++
            delay(listDelay)
            return listOf(lesson("lesson", courseId, unitId ?: "unit"))
        }
        override suspend fun getLesson(lessonId: String): Lesson {
            contentCalls++
            delay(contentDelay)
            contentError?.let { throw it }
            return lesson(lessonId)
        }
        override suspend fun getLessonProgress(lessonId: String): LessonProgress {
            progressCalls++
            delay(progressDelay)
            progressError?.let { throw it }
            return LessonProgress(lessonId, null, 0, null, if (completed) "completed" else "not_started")
        }
        override suspend fun publishLesson(lessonId: String, command: PublishLessonCommand) = lesson(lessonId)
    }

    private fun run(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try { block() } finally { Dispatchers.resetMain() }
    }

    @Test fun reopeningShowsCachedContentImmediatelyAndRefreshesProgressOnly() = run {
        val repo = Lessons()
        val vm = LessonViewModel(repo)
        vm.initialize("user"); vm.open("lesson"); advanceUntilIdle()
        repo.completed = true
        vm.open("lesson")
        assertEquals("lesson", vm.state.value.lesson?.id)
        assertFalse(vm.state.value.detailLoading)
        assertEquals("not_started", vm.state.value.progress?.status)
        advanceUntilIdle()
        assertEquals(1, repo.contentCalls)
        assertEquals(2, repo.progressCalls)
        assertEquals("completed", vm.state.value.progress?.status)
    }

    @Test fun switchingBetweenLessonsUsesTheCorrectCachedContent() = run {
        val repo = Lessons()
        val vm = LessonViewModel(repo)
        vm.open("a"); advanceUntilIdle()
        vm.open("b")
        assertNull(vm.state.value.lesson)
        advanceUntilIdle()
        vm.open("a")
        assertEquals("a", vm.state.value.lesson?.id)
        assertFalse(vm.state.value.detailLoading)
        advanceUntilIdle()
        assertEquals(2, repo.contentCalls)
        assertEquals(3, repo.progressCalls)
    }

    @Test fun expiredContentRevalidatesWithoutBlankingTheScreenAndForceBypassesCache() = run {
        var now = 0L
        val repo = Lessons()
        val vm = LessonViewModel(repo) { now }
        vm.open("lesson"); advanceUntilIdle()
        now = 300_000
        repo.version = 2
        vm.open("lesson")
        assertEquals(1, vm.state.value.lesson?.contentVersion)
        assertTrue(vm.state.value.detailLoading)
        advanceUntilIdle()
        assertEquals(2, vm.state.value.lesson?.contentVersion)
        vm.open("lesson", force = true); advanceUntilIdle()
        assertEquals(3, repo.contentCalls)
    }

    @Test fun listsAreCachedByCourseAndUnitAndExpireAfterFiveMinutes() = run {
        var now = 0L
        val repo = Lessons()
        val vm = LessonViewModel(repo) { now }
        vm.list("a", "unit-a"); advanceUntilIdle()
        vm.list("a", "unit-b"); advanceUntilIdle()
        vm.list("b", "unit-a"); advanceUntilIdle()
        vm.list("a", "unit-a")
        assertFalse(vm.state.value.loading)
        assertEquals("a", vm.state.value.lessons.single().courseId)
        assertEquals("unit-a", vm.state.value.lessons.single().unitId)
        assertEquals(3, repo.listCalls)
        now = 300_000
        vm.list("a", "unit-a"); advanceUntilIdle()
        assertEquals(4, repo.listCalls)
    }

    @Test fun newerCatalogRevisionInvalidatesCachedLessonContent() = run {
        val repo = Lessons()
        val vm = LessonViewModel(repo)
        vm.open("lesson"); advanceUntilIdle()
        repo.version = 2
        vm.list("course", force = true); advanceUntilIdle()
        vm.open("lesson")
        assertNull(vm.state.value.lesson)
        advanceUntilIdle()
        assertEquals(2, repo.contentCalls)
        assertEquals(2, vm.state.value.lesson?.contentVersion)
    }

    @Test fun changingAccountClearsAllCachedContentListsAndProgress() = run {
        val repo = Lessons()
        val vm = LessonViewModel(repo)
        vm.initialize("a"); vm.list("course"); vm.open("lesson"); advanceUntilIdle()
        vm.initialize(null)
        assertNull(vm.state.value.lesson)
        assertTrue(vm.state.value.lessons.isEmpty())
        vm.initialize("b"); vm.list("course"); vm.open("lesson")
        assertNull(vm.state.value.lesson)
        assertNull(vm.state.value.progress)
        assertTrue(vm.state.value.lessons.isEmpty())
        advanceUntilIdle()
        assertEquals(2, repo.contentCalls)
        assertEquals(2, repo.listCalls)
    }

    @Test fun networkFailureKeepsCachedReadingButAccessDenialEvictsIt() = run {
        val repo = Lessons()
        val vm = LessonViewModel(repo)
        vm.open("lesson"); advanceUntilIdle()
        repo.progressError = IOException()
        vm.open("lesson"); advanceUntilIdle()
        assertEquals("lesson", vm.state.value.lesson?.id)
        assertNotNull(vm.state.value.progressError)
        repo.progressError = AppException("DENIED", "Access denied", status = 403)
        vm.open("lesson"); advanceUntilIdle()
        assertNull(vm.state.value.lesson)
        assertNull(vm.state.value.progress)
        assertNotNull(vm.state.value.detailError)
        repo.progressError = null
        vm.open("lesson"); advanceUntilIdle()
        assertEquals(2, repo.contentCalls)
    }

    @Test fun firstOpenFetchesContentAndProgressInParallelAndShowsContentBeforeProgress() = run {
        val repo = Lessons().apply { contentDelay = 1_000; progressDelay = 2_000 }
        val vm = LessonViewModel(repo)
        vm.open("lesson"); runCurrent()
        assertEquals(1, repo.contentCalls)
        assertEquals(1, repo.progressCalls)
        vm.open("lesson"); runCurrent()
        assertEquals(1, repo.contentCalls)
        advanceTimeBy(1_000); runCurrent()
        assertEquals("lesson", vm.state.value.lesson?.id)
        assertFalse(vm.state.value.detailLoading)
        assertTrue(vm.state.value.progressLoading)
        advanceUntilIdle()
        assertFalse(vm.state.value.progressLoading)
        assertEquals(2_000L, testScheduler.currentTime)
    }

    @Test fun contentCacheIsBoundedAndEvictsTheLeastRecentlyUsedLesson() = run {
        val repo = Lessons()
        val vm = LessonViewModel(repo)
        repeat(20) { vm.open("lesson-$it"); advanceUntilIdle() }
        vm.open("lesson-0"); advanceUntilIdle()
        vm.open("lesson-20"); advanceUntilIdle()
        assertEquals(21, repo.contentCalls)
        vm.open("lesson-0"); advanceUntilIdle()
        assertEquals(21, repo.contentCalls)
        vm.open("lesson-1"); advanceUntilIdle()
        assertEquals(22, repo.contentCalls)
    }

    @Test fun savedLessonListShowsOnColdStartWhileItRefreshes() = run {
        val cache = com.example.languagelearning.core.cache.FileSnapshotCache(java.nio.file.Files.createTempDirectory("lessons").toFile(), "1")
        val io = StandardTestDispatcher(testScheduler)
        LessonViewModel(Lessons(), snapshots = cache, io = io).apply { initialize("user"); list("course") }
        advanceUntilIdle()

        val repo = Lessons().apply { listDelay = 1_000 }
        val vm = LessonViewModel(repo, snapshots = cache, io = io)
        vm.initialize("user"); vm.list("course"); runCurrent()
        assertEquals(listOf("lesson"), vm.state.value.lessons.map { it.id })
        assertTrue(vm.state.value.loading)
        advanceUntilIdle()
        assertFalse(vm.state.value.loading)
        assertEquals(1, repo.listCalls)
        // Another unit has no saved list: nothing from the course list leaks into it.
        val other = LessonViewModel(Lessons().apply { listDelay = 1_000 }, snapshots = cache, io = io)
        other.initialize("user"); other.list("course", "unit-2"); runCurrent()
        assertTrue(other.state.value.lessons.isEmpty())
        advanceUntilIdle()
    }
}

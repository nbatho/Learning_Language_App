package com.example.languagelearning

import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.cache.FileSnapshotCache
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.CourseRepository
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.home.DashboardSection
import com.example.languagelearning.feature.home.HomeDashboard
import com.example.languagelearning.feature.home.HomeDashboardViewModel
import com.example.languagelearning.feature.home.TodaysTasks
import java.io.IOException
import java.nio.file.Files
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SnapshotCacheTest {
    private val user = User("user", "An", null, timezone = "UTC")
    private val hsk = Course("hsk", "zh", "HSK", "1", "published", emptyMap())
    private val card = ReviewCard("card", "lexeme", "2026-11-26T00:00:00Z", 1, 2.5)
    private val task = PlanTask("task", "plan", "Bài 1", "2026-11-26T08:00:00Z", "2026-11-26T08:30:00Z", "scheduled", 1, "lesson", "lesson", 30)
    private fun cache(build: String = "1") = FileSnapshotCache(Files.createTempDirectory("snapshots").toFile(), build)
    private fun clockOn(day: String) = Clock.fixed(Instant.parse("${day}T12:00:00Z"), ZoneOffset.UTC)
    private fun full(due: Int) = HomeDashboard(
        DashboardSection(CourseProgress("hsk", 2, 5, 40.0)),
        DashboardSection(ReviewSchedule(due, null, listOf(card))),
        DashboardSection(TodaysTasks(listOf(task), "UTC")),
        today = DashboardSection(PersonalStats("2026-11-26", "2026-12-03", "UTC", 600, 2, 4, null)),
    )

    private fun run(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try { block() } finally { Dispatchers.resetMain() }
    }

    @Test fun snapshotRoundTripsGenericSectionsAndRejectsOtherBuilds() {
        val root = Files.createTempDirectory("snapshots").toFile()
        val saved = FileSnapshotCache(root, "1")
        saved.write("user", "home.dashboard", full(3))
        val read = saved.read("user", "home.dashboard", HomeDashboard::class.java)!!
        assertEquals(3, read.review.value!!.dueCount)
        assertEquals("Bài 1", read.schedule.value!!.tasks.single().title)
        assertNull(FileSnapshotCache(root, "2").read("user", "home.dashboard", HomeDashboard::class.java))
        // The other build dropped the file: nothing stale survives an update.
        assertNull(saved.read("user", "home.dashboard", HomeDashboard::class.java))
        assertNull(saved.read("../user", "home.dashboard", HomeDashboard::class.java))
    }

    @Test fun sectionsAppearOneByOneInsteadOfAllAtOnce() = run {
        val vm = HomeDashboardViewModel({ _, _, _, _, onUpdate ->
            onUpdate(HomeDashboard.Pending.copy(review = DashboardSection(ReviewSchedule(7, null, emptyList()))))
            delay(1_000)
            full(7)
        })
        vm.load(hsk, user, true, true); runCurrent()
        val partial = vm.state.value.dashboard!!
        assertEquals(7, partial.review.value!!.dueCount)
        assertTrue(partial.progress.pending && partial.schedule.pending && partial.today!!.pending)
        advanceUntilIdle()
        assertFalse(vm.state.value.dashboard!!.today!!.pending)
        assertFalse(vm.state.value.refreshing)
    }

    @Test fun coldStartShowsSavedDashboardWhileRefreshing() = run {
        val cache = cache()
        val io = StandardTestDispatcher(testScheduler)
        val first = HomeDashboardViewModel({ _, _, _, _, _ -> full(3) }, cache, io, clockOn("2026-11-26"))
        first.load(hsk, user, true, true); advanceUntilIdle()

        val slow = CompletableDeferred<HomeDashboard>()
        val next = HomeDashboardViewModel({ _, _, _, _, _ -> slow.await() }, cache, io, clockOn("2026-11-26"))
        next.load(hsk, user, true, true); runCurrent()
        val shown = next.state.value.dashboard!!
        assertTrue(next.state.value.refreshing)
        assertEquals(3, shown.review.value!!.dueCount)
        assertTrue("Home only needs the count", shown.review.value!!.cards.isEmpty())
        assertEquals("Bài 1", shown.schedule.value!!.tasks.single().title)
        slow.complete(full(4)); advanceUntilIdle()
        assertEquals(4, next.state.value.dashboard!!.review.value!!.dueCount)
    }

    @Test fun savedDashboardOfAnotherDayOrCourseIsNotShown() = run {
        val cache = cache()
        val io = StandardTestDispatcher(testScheduler)
        HomeDashboardViewModel({ _, _, _, _, _ -> full(3) }, cache, io, clockOn("2026-11-25")).load(hsk, user, true, true)
        advanceUntilIdle()

        val nextDay = HomeDashboardViewModel({ _, _, _, _, _ -> awaitCancellation() }, cache, io, clockOn("2026-11-26"))
        nextDay.load(hsk, user, true, true); runCurrent()
        val shown = nextDay.state.value.dashboard!!
        assertEquals(3, shown.review.value!!.dueCount)
        // The previous date's schedule and activity stay hidden while today loads.
        assertNull(shown.schedule.value); assertTrue(shown.schedule.pending)
        assertNull(shown.today!!.value); assertTrue(shown.today.pending)

        val otherCourse = HomeDashboardViewModel({ _, _, _, _, _ -> awaitCancellation() }, cache, io, clockOn("2026-11-25"))
        otherCourse.load(hsk.copy(id = "other"), user, true, true); runCurrent()
        assertNull(otherCourse.state.value.dashboard)
        nextDay.viewModelScope.cancel(); otherCourse.viewModelScope.cancel()
    }

    @Test fun catalogSnapshotShowsAtOnceAndSurvivesAnOfflineRefresh() = run {
        val cache = cache()
        val io = StandardTestDispatcher(testScheduler)
        var offline = false
        val repository = object : CourseRepository {
            override suspend fun listLanguages(): List<LearningLanguage> { delay(500); if (offline) throw IOException("offline"); return emptyList() }
            override suspend fun listCourses(languageCode: String?) = listOf(hsk)
            override suspend fun listEnrollments() = listOf(hsk)
            override suspend fun getCourse(courseId: String) = hsk
            override suspend fun listUnits(courseId: String) = emptyList<CourseUnit>()
            override suspend fun enrollCourse(courseId: String) = error("Not used")
        }
        CourseViewModel(repository, snapshots = cache, io = io).apply { initialize("user"); load() }
        advanceUntilIdle()

        offline = true
        val vm = CourseViewModel(repository, snapshots = cache, io = io)
        vm.initialize("user"); vm.load(); runCurrent()
        assertTrue(vm.state.value.loaded); assertTrue(vm.state.value.loading)
        assertEquals(listOf(hsk), vm.state.value.enrollments)
        advanceUntilIdle()
        // Offline: the saved catalog stays usable and the failure is only reported.
        assertNull(vm.state.value.error)
        assertNotNull(vm.state.value.refreshError)
        assertEquals(hsk, vm.state.value.homeCourse("zh", null))
    }

    @Test fun courseDetailsStayOnScreenWhileRefreshingAndLeaveWhenUnpublished() = run {
        val cache = cache()
        val io = StandardTestDispatcher(testScheduler)
        var gone = false
        val repository = object : CourseRepository {
            override suspend fun listLanguages() = emptyList<LearningLanguage>()
            override suspend fun listCourses(languageCode: String?) = listOf(hsk)
            override suspend fun listEnrollments() = listOf(hsk)
            override suspend fun getCourse(courseId: String): Course {
                delay(500)
                if (gone) throw com.example.languagelearning.domain.error.AppException("NOT_FOUND", "gone", status = 404)
                return hsk
            }
            override suspend fun listUnits(courseId: String) = listOf(CourseUnit("unit", courseId, "Unit", 1))
            override suspend fun enrollCourse(courseId: String) = error("Not used")
        }
        CourseViewModel(repository, snapshots = cache, io = io).apply { initialize("user"); select("hsk") }
        advanceUntilIdle()

        // Cold start: the saved course and units show before the 500 ms request ends.
        val vm = CourseViewModel(repository, snapshots = cache, io = io)
        vm.initialize("user"); vm.select("hsk"); runCurrent()
        assertEquals(hsk, vm.state.value.selected)
        assertEquals(1, vm.state.value.units.size)
        assertTrue(vm.state.value.detailLoading)
        advanceUntilIdle()

        // Reopening refreshes in place; an unpublished course then leaves the screen.
        gone = true
        vm.select("hsk", force = true); runCurrent()
        assertEquals(hsk, vm.state.value.selected)
        advanceUntilIdle()
        assertNull(vm.state.value.selected)
        assertNotNull(vm.state.value.detailError)
    }
}

package com.example.languagelearning

import com.example.languagelearning.domain.model.PersonalStats
import com.example.languagelearning.domain.repository.ProgressRepository
import com.example.languagelearning.feature.progress.PersonalProgressViewModel
import java.io.IOException
import java.time.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PersonalProgressViewModelTest {
    private class Repo : ProgressRepository {

    override suspend fun getCourseProgress(courseId: String): com.example.languagelearning.domain.model.CourseProgress =
        com.example.languagelearning.data.pendingIntegration("/api/v2/progress/courses/:courseId")

    override suspend fun startStudySession(command: com.example.languagelearning.domain.model.StartStudySessionCommand): com.example.languagelearning.domain.model.StudySession =
        com.example.languagelearning.data.pendingIntegration("/api/v2/progress/study-sessions")

    override suspend fun heartbeatStudySession(sessionId: String, command: com.example.languagelearning.domain.model.HeartbeatStudySessionCommand): com.example.languagelearning.domain.model.StudySession =
        com.example.languagelearning.data.pendingIntegration("/api/v2/progress/study-sessions/:sessionId/heartbeat")

    override suspend fun endStudySession(sessionId: String): com.example.languagelearning.domain.model.StudySession =
        com.example.languagelearning.data.pendingIntegration("/api/v2/progress/study-sessions/:sessionId/end")

        val calls = mutableListOf<Triple<Boolean, String, String>>()
        var failure = false
        var delayed = false
        override suspend fun stats(monthly: Boolean, from: String, timezone: String): PersonalStats {
            calls += Triple(monthly, from, timezone)
            if (delayed) withContext(NonCancellable) { delay(1000) }
            if (failure) throw IOException("offline")
            return PersonalStats(from, LocalDate.parse(from).let { if (monthly) it.plusMonths(1) else it.plusWeeks(1) }.toString(), timezone, 0, 2, 0, null)
        }
    }
    private val clock = Clock.fixed(Instant.parse("2026-11-01T00:30:00Z"), ZoneOffset.UTC)
    private fun run(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try { block() } finally { Dispatchers.resetMain() }
    }
    @Test fun calendarPeriodsUseProfileTimezoneAtMonthBoundary() = run {
        val repo = Repo(); val vm = PersonalProgressViewModel(repo, clock)
        vm.initialize("user", "America/Los_Angeles")
        vm.load(); vm.load(monthly = true); advanceUntilIdle()
        assertEquals(Triple(false, "2026-10-26", "America/Los_Angeles"), repo.calls[0])
        assertEquals(Triple(true, "2026-10-01", "America/Los_Angeles"), repo.calls[1])
        vm.initialize("user", "Asia/Ho_Chi_Minh"); vm.load(monthly = true); advanceUntilIdle()
        assertEquals("2026-11-01", repo.calls.last().second)
    }
    @Test fun pagingHasNoFuturePeriodsAndHomeResetsToThisWeek() = run {
        val repo = Repo(); val vm = PersonalProgressViewModel(repo, clock)
        vm.initialize("user", "UTC"); vm.move(false, 1); advanceUntilIdle()
        assertTrue(repo.calls.isEmpty())
        vm.move(false, -1); advanceUntilIdle(); assertEquals("2026-10-19", repo.calls.last().second)
        vm.load(current = true); advanceUntilIdle(); assertEquals("2026-10-26", repo.calls.last().second)
        vm.move(true, -1); advanceUntilIdle(); assertEquals("2026-10-01", repo.calls.last().second)
    }
    @Test fun changingAccountDropsOldRequestEvenWhenRepositoryIgnoresCancellation() = run {
        val repo = Repo().apply { delayed = true }; val vm = PersonalProgressViewModel(repo, clock)
        vm.initialize("first", "UTC"); vm.load(); runCurrent()
        vm.initialize("second", "UTC"); advanceUntilIdle()
        assertNull(vm.state.value.week.data); assertFalse(vm.state.value.week.loading)
        vm.load(); runCurrent(); vm.initialize(null, "UTC"); advanceUntilIdle()
        assertNull(vm.state.value.week.data)
        val count = repo.calls.size; vm.load(); advanceUntilIdle(); assertEquals(count, repo.calls.size)
    }
    @Test fun cancelledPeriodCannotOverwriteNewPeriod() = run {
        val repo = Repo().apply { delayed = true }; val vm = PersonalProgressViewModel(repo, clock)
        vm.initialize("user", "UTC"); vm.load(); runCurrent()
        vm.move(false, -1); advanceUntilIdle()
        assertEquals("2026-10-19", vm.state.value.week.data!!.from)
    }
    @Test fun refreshingSamePeriodKeepsNumbersAndNewPeriodStartsEmpty() = run {
        val repo = Repo(); val vm = PersonalProgressViewModel(repo, clock)
        vm.initialize("user", "UTC"); vm.load(); advanceUntilIdle()
        repo.delayed = true; vm.load(current = true); runCurrent()
        assertTrue(vm.state.value.week.loading); assertNotNull(vm.state.value.week.data)
        advanceUntilIdle()
        repo.failure = true; repo.delayed = false; vm.load(current = true); advanceUntilIdle()
        assertNotNull(vm.state.value.week.error); assertNotNull(vm.state.value.week.data)
        repo.failure = false; repo.delayed = true; vm.move(false, -1); runCurrent()
        assertNull(vm.state.value.week.data)
        advanceUntilIdle(); assertEquals("2026-10-19", vm.state.value.week.data!!.from)
    }
    @Test fun offlineHasRetryAndNullAccuracySurvives() = run {
        val repo = Repo().apply { failure = true }; val vm = PersonalProgressViewModel(repo, clock)
        vm.initialize("user", "UTC"); vm.load(); advanceUntilIdle()
        assertNotNull(vm.state.value.week.error); assertNull(vm.state.value.week.data)
        repo.failure = false; vm.load(); advanceUntilIdle()
        assertNull(vm.state.value.week.error); assertNull(vm.state.value.week.data!!.accuracy)
    }

    @Test fun savedCurrentWeekShowsAtOnceAndAnOldWeekIsNotSaved() = run {
        val cache = com.example.languagelearning.core.cache.FileSnapshotCache(java.nio.file.Files.createTempDirectory("stats").toFile(), "1")
        val io = StandardTestDispatcher(testScheduler)
        PersonalProgressViewModel(Repo(), clock, cache, io).apply { initialize("user", "UTC"); load(current = true) }
        advanceUntilIdle()

        val repo = Repo().apply { delayed = true; failure = true }
        val vm = PersonalProgressViewModel(repo, clock, cache, io)
        vm.initialize("user", "UTC"); vm.load(current = true); runCurrent()
        assertTrue(vm.state.value.week.loading)
        assertEquals(2, vm.state.value.week.data?.completedLessons)
        advanceUntilIdle()
        // Offline: the saved week stays and the failure is reported next to it.
        assertEquals(2, vm.state.value.week.data?.completedLessons)
        assertNotNull(vm.state.value.week.error)

        val past = PersonalProgressViewModel(Repo().apply { delayed = true }, clock, cache, io)
        past.initialize("user", "UTC"); past.move(monthly = false, offset = -1); runCurrent()
        assertNull(past.state.value.week.data)
        advanceUntilIdle()
    }
}

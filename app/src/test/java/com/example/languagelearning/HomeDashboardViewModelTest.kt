package com.example.languagelearning

import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.ReviewSchedule
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.feature.home.DashboardSection
import com.example.languagelearning.feature.home.HomeDashboard
import com.example.languagelearning.feature.home.HomeDashboardViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeDashboardViewModelTest {
    private val user = User("user", "An", null)
    private val hsk = Course("hsk", "zh", "HSK", "1", "published", emptyMap())
    private val other = Course("other", "zh", "Other", "1", "published", emptyMap())

    private fun dashboard(due: Int?, error: String? = null) = HomeDashboard(DashboardSection(),
        if (due == null) DashboardSection(error = error) else DashboardSection(ReviewSchedule(due, null, emptyList())),
        DashboardSection(), DashboardSection())

    private fun run(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try { block() } finally { Dispatchers.resetMain() }
    }

    @Test fun returningToHomeKeepsLastDashboardWhileRefreshing() = run {
        val results = ArrayDeque(listOf(dashboard(1), dashboard(2)))
        val vm = HomeDashboardViewModel({ _, _, _, _, _ -> delay(100); results.removeFirst() })
        vm.load(hsk, user, true, true); advanceUntilIdle()
        assertEquals(1, vm.state.value.dashboard!!.review.value!!.dueCount)

        vm.load(hsk, user, true, true); runCurrent()
        assertTrue(vm.state.value.refreshing)
        assertEquals(1, vm.state.value.dashboard!!.review.value!!.dueCount)
        advanceUntilIdle()
        assertFalse(vm.state.value.refreshing)
        assertEquals(2, vm.state.value.dashboard!!.review.value!!.dueCount)
    }

    @Test fun preloadAndHomeShareOneRequest() = run {
        var calls = 0
        val vm = HomeDashboardViewModel({ _, _, _, _, _ -> calls++; delay(100); dashboard(1) })
        vm.load(hsk, user, true, true); vm.load(hsk, user, true, true); advanceUntilIdle()
        assertEquals(1, calls)
    }

    @Test fun failedRefreshKeepsSectionValue() = run {
        val results = ArrayDeque(listOf(dashboard(3), dashboard(null, "offline")))
        val vm = HomeDashboardViewModel({ _, _, _, _, _ -> results.removeFirst() })
        vm.load(hsk, user, true, true); advanceUntilIdle()
        vm.load(hsk, user, true, true); advanceUntilIdle()
        val review = vm.state.value.dashboard!!.review
        assertEquals(3, review.value!!.dueCount); assertNull(review.error)
    }

    @Test fun anotherCourseOrAccountNeverShowsOldDashboard() = run {
        val vm = HomeDashboardViewModel({ course, _, _, _, _ -> delay(100); dashboard(if (course?.id == "hsk") 1 else 5) })
        vm.load(hsk, user, true, true); advanceUntilIdle()
        vm.load(other, user, true, true); runCurrent()
        assertNull(vm.state.value.dashboard)
        // The slower HSK answer of an earlier request cannot land on the new course.
        advanceUntilIdle()
        assertEquals("other", vm.state.value.key!!.courseId)
        assertEquals(5, vm.state.value.dashboard!!.review.value!!.dueCount)
        vm.load(other, null, true, true)
        assertNull(vm.state.value.dashboard); assertNull(vm.state.value.key)
    }
}

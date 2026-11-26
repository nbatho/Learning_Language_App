package com.example.languagelearning.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.User
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** What a dashboard was loaded for; data for another account, course or flag set is never shown. */
internal data class HomeDashboardKey(val userId: String, val courseId: String?, val reviewEnabled: Boolean, val plannerEnabled: Boolean)

internal data class HomeDashboardUiState(
    val key: HomeDashboardKey? = null,
    val dashboard: HomeDashboard? = null,
    val refreshing: Boolean = false,
)

/**
 * HOME-01/02 data that outlives the Home tab. The app preloads it after sign-in, and coming back to
 * the tab shows the last dashboard at once while a silent refresh replaces it.
 */
internal class HomeDashboardViewModel(
    private val loader: suspend (course: Course?, user: User, reviewEnabled: Boolean, plannerEnabled: Boolean) -> HomeDashboard,
) : ViewModel() {
    private val mutableState = MutableStateFlow(HomeDashboardUiState())
    val state = mutableState.asStateFlow()
    private var job: Job? = null

    /** Loads [course]'s dashboard, keeping what is on screen for the same key until new data arrives. */
    fun load(course: Course?, user: User?, reviewEnabled: Boolean, plannerEnabled: Boolean) {
        if (user == null) {
            job?.cancel()
            mutableState.value = HomeDashboardUiState()
            return
        }
        val key = HomeDashboardKey(user.id, course?.id, reviewEnabled, plannerEnabled)
        val current = state.value
        if (current.key == key && current.refreshing) return
        job?.cancel()
        mutableState.value = if (current.key == key) current.copy(refreshing = true)
            else HomeDashboardUiState(key = key, refreshing = true)
        job = viewModelScope.launch {
            // Sections report their own failures; anything else only ends the refresh.
            val fresh = try { loader(course, user, reviewEnabled, plannerEnabled) }
                catch (error: CancellationException) { throw error }
                catch (error: Exception) { null }
            val shown = state.value
            if (shown.key == key) mutableState.value = shown.copy(refreshing = false,
                dashboard = fresh?.let { new -> shown.dashboard?.let { new.keepingValuesOf(it) } ?: new } ?: shown.dashboard)
        }
    }
}

/** A section that failed to refresh keeps its last value instead of replacing it with an error. */
internal fun HomeDashboard.keepingValuesOf(previous: HomeDashboard) = HomeDashboard(
    progress.orPrevious(previous.progress), review.orPrevious(previous.review),
    schedule.orPrevious(previous.schedule), week.orPrevious(previous.week),
)

private fun <T> DashboardSection<T>.orPrevious(previous: DashboardSection<T>) =
    if (error != null && previous.value != null) previous else this

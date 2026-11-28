package com.example.languagelearning.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.cache.SnapshotCache
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.User
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What a dashboard was loaded for; data for another account, course or flag set is never shown. */
internal data class HomeDashboardKey(val userId: String, val courseId: String?, val reviewEnabled: Boolean, val plannerEnabled: Boolean)

internal data class HomeDashboardUiState(
    val key: HomeDashboardKey? = null,
    val dashboard: HomeDashboard? = null,
    val refreshing: Boolean = false,
)

internal typealias HomeDashboardSource =
    suspend (course: Course?, user: User, reviewEnabled: Boolean, plannerEnabled: Boolean, onUpdate: (HomeDashboard) -> Unit) -> HomeDashboard

/** The last dashboard of an account, with what it was loaded for and the learner's date it was saved on. */
internal data class HomeDashboardSnapshot(val key: HomeDashboardKey, val date: String, val dashboard: HomeDashboard)

/**
 * HOME-01/02 data that outlives the Home tab. The app preloads it after sign-in, and coming back to
 * the tab shows the last dashboard at once while a silent refresh replaces it. On a cold start the
 * dashboard saved on the device stands in until the backend answers, and each section is shown as
 * soon as its own request finishes.
 */
internal class HomeDashboardViewModel(
    private val loader: HomeDashboardSource,
    private val snapshots: SnapshotCache? = null,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val clock: Clock = Clock.systemUTC(),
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
        val today = today(user)
        job = viewModelScope.launch {
            if (state.value.dashboard == null) snapshots
                ?.let { cache -> withContext(io) { cache.read(user.id, SNAPSHOT, HomeDashboardSnapshot::class.java) } }
                ?.takeIf { it.key == key }
                ?.let { saved -> show(key, saved.restoredOn(today)) }
            // Sections report their own failures; anything else only ends the refresh.
            val fresh = try { loader(course, user, reviewEnabled, plannerEnabled) { partial -> show(key, partial) } }
                catch (error: CancellationException) { throw error }
                catch (error: Exception) { null }
            val shown = state.value
            if (shown.key != key) return@launch
            val merged = fresh?.let { new -> shown.dashboard?.let { new.keepingValuesOf(it) } ?: new }
                ?: shown.dashboard?.settled()
            mutableState.value = shown.copy(refreshing = false, dashboard = merged)
            if (fresh != null && merged != null) snapshots?.let { cache ->
                withContext(io) { cache.write(user.id, SNAPSHOT, HomeDashboardSnapshot(key, today.toString(), merged.forSnapshot())) }
            }
        }
    }

    /** A section that arrived replaces its placeholder or old value; the rest stay as they are. */
    private fun show(key: HomeDashboardKey, partial: HomeDashboard) {
        val shown = state.value
        if (shown.key == key) mutableState.value = shown.copy(dashboard = shown.dashboard?.let { partial.keepingValuesOf(it) } ?: partial)
    }

    private fun today(user: User): LocalDate =
        try { LocalDate.now(clock.withZone(ZoneId.of(user.timezone))) } catch (_: Exception) { LocalDate.now(clock) }

    private companion object { const val SNAPSHOT = "home.dashboard" }
}

/** A section still loading or failing to refresh keeps its last value instead of a placeholder or an error. */
internal fun HomeDashboard.keepingValuesOf(previous: HomeDashboard) = HomeDashboard(
    progress.orPrevious(previous.progress), review.orPrevious(previous.review),
    schedule.orPrevious(previous.schedule), week.orPrevious(previous.week),
    nextLesson?.orPrevious(previous.nextLesson ?: DashboardSection()), today?.orPrevious(previous.today ?: DashboardSection()),
)

private fun <T> DashboardSection<T>.orPrevious(previous: DashboardSection<T>) =
    if ((error != null || pending) && previous.value != null) previous.copy(pending = false) else this

/**
 * What the device keeps: values only. Review cards are left out (Home shows only the due count), and
 * a section without a value is saved as pending so the next launch draws a placeholder, not an old error.
 */
private fun HomeDashboard.forSnapshot() = HomeDashboard(
    progress.saved(), review.saved().let { s -> s.copy(value = s.value?.copy(cards = emptyList())) }, schedule.saved(), week.saved(),
    nextLesson?.saved(), today?.saved(),
)

private fun <T> DashboardSection<T>.saved() = DashboardSection(value, pending = value == null && (error != null || pending))

/** Today's lessons and this week's totals of another day are not shown, only their placeholders. */
private fun HomeDashboardSnapshot.restoredOn(today: LocalDate) =
    if (date == today.toString()) dashboard
    else dashboard.copy(schedule = DashboardSection(pending = true), week = DashboardSection(pending = true),
        today = DashboardSection(pending = true))

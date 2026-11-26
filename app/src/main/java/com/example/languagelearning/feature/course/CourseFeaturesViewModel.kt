package com.example.languagelearning.feature.course

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.domain.model.FeatureFlags
import com.example.languagelearning.domain.model.LearningFeature
import com.example.languagelearning.domain.repository.FeatureRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CourseFeaturesUiState(
    val courseId: String? = null,
    val flags: FeatureFlags? = null,
    val loading: Boolean = false,
    val failed: Boolean = false,
) {
    /**
     * Locks only what the backend reported as disabled for this course. Unknown flags (no course,
     * not loaded yet, request failed) lock nothing: every gated route is still enforced server-side.
     */
    fun isLocked(feature: LearningFeature): Boolean =
        flags?.takeIf { it.courseId == courseId }?.isEnabled(feature) == false
}

/** Feature flags of the course being studied; entries of disabled features are locked. */
class CourseFeaturesViewModel(private val repository: FeatureRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(CourseFeaturesUiState())
    val state = mutableState.asStateFlow()
    private var job: Job? = null

    /**
     * Switches to [courseId], showing its cached flags at once and refreshing them from the backend.
     * Call again with [refresh] after the course is reloaded so a flag switched off since takes effect.
     */
    fun use(courseId: String?, refresh: Boolean = false) {
        val current = state.value
        if (courseId == null) {
            job?.cancel()
            mutableState.value = CourseFeaturesUiState()
            return
        }
        if (!refresh && current.courseId == courseId && (current.loading || current.flags != null)) return
        job?.cancel()
        mutableState.value = CourseFeaturesUiState(courseId, repository.cachedFeatures(courseId) ?: current.flags?.takeIf { it.courseId == courseId }, loading = true)
        job = viewModelScope.launch {
            try {
                val flags = repository.getAvailableFeatures(courseId, refresh = true)
                if (state.value.courseId == courseId) mutableState.value = state.value.copy(flags = flags, loading = false, failed = false)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                // Keep the cached flags; the next reload retries.
                if (state.value.courseId == courseId) mutableState.value = state.value.copy(loading = false, failed = true)
            }
        }
    }
}

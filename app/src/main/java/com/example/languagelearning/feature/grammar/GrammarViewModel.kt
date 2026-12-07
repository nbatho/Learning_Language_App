package com.example.languagelearning.feature.grammar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.model.Exercise
import com.example.languagelearning.domain.model.GrammarPoint
import com.example.languagelearning.domain.repository.GrammarRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GrammarUiState(
    val languageCode: String = "zh",
    val level: String? = null,
    val points: List<GrammarPoint> = emptyList(),
    val nextCursor: String? = null,
    val loading: Boolean = false,
    val loaded: Boolean = false,
    val error: String? = null,
    val selected: GrammarPoint? = null,
    val exercises: List<Exercise> = emptyList(),
    val detailLoading: Boolean = false,
    val detailError: String? = null,
    /** PRACTICE-24: grammar exercises this learner last answered wrong, newest first. */
    val retry: List<Exercise> = emptyList(),
    val retryCursor: String? = null,
    val retryLoading: Boolean = false,
    val retryLoaded: Boolean = false,
    val retryError: String? = null,
) {
    /** Levels seen so far, in server order; the list is filtered on the server by `level`. */
    val levels: List<String> get() = points.map { it.level }.distinct()
}

class GrammarViewModel(private val grammar: GrammarRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(GrammarUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var listJob: Job? = null
    private var detailJob: Job? = null
    private var retryJob: Job? = null
    /** Levels from the unfiltered list, kept so the filter chips survive filtering. */
    private var knownLevels: List<String> = emptyList()

    val levels: List<String> get() = (knownLevels + state.value.levels).distinct()

    fun initialize(id: String?, languageCode: String) {
        if (userId == id && state.value.languageCode == languageCode) return
        listJob?.cancel(); detailJob?.cancel(); retryJob?.cancel()
        userId = id
        knownLevels = emptyList()
        mutableState.value = GrammarUiState(languageCode = languageCode)
    }

    fun load(force: Boolean = false) {
        val s = state.value
        if (userId == null || s.loading || (s.loaded && !force)) return
        fetch(s.level, null)
    }

    fun filter(level: String?) {
        if (state.value.level == level && state.value.loaded) return
        listJob?.cancel()
        mutableState.value = state.value.copy(level = level, points = emptyList(), nextCursor = null, loaded = false, loading = false)
        fetch(level, null)
    }

    fun loadMore() {
        val s = state.value
        if (s.loading) return
        fetch(s.level, s.nextCursor ?: return)
    }

    private fun fetch(level: String?, cursor: String?) {
        mutableState.value = state.value.copy(loading = true, error = null)
        listJob = viewModelScope.launch {
            try {
                val page = grammar.listGrammarPoints(state.value.languageCode, level, PAGE_SIZE, cursor)
                val points = if (cursor == null) page.items else state.value.points + page.items
                if (level == null) knownLevels = (knownLevels + page.items.map { it.level }).distinct()
                mutableState.value = state.value.copy(points = points, nextCursor = page.nextCursor, loaded = true)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(error = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(loading = false) }
        }
    }

    /** The list already carries the explanation; only the exercises need a request. */
    fun open(point: GrammarPoint) {
        detailJob?.cancel()
        mutableState.value = state.value.copy(selected = point, exercises = emptyList(), detailLoading = true, detailError = null)
        detailJob = viewModelScope.launch {
            try {
                mutableState.value = state.value.copy(exercises = grammar.listGrammarExercises(point.id))
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(detailError = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(detailLoading = false) }
        }
    }

    fun close() {
        detailJob?.cancel()
        mutableState.value = state.value.copy(selected = null, exercises = emptyList(), detailLoading = false, detailError = null)
    }

    /** The "cần luyện lại" list of the review tab; the same exercises practise inside their lesson. */
    fun loadRetry(force: Boolean = false) {
        val s = state.value
        if (userId == null || s.retryLoading || (s.retryLoaded && !force)) return
        fetchRetry(null)
    }

    fun loadMoreRetry() {
        val s = state.value
        if (s.retryLoading) return
        fetchRetry(s.retryCursor ?: return)
    }

    private fun fetchRetry(cursor: String?) {
        mutableState.value = state.value.copy(retryLoading = true, retryError = null)
        retryJob = viewModelScope.launch {
            try {
                val page = grammar.listIncorrectGrammarExercises(state.value.languageCode, PAGE_SIZE, cursor)
                val items = if (cursor == null) page.items else state.value.retry + page.items
                mutableState.value = state.value.copy(retry = items, retryCursor = page.nextCursor, retryLoaded = true)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(retryError = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(retryLoading = false) }
        }
    }

    companion object { const val PAGE_SIZE = 20 }
}

package com.example.languagelearning.feature.hanzi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.model.HanziStudyContent
import com.example.languagelearning.domain.model.RadicalGuide
import com.example.languagelearning.domain.model.RadicalSummary
import com.example.languagelearning.domain.repository.HandwritingRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RadicalGuideUiState(
    val radicals: List<RadicalSummary> = emptyList(),
    val nextCursor: String? = null,
    val loading: Boolean = false,
    val loaded: Boolean = false,
    val error: String? = null,
    val guide: RadicalGuide? = null,
    val guideLoading: Boolean = false,
    val guideError: String? = null,
    /** Strokes already drawn in the step-by-step player, 0..strokes.size. */
    val step: Int = 0,
    val requestedCharacter: String? = null,
    val studyContent: HanziStudyContent? = null,
    val studyLoading: Boolean = false,
    val studyError: String? = null,
    val accountId: String? = null,
)

/**
 * The 214 Kangxi radicals (zh only). The backend has no stroke grading API: the app only shows
 * the model strokes and their order.
 */
class RadicalGuideViewModel(private val handwriting: HandwritingRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(RadicalGuideUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var listJob: Job? = null
    private var guideJob: Job? = null
    private var studyJob: Job? = null
    private val cache = mutableMapOf<String, RadicalGuide>()

    fun initialize(id: String?) {
        if (userId == id) return
        listJob?.cancel(); guideJob?.cancel(); studyJob?.cancel(); cache.clear()
        userId = id
        requested = null
        mutableState.value = RadicalGuideUiState(accountId = id)
    }

    fun loadStudyContent() {
        val account = userId ?: return
        if (state.value.studyLoading || state.value.studyContent != null) return
        mutableState.value = state.value.copy(studyLoading = true, studyError = null)
        studyJob = viewModelScope.launch {
            try {
                val content = handwriting.getStudyContent(LANGUAGE)
                if (isActive && userId == account) mutableState.value = state.value.copy(studyContent = content)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (isActive && userId == account) mutableState.value = state.value.copy(studyError = errorMessage(error))
            } finally {
                if (isActive && userId == account) mutableState.value = state.value.copy(studyLoading = false)
            }
        }
    }

    fun load(force: Boolean = false) {
        val s = state.value
        if (userId == null || s.loading || (s.loaded && !force)) return
        fetch(null)
    }

    fun loadMore() {
        val s = state.value
        if (s.loading) return
        fetch(s.nextCursor ?: return)
    }

    fun retryList() {
        val current = state.value
        if (!current.loaded) load(force = true)
        else if (current.error != null) loadMore()
    }

    private fun fetch(cursor: String?) {
        mutableState.value = state.value.copy(loading = true, error = null)
        listJob = viewModelScope.launch {
            try {
                val page = handwriting.listStrokeGuides(LANGUAGE, PAGE_SIZE, cursor)
                val known = if (cursor == null) emptyList() else state.value.radicals
                mutableState.value = state.value.copy(radicals = (known + page.items).distinctBy { it.guideId },
                    nextCursor = page.nextCursor, loaded = true)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(error = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(loading = false) }
        }
    }

    /** Opens by the radical's base form; a variant such as 氵 resolves to 水 on the server. */
    private var requested: String? = null

    fun retry() { requested?.let(::open) }

    fun open(character: String) {
        if (userId == null || (requested == character && state.value.guideLoading)) return
        requested = character
        guideJob?.cancel()
        cache[character]?.let {
            mutableState.value = state.value.copy(guide = it, guideLoading = false, guideError = null,
                step = 0,
                requestedCharacter = character)
            return
        }
        mutableState.value = state.value.copy(guide = null, guideLoading = true, guideError = null, step = 0, requestedCharacter = character)
        guideJob = viewModelScope.launch {
            try {
                val guide = handwriting.getStrokeGuide(character, LANGUAGE)
                cache[character] = guide
                mutableState.value = state.value.copy(guide = guide)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(guideError = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(guideLoading = false) }
        }
    }

    fun nextStroke() {
        val guide = state.value.guide ?: return
        mutableState.value = state.value.copy(step = (state.value.step + 1).coerceAtMost(guide.strokes.size))
    }

    fun previousStroke() {
        mutableState.value = state.value.copy(step = (state.value.step - 1).coerceAtLeast(0))
    }

    fun showAll() {
        val guide = state.value.guide ?: return
        mutableState.value = state.value.copy(step = guide.strokes.size)
    }

    fun restart() { mutableState.value = state.value.copy(step = 0) }

    companion object {
        const val LANGUAGE = "zh"
        const val PAGE_SIZE = 50
    }
}

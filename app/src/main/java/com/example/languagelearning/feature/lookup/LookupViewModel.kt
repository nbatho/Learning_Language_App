package com.example.languagelearning.feature.lookup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.LookupHistoryStore
import com.example.languagelearning.domain.repository.ReviewRepository
import com.example.languagelearning.domain.repository.VocabularyRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LookupUiState(
    val languageCode: String = "zh",
    val query: String = "",
    /** Query the current [results] belong to; differs from [query] while a new search is pending. */
    val searchedQuery: String? = null,
    val results: List<Lexeme> = emptyList(),
    val nextCursor: String? = null,
    val searching: Boolean = false,
    val loadingMore: Boolean = false,
    val searchError: String? = null,
    val history: List<String> = emptyList(),
    val selected: Lexeme? = null,
    val detailLoading: Boolean = false,
    val detailError: String? = null,
    val topics: List<Topic> = emptyList(),
    val topicsLoaded: Boolean = false,
    val topicsLoading: Boolean = false,
    val topicsError: String? = null,
    val topic: Topic? = null,
    val topicLexemes: List<Lexeme> = emptyList(),
    val topicCursor: String? = null,
    val topicLoading: Boolean = false,
    val topicError: String? = null,
    val addingTopic: Boolean = false,
    val topicMessage: String? = null,
    /** "Thêm vào ôn tập" on the word on screen (POST /reviews/cards). */
    val addingWord: Boolean = false,
    val wordMessage: String? = null,
    val wordError: String? = null,
) {
    val notFound: Boolean get() = searchedQuery != null && searchedQuery == query.trim() && !searching && searchError == null && results.isEmpty()
}

/**
 * Dictionary lookup: typing searches after [debounceMillis] and cancels the previous request;
 * history stays on the device. Topic browsing and "add topic to review" live here as well.
 */
class LookupViewModel(
    private val vocabulary: VocabularyRepository,
    private val history: LookupHistoryStore,
    private val reviews: ReviewRepository? = null,
    private val debounceMillis: Long = 300,
) : ViewModel() {
    private val mutableState = MutableStateFlow(LookupUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var searchJob: Job? = null
    private var detailJob: Job? = null
    private var topicJob: Job? = null
    private var topicsListJob: Job? = null

    fun initialize(id: String?, languageCode: String) {
        if (userId == id && state.value.languageCode == languageCode) return
        searchJob?.cancel(); detailJob?.cancel(); topicJob?.cancel(); topicsListJob?.cancel()
        userId = id
        mutableState.value = LookupUiState(languageCode = languageCode)
        if (id != null) viewModelScope.launch {
            val saved = runCatching { history.read(id, languageCode) }.getOrDefault(emptyList())
            if (userId == id && state.value.languageCode == languageCode) mutableState.value = state.value.copy(history = saved)
        }
    }

    fun changeQuery(text: String) {
        mutableState.value = state.value.copy(query = text, searchError = null)
        searchJob?.cancel()
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            mutableState.value = state.value.copy(results = emptyList(), nextCursor = null, searchedQuery = null, searching = false, loadingMore = false)
            return
        }
        searchJob = viewModelScope.launch {
            delay(debounceMillis)
            runSearch(trimmed)
        }
    }

    /** Keyboard search: run now and remember the query. */
    fun submit() {
        val trimmed = state.value.query.trim()
        if (trimmed.isEmpty()) return
        remember(trimmed)
        if (state.value.searchedQuery == trimmed && state.value.searchError == null && !state.value.searching) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch { runSearch(trimmed) }
    }

    fun searchAgain(query: String) {
        changeQuery(query)
        submit()
    }

    fun retrySearch() {
        val trimmed = state.value.query.trim()
        if (trimmed.isEmpty()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch { runSearch(trimmed) }
    }

    fun loadMore() {
        val s = state.value
        val cursor = s.nextCursor ?: return
        val query = s.searchedQuery ?: return
        if (s.searching || s.loadingMore || query != s.query.trim()) return
        mutableState.value = s.copy(loadingMore = true, searchError = null)
        searchJob = viewModelScope.launch {
            try {
                val page = vocabulary.searchLexemes(s.languageCode, query, PAGE_SIZE, cursor)
                val known = state.value.results.map { it.id }.toSet()
                mutableState.value = state.value.copy(results = state.value.results + page.items.filterNot { it.id in known }, nextCursor = page.nextCursor)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(searchError = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(loadingMore = false) }
        }
    }

    private suspend fun runSearch(query: String) {
        val language = state.value.languageCode
        mutableState.value = state.value.copy(searching = true, searchError = null)
        try {
            val page = vocabulary.searchLexemes(language, query, PAGE_SIZE, null)
            mutableState.value = state.value.copy(results = page.items, nextCursor = page.nextCursor, searchedQuery = query)
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            mutableState.value = state.value.copy(searchError = errorMessage(error), searchedQuery = null, results = emptyList(), nextCursor = null)
        } finally {
            if (currentCoroutineContext().isActive) mutableState.value = state.value.copy(searching = false)
        }
    }

    /** A search result already carries the whole entry; the detail screen shows it without another request. */
    fun open(lexeme: Lexeme) {
        detailJob?.cancel()
        state.value.searchedQuery?.let(::remember)
        mutableState.value = state.value.copy(selected = lexeme, detailLoading = false, detailError = null, wordMessage = null, wordError = null)
    }

    fun openById(lexemeId: String) {
        if (state.value.selected?.id == lexemeId && state.value.detailError == null) return
        detailJob?.cancel()
        mutableState.value = state.value.copy(selected = null, detailLoading = true, detailError = null, wordMessage = null, wordError = null)
        detailJob = viewModelScope.launch {
            try {
                val lexeme = vocabulary.getLexeme(lexemeId)
                check(lexeme.id.equals(lexemeId, ignoreCase = true) && lexeme.languageCode == state.value.languageCode)
                mutableState.value = state.value.copy(selected = lexeme)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(detailError = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(detailLoading = false) }
        }
    }

    fun clearHistory() = saveHistory(emptyList())

    fun removeFromHistory(query: String) = saveHistory(state.value.history.filterNot { it.equals(query, ignoreCase = true) })

    private fun remember(query: String) =
        saveHistory((listOf(query) + state.value.history.filterNot { it.equals(query, ignoreCase = true) }).take(MAX_HISTORY))

    private fun saveHistory(queries: List<String>) {
        if (queries == state.value.history) return
        mutableState.value = state.value.copy(history = queries)
        val id = userId ?: return
        val language = state.value.languageCode
        viewModelScope.launch { runCatching { history.write(id, language, queries) } }
    }

    fun loadTopics(force: Boolean = false) {
        val s = state.value
        if (s.topicsLoading || (s.topicsLoaded && !force)) return
        mutableState.value = s.copy(topicsLoading = true, topicsError = null)
        topicsListJob = viewModelScope.launch {
            try {
                mutableState.value = state.value.copy(topics = vocabulary.listTopics(s.languageCode), topicsLoaded = true)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(topicsError = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(topicsLoading = false) }
        }
    }

    fun openTopic(topic: Topic) {
        topicJob?.cancel()
        mutableState.value = state.value.copy(topic = topic, topicLexemes = emptyList(), topicCursor = null, topicError = null, topicMessage = null)
        loadTopicPage(topic, null)
    }

    fun closeTopic() {
        topicJob?.cancel()
        mutableState.value = state.value.copy(topic = null, topicLexemes = emptyList(), topicCursor = null, topicLoading = false, topicError = null, topicMessage = null)
    }

    fun loadMoreTopic() {
        val s = state.value
        val topic = s.topic ?: return
        if (s.topicLoading) return
        if (s.topicError != null && s.topicLexemes.isEmpty()) { loadTopicPage(topic, null); return }
        loadTopicPage(topic, s.topicCursor ?: return)
    }

    private fun loadTopicPage(topic: Topic, cursor: String?) {
        mutableState.value = state.value.copy(topicLoading = true, topicError = null)
        topicJob = viewModelScope.launch {
            try {
                val page = vocabulary.listTopicLexemes(topic.id, PAGE_SIZE, cursor)
                mutableState.value = state.value.copy(topicLexemes = state.value.topicLexemes + page.items, topicCursor = page.nextCursor)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(topicError = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(topicLoading = false) }
        }
    }

    /** POST /reviews/topics/:topicId/cards keeps the schedule of cards that already exist. */
    fun addTopicToReview(courseId: String?) {
        val s = state.value
        val topic = s.topic ?: return
        val repository = reviews ?: return
        if (s.addingTopic) return
        mutableState.value = s.copy(addingTopic = true, topicMessage = null, topicError = null)
        viewModelScope.launch {
            try {
                val result = repository.addCardsFromTopic(topic.id, AddCardsFromTopicCommand(courseId))
                mutableState.value = state.value.copy(topicMessage = addedMessage(result))
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(topicError = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(addingTopic = false) }
        }
    }

    /** Adds the word on screen; a word that already has a card keeps its schedule. */
    fun addWordToReview(courseId: String?) {
        val s = state.value
        val lexeme = s.selected ?: return
        val repository = reviews ?: return
        if (s.addingWord) return
        mutableState.value = s.copy(addingWord = true, wordMessage = null, wordError = null)
        viewModelScope.launch {
            try {
                val result = repository.addCard(AddReviewCardCommand(lexeme.id, courseId))
                if (state.value.selected?.id == lexeme.id) mutableState.value = state.value.copy(
                    wordMessage = if (result.created) WORD_ADDED else WORD_EXISTS)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (state.value.selected?.id == lexeme.id) mutableState.value = state.value.copy(wordError = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(addingWord = false) }
        }
    }

    companion object {
        const val WORD_ADDED = "Đã thêm từ này vào ôn tập."
        const val WORD_EXISTS = "Từ này đã có trong ôn tập; lịch ôn được giữ nguyên."
        const val PAGE_SIZE = 20
        const val MAX_HISTORY = 20

        fun addedMessage(result: AddCardsResult): String = when {
            result.addedCount == 0 -> "Mọi từ của chủ đề đã có trong ôn tập (${result.existingCount} thẻ)."
            result.existingCount == 0 -> "Đã thêm ${result.addedCount} thẻ vào ôn tập."
            else -> "Đã thêm ${result.addedCount} thẻ mới; ${result.existingCount} thẻ đã có sẵn."
        }
    }
}

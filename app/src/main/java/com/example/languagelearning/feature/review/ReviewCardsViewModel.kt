package com.example.languagelearning.feature.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.error.errorKind
import com.example.languagelearning.domain.model.ReviewCard
import com.example.languagelearning.domain.model.ReviewCardState
import com.example.languagelearning.domain.repository.ReviewRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ReviewCardsUiState(
    val languageCode: String = "zh",
    val courseId: String? = null,
    /** null = every card. */
    val filter: ReviewCardState? = null,
    val cards: List<ReviewCard> = emptyList(),
    val nextCursor: String? = null,
    val loading: Boolean = false,
    val loaded: Boolean = false,
    val loadingMore: Boolean = false,
    val error: String? = null,
    /** Card waiting for the learner to confirm its deletion. */
    val confirmDelete: ReviewCard? = null,
    val deleting: String? = null,
    val message: String? = null,
) {
    val empty: Boolean get() = loaded && !loading && error == null && cards.isEmpty()
}

/**
 * REVIEW-07: the learner's cards, newest first, filtered by state (GET /reviews/cards), with
 * deletion behind a confirmation (DELETE /reviews/cards/:cardId). Deleting also removes the
 * card's review history on the server, so the dialog says so.
 */
class ReviewCardsViewModel(private val reviews: ReviewRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(ReviewCardsUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var loadJob: Job? = null

    fun initialize(id: String?, languageCode: String, courseId: String?) {
        val s = state.value
        if (userId == id && s.languageCode == languageCode && s.courseId == courseId) return
        loadJob?.cancel()
        userId = id
        mutableState.value = ReviewCardsUiState(languageCode = languageCode, courseId = courseId, filter = s.filter)
    }

    fun load(force: Boolean = false) {
        val s = state.value
        if (userId == null || s.loading || (s.loaded && !force)) return
        fetch(s.filter, more = false)
    }

    fun select(filter: ReviewCardState?) {
        if (filter == state.value.filter && state.value.loaded) return
        mutableState.value = state.value.copy(filter = filter, cards = emptyList(), nextCursor = null, loaded = false, message = null)
        fetch(filter, more = false)
    }

    fun loadMore() {
        val s = state.value
        if (s.loading || s.loadingMore || s.nextCursor == null) return
        fetch(s.filter, more = true)
    }

    private fun fetch(filter: ReviewCardState?, more: Boolean) {
        if (userId == null) return
        loadJob?.cancel()
        val s = state.value
        mutableState.value = if (more) s.copy(loadingMore = true, error = null) else s.copy(loading = true, error = null)
        loadJob = viewModelScope.launch {
            try {
                val page = reviews.listCards(s.languageCode, s.courseId, filter, PAGE_SIZE, if (more) s.nextCursor else null)
                val current = state.value
                if (current.filter != filter) return@launch
                mutableState.value = current.copy(cards = if (more) (current.cards + page.items).distinctBy { it.id } else page.items,
                    nextCursor = page.nextCursor, loaded = true)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(error = errorMessage(error))
            } finally {
                if (isActive) mutableState.value = state.value.copy(loading = false, loadingMore = false)
            }
        }
    }

    fun askDelete(card: ReviewCard) { mutableState.value = state.value.copy(confirmDelete = card, message = null) }

    fun cancelDelete() { mutableState.value = state.value.copy(confirmDelete = null) }

    fun confirmDelete() {
        val card = state.value.confirmDelete ?: return
        if (state.value.deleting != null) return
        mutableState.value = state.value.copy(confirmDelete = null, deleting = card.id, message = null, error = null)
        viewModelScope.launch {
            try {
                reviews.deleteCard(card.id)
                removed(card, DELETED)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                // Already gone (deleted on another device): the list simply catches up.
                if (error.errorKind == ErrorKind.NOT_FOUND) removed(card, DELETED)
                else mutableState.value = state.value.copy(error = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(deleting = null) }
        }
    }

    private fun removed(card: ReviewCard, message: String) {
        mutableState.value = state.value.copy(cards = state.value.cards.filterNot { it.id == card.id }, message = message)
    }

    companion object {
        const val PAGE_SIZE = 20
        const val DELETED = "Đã xóa thẻ khỏi ôn tập."
    }
}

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
import java.time.Instant

data class ReviewCardsUiState(
    val languageCode: String = "zh",
    val courseId: String? = null,
    /** null = every card. */
    val filter: ReviewCardState? = null,
    val newOnly: Boolean = false,
    val totalCount: Int? = null,
    val dueCount: Int? = null,
    val newCount: Int? = null,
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
        mutableState.value = ReviewCardsUiState(languageCode = languageCode, courseId = courseId,
            filter = s.filter, newOnly = s.newOnly)
    }

    fun load(force: Boolean = false) {
        val s = state.value
        if (userId == null || s.loading || (s.loaded && !force)) return
        fetch(s.filter, more = false)
    }

    fun select(filter: ReviewCardState?, newOnly: Boolean = false) {
        val s = state.value
        if (filter == s.filter && newOnly == s.newOnly && (s.loaded || s.loading)) return
        mutableState.value = s.copy(filter = filter, newOnly = newOnly, cards = emptyList(),
            nextCursor = null, loaded = false, message = null)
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
                var cursor = if (more) s.nextCursor else null
                val items = mutableListOf<ReviewCard>()
                do {
                    val page = reviews.listCards(s.languageCode, s.courseId, filter, PAGE_SIZE, cursor)
                    items += if (s.newOnly) page.items.filter { it.version == 1 } else page.items
                    cursor = page.nextCursor
                } while (s.newOnly && items.isEmpty() && cursor != null)
                if (!isActive) return@launch
                val current = state.value
                val cards = if (more) (current.cards + items).distinctBy { it.id } else items
                val all = cursor == null && filter == null && !s.newOnly
                val now = Instant.now()
                mutableState.value = current.copy(cards = cards, nextCursor = cursor, loaded = true,
                    totalCount = if (all) cards.size else current.totalCount,
                    dueCount = when {
                        all -> cards.count { isDue(it, now) }
                        cursor == null && filter == ReviewCardState.DUE -> cards.size
                        else -> current.dueCount
                    },
                    newCount = when {
                        all -> cards.count { it.version == 1 }
                        cursor == null && s.newOnly -> cards.size
                        else -> current.newCount
                    })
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
        val deletingState = state.value
        val account = userId
        mutableState.value = state.value.copy(confirmDelete = null, deleting = card.id, message = null, error = null)
        viewModelScope.launch {
            try {
                reviews.deleteCard(card.id)
                if (sameScope(deletingState, account)) removed(card)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                // Already gone (deleted on another device): the list simply catches up.
                if (sameScope(deletingState, account)) {
                    if (error.errorKind == ErrorKind.NOT_FOUND) removed(card)
                    else mutableState.value = state.value.copy(error = errorMessage(error))
                }
            } finally {
                if (isActive && sameScope(deletingState, account)) {
                    mutableState.value = state.value.copy(deleting = null)
                }
            }
        }
    }

    private fun sameScope(previous: ReviewCardsUiState, account: String?): Boolean =
        userId == account && previous.languageCode == state.value.languageCode && previous.courseId == state.value.courseId

    private fun removed(card: ReviewCard) {
        val s = state.value
        mutableState.value = s.copy(cards = s.cards.filterNot { it.id == card.id }, message = DELETED,
            totalCount = s.totalCount?.minus(1)?.coerceAtLeast(0),
            dueCount = s.dueCount?.minus(if (isDue(card, Instant.now())) 1 else 0)?.coerceAtLeast(0),
            newCount = s.newCount?.minus(if (card.version == 1) 1 else 0)?.coerceAtLeast(0))
        if (s.nextCursor == card.id) load(force = true)
    }

    companion object {
        const val PAGE_SIZE = 20
        const val DELETED = "Đã xóa thẻ khỏi ôn tập."
    }
}

private fun isDue(card: ReviewCard, now: Instant) =
    runCatching { !Instant.parse(card.dueAt).isAfter(now) }.getOrDefault(false)

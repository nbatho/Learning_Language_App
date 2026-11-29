package com.example.languagelearning.feature.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.cache.SnapshotCache
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.error.errorKind
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.PendingReviewStore
import com.example.languagelearning.domain.repository.ReviewRepository
import com.example.languagelearning.domain.repository.VocabularyRepository
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit

data class ReviewUiState(
    val languageCode: String = "zh",
    val courseId: String? = null,
    val loading: Boolean = false,
    val loaded: Boolean = false,
    val error: String? = null,
    val dueCount: Int = 0,
    val nextDueAt: String? = null,
    /** Cards of this sitting, in server order; [index] points at the card on screen. */
    val queue: List<ReviewCard> = emptyList(),
    val index: Int = 0,
    val flipped: Boolean = false,
    val contents: Map<String, Lexeme> = emptyMap(),
    val contentErrors: Map<String, String> = emptyMap(),
    val reviewed: Int = 0,
    val remembered: Int = 0,
    val ratings: Map<Int, Int> = emptyMap(),
    val startedAtMillis: Long? = null,
    val elapsedMillis: Long = 0,
    val singleCardSession: Boolean = false,
    /** Ratings saved on the device and not yet confirmed by the backend. */
    val pending: Int = 0,
    val syncing: Boolean = false,
    val syncError: String? = null,
    val message: String? = null,
    /** [dueCount] and [nextDueAt] come from the device snapshot; the cards themselves are still loading. */
    val savedSummary: Boolean = false,
    val filter: ReviewFilter = ReviewFilter(),
    val dailyCounts: List<ReviewDayCount> = emptyList(),
    val savedCount: Int? = null,
) {
    val filterCourseId: String? get() = filter.course?.id ?: courseId
    val current: ReviewCard? get() = queue.getOrNull(index)
    val finished: Boolean get() = loaded && queue.isNotEmpty() && index >= queue.size
    val empty: Boolean get() = loaded && !loading && error == null && queue.isEmpty()
}

/**
 * SRS sitting. A rating is written to [PendingReviewStore] before POST /reviews and keeps its
 * clientRequestId and payload until the backend answers definitively, so an offline gap or a
 * killed app never loses a rating or records it twice. 409 means the card moved on elsewhere:
 * the stale rating is dropped and the due cards are reloaded.
 */
/** What the Review tab shows before its cards arrive. */
internal data class ReviewSummarySnapshot(val languageCode: String, val dueCount: Int, val nextDueAt: String?)

class ReviewViewModel(
    private val reviews: ReviewRepository,
    private val vocabulary: VocabularyRepository,
    private val store: PendingReviewStore,
    private val snapshots: SnapshotCache? = null,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val newRequestId: () -> String = { UUID.randomUUID().toString() },
) : ViewModel() {
    private val mutableState = MutableStateFlow(ReviewUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var pending: List<SubmitReviewCommand> = emptyList()
    private var staging = false
    private val syncLock = Mutex()
    private val contentPermits = Semaphore(CONTENT_PARALLELISM)
    private val contentJobs = mutableMapOf<String, Job>()
    private var loadJob: Job? = null
    private var restored: Job? = null

    internal suspend fun filterOptions(languageCode: String) = reviews.getFilterOptions(languageCode)

    internal suspend fun previewFilter(languageCode: String, courseId: String?, filter: ReviewFilter): Int =
        reviews.getReviewSchedule(
            languageCode, filter.course?.id ?: courseId, filter.topic?.id, filter.status, summaryOnly = true,
        ).matchingCount ?: error("Missing review filter count")

    internal fun applyFilter(filter: ReviewFilter) {
        val current = state.value
        if (current.filter == filter) return
        loadJob?.cancel()
        mutableState.value = ReviewUiState(
            languageCode = current.languageCode, courseId = current.courseId, filter = filter,
            contents = current.contents, pending = current.pending, syncing = current.syncing,
            syncError = current.syncError,
        )
        load(force = true)
    }

    fun initialize(id: String?, languageCode: String, courseId: String?) {
        val s = state.value
        if (userId == id && s.languageCode == languageCode && s.courseId == courseId) return
        val sameAccount = userId == id
        loadJob?.cancel(); contentJobs.values.forEach { it.cancel() }; contentJobs.clear()
        userId = id
        if (!sameAccount) pending = emptyList()
        mutableState.value = ReviewUiState(languageCode = languageCode, courseId = courseId,
            contents = if (sameAccount) s.contents else emptyMap(), pending = pending.size)
        if (!sameAccount && id != null) restored = viewModelScope.launch {
            val saved = runCatching { store.read(id) }.getOrDefault(emptyList())
            if (userId != id) return@launch
            pending = (saved + pending).distinctBy { it.clientRequestId }
            mutableState.value = state.value.copy(pending = pending.size)
        }
    }

    /** Sends saved ratings first, then opens a sitting with the cards due now. */
    fun load(force: Boolean = false) {
        val s = state.value
        if (userId == null || s.loading || (s.loaded && !force && !s.finished)) return
        // A finished sitting must not stay "finished" while the next one loads.
        mutableState.value = s.copy(loading = true, error = null, message = null,
            queue = if (s.finished) emptyList() else s.queue, index = if (s.finished) 0 else s.index)
        val account = userId
        // Only the language-wide summary is saved: a course-scoped sitting counts other cards.
        val summaryName = if (s.courseId == null && s.filter == ReviewFilter()) "review.summary.${s.languageCode}" else null
        loadJob = viewModelScope.launch {
            try {
                if (!s.loaded && account != null && summaryName != null) snapshots
                    ?.let { cache -> withContext(io) { cache.read(account, summaryName, ReviewSummarySnapshot::class.java) } }
                    ?.takeIf { it.languageCode == s.languageCode && !state.value.loaded }
                    ?.let { saved -> mutableState.value = state.value.copy(dueCount = saved.dueCount, nextDueAt = saved.nextDueAt, savedSummary = true) }
                restored?.join()
                flush()
                coroutineScope {
                    val schedule = async {
                        reviews.getReviewSchedule(s.languageCode, s.filterCourseId, s.filter.topic?.id, s.filter.status)
                    }
                    val due = async {
                        reviews.listDueCards(s.languageCode, s.filterCourseId, DUE_LIMIT, s.filter.topic?.id, s.filter.status)
                    }
                    val waiting = pending.map { it.cardId }.toSet()
                    val cards = due.await().filterNot { it.id in waiting }
                    val plan = schedule.await()
                    mutableState.value = state.value.copy(queue = cards, index = 0, flipped = false, reviewed = 0, remembered = 0,
                        ratings = emptyMap(), startedAtMillis = null, elapsedMillis = 0, singleCardSession = false,
                        dueCount = plan.dueCount, nextDueAt = plan.nextDueAt, loaded = true, savedSummary = false,
                        dailyCounts = plan.dailyCounts,
                        savedCount = plan.savedCount ?: plan.cards.size.takeIf { it < SCHEDULE_LIMIT })
                    prefetch(cards)
                    if (account != null && summaryName != null) snapshots?.let { cache ->
                        withContext(io) { cache.write(account, summaryName, ReviewSummarySnapshot(s.languageCode, plan.dueCount, plan.nextDueAt)) }
                    }
                }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(error = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(loading = false) }
        }
    }

    fun flip() {
        if (state.value.current?.lexemeId !in state.value.contents) return
        mutableState.value = state.value.copy(flipped = !state.value.flipped)
        state.value.current?.let { prefetch(listOf(it)) }
    }

    internal fun markSessionStarted() {
        val s = state.value
        if (s.current != null && s.startedAtMillis == null) {
            mutableState.value = s.copy(startedAtMillis = android.os.SystemClock.elapsedRealtime())
        }
    }

    internal fun startSingleCard(card: ReviewCard, lexeme: Lexeme) {
        val s = state.value
        loadJob?.cancel()
        mutableState.value = s.copy(queue = listOf(card), index = 0, flipped = false,
            reviewed = 0, remembered = 0, ratings = emptyMap(), elapsedMillis = 0, startedAtMillis = null,
            contents = s.contents + (card.lexemeId to lexeme), singleCardSession = true,
            loading = false, loaded = true, error = null, message = null)
    }

    /** 0–5 as in SM-2: below 3 means the word was forgotten. */
    fun rate(rating: Int) {
        val s = state.value
        val card = s.current ?: return
        if (rating !in 0..5 || card.lexemeId !in s.contents || !s.flipped || staging) return
        val id = userId ?: return
        val command = SubmitReviewCommand(card.id, rating, card.version, newRequestId(),
            s.filterCourseId.takeUnless { s.singleCardSession })
        staging = true
        viewModelScope.launch {
            try {
                store.add(id, command)
                if (userId != id) return@launch
                pending = (pending + command).distinctBy { it.clientRequestId }
                val current = state.value
                mutableState.value = if (current.current?.id == card.id) current.copy(index = current.index + 1,
                    flipped = false, reviewed = current.reviewed + 1, remembered = current.remembered + if (rating >= 3) 1 else 0,
                    ratings = current.ratings + (rating to ((current.ratings[rating] ?: 0) + 1)),
                    elapsedMillis = current.startedAtMillis?.let { android.os.SystemClock.elapsedRealtime() - it } ?: 0,
                    pending = pending.size, syncError = null) else current.copy(pending = pending.size)
            } catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                if (userId == id) mutableState.value = state.value.copy(syncError = errorMessage(error))
                return@launch
            } finally { staging = false }
            flush()
        }
    }

    fun retryContent(lexemeId: String) {
        mutableState.value = state.value.copy(contentErrors = state.value.contentErrors - lexemeId)
        state.value.queue.firstOrNull { it.lexemeId == lexemeId }?.let { prefetch(listOf(it)) }
    }

    fun sync() {
        viewModelScope.launch { flush() }
    }

    /** Resends in order with the original clientRequestId and payload; stops at the first open outcome. */
    private suspend fun flush() = syncLock.withLock {
        val id = userId ?: return@withLock
        if (pending.isEmpty()) return@withLock
        mutableState.value = state.value.copy(syncing = true)
        var conflicts = 0
        var rejected: String? = null
        var openOutcome: String? = null
        try {
            while (pending.isNotEmpty() && userId == id) {
                val command = pending.first()
                try {
                    reviews.submitReview(command)
                } catch (error: Exception) {
                    if (error is CancellationException) throw error
                    when (error.errorKind) {
                        ErrorKind.CONFLICT -> conflicts++
                        ErrorKind.NETWORK, ErrorKind.RATE_LIMITED, ErrorKind.UNAVAILABLE, ErrorKind.SERVER, ErrorKind.UNAUTHORIZED -> {
                            openOutcome = errorMessage(error)
                            break
                        }
                        else -> rejected = errorMessage(error)
                    }
                }
                if (userId == id) {
                    pending = pending.filterNot { it.clientRequestId == command.clientRequestId }
                    store.remove(id, command.clientRequestId)
                }
            }
        } finally {
            if (userId == id) mutableState.value = state.value.copy(syncing = false, pending = pending.size,
                syncError = openOutcome?.let { "Chưa lưu được ${pending.size} kết quả: $it Ứng dụng sẽ gửi lại." } ?: rejected,
                message = if (conflicts > 0) "$conflicts thẻ đã được ôn ở nơi khác; kết quả cũ được bỏ qua và thẻ được tải lại." else state.value.message)
        }
        if (conflicts > 0 && userId == id) refreshQueue()
    }

    /** After a conflict, adds the server's current due cards that this sitting does not show yet. */
    private suspend fun refreshQueue() {
        val s = state.value
        if (s.singleCardSession) return
        val account = userId
        val due = runCatching {
            reviews.listDueCards(s.languageCode, s.filterCourseId, DUE_LIMIT, s.filter.topic?.id, s.filter.status)
        }.getOrNull() ?: return
        val latest = state.value
        if (userId != account || latest.languageCode != s.languageCode || latest.courseId != s.courseId ||
            latest.filter != s.filter || latest.singleCardSession) return
        val shown = latest.queue.drop(latest.index).map { it.id }.toSet()
        val waiting = pending.map { it.cardId }.toSet()
        val added = due.filterNot { it.id in shown || it.id in waiting }
        if (added.isEmpty()) return
        val remaining = latest.queue.drop(latest.index).map { card -> due.firstOrNull { it.id == card.id } ?: card }
        mutableState.value = latest.copy(queue = latest.queue.take(latest.index) + remaining + added)
        prefetch(added)
    }

    /**
     * Cards read from the server carry their word; only a card without one (unpublished word, older
     * backend) falls back to GET /vocabulary/:lexemeId, with bounded parallelism.
     */
    private fun prefetch(cards: List<ReviewCard>) {
        val embedded = cards.mapNotNull { card -> card.lexeme?.let { card.lexemeId to it } }.toMap()
        if (embedded.isNotEmpty()) mutableState.value = state.value.copy(contents = state.value.contents + embedded,
            contentErrors = state.value.contentErrors - embedded.keys)
        for (lexemeId in cards.map { it.lexemeId }.distinct()) {
            if (lexemeId in state.value.contents || contentJobs[lexemeId]?.isActive == true) continue
            contentJobs[lexemeId] = viewModelScope.launch {
                contentPermits.withPermit {
                    try {
                        val lexeme = vocabulary.getLexeme(lexemeId)
                        mutableState.value = state.value.copy(contents = state.value.contents + (lexemeId to lexeme),
                            contentErrors = state.value.contentErrors - lexemeId)
                    } catch (error: Exception) {
                        if (error is CancellationException) throw error
                        mutableState.value = state.value.copy(contentErrors = state.value.contentErrors + (lexemeId to errorMessage(error)))
                    }
                }
            }
        }
    }

    companion object {
        const val DUE_LIMIT = 50
        internal const val SCHEDULE_LIMIT = 50
        const val CONTENT_PARALLELISM = 4
    }
}

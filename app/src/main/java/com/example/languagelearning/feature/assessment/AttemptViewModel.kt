package com.example.languagelearning.feature.assessment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.error.errorKind
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.AssessmentAttemptStore
import com.example.languagelearning.domain.repository.AssessmentRepository
import com.example.languagelearning.domain.repository.MediaUploadQueue
import com.example.languagelearning.domain.repository.MediaUploadStatus
import com.example.languagelearning.domain.request.ClientRequestIds
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class SaveState { SAVED, WAITING, SAVING, FAILED }

/** The learner's answer to one item and how far it is from the backend copy. */
data class LocalAnswer(val value: AnswerValue? = null, val mediaId: String? = null, val version: Int = 0,
    val state: SaveState = SaveState.SAVED, val error: String? = null, val uploading: Boolean = false)

data class AttemptUiState(
    val attemptId: String? = null,
    val content: AssessmentContent? = null,
    val loading: Boolean = false, val error: String? = null,
    val answers: Map<String, LocalAnswer> = emptyMap(),
    val index: Int = 0,
    val plays: Map<String, Int> = emptyMap(),
    /** The deadline passed: answers are frozen, only submitting is left. */
    val timeUp: Boolean = false,
    val contentClosed: Boolean = false,
    val submitting: Boolean = false, val submitError: String? = null,
    /** One-shot: the submitted attempt, to open its result. */
    val submitted: AssessmentAttempt? = null,
) {
    val items: List<ContentItem> get() = content?.items.orEmpty()
    val item: ContentItem? get() = items.getOrNull(index)
    /** Nothing may be in flight when submitting: an unsaved answer or an unfinished upload would be lost. */
    val busy: Boolean get() = answers.values.any { it.state == SaveState.WAITING || it.state == SaveState.SAVING || it.uploading }
    val unanswered: Int get() = items.count { it.answerable && answers[it.id]?.let { a -> a.value != null || a.mediaId != null } != true }
    /** Writing/speaking sections with no answer at all: submitting scores them 0 (decisions-pending §5). */
    val blankEssaySections: Int get() = content?.sections.orEmpty().count { section ->
        section.skill in ESSAY_SKILLS && section.items.none { answers[it.id]?.let { a -> a.value != null || a.mediaId != null } == true }
    }
    val failed: Int get() = answers.values.count { it.state == SaveState.FAILED }
}

/**
 * Answering an attempt (GET content → PUT each answer → POST submit). Choices and orderings are saved
 * at once, writing after a pause, speaking after its recording is uploaded. One save runs per item at a
 * time and always sends the version the last save returned.
 */
class AttemptViewModel(
    private val assessments: AssessmentRepository,
    private val uploads: MediaUploadQueue,
    private val requestIds: ClientRequestIds,
    private val store: AssessmentAttemptStore,
    private val nowMillis: () -> Long = System::currentTimeMillis,
    private val debounceMillis: Long = WRITING_DEBOUNCE_MILLIS,
) : ViewModel() {
    private val mutableState = MutableStateFlow(AttemptUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var assignmentId: String? = null
    private val saves = mutableMapOf<String, Job>()
    private val waits = mutableMapOf<String, Job>()

    /** Opens (or reopens after the app was closed) an in-progress attempt from the backend copy. */
    fun open(user: String, attemptId: String, assignment: String) {
        if (state.value.attemptId == attemptId && state.value.content != null) return
        (saves.values + waits.values).forEach { it.cancel() }; saves.clear(); waits.clear()
        userId = user; assignmentId = assignment
        mutableState.value = AttemptUiState(attemptId = attemptId)
        reload()
    }

    fun reload() {
        val attemptId = state.value.attemptId ?: return
        mutableState.value = state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val content = assessments.getAttemptContent(attemptId)
                val queued = assessments.pendingResponses(attemptId)
                if (state.value.attemptId != attemptId) return@launch
                val fromServer = content.items.associate { it.id to fromServer(it) }
                val drafts = queued.filterKeys { it in fromServer }.mapValues { (_, answer) ->
                    LocalAnswer(answer.value, answer.mediaId, answer.expectedVersion, SaveState.FAILED,
                        error = "Đã lưu trên thiết bị. Câu trả lời đang chờ đồng bộ.")
                }
                mutableState.value = state.value.copy(loading = false, content = content,
                    answers = fromServer + drafts + state.value.answers.filterValues { it.uploading },
                    timeUp = remainingMillis(content) == 0L)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (state.value.attemptId != attemptId) return@launch
                mutableState.value = state.value.copy(loading = false, error = errorMessage(error),
                    contentClosed = error.errorKind == ErrorKind.CONFLICT,
                    timeUp = state.value.timeUp || error.errorKind == ErrorKind.CONFLICT)
            }
        }
    }

    fun select(index: Int) { if (index in state.value.items.indices) mutableState.value = state.value.copy(index = index) }

    fun remainingMillis(content: AssessmentContent? = state.value.content): Long =
        content?.let { runCatching { (Instant.parse(it.expiresAt).toEpochMilli() - nowMillis()).coerceAtLeast(0) }.getOrDefault(0L) } ?: 0

    /** Called every second by the screen. */
    fun tick() { if (!state.value.timeUp && state.value.content != null && remainingMillis() == 0L) mutableState.value = state.value.copy(timeUp = true) }

    fun choose(itemId: String, optionId: String) {
        val item = editable(itemId, "multiple_choice", "true_false_not_given") ?: return
        if (item.options.none { it.id == optionId }) return
        change(itemId) { it.copy(value = AnswerValue.Text(optionId)) }
        save(itemId)
    }

    /** Tapping an option appends it to the order; tapping a placed one removes it. */
    fun toggleOrder(itemId: String, optionId: String) {
        val item = editable(itemId, "ordering") ?: return
        if (item.options.none { it.id == optionId }) return
        val current = (state.value.answers[itemId]?.value as? AnswerValue.Options)?.optionIds.orEmpty()
        val next = if (optionId in current) current - optionId else current + optionId
        change(itemId) { it.copy(value = if (next.isEmpty()) null else AnswerValue.Options(next)) }
        // The backend needs at least one option; an emptied order stays local until something is placed.
        if (next.isNotEmpty()) save(itemId)
    }

    /**
     * Matches [promptId] with [optionId]; an option already matched elsewhere moves here, and tapping the
     * current match removes it. Every change is saved at once, like a choice.
     */
    fun match(itemId: String, promptId: String, optionId: String) {
        val item = editable(itemId, "matching") ?: return
        if (item.prompts.none { it.id == promptId } || item.options.none { it.id == optionId }) return
        val current = (state.value.answers[itemId]?.value as? AnswerValue.Pairs)?.pairs.orEmpty()
        val next = if (current[promptId] == optionId) current - promptId
            else current.filterValues { it != optionId } + (promptId to optionId)
        change(itemId) { it.copy(value = if (next.isEmpty()) null else AnswerValue.Pairs(next)) }
        // The backend needs at least one pair; a cleared item stays local until something is matched.
        if (next.isNotEmpty()) save(itemId)
    }

    /** Writing and short answers: saved after a pause in typing. Short answers keep the backend limit. */
    fun write(itemId: String, input: String) {
        val item = editable(itemId, "writing", "short_answer") ?: return
        val text = if (item.type == "short_answer") input.take(SHORT_ANSWER_MAX) else input
        change(itemId) { it.copy(value = if (text.isBlank()) null else AnswerValue.Text(text), state = if (text.isBlank()) it.state else SaveState.WAITING) }
        waits.remove(itemId)?.cancel()
        if (text.isBlank()) return
        waits[itemId] = viewModelScope.launch { delay(debounceMillis); save(itemId) }
    }

    /** A finished speaking take: upload it for this assessment, then save its mediaId as the answer. */
    fun recorded(itemId: String, filePath: String, durationMs: Long) {
        val user = userId ?: return
        editable(itemId, "speaking") ?: return
        change(itemId) { it.copy(uploading = true, error = null) }
        viewModelScope.launch {
            val uploadId = uploads.enqueue(user, filePath, durationMs, MediaPurpose.ASSESSMENT)
            when (val status = uploads.status(uploadId).first { it !is MediaUploadStatus.Pending }) {
                is MediaUploadStatus.Ready -> { change(itemId) { it.copy(uploading = false, mediaId = status.mediaId, value = null) }; save(itemId) }
                is MediaUploadStatus.Failed -> change(itemId) { it.copy(uploading = false, state = SaveState.FAILED, error = UPLOAD_FAILED) }
                MediaUploadStatus.Pending -> Unit
            }
        }
    }

    /** Retries a failed save with the current answer. */
    fun retry(itemId: String) { if (state.value.answers[itemId]?.state == SaveState.FAILED) save(itemId) }

    /** Allowed with unanswered items (they score zero) but never while an answer is still on its way. */
    fun submit() {
        val s = state.value
        val attemptId = s.attemptId ?: return
        if (s.submitting || s.busy) return
        mutableState.value = s.copy(submitting = true, submitError = null)
        viewModelScope.launch {
            try {
                val attempt = requestIds.run("assessments.submit:$attemptId") { id -> assessments.submitAttempt(attemptId, SubmitAttemptCommand(id)) }
                val user = userId; val assignment = assignmentId
                if (user != null && assignment != null) store.read(user, assignment)?.let { store.write(user, assignment, it.copy(attemptId = attempt.id, status = attempt.status)) }
                mutableState.value = state.value.copy(submitting = false, submitted = attempt)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (state.value.attemptId != attemptId) return@launch
                mutableState.value = state.value.copy(submitting = false, submitError = errorMessage(error),
                    contentClosed = error.errorKind == ErrorKind.CONFLICT || state.value.contentClosed)
            }
        }
    }

    /** Listening limit: true and counted when the stimulus may be played once more. */
    fun play(itemId: String): Boolean {
        val max = state.value.content?.listeningMaxPlays
        val played = state.value.plays[itemId] ?: 0
        if (max != null && played >= max) return false
        mutableState.value = state.value.copy(plays = state.value.plays + (itemId to played + 1))
        return true
    }

    fun submittedHandled() { mutableState.value = state.value.copy(submitted = null) }

    private fun editable(itemId: String, vararg types: String): ContentItem? {
        if (state.value.timeUp || state.value.submitting) return null
        return state.value.items.firstOrNull { it.id == itemId && it.type in types && it.answerable }
    }

    private fun save(itemId: String) {
        waits.remove(itemId)?.cancel()
        if (saves[itemId]?.isActive == true) { change(itemId) { it.copy(state = SaveState.WAITING) }; return }
        val attemptId = state.value.attemptId ?: return
        saves[itemId] = viewModelScope.launch {
            while (true) {
                val answer = state.value.answers[itemId] ?: return@launch
                if (answer.value == null && answer.mediaId == null) { change(itemId) { it.copy(state = SaveState.SAVED) }; return@launch }
                change(itemId) { it.copy(state = SaveState.SAVING, error = null) }
                val payload = Triple(answer.value, answer.mediaId, answer.version)
                try {
                    val queued = assessments.pendingResponses(attemptId)[itemId]
                        ?.takeIf { it.value == answer.value && it.mediaId == answer.mediaId }
                    val saved = if (queued != null) assessments.saveResponse(attemptId, itemId, queued)
                    else requestIds.run("assessments.save:$attemptId:$itemId", payload) { id ->
                        assessments.saveResponse(attemptId, itemId, SaveResponseCommand(answer.value, answer.mediaId, answer.version, id))
                    }
                    val now = state.value.answers[itemId]
                    val changed = now != null && (now.value != answer.value || now.mediaId != answer.mediaId)
                    change(itemId) { it.copy(version = saved.version, state = if (changed) SaveState.WAITING else SaveState.SAVED) }
                    // Edited while this save was running: send the newer answer on top of the new version.
                    if (!changed) return@launch
                } catch (error: Exception) {
                    if (error is CancellationException) throw error
                    if (error.errorKind == ErrorKind.CONFLICT) { refreshItem(itemId); return@launch }
                    change(itemId) { it.copy(state = SaveState.FAILED, error = errorMessage(error)) }
                    return@launch
                }
            }
        }
    }

    /** 409: another device saved this item or time ran out; take the backend copy of this item. */
    private suspend fun refreshItem(itemId: String) {
        val attemptId = state.value.attemptId ?: return
        try {
            val content = assessments.getAttemptContent(attemptId)
            val server = content.items.firstOrNull { it.id == itemId }?.let(::fromServer)
            mutableState.value = state.value.copy(content = content,
                answers = state.value.answers + (itemId to (server ?: LocalAnswer()).copy(error = CHANGED_ELSEWHERE)))
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            // The attempt can no longer be read: it timed out or was submitted elsewhere.
            mutableState.value = state.value.copy(timeUp = true)
            change(itemId) { it.copy(state = SaveState.FAILED, error = errorMessage(error)) }
        }
    }

    private fun fromServer(item: ContentItem) = LocalAnswer(item.response?.value, item.response?.mediaId, item.response?.version ?: 0)

    private fun change(itemId: String, update: (LocalAnswer) -> LocalAnswer) {
        val answers = state.value.answers
        mutableState.value = state.value.copy(answers = answers + (itemId to update(answers[itemId] ?: LocalAnswer())))
    }

    companion object {
        const val WRITING_DEBOUNCE_MILLIS = 1_500L
        const val CHANGED_ELSEWHERE = "Câu này vừa được cập nhật từ thiết bị khác; đã tải lại câu trả lời đang lưu."
        const val UPLOAD_FAILED = "Chưa tải được bản ghi lên. Hãy ghi âm lại câu này."
    }
}

/** Same limit as the backend for short_answer values. */
const val SHORT_ANSWER_MAX = 500
private val ESSAY_SKILLS = setOf("writing", "speaking")

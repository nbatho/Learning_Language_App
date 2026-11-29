package com.example.languagelearning.feature.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.*
import com.example.languagelearning.domain.request.ClientRequestIds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class SubmissionStage { UPLOADING, GRADING, DONE, FAILED }

/** What the learner should do after a failed attempt (docs/api-guide.md, errorCode table). */
enum class PronunciationNextStep { RECORD_AGAIN, RECORD_SHORTER, TRY_LATER }

data class PronunciationGuide(val title: String, val message: String, val next: PronunciationNextStep)

fun pronunciationGuide(errorCode: String?): PronunciationGuide = when (errorCode) {
    "NO_SPEECH" -> PronunciationGuide("Chưa nghe thấy lời nói", "Hãy nói rõ, gần micro và ở nơi yên tĩnh rồi ghi lại.", PronunciationNextStep.RECORD_AGAIN)
    "AUDIO_TOO_LONG" -> PronunciationGuide("Bản ghi quá dài", "Chỉ đọc câu mẫu, tối đa 30 giây.", PronunciationNextStep.RECORD_SHORTER)
    "AUDIO_REJECTED", "AUDIO_FORMAT_UNSUPPORTED" -> PronunciationGuide("Bản ghi chưa dùng được", "Hãy ghi âm lại câu này.", PronunciationNextStep.RECORD_AGAIN)
    "MEDIA_EXPIRED", "MEDIA_MISSING" -> PronunciationGuide("Bản ghi không còn trên máy chủ", "Hãy ghi âm và gửi lại.", PronunciationNextStep.RECORD_AGAIN)
    "GRADER_UNAVAILABLE", "EVALUATION_TIMEOUT", "INVALID_EVALUATION" ->
        PronunciationGuide("Dịch vụ chưa phản hồi", "Chưa có điểm cho lượt này. Hãy thử lại sau ít phút.", PronunciationNextStep.TRY_LATER)
    else -> PronunciationGuide("Chưa phân tích được", "Hãy ghi âm lại hoặc thử lại sau.", PronunciationNextStep.RECORD_AGAIN)
}

data class PronunciationUiState(
    val lessonId: String? = null,
    val loading: Boolean = false, val error: String? = null,
    val tasks: List<PronunciationTask> = emptyList(), val index: Int = 0,
    /** Loaded, but no lesson in reach has pronunciation tasks. */
    val empty: Boolean = false,
    val stage: SubmissionStage? = null,
    val attempt: PronunciationAttempt? = null,
    val submitError: String? = null,
    /** Polling stopped while the attempt is still pending; the learner can check again. */
    val gradingSlow: Boolean = false,
    val history: List<PronunciationAttempt> = emptyList(), val historyCursor: String? = null,
    val historyLoading: Boolean = false,
) {
    val task: PronunciationTask? get() = tasks.getOrNull(index)
    val guide: PronunciationGuide? get() = attempt?.takeIf { it.status == "failed" }?.let { pronunciationGuide(it.errorCode) }
}

/**
 * Pronunciation practice: tasks of a lesson, recording upload (background queue) → attempt → polling
 * until the backend grades it. Scores, metrics and word feedback always come from the backend.
 */
class PronunciationViewModel(
    private val pronunciation: PronunciationRepository,
    private val lessons: LessonRepository,
    private val uploads: MediaUploadQueue,
    private val requestIds: ClientRequestIds,
) : ViewModel() {
    private val mutableState = MutableStateFlow(PronunciationUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var courseId: String? = null
    private var defaultLessonId: String? = null
    private var requestedTaskId: String? = null
    private var loadJob: Job? = null
    private var submitJob: Job? = null
    /** Media of the take being submitted; kept so "send again" creates the attempt for the same upload. */
    private var readyMediaId: String? = null

    fun initialize(user: String?, course: String?, lesson: String?) {
        if (userId == user && courseId == course && defaultLessonId == lesson) return
        loadJob?.cancel(); submitJob?.cancel()
        userId = user; courseId = course; readyMediaId = null
        defaultLessonId = lesson
        requestedTaskId = null
        mutableState.value = PronunciationUiState()
        if (user != null) load(lesson)
    }

    fun open(taskId: String?) {
        if (userId == null) return
        if (taskId == null) {
            if (requestedTaskId != null) {
                submitJob?.cancel()
                readyMediaId = null
                mutableState.value = PronunciationUiState()
                load(defaultLessonId)
            } else if (state.value.error != null) load(defaultLessonId)
            return
        }
        if (requestedTaskId == taskId && (state.value.loading || state.value.task?.id == taskId)) return
        requestedTaskId = taskId
        loadJob?.cancel()
        submitJob?.cancel()
        readyMediaId = null
        mutableState.value = PronunciationUiState(loading = true)
        loadJob = viewModelScope.launch {
            try {
                val task = pronunciation.getTask(taskId)
                check(task.id == taskId)
                mutableState.value = PronunciationUiState(lessonId = task.lessonId, tasks = listOf(task))
                loadHistory()
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = PronunciationUiState(error = errorMessage(error))
            }
        }
    }

    /** Tasks of [lesson], or of the first lessons of the course until one has tasks. */
    fun load(lesson: String? = state.value.lessonId) {
        requestedTaskId = null
        val course = courseId
        if (lesson == null && course == null) { mutableState.value = PronunciationUiState(empty = true); return }
        loadJob?.cancel()
        mutableState.value = state.value.copy(loading = true, error = null, empty = false)
        loadJob = viewModelScope.launch {
            try {
                val candidates = lesson?.let(::listOf) ?: lessons.listLessons(requireNotNull(course)).take(LESSON_SCAN_LIMIT).map { it.id }
                var found: Pair<String, List<PronunciationTask>>? = null
                for (id in candidates) {
                    val tasks = pronunciation.listTasks(id)
                    if (tasks.isNotEmpty()) { found = id to tasks; break }
                }
                mutableState.value = state.value.copy(loading = false, lessonId = found?.first ?: lesson,
                    tasks = found?.second.orEmpty(), index = 0, empty = found == null)
                loadHistory()
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(loading = false, error = errorMessage(error))
            }
        }
    }

    fun next() = moveTo(state.value.index + 1)

    private fun moveTo(index: Int) {
        if (index !in state.value.tasks.indices || state.value.stage == SubmissionStage.UPLOADING) return
        submitJob?.cancel(); readyMediaId = null
        mutableState.value = state.value.copy(index = index, stage = null, attempt = null, submitError = null, gradingSlow = false,
            history = emptyList(), historyCursor = null)
        loadHistory()
    }

    /** Sends a finished take: upload in the background, then create the attempt and wait for the grade. */
    fun submit(clipPath: String, durationMs: Long) {
        val user = userId ?: return
        val task = state.value.task ?: return
        if (state.value.stage == SubmissionStage.UPLOADING || state.value.stage == SubmissionStage.GRADING) return
        submitJob?.cancel(); readyMediaId = null
        mutableState.value = state.value.copy(stage = SubmissionStage.UPLOADING, attempt = null, submitError = null, gradingSlow = false)
        submitJob = viewModelScope.launch {
            val uploadId = uploads.enqueue(user, clipPath, durationMs, MediaPurpose.PRONUNCIATION)
            when (val status = uploads.status(uploadId).first { it !is MediaUploadStatus.Pending }) {
                is MediaUploadStatus.Ready -> { readyMediaId = status.mediaId; createAttempt(task, status.mediaId) }
                is MediaUploadStatus.Failed -> mutableState.value = state.value.copy(stage = SubmissionStage.FAILED, submitError = uploadMessage(status.reason))
                MediaUploadStatus.Pending -> Unit
            }
        }
    }

    /** Reuse a completed upload; send the kept take again if the upload itself failed. */
    fun retrySubmit(clipPath: String? = null, durationMs: Long? = null) {
        val task = state.value.task ?: return
        if (state.value.stage != SubmissionStage.FAILED || state.value.attempt != null) return
        val media = readyMediaId
        if (media != null) submitJob = viewModelScope.launch { createAttempt(task, media) }
        else if (clipPath != null && durationMs != null) submit(clipPath, durationMs)
    }

    /** Polls again when grading took longer than the screen waited. */
    fun refreshAttempt() {
        val attempt = state.value.attempt ?: return
        if (attempt.finished || submitJob?.isActive == true) return
        submitJob = viewModelScope.launch { poll(attempt) }
    }

    fun loadHistory(more: Boolean = false) {
        val task = state.value.task ?: return
        if (state.value.historyLoading || (more && state.value.historyCursor == null)) return
        val cursor = if (more) state.value.historyCursor else null
        mutableState.value = state.value.copy(historyLoading = true)
        viewModelScope.launch {
            try {
                val page = pronunciation.listAttempts(task.id, HISTORY_PAGE, cursor)
                if (state.value.task?.id != task.id) return@launch
                val known = if (more) state.value.history else emptyList()
                mutableState.value = state.value.copy(history = known + page.attempts.filter { a -> known.none { it.id == a.id } },
                    historyCursor = page.nextCursor, historyLoading = false)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(historyLoading = false)
            }
        }
    }

    private suspend fun createAttempt(task: PronunciationTask, mediaId: String) {
        mutableState.value = state.value.copy(stage = SubmissionStage.GRADING, submitError = null)
        val attempt = try {
            // One attempt per recording: the key is the media, so a replay returns the same attempt.
            requestIds.run("pronunciation.attempt:$mediaId", task.id) { id -> pronunciation.createAttempt(CreateAttemptCommand(task.id, mediaId, id)) }
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            mutableState.value = state.value.copy(stage = SubmissionStage.FAILED, submitError = errorMessage(error))
            return
        }
        mutableState.value = state.value.copy(attempt = attempt)
        poll(attempt)
    }

    private suspend fun poll(start: PronunciationAttempt) {
        var attempt = start
        var waited = 0L
        var step = 0
        mutableState.value = state.value.copy(stage = SubmissionStage.GRADING, gradingSlow = false)
        while (!attempt.finished) {
            if (waited >= POLL_LIMIT_MILLIS) {
                mutableState.value = state.value.copy(attempt = attempt, gradingSlow = true)
                return
            }
            val pause = POLL_DELAYS_MILLIS[minOf(step++, POLL_DELAYS_MILLIS.lastIndex)]
            delay(pause); waited += pause
            attempt = try { pronunciation.getAttempt(attempt.id) } catch (error: Exception) {
                if (error is CancellationException) throw error
                attempt // A failed read is retried on the next tick.
            }
            mutableState.value = state.value.copy(attempt = attempt)
        }
        mutableState.value = state.value.copy(attempt = attempt, stage = if (attempt.status == "completed") SubmissionStage.DONE else SubmissionStage.FAILED)
        loadHistory()
    }

    private fun uploadMessage(reason: MediaUploadFailure) = when (reason) {
        MediaUploadFailure.REJECTED -> "Máy chủ không nhận bản ghi này. Hãy ghi âm lại."
        MediaUploadFailure.EXPIRED -> "Bản ghi đã quá hạn tải lên. Hãy ghi âm lại."
        MediaUploadFailure.FILE_MISSING -> "Không còn bản ghi trên máy. Hãy ghi âm lại."
        MediaUploadFailure.SIGNED_OUT -> "Phiên đăng nhập đã đổi. Hãy đăng nhập rồi thử lại."
        MediaUploadFailure.REFUSED -> "Chưa tải được bản ghi lên. Hãy ghi âm lại."
    }

    companion object {
        const val LESSON_SCAN_LIMIT = 10
        const val HISTORY_PAGE = 10
        val POLL_DELAYS_MILLIS = longArrayOf(1_000, 2_000, 4_000, 8_000, 15_000)
        const val POLL_LIMIT_MILLIS = 3 * 60_000L
    }
}

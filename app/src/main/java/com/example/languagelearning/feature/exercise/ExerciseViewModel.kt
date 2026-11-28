package com.example.languagelearning.feature.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.core.ui.error.featureLockedMessage
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.*
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ExerciseUiState(
    val lesson: Lesson? = null, val session: PracticeSession? = null, val exercise: Exercise? = null,
    val selectedIds: List<String> = emptyList(), val feedback: AnswerResult? = null,
    val loading: Boolean = false, val busy: Boolean = false, val error: String? = null,
    val errorStatus: Int? = null, val pending: Boolean = false, val finished: Boolean = false,
    val empty: Boolean = false, val pinyin: Boolean = true, val sessionFresh: Boolean = false,
)

class ExerciseViewModel(private val exercises: ExerciseRepository, private val practice: PracticeRepository,
    private val lessons: LessonRepository, private val drafts: ExerciseDraftStore,
    private val features: FeatureRepository? = null) : ViewModel() {
    private val mutableState = MutableStateFlow(ExerciseUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var lessonId: String? = null
    private var requestedExerciseId: String? = null
    private var requestedType: String? = null
    private var draft: ExerciseDraft? = null
    private var job: Job? = null
    private var saveJob: Job? = null

    fun initialize(id: String?) {
        if (userId == id) return
        job?.cancel(); saveJob?.cancel()
        userId = id; lessonId = null; draft = null
        requestedExerciseId = null; requestedType = null
        drafts.useAccount(id)
        mutableState.value = ExerciseUiState()
    }
    fun open(id: String, force: Boolean = false, exerciseId: String? = null, exerciseType: String? = null) {
        val sameTarget = lessonId == id && requestedExerciseId == exerciseId && requestedType == exerciseType
        if (userId == null || (!force && sameTarget && (state.value.loading || state.value.session != null || state.value.empty))) return
        // The latest selection may still be queued for disk when the screen resumes.
        val retainedDraft = draft?.takeIf { it.lessonId == id }
        job?.cancel(); saveJob?.cancel()
        lessonId = id
        requestedExerciseId = exerciseId
        requestedType = exerciseType
        draft = null
        mutableState.value = ExerciseUiState(loading = true)
        job = viewModelScope.launch {
            try {
                val lesson = lessons.getLesson(id)
                val saved = retainedDraft ?: drafts.read(requireNotNull(userId), id)
                draft = saved ?: ExerciseDraft(id, lesson.contentVersion, UUID.randomUUID().toString())
                mutableState.value = state.value.copy(lesson = lesson)
                val available = exercises.listLessonExercises(id)
                val candidates = available.filter { candidate ->
                    (exerciseId == null || candidate.id == exerciseId) &&
                        (exerciseType == null || candidate.type == exerciseType)
                }
                if ((exerciseId != null || exerciseType != null) && candidates.isEmpty()) {
                    mutableState.value = state.value.copy(empty = true)
                    return@launch
                }
                if (available.none { it.type !in setOf("writing", "speaking", "handwriting") } && draft?.sessionId == null) {
                    mutableState.value = state.value.copy(empty = true)
                    return@launch
                }
                save(requireNotNull(draft))
                val started = draft?.sessionId?.let { practice.getPracticeSession(it) } ?: run {
                    val current = requireNotNull(draft)
                    val created = practice.startPracticeSession(id, current.contentVersion, current.startRequestId)
                    save(current.copy(sessionId = created.id))
                    // POST may replay an older receipt. GET provides the authoritative current state.
                    practice.getPracticeSession(created.id)
                }
                acceptSession(started)
                if (started.contentVersion != lesson.contentVersion) throw versionError()
                restoreQuestion(
                    preferred = candidates.map { it.id }.takeIf { exerciseId != null || exerciseType != null },
                    retryTarget = exerciseId,
                )
            } catch (error: Exception) { failure(error) }
            finally { if (isActive) mutableState.value = state.value.copy(loading = false) }
        }
    }
    /** Reconcile with BE when returning to this screen, without interrupting an in-flight submission. */
    fun resume(id: String, exerciseId: String? = null, exerciseType: String? = null) {
        if (lessonId == id && (state.value.loading || state.value.busy)) return
        open(id, force = true, exerciseId, exerciseType)
    }
    fun select(optionId: String) {
        val s = state.value
        val exercise = s.exercise ?: return
        if (s.loading || s.busy || s.pending || s.feedback != null || s.finished) return
        if (exercise.options.orEmpty().none { it.id == optionId }) return
        val selected = if (exercise.type == "ordering") {
            if (optionId in s.selectedIds) s.selectedIds - optionId else s.selectedIds + optionId
        } else listOf(optionId)
        mutableState.value = s.copy(selectedIds = selected, error = null, errorStatus = null)
        draft = requireNotNull(draft).copy(selectedIds = selected)
        persistSelection()
    }
    fun togglePinyin() { mutableState.value = state.value.copy(pinyin = !state.value.pinyin) }
    fun submit() {
        val s = state.value
        if (s.busy || s.loading || s.feedback != null || s.errorStatus == 409) return
        val current = draft ?: return
        val exercise = s.exercise ?: return
        val pending = current.pending ?: run {
            if (!canSubmit(s)) return
            AnswerSubmission(requireNotNull(s.session).id, current.contentVersion,
                ExerciseAnswer(exercise.id, exercise.type, s.selectedIds.toList()), UUID.randomUUID().toString(), current.retryOfAnswerId)
        }
        operation {
            // Commit before HTTP; a timeout or process death must preserve this exact ID and payload.
            save(requireNotNull(draft).copy(pending = pending))
            mutableState.value = state.value.copy(pending = true)
            val feedback = exercises.submitAnswer(pending)
            if (feedback.sessionId != pending.sessionId || feedback.exerciseId != pending.answer.exerciseId) throw invalidResponse()
            save(requireNotNull(draft).copy(pending = null, feedback = feedback, retryOfAnswerId = feedback.answerId))
            mutableState.value = state.value.copy(feedback = feedback, pending = false, sessionFresh = false)
            refreshSession()
        }
    }
    fun next() {
        if (state.value.feedback == null || state.value.busy || state.value.loading) return
        operation {
            refreshSession()
            save(requireNotNull(draft).copy(currentExerciseId = null, selectedIds = emptyList(), feedback = null, retryOfAnswerId = null))
            mutableState.value = state.value.copy(feedback = null, selectedIds = emptyList())
            restoreQuestion()
        }
    }
    fun retryQuestion() {
        val feedback = state.value.feedback ?: return
        if (state.value.busy || state.value.loading) return
        draft = requireNotNull(draft).copy(feedback = null, selectedIds = emptyList(), retryOfAnswerId = feedback.answerId)
        mutableState.value = state.value.copy(feedback = null, selectedIds = emptyList(), error = null, errorStatus = null)
        persistSelection()
    }
    /** Drop a definitively rejected payload only after obtaining authoritative session state. */
    fun synchronize() {
        if (state.value.busy || state.value.loading) return
        val id = lessonId ?: return
        if (state.value.session == null) { open(id, true, requestedExerciseId, requestedType); return }
        if (state.value.pending && state.value.errorStatus == null) { submit(); return }
        val rejected = state.value.errorStatus != null
        operation {
            refreshSession()
            if (rejected || draft?.pending != null) {
                save(requireNotNull(draft).copy(pending = null, feedback = null, currentExerciseId = null,
                    selectedIds = emptyList(), retryOfAnswerId = null))
            }
            restoreQuestion()
        }
    }
    fun restart() {
        if (state.value.busy || state.value.loading) return
        val current = draft ?: return
        operation(after = { lessonId?.let { open(it, true, requestedExerciseId, requestedType) } }) {
            // Cached state may still say in_progress after a lost final-answer response.
            var session = current.sessionId?.let { practice.getPracticeSession(it) }
            if (session == null && current.sessionId == null) {
                // Recover an uncertain start before replacing its idempotency key.
                try {
                    val recovered = practice.startPracticeSession(current.lessonId, current.contentVersion, current.startRequestId)
                    save(current.copy(sessionId = recovered.id))
                    session = practice.getPracticeSession(recovered.id)
                }
                catch (error: AppException) { if (error.status != 409) throw error }
            }
            if (session?.status == "in_progress") practice.abandonPracticeSession(session.id)
            saveJob?.cancelAndJoin()
            drafts.remove(requireNotNull(userId), current.lessonId)
            draft = null
            // Start happens only on the next explicit opening, after abandonment is confirmed.
            mutableState.value = state.value.copy(session = null, exercise = null, feedback = null, pending = false,
                selectedIds = emptyList(), finished = false, empty = false)
        }
    }
    private fun operation(after: (() -> Unit)? = null, block: suspend () -> Unit) {
        if (state.value.busy || state.value.loading) return
        mutableState.value = state.value.copy(busy = true, error = null, errorStatus = null)
        job = viewModelScope.launch {
            var succeeded = false
            try { block(); succeeded = true }
            catch (error: Exception) { failure(error) }
            finally { if (isActive) mutableState.value = state.value.copy(busy = false) }
            if (succeeded) after?.invoke()
        }
    }
    private suspend fun save(value: ExerciseDraft) {
        saveJob?.cancelAndJoin()
        drafts.write(requireNotNull(userId), value)
        draft = value
    }
    private fun persistSelection() {
        val owner = userId ?: return
        val snapshot = draft ?: return
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            try { drafts.write(owner, snapshot) } catch (error: Exception) { failure(error) }
        }
    }
    private fun acceptSession(session: PracticeSession) {
        val expected = draft ?: throw invalidResponse()
        if ((expected.sessionId != null && session.id != expected.sessionId) ||
            session.lessonId != expected.lessonId || session.contentVersion != expected.contentVersion ||
            session.totalCount != session.exerciseIds.size || session.exerciseIds.distinct().size != session.totalCount ||
            session.answeredExerciseIds.distinct().size != session.answeredExerciseIds.size ||
            session.answeredExerciseIds.any { it !in session.exerciseIds } ||
            session.latestAnswerIds.keys.any { it !in session.answeredExerciseIds } || session.correctCount !in 0..session.answeredExerciseIds.size ||
            session.status !in setOf("in_progress", "completed", "abandoned") ||
            (session.status == "completed" && session.answeredExerciseIds.size != session.totalCount)) throw invalidResponse()
        mutableState.value = state.value.copy(session = session, sessionFresh = true)
    }
    private suspend fun refreshSession() {
        acceptSession(practice.getPracticeSession(requireNotNull(draft?.sessionId)))
        if (state.value.session?.contentVersion != state.value.lesson?.contentVersion) throw versionError()
    }
    private suspend fun restoreQuestion(preferred: List<String>? = null, retryTarget: String? = null) {
        val session = requireNotNull(state.value.session)
        val d = requireNotNull(draft)
        if (session.status == "abandoned") {
            mutableState.value = state.value.copy(exercise = null, feedback = null, selectedIds = emptyList(), finished = false)
            return
        }
        val preserve = d.currentExerciseId?.takeIf {
            it in session.exerciseIds && (d.pending != null || d.feedback != null || d.retryOfAnswerId != null || it !in session.answeredExerciseIds)
        }
        val pending = preserve?.takeIf { d.pending != null || d.retryOfAnswerId != null }
        val preferredId = preferred?.firstOrNull {
            it == preserve || (it in session.exerciseIds && (it !in session.answeredExerciseIds ||
                (it == retryTarget && it in session.latestAnswerIds)))
        }
        if (preferred != null && pending == null && preferredId == null) {
            mutableState.value = state.value.copy(exercise = null, feedback = null, selectedIds = emptyList(), empty = true,
                finished = session.status == "completed")
            return
        }
        val next = pending ?: preferredId ?: preserve ?: session.exerciseIds.firstOrNull { it !in session.answeredExerciseIds }
        if (next == null) {
            if (session.status != "completed") throw invalidResponse()
            mutableState.value = state.value.copy(exercise = null, feedback = null, finished = true, pending = false)
            return
        }
        val exercise = exercises.getExercise(next)
        if (exercise.id != next || exercise.lessonId != session.lessonId) throw invalidResponse()
        val options = exercise.options.orEmpty()
        if (options.map { it.id }.distinct().size != options.size) throw invalidResponse()
        val updated = if (next == preserve) d else d.copy(
            currentExerciseId = next, selectedIds = emptyList(), feedback = null, pending = null,
            retryOfAnswerId = session.latestAnswerIds[next].takeIf { next == retryTarget },
        )
        if (updated.selectedIds.any { id -> options.none { it.id == id } }) throw versionError()
        save(updated)
        mutableState.value = state.value.copy(exercise = exercise, selectedIds = updated.selectedIds,
            feedback = updated.feedback, pending = updated.pending != null, finished = false)
    }
    private fun failure(error: Exception) {
        if (error is CancellationException) throw error
        mutableState.value = state.value.copy(error = errorMessage(error), errorStatus = (error as? AppException)?.status)
        if ((error as? AppException)?.kind == ErrorKind.FORBIDDEN) explainForbidden()
    }
    /** A 403 is also what a disabled skill returns; confirm with fresh course flags before saying so. */
    private fun explainForbidden() {
        val repository = features ?: return
        val courseId = state.value.lesson?.courseId ?: return
        val feature = LearningFeature.of(state.value.exercise?.skill) ?: return
        viewModelScope.launch {
            val flags = try { repository.getAvailableFeatures(courseId, refresh = true) }
            catch (error: Exception) { if (error is CancellationException) throw error; return@launch }
            if (!flags.isEnabled(feature) && state.value.errorStatus == 403) {
                mutableState.value = state.value.copy(error = featureLockedMessage(feature))
            }
        }
    }
    private fun invalidResponse() = AppException("INVALID_RESPONSE", "Máy chủ trả phiên hoặc bài tập không hợp lệ. Vui lòng đồng bộ lại.")
    private fun versionError() = AppException("LESSON_CHANGED", "Nội dung bài đã thay đổi. Hãy kết thúc phiên cũ và mở lượt mới.", status = 409)
}

fun canSubmit(state: ExerciseUiState): Boolean {
    val exercise = state.exercise ?: return false
    val ids = exercise.options.orEmpty().map { it.id }
    return !state.busy && !state.loading && !state.pending && state.errorStatus != 409 && state.feedback == null && ids.isNotEmpty() && when (exercise.type) {
        "multiple_choice" -> state.selectedIds.size == 1 && state.selectedIds.single() in ids
        "ordering" -> state.selectedIds.size == ids.size && state.selectedIds.toSet() == ids.toSet()
        else -> false
    }
}

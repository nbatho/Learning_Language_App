package com.example.languagelearning.feature.assessment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.error.errorKind
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.AssessmentAttemptStore
import com.example.languagelearning.domain.repository.AssessmentRepository
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AssignmentAvailability {
    /** Can be started now. */
    OPEN,
    /** Started and still within the attempt's time limit. */
    IN_PROGRESS,
    /** The attempt's time limit elapsed, even if submission has not finished. */
    ATTEMPT_EXPIRED,
    /** Submitted: show the result instead of a start button. */
    DONE,
    /** The latest attempt failed and an attempt is left (decisions-pending §3): start a new one. */
    RETAKE,
    /** The backend says it was already attempted, but this device does not know the attempt (other device, reinstall). */
    DONE_ELSEWHERE,
    NOT_YET_OPEN,
    PAST_DUE,
    /** The assignment is no longer "assigned" (closed by the teacher or the system). */
    CLOSED,
}

data class AssignmentItem(val assignment: Assignment, val assessment: Assessment, val availability: AssignmentAvailability,
    val stored: StoredAttempt?)

data class AssessmentUiState(
    val courseId: String? = null,
    val loading: Boolean = false, val loaded: Boolean = false, val error: String? = null,
    /** Assigned to the learner in this course, soonest due first. */
    val assignments: List<AssignmentItem> = emptyList(),
    /** Published in the course but not assigned to the learner: shown for information, cannot be started. */
    val unassigned: List<Assessment> = emptyList(),
    val selectedId: String? = null,
    val starting: Boolean = false, val startError: String? = null,
    /** One-shot: an in-progress attempt to open (FE-20 answers it). */
    val opened: AssessmentAttempt? = null,
    /** One-shot: a finished attempt whose result to open. */
    val resultAttemptId: String? = null,
) {
    val selected: AssignmentItem? get() = assignments.firstOrNull { it.assignment.id == selectedId }
}

/**
 * Assigned tests of the course being studied and starting them. The start request ID is stored per
 * assignment before it is sent, so a lost response replays the same attempt. The assignment itself says
 * which attempt is the latest (any device) and whether a failed one may be retaken; a retake always
 * sends a new request ID, since replaying the old one would return the failed attempt.
 */
class AssessmentViewModel(
    private val assessments: AssessmentRepository,
    private val store: AssessmentAttemptStore,
    private val nowMillis: () -> Long = System::currentTimeMillis,
) : ViewModel() {
    private val mutableState = MutableStateFlow(AssessmentUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var loadJob: Job? = null
    private var startJob: Job? = null

    fun initialize(user: String?, courseId: String?) {
        if (userId == user && state.value.courseId == courseId) return
        loadJob?.cancel(); startJob?.cancel()
        userId = user
        mutableState.value = AssessmentUiState(courseId = courseId)
    }

    fun load(force: Boolean = false) {
        val user = userId ?: return
        val courseId = state.value.courseId ?: return
        if (state.value.loading || (state.value.loaded && !force)) return
        mutableState.value = state.value.copy(loading = true, error = null)
        loadJob = viewModelScope.launch {
            try {
                val (assignments, catalog) = coroutineScope {
                    val a = async { assessments.listAssignments() }
                    val c = async { assessments.listAssessments(courseId) }
                    a.await() to c.await()
                }
                val known = catalog.associateBy { it.id }.toMutableMap()
                // Assignments may point at assessments outside the course page; look them up, drop the unpublished.
                coroutineScope {
                    assignments.map { it.assessmentId }.distinct().filter { it !in known }.map { id ->
                        async { try { assessments.getAssessment(id) } catch (error: Exception) {
                            if (error is CancellationException) throw error
                            if (error.errorKind == ErrorKind.NOT_FOUND) null else throw error
                        } }
                    }.awaitAll().filterNotNull().forEach { known[it.id] = it }
                }
                val items = assignments.mapNotNull { assignment ->
                    val assessment = known[assignment.assessmentId]?.takeIf { it.courseId == courseId } ?: return@mapNotNull null
                    val stored = store.read(user, assignment.id)
                    AssignmentItem(assignment, assessment, availability(assignment, stored), stored)
                }.sortedBy { it.assignment.dueAt }
                val assigned = items.map { it.assessment.id }.toSet()
                mutableState.value = state.value.copy(loading = false, loaded = true, assignments = items,
                    unassigned = catalog.filter { it.id !in assigned })
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(loading = false, error = errorMessage(error))
            }
        }
    }

    fun select(assignmentId: String) {
        mutableState.value = state.value.copy(selectedId = assignmentId, startError = null)
    }

    fun refreshAttemptDeadlines() {
        val current = state.value
        val updated = current.assignments.map { item ->
            if (item.availability == AssignmentAvailability.IN_PROGRESS &&
                availability(item.assignment, item.stored) == AssignmentAvailability.ATTEMPT_EXPIRED) {
                item.copy(availability = AssignmentAvailability.ATTEMPT_EXPIRED)
            } else item
        }
        if (updated != current.assignments) {
            val selectedExpired = updated.any { it.assignment.id == current.selectedId && it.availability == AssignmentAvailability.ATTEMPT_EXPIRED }
            mutableState.value = current.copy(assignments = updated, startError = current.startError.takeUnless { selectedExpired })
        }
    }

    /** Starts, resumes or reopens the selected assignment's attempt. */
    fun start() {
        val user = userId ?: return
        refreshAttemptDeadlines()
        val item = state.value.selected ?: return
        if (state.value.starting || item.availability !in setOf(AssignmentAvailability.OPEN, AssignmentAvailability.IN_PROGRESS,
                AssignmentAvailability.DONE, AssignmentAvailability.RETAKE)) return
        // The result of a finished attempt is known without a request.
        val latest = item.assignment.latestAttemptId
        if (item.availability == AssignmentAvailability.DONE && latest != null) {
            mutableState.value = state.value.copy(resultAttemptId = latest, startError = null)
            return
        }
        mutableState.value = state.value.copy(starting = true, startError = null)
        startJob = viewModelScope.launch {
            // Written before sending: a lost response or a killed app must replay this exact ID.
            val previous = store.read(user, item.assignment.id)
            // Replaying the ID of a finished attempt returns that attempt: a retake, or an attempt opened
            // on another device since, needs a new ID. An ID whose response was lost is replayed.
            val outdated = previous?.attemptId != null && (item.availability == AssignmentAvailability.RETAKE ||
                (latest != null && previous.attemptId != latest))
            val stored = previous?.takeUnless { outdated } ?: StoredAttempt(UUID.randomUUID().toString()).also {
                store.write(user, item.assignment.id, it)
            }
            try {
                val attempt = assessments.startAttempt(item.assignment.id, StartAttemptCommand(stored.clientRequestId))
                if (attempt.assignmentId != item.assignment.id) throw IllegalStateException("Máy chủ trả lượt làm bài của bài khác.")
                val saved = stored.copy(attemptId = attempt.id, status = attempt.status, expiresAt = attempt.expiresAt)
                store.write(user, item.assignment.id, saved)
                val expired = attempt.status == "expired" || (attempt.inProgress && deadlinePassed(attempt.expiresAt, nowMillis()))
                update(item.assignment.id) {
                    it.copy(stored = saved, availability = if (expired) AssignmentAvailability.ATTEMPT_EXPIRED
                        else availability(it.assignment, saved))
                }
                mutableState.value = state.value.copy(starting = false,
                    opened = attempt.takeIf { it.inProgress && !expired },
                    resultAttemptId = attempt.id.takeUnless { attempt.inProgress || expired })
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (error is AppException && error.status == 409 && error.details.any { it.name == "attempt.expiresAt" }) {
                    update(item.assignment.id) { it.copy(availability = AssignmentAvailability.ATTEMPT_EXPIRED) }
                    mutableState.value = state.value.copy(starting = false, startError = null)
                    return@launch
                }
                // 409 for a request this device never completed: another device (or an old install) used the one attempt.
                val elsewhere = error.errorKind == ErrorKind.CONFLICT && stored.attemptId == null &&
                    availability(item.assignment, null) == AssignmentAvailability.OPEN
                if (elsewhere) update(item.assignment.id) { it.copy(availability = AssignmentAvailability.DONE_ELSEWHERE) }
                mutableState.value = state.value.copy(starting = false,
                    startError = if (elsewhere) DONE_ELSEWHERE_MESSAGE else errorMessage(error))
            }
        }
    }

    fun navigated() { mutableState.value = state.value.copy(opened = null, resultAttemptId = null) }

    private fun availability(assignment: Assignment, stored: StoredAttempt?): AssignmentAvailability {
        val now = nowMillis()
        // A retake started on this device but not answered yet is newer than what the list reported.
        val startedHere = stored?.attemptId != null && stored.status == "in_progress" &&
            stored.attemptId != assignment.latestAttemptId && assignment.latestAttemptStatus != "in_progress"
        val deadline = if (startedHere) stored?.expiresAt else assignment.latestAttemptExpiresAt ?:
            stored?.takeIf { it.attemptId == assignment.latestAttemptId }?.expiresAt
        return when {
            assignment.latestAttemptStatus == "expired" -> AssignmentAvailability.ATTEMPT_EXPIRED
            (assignment.latestAttemptStatus == "in_progress" || startedHere) &&
                ((!startedHere && assignment.latestAttemptTimedOut) || deadlinePassed(deadline, now)) -> AssignmentAvailability.ATTEMPT_EXPIRED
            assignment.latestAttemptStatus == "in_progress" || startedHere -> AssignmentAvailability.IN_PROGRESS
            assignment.canRetake -> AssignmentAvailability.RETAKE
            assignment.latestAttemptId != null -> AssignmentAvailability.DONE
            stored?.attemptId != null && stored.status == "in_progress" -> AssignmentAvailability.IN_PROGRESS
            stored?.attemptId != null -> AssignmentAvailability.DONE
            assignment.status != "assigned" -> AssignmentAvailability.CLOSED
            now < Instant.parse(assignment.opensAt).toEpochMilli() -> AssignmentAvailability.NOT_YET_OPEN
            now > Instant.parse(assignment.dueAt).toEpochMilli() -> AssignmentAvailability.PAST_DUE
            else -> AssignmentAvailability.OPEN
        }
    }

    private fun deadlinePassed(deadline: String?, now: Long): Boolean =
        deadline?.let { Instant.parse(it).toEpochMilli() <= now } == true

    private fun update(assignmentId: String, change: (AssignmentItem) -> AssignmentItem) {
        mutableState.value = state.value.copy(assignments = state.value.assignments.map { if (it.assignment.id == assignmentId) change(it) else it })
    }

    companion object {
        const val DONE_ELSEWHERE_MESSAGE = "Bạn đã làm bài này trên thiết bị khác hoặc trước khi cài lại ứng dụng. Mỗi bài chỉ làm một lần; kết quả chưa xem được trên máy này."
    }
}

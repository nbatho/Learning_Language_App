package com.example.languagelearning.feature.assessment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.model.AssessmentResult
import com.example.languagelearning.domain.model.Receipt
import com.example.languagelearning.domain.model.RequestReviewCommand
import com.example.languagelearning.domain.repository.AssessmentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ResultUiState(
    val attemptId: String? = null,
    /** Assessment title, when the screen that opened the result knew it. */
    val title: String? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val result: AssessmentResult? = null,
    val reason: String = "",
    val requesting: Boolean = false,
    val reviewError: String? = null,
    /** The open review request, once sent from this screen. */
    val review: Receipt? = null,
    /** One-shot: the request was accepted, show the confirmation. */
    val reviewSent: Boolean = false,
) {
    val graded: Boolean get() = result?.status == GRADED
    /** Only a final result can be reviewed, and only one request at a time. */
    val canRequestReview: Boolean get() = graded && review == null
    val reasonValid: Boolean get() = reason.trim().length in 1..REASON_MAX
}

private const val GRADED = "graded"
const val REASON_MAX = 2000

/**
 * TEST-09/13 (result as it is graded) and TEST-14/15 (asking for a review). Sections without a score are
 * waiting for a reviewer; the total and pass only exist once every section is graded, so the screen never
 * adds up the section scores itself.
 */
class ResultViewModel(private val assessments: AssessmentRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(ResultUiState())
    val state = mutableState.asStateFlow()
    private var loadJob: Job? = null
    private var reviewJob: Job? = null

    /** Shows another attempt's result; reopening the same one keeps what was typed and sent. */
    fun open(attemptId: String, title: String? = null) {
        if (state.value.attemptId == attemptId) {
            if (title != null) mutableState.value = state.value.copy(title = title)
            reload()
            return
        }
        loadJob?.cancel(); reviewJob?.cancel()
        mutableState.value = ResultUiState(attemptId = attemptId, title = title)
        reload()
    }

    fun reload() {
        val attemptId = state.value.attemptId ?: return
        if (state.value.loading) return
        mutableState.value = state.value.copy(loading = true, error = null)
        loadJob = viewModelScope.launch {
            try {
                val result = assessments.getResult(attemptId)
                if (result.attemptId != attemptId) throw IllegalStateException("Máy chủ trả kết quả của lượt khác.")
                mutableState.value = state.value.copy(loading = false, result = result)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(loading = false, error = errorMessage(error))
            }
        }
    }

    /** Background poll while a submission is pending AI grading; silent on transient failures. */
    suspend fun refreshPending(): Boolean {
        val attemptId = state.value.attemptId ?: return false
        if (state.value.loading || state.value.graded) return state.value.graded
        return try {
            val result = assessments.getResult(attemptId)
            if (result.attemptId == attemptId && state.value.attemptId == attemptId) {
                mutableState.value = state.value.copy(result = result, error = null)
            }
            result.status == GRADED
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            false
        }
    }

    fun reason(text: String) {
        mutableState.value = state.value.copy(reason = text.take(REASON_MAX), reviewError = null)
    }

    /**
     * The contract has no clientRequestId: the backend treats the same reason on an open request as a retry,
     * so a lost response is resent unchanged and returns the request already created.
     */
    fun requestReview() {
        val current = state.value
        val attemptId = current.attemptId ?: return
        if (current.requesting || !current.canRequestReview || !current.reasonValid) return
        mutableState.value = current.copy(requesting = true, reviewError = null)
        reviewJob = viewModelScope.launch {
            try {
                val receipt = assessments.requestReview(attemptId, RequestReviewCommand(current.reason.trim()))
                mutableState.value = state.value.copy(requesting = false, review = receipt, reviewSent = true)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(requesting = false, reviewError = errorMessage(error))
            }
        }
    }

    fun reviewSentHandled() { mutableState.value = state.value.copy(reviewSent = false) }
}

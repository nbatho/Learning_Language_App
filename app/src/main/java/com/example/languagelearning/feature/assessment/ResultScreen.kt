package com.example.languagelearning.feature.assessment

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.AssessmentResult
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes

private fun score(value: Double) = value.toBigDecimal().stripTrailingZeros().toPlainString()

/** TEST-09/13: one native screen for a result still being graded and a final one. */
@Composable
fun ResultRoute(actions: ScreenActions, viewModel: ResultViewModel, onRetake: ((assignmentId: String) -> Unit)? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.attemptId) { if (state.attemptId == null) actions.replace(AssessmentRoutes.AssessmentHome) }
    val result = state.result
    val retakeFor = result?.assignmentId?.takeIf { result.canRetake && onRetake != null }
    StudyScreen(footer = if (state.canRequestReview || retakeFor != null) { {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (retakeFor != null) StudyButton(stringResource(R.string.assessment_retake), { onRetake?.invoke(retakeFor) })
            if (state.canRequestReview) StudyButton(stringResource(R.string.result_request_review), { actions.navigate(AssessmentRoutes.RequestReview) },
                background = if (retakeFor != null) StudyColor.Surface else StudyColor.Primary,
                foreground = if (retakeFor != null) StudyColor.Heading else StudyColor.OnPrimary)
        }
    } } else null) {
        V2TopBar(stringResource(R.string.result_context), state.title ?: stringResource(R.string.result_title), actions.back)
        when {
            state.loading && result == null -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator(Modifier.size(20.dp)); StudyText(stringResource(R.string.result_loading), color = StudyColor.Muted)
            }
            state.error != null && result == null -> { OperationStatus(state.error, null); StudyButton(stringResource(R.string.assessment_retry), viewModel::reload) }
        }
        if (result != null) ResultBody(result, state, viewModel::reload)
    }
}

@Composable
private fun ResultBody(result: AssessmentResult, state: ResultUiState, onReload: () -> Unit) {
    StudyText(statusLabel(result.status), weight = FontWeight.ExtraBold,
        color = if (state.graded) StudyColor.SuccessInk else StudyColor.Primary)
    val total = result.totalScore
    if (total != null) {
        StudyPanel(color = StudyColor.Surface, border = StudyColor.Border) {
            StudyText(stringResource(R.string.result_total, score(total)), size = 28, lineHeight = 36, weight = FontWeight.ExtraBold)
            result.passed?.let { passed ->
                StudyText(stringResource(if (passed) R.string.result_passed else R.string.result_not_passed),
                    weight = FontWeight.Bold, color = if (passed) StudyColor.SuccessInk else StudyColor.Error)
            }
        }
    } else {
        StudyText(stringResource(if (result.scoresHidden) R.string.result_scores_hidden else R.string.result_total_pending),
            size = 13, lineHeight = 18, color = StudyColor.Muted)
    }
    StudyText(stringResource(R.string.result_sections), size = 14, weight = FontWeight.ExtraBold)
    result.sections.forEach { section ->
        StudyPanel(color = StudyColor.Surface, border = StudyColor.Border) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StudyText(skillLabel(section.skill), weight = FontWeight.Bold)
                val sectionScore = section.score
                if (sectionScore != null) StudyText(stringResource(R.string.result_section_score, score(sectionScore)), weight = FontWeight.ExtraBold)
                else StudyText(stringResource(if (result.scoresHidden) R.string.result_section_hidden else R.string.result_section_pending),
                    size = 14, color = StudyColor.Muted)
            }
        }
    }
    if (!state.graded) {
        StudyButton(stringResource(R.string.result_reload), onReload, background = StudyColor.Surface, foreground = StudyColor.Text, enabled = !state.loading)
        OperationStatus(state.error, null)
    }
    when {
        state.review != null -> StudyText(stringResource(R.string.appeal_open, reviewStatusLabel(state.review.status)), size = 13, lineHeight = 18, color = StudyColor.Muted)
        state.graded -> StudyText(stringResource(R.string.result_review_note), size = 13, lineHeight = 18, color = StudyColor.Muted)
    }
}

/** TEST-14: the reason for a review of a final result. */
@Composable
fun RequestReviewRoute(actions: ScreenActions, viewModel: ResultViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.attemptId) { if (state.attemptId == null) actions.replace(AssessmentRoutes.AssessmentHome) }
    LaunchedEffect(state.reviewSent) {
        if (state.reviewSent) { viewModel.reviewSentHandled(); actions.replace(AssessmentRoutes.ReviewRequested) }
    }
    StudyScreen(footer = {
        StudyButton(stringResource(if (state.requesting) R.string.appeal_sending else R.string.appeal_send), viewModel::requestReview,
            enabled = state.canRequestReview && state.reasonValid && !state.requesting)
    }) {
        V2TopBar(stringResource(R.string.result_context), stringResource(R.string.appeal_title), actions.back)
        StudyText(stringResource(R.string.appeal_body), size = 14, lineHeight = 20, color = StudyColor.Muted)
        StudyField(stringResource(R.string.appeal_reason), stringResource(R.string.appeal_reason_example),
            stringResource(R.string.appeal_reason_count, state.reason.length, REASON_MAX), state.reason, viewModel::reason,
            multiline = true, enabled = !state.requesting && state.canRequestReview)
        if (!state.graded) StudyText(stringResource(R.string.appeal_not_final), size = 13, lineHeight = 18, color = StudyColor.Error)
        OperationStatus(state.reviewError, null)
    }
}

/** TEST-15: the request was recorded. */
@Composable
fun ReviewRequestedRoute(actions: ScreenActions, viewModel: ResultViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.review == null) { if (state.review == null) actions.replace(AssessmentRoutes.TestResultPending) }
    val review = state.review ?: return
    StudyScreen(footer = { StudyButton(stringResource(R.string.appeal_back_to_result), { actions.replace(AssessmentRoutes.TestResultPending) }) }) {
        V2TopBar(stringResource(R.string.result_context), stringResource(R.string.appeal_sent_title), actions.back)
        StudyText(stringResource(R.string.appeal_sent_body), size = 14, lineHeight = 20)
        StudyText(stringResource(R.string.appeal_open, reviewStatusLabel(review.status)), size = 13, lineHeight = 18, color = StudyColor.Muted)
    }
}

@Composable
private fun statusLabel(status: String) = when (status) {
    "graded" -> stringResource(R.string.result_status_graded)
    "pending_review" -> stringResource(R.string.result_status_pending)
    "in_progress" -> stringResource(R.string.result_status_in_progress)
    "expired" -> stringResource(R.string.result_status_expired)
    "cancelled" -> stringResource(R.string.result_status_cancelled)
    else -> status
}

@Composable
private fun reviewStatusLabel(status: String) = when (status) {
    "pending" -> stringResource(R.string.appeal_status_pending)
    "accepted" -> stringResource(R.string.appeal_status_accepted)
    else -> status
}

@Composable
internal fun skillLabel(skill: String) = when (skill) {
    "listening" -> stringResource(R.string.assessment_skill_listening)
    "reading" -> stringResource(R.string.assessment_skill_reading)
    "writing" -> stringResource(R.string.assessment_skill_writing)
    "speaking" -> stringResource(R.string.assessment_skill_speaking)
    else -> skill
}

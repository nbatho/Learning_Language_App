package com.example.languagelearning.feature.assessment

import androidx.compose.foundation.layout.*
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
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.AssessmentSectionResult
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes
import kotlinx.coroutines.delay

private fun score(value: Double) = value.toBigDecimal().stripTrailingZeros().toPlainString()

/** TEST-09/13: one native screen for a result still being graded and a final one. */
@Composable
fun ResultRoute(actions: ScreenActions, viewModel: ResultViewModel, onRetake: ((assignmentId: String) -> Unit)? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.attemptId) { if (state.attemptId == null) actions.replace(AssessmentRoutes.AssessmentHome) }
    val result = state.result
    val retakeFor = result?.assignmentId?.takeIf { result.canRetake && onRetake != null }
    LaunchedEffect(result?.attemptId, result?.status) {
        if (result?.status != "pending_review") return@LaunchedEffect
        repeat(12) {
            delay(4_000L)
            if (viewModel.refreshPending()) return@LaunchedEffect
        }
    }
    if (result == null) {
        StudyScreen {
            V2TopBar(stringResource(R.string.result_context), state.title ?: stringResource(R.string.result_title), actions.back)
            RequestStatus(state.loading, state.error, stringResource(R.string.assessment_retry), viewModel::reload,
                loadingMessage = stringResource(R.string.result_loading))
        }
        return
    }

    val final = state.graded
    val route = if (final) AssessmentRoutes.TestResultComplete else AssessmentRoutes.TestResultPending
    val context = state.title ?: stringResource(R.string.result_context)
    val status = statusLabel(result.status)
    val total = result.totalScore
    val scored = result.sections.filter { it.score != null }
    val pending = result.sections.filter { it.score == null }
    val scoresLabel = stringResource(R.string.result_sections)
    val pendingLabel = stringResource(R.string.result_section_pending)
    val hiddenLabel = stringResource(R.string.result_section_hidden)
    val info = stringResource(if (result.scoresHidden) R.string.result_scores_hidden else R.string.result_total_pending)
    val reviewStatus = state.review?.let { stringResource(R.string.appeal_open, reviewStatusLabel(it.status)) }

    V2Screen(route, actions, V2Bindings(
        preserveGeometry = true,
        texts = mapOf(
            "296:8127" to context, "296:8129" to status,
            "296:8353" to context, "296:8355" to status,
            "I296:8356;282:4224" to (total?.let { stringResource(R.string.result_total, score(it)) }.orEmpty()),
            "I296:8356;282:4225" to when (result.passed) {
                true -> stringResource(R.string.result_passed)
                false -> stringResource(R.string.result_not_passed)
                null -> ""
            },
            "I296:8159;282:4206" to info,
        ),
        hidden = buildSet {
            add("296:8387")
            if (total == null) add("296:8356")
            if (scored.isEmpty()) add("296:8130")
            if (pending.isEmpty()) add("296:8148")
            if (result.status != "pending_review") add("296:8159")
        },
        slots = mapOf(
            "296:8130" to {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    scored.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { section ->
                                V2StatTile(score(requireNotNull(section.score)), skillLabel(section.skill),
                                    if (section.skill == "listening") "3672c.svg" else "87bd7.svg", Modifier.weight(1f))
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            },
            "296:8148" to {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssessmentScoreList(if (result.scoresHidden) scoresLabel else pendingLabel,
                        pending.map { skillLabel(it.skill) to if (result.scoresHidden) hiddenLabel else pendingLabel })
                    if (result.status == "pending_review") {
                        StudyText(stringResource(R.string.result_ai_grading_auto_refresh), size = 13, lineHeight = 18, color = StudyColor.Muted)
                    }
                }
            },
            "296:8368" to {
                val rubricSections = result.sections.filter { it.criteriaScores.isNotEmpty() || !it.feedback.isNullOrBlank() }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AssessmentScoreList(scoresLabel,
                        result.sections.map { skillLabel(it.skill) to (it.score?.let(::score) ?: pendingLabel) })
                    rubricSections.forEach { section ->
                        RubricFeedbackCard(section)
                    }
                    reviewStatus?.let { StudyText(it, size = 13, lineHeight = 18, color = StudyColor.Muted) }
                }
            },
            "Primary action" to {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (final) {
                        StudyButton(stringResource(R.string.v2_test_13_019), { actions.replace(AssessmentRoutes.AssessmentHome) })
                        if (retakeFor != null) StudyButton(stringResource(R.string.assessment_retake), {
                            onRetake?.invoke(retakeFor)
                        }, background = StudyColor.Surface, border = StudyColor.Outline)
                        if (state.canRequestReview) StudyButton(stringResource(R.string.result_request_review), {
                            actions.navigate(AssessmentRoutes.RequestReview)
                        }, background = StudyColor.Surface, border = StudyColor.Outline)
                    } else {
                        OperationStatus(state.error, null)
                        StudyButton(stringResource(R.string.result_reload), viewModel::reload, loading = state.loading)
                        if (result.status == "pending_review") StudyButton(stringResource(R.string.v2_test_09_015), {
                            actions.navigate("${AssessmentRoutes.ScoringCriteria}?rubricSource=result")
                        }, background = StudyColor.Surface, border = StudyColor.Outline)
                    }
                }
            },
        ),
    ))
}

@Composable
internal fun AssessmentScoreList(heading: String, rows: List<Pair<String, String>>) {
    StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, gap = 0, verticalPadding = 6) {
        StudyText(heading, Modifier.padding(vertical = 10.dp), size = 13, lineHeight = 18, weight = FontWeight.ExtraBold)
        rows.forEach { (label, value) ->
            androidx.compose.material3.HorizontalDivider(color = StudyColor.Border.resolve())
            Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudyText(label, Modifier.weight(1f), size = 14, lineHeight = 20)
                StudyText(value, size = 14, lineHeight = 20, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
            }
        }
    }
}

@Composable
private fun RubricFeedbackCard(section: AssessmentSectionResult) {
    val heading = stringResource(R.string.result_rubric_detail_heading, skillLabel(section.skill))
    val sourceLabel = when (section.gradedBy) {
        "ai" -> stringResource(R.string.result_graded_by_ai)
        "reviewer" -> stringResource(R.string.result_graded_by_reviewer)
        else -> null
    }
    StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, gap = 6, verticalPadding = 12) {
        StudyText(heading, size = 14, lineHeight = 20, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
        sourceLabel?.let {
            StudyText(it, size = 12, lineHeight = 16, color = StudyColor.Muted)
        }
        section.criteriaScores.forEach { criterion ->
            androidx.compose.material3.HorizontalDivider(color = StudyColor.Border.resolve())
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudyText(criterion.title, Modifier.weight(1f), size = 13, lineHeight = 18, color = StudyColor.Text)
                StudyText(
                    stringResource(R.string.result_criterion_score, criterion.score, criterion.maxScore),
                    size = 13,
                    lineHeight = 18,
                    weight = FontWeight.ExtraBold,
                    color = StudyColor.Heading,
                )
            }
        }
        section.feedback?.let { feedback ->
            androidx.compose.material3.HorizontalDivider(color = StudyColor.Border.resolve())
            StudyText(stringResource(R.string.result_feedback_heading), size = 12, lineHeight = 16, weight = FontWeight.Bold, color = StudyColor.Muted)
            StudyText(feedback, size = 14, lineHeight = 20, color = StudyColor.Text)
        }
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
    V2Screen(AssessmentRoutes.RequestReview, actions, V2Bindings(
        preserveGeometry = true,
        hidden = setOf("Chips"),
        texts = mapOf("296:8430" to stringResource(R.string.appeal_body)),
        slots = mapOf(
            "296:8440" to {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyField(stringResource(R.string.appeal_reason), stringResource(R.string.appeal_reason_example),
                        stringResource(R.string.appeal_reason_count, state.reason.length, REASON_MAX), state.reason, viewModel::reason,
                        multiline = true, enabled = !state.requesting && state.canRequestReview, fieldBorder = StudyColor.PrimaryEdge)
                    if (!state.graded) StudyText(stringResource(R.string.appeal_not_final),
                        size = 13, lineHeight = 18, color = StudyColor.Error)
                    OperationStatus(state.reviewError, null)
                }
            },
            "Primary action" to {
                StudyButton(stringResource(R.string.appeal_send), viewModel::requestReview,
                    enabled = state.canRequestReview && state.reasonValid, loading = state.requesting)
            },
        ),
    ))
}

/** TEST-15: the request was recorded. */
@Composable
fun ReviewRequestedRoute(actions: ScreenActions, viewModel: ResultViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.review == null) { if (state.review == null) actions.replace(AssessmentRoutes.TestResultPending) }
    val review = state.review ?: return
    V2Screen(AssessmentRoutes.ReviewRequested, actions, V2Bindings(
        preserveGeometry = true,
        handlers = mapOf("296:8488" to { actions.replace(AssessmentRoutes.TestResultComplete) }),
        texts = mapOf("I296:8477;282:4206" to stringResource(R.string.appeal_open, reviewStatusLabel(review.status))),
    ))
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

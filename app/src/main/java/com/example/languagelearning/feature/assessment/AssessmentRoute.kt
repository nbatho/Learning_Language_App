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
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val dateFormat = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy").withZone(ZoneId.systemDefault())
private fun local(instant: String) = dateFormat.format(Instant.parse(instant))

/** TEST-01 (assigned tests of the studied course) and TEST-02 (one assignment, start/resume/result). */
@Composable
fun AssessmentRoute(route: String, actions: ScreenActions, viewModel: AssessmentViewModel,
    userId: String?, courseId: String?, assessmentId: String?,
    onOpenAttempt: (com.example.languagelearning.domain.model.AssessmentAttempt) -> Unit = {},
    onOpenResult: (attemptId: String) -> Unit = {}) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel, route, userId, courseId) {
        if (route == AssessmentRoutes.AssessmentHome) viewModel.initialize(userId, courseId)
        viewModel.load()
    }
    LaunchedEffect(state.opened, state.resultAttemptId) {
        // Answering (TEST-03) and results (TEST-09) take over from here.
        when {
            state.opened != null -> { onOpenAttempt(requireNotNull(state.opened)); viewModel.navigated(); actions.navigate(AssessmentRoutes.TestListening) }
            state.resultAttemptId != null -> { onOpenResult(requireNotNull(state.resultAttemptId)); viewModel.navigated(); actions.navigate(AssessmentRoutes.TestResultPending) }
        }
    }
    when (route) {
        AssessmentRoutes.AssessmentHome -> {
            val scoped = state.takeIf { it.courseId == courseId } ?: AssessmentUiState(courseId = courseId, loading = true)
            val filtered = if (assessmentId == null) scoped else scoped.copy(
                assignments = scoped.assignments.filter { it.assessment.id == assessmentId },
                unassigned = scoped.unassigned.filter { it.id == assessmentId },
            )
            AssessmentListScreen(filtered, onOpen = {
                viewModel.select(it)
                actions.navigate(AssessmentRoutes.ModuleTestOverview)
            }, onRetry = { viewModel.load(force = true) }, onBack = actions.back.takeIf { assessmentId != null })
        }
        AssessmentRoutes.ModuleTestOverview -> {
            LaunchedEffect(state.selected == null, state.loaded) { if (state.loaded && state.selected == null) actions.back() }
            AssignmentOverviewScreen(state, actions, viewModel::start)
        }
    }
}

@Composable
private fun AssessmentListScreen(state: AssessmentUiState, onOpen: (String) -> Unit, onRetry: () -> Unit, onBack: (() -> Unit)?) {
    StudyScreen(gap = 12) {
        onBack?.let { com.example.languagelearning.core.ui.v2.V2BackButton(it) }
        StudyText(stringResource(R.string.assessment_list_context), size = 13, lineHeight = 18, weight = FontWeight.Bold, color = StudyColor.Muted)
        StudyText(stringResource(R.string.assessment_list_title), size = 28, lineHeight = 36, weight = FontWeight.ExtraBold)
        when {
            state.courseId == null -> StudyText(stringResource(R.string.assessment_no_course), color = StudyColor.Muted)
            state.loading && !state.loaded -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator(Modifier.size(20.dp)); StudyText(stringResource(R.string.assessment_loading), color = StudyColor.Muted)
            }
            state.error != null -> { OperationStatus(state.error, null); StudyButton(stringResource(R.string.assessment_retry), onRetry) }
            state.loaded && state.assignments.isEmpty() -> StudyText(stringResource(R.string.assessment_none_assigned), color = StudyColor.Muted)
        }
        state.assignments.forEach { item ->
            StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, onClick = { onOpen(item.assignment.id) }) {
                StudyText(availabilityLabel(item.availability), size = 12, lineHeight = 16, weight = FontWeight.ExtraBold, color = availabilityColor(item.availability))
                StudyText(item.assessment.title, weight = FontWeight.ExtraBold)
                StudyText(stringResource(R.string.assessment_card_detail, item.assessment.durationMinutes, item.assessment.sectionCount, local(item.assignment.dueAt)),
                    size = 13, lineHeight = 18, color = StudyColor.Muted)
            }
        }
        if (state.unassigned.isNotEmpty()) {
            StudyText(stringResource(R.string.assessment_unassigned_title), size = 12, lineHeight = 17, weight = FontWeight.ExtraBold, color = StudyColor.Muted)
            state.unassigned.forEach { assessment ->
                StudyText("${assessment.title} · ${stringResource(R.string.assessment_minutes, assessment.durationMinutes)}", size = 14, color = StudyColor.Muted)
            }
            StudyText(stringResource(R.string.assessment_unassigned_note), size = 12, lineHeight = 17, color = StudyColor.Muted)
        }
    }
}

@Composable
private fun AssignmentOverviewScreen(state: AssessmentUiState, actions: ScreenActions, onStart: () -> Unit) {
    val item = state.selected ?: return
    val action = when (item.availability) {
        AssignmentAvailability.OPEN -> R.string.assessment_start
        AssignmentAvailability.IN_PROGRESS -> R.string.assessment_resume
        AssignmentAvailability.DONE -> R.string.assessment_view_result
        AssignmentAvailability.RETAKE -> R.string.assessment_retake
        else -> null
    }
    StudyScreen(footer = action?.let { { StudyButton(stringResource(it), onStart, enabled = !state.starting) } }) {
        V2TopBar(stringResource(R.string.assessment_list_context), item.assessment.title, actions.back)
        StudyText(availabilityLabel(item.availability), weight = FontWeight.ExtraBold, color = availabilityColor(item.availability))
        StudyPanel(color = StudyColor.Surface, border = StudyColor.Border) {
            StudyText(stringResource(R.string.assessment_minutes, item.assessment.durationMinutes), weight = FontWeight.Bold)
            StudyText(stringResource(R.string.assessment_sections, item.assessment.sectionCount), size = 14, color = StudyColor.Muted)
            StudyText(stringResource(R.string.assessment_window, local(item.assignment.opensAt), local(item.assignment.dueAt)), size = 14, color = StudyColor.Muted)
        }
        when (item.availability) {
            AssignmentAvailability.OPEN -> StudyText(stringResource(R.string.assessment_attempt_policy, item.assignment.maxAttempts),
                size = 13, lineHeight = 18, color = StudyColor.Muted)
            AssignmentAvailability.RETAKE -> StudyText(stringResource(R.string.assessment_retake_note,
                item.assignment.attemptCount + 1, item.assignment.maxAttempts), size = 13, lineHeight = 18, color = StudyColor.Muted)
            AssignmentAvailability.IN_PROGRESS -> StudyText(stringResource(R.string.assessment_resume_note), size = 13, lineHeight = 18, color = StudyColor.Muted)
            AssignmentAvailability.DONE_ELSEWHERE -> StudyText(AssessmentViewModel.DONE_ELSEWHERE_MESSAGE, size = 13, lineHeight = 18, color = StudyColor.Muted)
            else -> Unit
        }
        StudyText(stringResource(R.string.assessment_before_title), size = 14, weight = FontWeight.ExtraBold)
        StudyText(stringResource(R.string.assessment_before_body), size = 13, lineHeight = 18, color = StudyColor.Muted)
        OperationStatus(state.startError.takeUnless { item.availability == AssignmentAvailability.DONE_ELSEWHERE }, null)
    }
}

@Composable
private fun availabilityLabel(availability: AssignmentAvailability) = stringResource(when (availability) {
    AssignmentAvailability.OPEN -> R.string.assessment_state_open
    AssignmentAvailability.IN_PROGRESS -> R.string.assessment_state_in_progress
    AssignmentAvailability.DONE, AssignmentAvailability.DONE_ELSEWHERE -> R.string.assessment_state_done
    AssignmentAvailability.RETAKE -> R.string.assessment_state_retake
    AssignmentAvailability.NOT_YET_OPEN -> R.string.assessment_state_not_yet
    AssignmentAvailability.PAST_DUE -> R.string.assessment_state_past_due
    AssignmentAvailability.CLOSED -> R.string.assessment_state_closed
})

private fun availabilityColor(availability: AssignmentAvailability) = when (availability) {
    AssignmentAvailability.OPEN, AssignmentAvailability.IN_PROGRESS, AssignmentAvailability.RETAKE -> StudyColor.Primary
    AssignmentAvailability.DONE, AssignmentAvailability.DONE_ELSEWHERE -> StudyColor.SuccessInk
    AssignmentAvailability.PAST_DUE, AssignmentAvailability.CLOSED -> StudyColor.Error
    AssignmentAvailability.NOT_YET_OPEN -> StudyColor.Muted
}

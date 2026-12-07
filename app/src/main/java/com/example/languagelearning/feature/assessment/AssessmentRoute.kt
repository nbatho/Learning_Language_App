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
import com.example.languagelearning.feature.planner.navigation.PlannerRoutes
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.text.NumberFormat
import kotlinx.coroutines.delay

private val dateFormat = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy").withZone(ZoneId.systemDefault())
private fun local(instant: String) = dateFormat.format(Instant.parse(instant))

/** TEST-01 (assigned tests of the studied course) and TEST-02 (one assignment, start/resume/result). */
@Composable
fun AssessmentRoute(route: String, actions: ScreenActions, viewModel: AssessmentViewModel,
    userId: String?, courseId: String?, assessmentId: String?,
    onOpenAttempt: (com.example.languagelearning.domain.model.AssessmentAttempt) -> Unit = {},
    onOpenResult: (attemptId: String) -> Unit = {}) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val hasActiveAttempt = state.assignments.any { it.availability == AssignmentAvailability.IN_PROGRESS }
    LaunchedEffect(viewModel, hasActiveAttempt) {
        if (hasActiveAttempt) while (true) {
            viewModel.refreshAttemptDeadlines()
            delay(1_000)
        }
    }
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
            }, onRetry = { viewModel.load(force = true) }, actions = actions, filteredFromCourse = assessmentId != null,
                onHistory = { item ->
                    viewModel.select(item.assignment.id)
                    val attempt = item.assignment.latestAttemptId ?: item.stored?.attemptId
                    if (attempt == null || item.availability in setOf(AssignmentAvailability.RETAKE, AssignmentAvailability.ATTEMPT_EXPIRED)) {
                        actions.navigate(AssessmentRoutes.ModuleTestOverview)
                    }
                    else {
                        onOpenResult(attempt)
                        actions.navigate(AssessmentRoutes.TestResultPending)
                    }
                })
        }
        AssessmentRoutes.ModuleTestOverview -> {
            LaunchedEffect(state.selected == null, state.loaded) { if (state.loaded && state.selected == null) actions.back() }
            AssignmentOverviewScreen(state, actions, viewModel::start)
        }
    }
}

@Composable
private fun AssessmentListScreen(
    state: AssessmentUiState,
    onOpen: (String) -> Unit,
    onRetry: () -> Unit,
    actions: ScreenActions,
    filteredFromCourse: Boolean,
    onHistory: (AssignmentItem) -> Unit,
) {
    val route = AssessmentRoutes.AssessmentHome
    val active = state.assignments.filter { it.availability !in finishedAssessments }
    val finished = state.assignments.filter { it.availability in finishedAssessments }
    V2Screen(route, actions, V2Bindings(
        preserveGeometry = true,
        texts = mapOf("296:7569" to stringResource(R.string.assessment_list_context)),
        hidden = setOf("296:7589", "296:7603"),
        handlers = mapOf("296:7620" to { actions.navigate(PlannerRoutes.PlannerHome) }),
        slots = buildMap {
            if (filteredFromCourse) put("Header") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    V2BackButton(actions.back)
                    V2Part(route, "Header", Modifier.fillMaxWidth(), V2Bindings(
                        texts = mapOf("296:7569" to stringResource(R.string.assessment_list_context)),
                    ))
                }
            }
            put("296:7572") {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when {
                        state.courseId == null -> StudyText(stringResource(R.string.assessment_no_course), color = StudyColor.Muted)
                        state.loading && !state.loaded -> RequestStatus(true, null, stringResource(R.string.assessment_retry), onRetry,
                            loadingMessage = stringResource(R.string.assessment_loading))
                        state.error != null -> RequestStatus(false, state.error, stringResource(R.string.assessment_retry), onRetry)
                        state.loaded && state.assignments.isEmpty() ->
                            StudyText(stringResource(R.string.assessment_none_assigned), color = StudyColor.Muted)
                    }
                    active.forEach { item ->
                        val template = if (item.assignment.kind == "periodic") "296:7572" else "296:7589"
                        V2Part(route, template, Modifier.fillMaxWidth(), V2Bindings(
                            preserveGeometry = true,
                            handlers = mapOf(template to { onOpen(item.assignment.id) }),
                            texts = mapOf(
                                "I$template;282:4223" to availabilityLabel(item.availability),
                                "I$template;282:4224" to item.assessment.title,
                                "I$template;282:4225" to stringResource(R.string.assessment_card_detail,
                                    item.assessment.durationMinutes, item.assessment.sectionCount, local(item.assignment.dueAt)),
                            ),
                        ))
                    }
                    if (state.unassigned.isNotEmpty()) {
                        StudyText(stringResource(R.string.assessment_unassigned_title), size = 14, lineHeight = 20, weight = FontWeight.ExtraBold)
                        state.unassigned.forEach { assessment ->
                            StudyText("${assessment.title} · ${stringResource(R.string.assessment_minutes, assessment.durationMinutes)}",
                                size = 14, lineHeight = 20, color = StudyColor.Muted)
                        }
                        StudyText(stringResource(R.string.assessment_unassigned_note), size = 12, lineHeight = 17, color = StudyColor.Muted)
                    }
                }
            }
            if (finished.isNotEmpty()) put("Section label") {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    StudyText(stringResource(R.string.v2_test_01_010), size = 17, weight = FontWeight.ExtraBold)
                    PeriodicScoreComparison(finished)
                    finished.forEach { item ->
                        V2Part(route, "296:7603", Modifier.fillMaxWidth(), V2Bindings(
                            preserveGeometry = true,
                            handlers = mapOf("296:7603" to { onHistory(item) }),
                            texts = mapOf(
                                "I296:7603;263:2769" to item.assessment.title,
                                "I296:7603;263:2770" to availabilityLabel(item.availability),
                            ),
                        ))
                    }
                }
            }
        },
    ))
}

@Composable
private fun PeriodicScoreComparison(history: List<AssignmentItem>) {
    val compatible = history.filter {
        it.assignment.kind == "periodic" && it.assignment.latestScore != null && it.assignment.comparisonKey != null
    }.groupBy { it.assignment.comparisonKey }.values.filter { it.size >= 2 }
    if (compatible.isEmpty()) return
    val format = remember { NumberFormat.getNumberInstance().apply { maximumFractionDigits = 2 } }
    compatible.forEach { group ->
        val latest = group.sortedByDescending { it.assignment.opensAt }.take(2)
        val change = requireNotNull(latest[0].assignment.latestScore) - requireNotNull(latest[1].assignment.latestScore)
        val delta = (if (change > 0) "+" else "") + format.format(change)
        StudyPanel(color = StudyColor.Surface, border = StudyColor.Border) {
            StudyText(stringResource(R.string.assessment_periodic_comparison), size = 16, weight = FontWeight.ExtraBold)
            latest.reversed().forEach { item ->
                StudyText(stringResource(R.string.assessment_periodic_score_line, item.assessment.title,
                    local(item.assignment.opensAt), format.format(item.assignment.latestScore)))
            }
            StudyText(stringResource(R.string.assessment_periodic_change, delta), color = StudyColor.Muted)
        }
    }
}

private val finishedAssessments = setOf(AssignmentAvailability.DONE, AssignmentAvailability.DONE_ELSEWHERE,
    AssignmentAvailability.RETAKE, AssignmentAvailability.ATTEMPT_EXPIRED)

@Composable
private fun AssignmentOverviewScreen(state: AssessmentUiState, actions: ScreenActions, onStart: () -> Unit) {
    val item = state.selected ?: return
    val action = when (item.availability) {
        AssignmentAvailability.OPEN -> R.string.v2_test_02_019
        AssignmentAvailability.IN_PROGRESS -> R.string.assessment_resume
        AssignmentAvailability.DONE -> R.string.assessment_view_result
        AssignmentAvailability.RETAKE -> R.string.assessment_retake
        else -> null
    }
    val note = when (item.availability) {
        AssignmentAvailability.OPEN -> stringResource(R.string.assessment_attempt_policy, item.assignment.maxAttempts)
        AssignmentAvailability.RETAKE -> stringResource(R.string.assessment_retake_note, item.assignment.attemptCount + 1, item.assignment.maxAttempts)
        AssignmentAvailability.IN_PROGRESS -> stringResource(R.string.assessment_resume_note)
        AssignmentAvailability.DONE_ELSEWHERE -> AssessmentViewModel.DONE_ELSEWHERE_MESSAGE
        else -> null
    }
    val duration = stringResource(R.string.assessment_minutes, item.assessment.durationMinutes)
    val availability = availabilityLabel(item.availability)
    val showSkills = item.assessment.sectionCount == 4
    V2Screen(AssessmentRoutes.ModuleTestOverview, actions, V2Bindings(
        preserveGeometry = true,
        texts = mapOf(
            "I296:7667;263:2814" to stringResource(if (showSkills) R.string.v2_test_02_001 else R.string.assessment_list_context),
            "I296:7667;263:2815" to item.assessment.title,
            "I296:7667;263:2821" to duration,
            "296:7683" to availability,
            "I296:7718;282:4206" to stringResource(R.string.result_scores_hidden),
        ),
        hidden = if (showSkills) emptySet() else setOf("296:7703", "296:7718"),
        slots = mapOf(
            "296:7684" to {
                StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, gap = 0) {
                    AssessmentFact(stringResource(R.string.assessment_overview_duration), duration)
                    androidx.compose.material3.HorizontalDivider(color = StudyColor.Border.resolve())
                    AssessmentFact(stringResource(R.string.assessment_overview_sections), item.assessment.sectionCount.toString())
                    androidx.compose.material3.HorizontalDivider(color = StudyColor.Border.resolve())
                    StudyText(stringResource(R.string.assessment_window, local(item.assignment.opensAt), local(item.assignment.dueAt)),
                        size = 14, lineHeight = 20, modifier = Modifier.padding(vertical = 12.dp))
                    note?.let { StudyText(it, size = 13, lineHeight = 18, color = StudyColor.Muted) }
                    OperationStatus(state.startError.takeUnless { item.availability == AssignmentAvailability.DONE_ELSEWHERE }, null)
                }
            },
            "Primary action" to {
                action?.let { StudyButton(stringResource(it), onStart, loading = state.starting) }
            },
        ),
    ))
}

@Composable
private fun AssessmentFact(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StudyText(label, Modifier.weight(1f), size = 14, lineHeight = 20)
        StudyText(value, size = 14, lineHeight = 20, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
    }
}
@Composable
private fun availabilityLabel(availability: AssignmentAvailability) = stringResource(when (availability) {
    AssignmentAvailability.OPEN -> R.string.assessment_state_open
    AssignmentAvailability.IN_PROGRESS -> R.string.assessment_state_in_progress
    AssignmentAvailability.ATTEMPT_EXPIRED -> R.string.assessment_state_attempt_expired
    AssignmentAvailability.DONE, AssignmentAvailability.DONE_ELSEWHERE -> R.string.assessment_state_done
    AssignmentAvailability.RETAKE -> R.string.assessment_state_retake
    AssignmentAvailability.NOT_YET_OPEN -> R.string.assessment_state_not_yet
    AssignmentAvailability.PAST_DUE -> R.string.assessment_state_past_due
    AssignmentAvailability.CLOSED -> R.string.assessment_state_closed
})

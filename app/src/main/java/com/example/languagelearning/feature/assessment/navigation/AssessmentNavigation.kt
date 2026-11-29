package com.example.languagelearning.feature.assessment.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.feature.assessment.screens.LiveScoringCriteriaScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.core.audio.VoiceRecorder
import com.example.languagelearning.feature.assessment.AssessmentRoute
import com.example.languagelearning.feature.assessment.AttemptRoute
import com.example.languagelearning.feature.assessment.AttemptViewModel
import com.example.languagelearning.feature.assessment.AssessmentViewModel
import com.example.languagelearning.feature.assessment.RequestReviewRoute
import com.example.languagelearning.feature.assessment.ResultRoute
import com.example.languagelearning.feature.assessment.ResultViewModel
import com.example.languagelearning.feature.assessment.ReviewRequestedRoute


object AssessmentRoutes {
    const val AssessmentHome = "TEST-01"
    const val ModuleTestOverview = "TEST-02"
    const val TestListening = "TEST-03"
    const val TestReading = "TEST-04"
    const val TestWriting = "TEST-05"
    const val TestSpeaking = "TEST-06"
    const val SubmitTest = "TEST-08"
    const val TestResultPending = "TEST-09"
    const val ScoringCriteria = "TEST-10"
    const val TestResultComplete = "TEST-13"
    const val RequestReview = "TEST-14"
    const val ReviewRequested = "TEST-15"
}

val assessmentScreens = listOf(
    ScreenDefinition(route = AssessmentRoutes.AssessmentHome, feature = "assessment", showBottomBar = true),
    ScreenDefinition(route = AssessmentRoutes.ModuleTestOverview, feature = "assessment", showBottomBar = false),
    ScreenDefinition(route = AssessmentRoutes.TestListening, feature = "assessment", showBottomBar = false),
    ScreenDefinition(route = AssessmentRoutes.TestResultPending, feature = "assessment", showBottomBar = false),
    ScreenDefinition(route = AssessmentRoutes.ScoringCriteria, feature = "assessment", showBottomBar = false),
    ScreenDefinition(route = AssessmentRoutes.TestResultComplete, feature = "assessment", showBottomBar = false),
    ScreenDefinition(route = AssessmentRoutes.RequestReview, feature = "assessment", showBottomBar = false),
    ScreenDefinition(route = AssessmentRoutes.ReviewRequested, feature = "assessment", showBottomBar = false),
)

/**
 * TEST-01/02 list and start real assignments, TEST-03 answers every section of the attempt, TEST-09/13 show
 * its result as it is graded and TEST-14/15 ask for a review. The other design screens of the flow (per-skill
 * TEST-04..06, upload, submit) are covered by TEST-03.
 */
fun assessmentDestinations(viewModel: AssessmentViewModel, attempt: AttemptViewModel? = null, voice: VoiceRecorder? = null,
    userId: String? = null, result: ResultViewModel? = null, courseId: String? = null) = assessmentScreens.map { screen ->
    val title = { viewModel.state.value.selected?.assessment?.title }
    when {
        screen.route == AssessmentRoutes.AssessmentHome || screen.route == AssessmentRoutes.ModuleTestOverview ->
            screen.copy(destination = { actions, arguments -> AssessmentRoute(screen.route, actions, viewModel,
                userId = userId, courseId = arguments.courseId ?: courseId, assessmentId = arguments.assessmentId,
                onOpenAttempt = { opened -> if (attempt != null && userId != null) attempt.open(userId, opened.id, opened.assignmentId) },
                onOpenResult = { attemptId -> result?.open(attemptId, title()) }) })
        screen.route == AssessmentRoutes.TestListening && attempt != null ->
            screen.copy(destination = { actions, _ -> AttemptRoute(actions, attempt, voice, userId,
                onOpenResult = { result?.open(it, title()) }) { submitted ->
                result?.open(submitted.id, title())
                // The list re-reads the stored attempt, so the assignment now shows its result instead of "resume".
                viewModel.load(force = true)
            } })
        result != null && (screen.route == AssessmentRoutes.TestResultPending || screen.route == AssessmentRoutes.TestResultComplete) ->
            screen.copy(destination = { actions, _ -> ResultRoute(actions, result, onRetake = { assignmentId ->
                // The list holds the retake flag; refresh it, then the overview starts the new attempt.
                viewModel.load(force = true)
                viewModel.select(assignmentId)
                actions.navigate(AssessmentRoutes.ModuleTestOverview)
            }) })
        result != null && screen.route == AssessmentRoutes.RequestReview ->
            screen.copy(destination = { actions, _ -> RequestReviewRoute(actions, result) })
        result != null && screen.route == AssessmentRoutes.ReviewRequested ->
            screen.copy(destination = { actions, _ -> ReviewRequestedRoute(actions, result) })
        screen.route == AssessmentRoutes.ScoringCriteria ->
            screen.copy(destination = { actions, arguments ->
                val rubrics = if (arguments.rubricSource == "result") {
                    val state = result?.state?.collectAsStateWithLifecycle()?.value
                    state?.result?.rubrics.orEmpty()
                } else {
                    val state = attempt?.state?.collectAsStateWithLifecycle()?.value
                    state?.content?.rubrics.orEmpty()
                }
                LiveScoringCriteriaScreen(rubrics, actions)
            })
        else -> screen
    }
}

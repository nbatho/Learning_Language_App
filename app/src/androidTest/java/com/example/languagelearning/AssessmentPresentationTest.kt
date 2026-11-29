package com.example.languagelearning

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.AssessmentAttemptStore
import com.example.languagelearning.domain.repository.AssessmentRepository
import com.example.languagelearning.domain.repository.MediaUploadQueue
import com.example.languagelearning.domain.repository.MediaUploadStatus
import com.example.languagelearning.domain.request.ClientRequestIds
import com.example.languagelearning.feature.assessment.AssessmentRoute
import com.example.languagelearning.feature.assessment.AssessmentViewModel
import com.example.languagelearning.feature.assessment.AttemptRoute
import com.example.languagelearning.feature.assessment.AttemptViewModel
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes
import com.example.languagelearning.feature.assessment.screens.LiveScoringCriteriaScreen
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.Flow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class AssessmentPresentationTest {
    @get:Rule val compose = createComposeRule()

    @Test fun scoringCriteriaShowsTheCurrentRubric() {
        val criterion = AssessmentCriterion("Tiêu chí của đề", "Mô tả của đề", listOf("Chưa có bài làm"))
        compose.setContent {
            StudyChineseTheme {
                LiveScoringCriteriaScreen(listOf(AssessmentRubric("writing", listOf(criterion))), ScreenActions.Preview)
            }
        }
        compose.onNodeWithText(criterion.title).assertIsDisplayed()
        compose.onNodeWithText("Xem các mức điểm").performClick()
        compose.onNodeWithText("0 điểm · Chưa có bài làm").assertIsDisplayed()
        compose.onNodeWithText("Hoàn thành nhiệm vụ · mạch lạc · từ vựng · ngữ pháp").assertDoesNotExist()
    }

    @Test fun assignedTestStartsAndFinishedTestOpensItsRealResult() {
        val viewModel = AssessmentViewModel(FakeAssessments, MemoryStore()) {
            Instant.parse("2026-10-08T00:00:00Z").toEpochMilli()
        }
        val route = mutableStateOf(AssessmentRoutes.AssessmentHome)
        var openedAttempt: String? = null
        var openedResult: String? = null
        compose.setContent {
            StudyChineseTheme {
                AssessmentRoute(route.value, ScreenActions(navigate = { route.value = it }), viewModel,
                    userId = "learner", courseId = "course", assessmentId = null,
                    onOpenAttempt = { openedAttempt = it.id }, onOpenResult = { openedResult = it })
            }
        }

        compose.waitUntil(5_000) { compose.onAllNodesWithText("Bài kiểm tra thật").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Kiểm tra & lịch sử").assertExists()
        compose.onNodeWithText("Lịch sử").assertExists()
        compose.onNodeWithText("Bài kiểm tra thật").performClick()
        compose.onNodeWithText("Bắt đầu kiểm tra").performClick()
        compose.waitUntil(5_000) { route.value == AssessmentRoutes.TestListening }
        compose.runOnIdle {
            assertEquals("active-attempt", openedAttempt)
            route.value = AssessmentRoutes.AssessmentHome
        }

        compose.onNodeWithText("Bài đã hoàn thành").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(AssessmentRoutes.TestResultPending, route.value)
            assertEquals("finished-attempt", openedResult)
        }
    }

    @Test fun anAnswerIsSavedAndSubmissionShowsActualSectionProgress() {
        val store = MemoryStore()
        val attempt = AttemptViewModel(FakeAssessments, UnusedMedia, ClientRequestIds(), store,
            nowMillis = { Instant.parse("2026-10-08T00:00:00Z").toEpochMilli() })
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val submit = context.getString(R.string.attempt_submit)
        var openedRoute: String? = null
        compose.setContent {
            StudyChineseTheme {
                AttemptRoute(ScreenActions(replace = { openedRoute = it }), attempt, voice = null, userId = "learner")
            }
        }
        compose.runOnIdle { attempt.open("learner", "active-attempt", "assignment") }
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Chào buổi sáng").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Chào buổi sáng").performClick().assertIsSelected()
        compose.waitUntil(5_000) { attempt.state.value.answers["question"]?.version == 1 }
        compose.onNodeWithText(submit).performClick()
        compose.onNodeWithText("1 / 1 đã lưu").assertExists()
        compose.onNodeWithText(submit).performClick()
        compose.waitUntil(5_000) { openedRoute == AssessmentRoutes.TestResultPending }
    }

    private object FakeAssessments : AssessmentRepository {
        private val active = Assessment("active", "course", "Bài kiểm tra thật", "module_final", 40, 4, "published")
        private val finished = Assessment("done", "course", "Bài đã hoàn thành", "periodic", 20, 1, "published")
        override suspend fun listAssignments() = listOf(
            Assignment("assignment", active.id, "2026-10-01T00:00:00Z", "2026-10-16T00:00:00Z", "assigned", "module_final"),
            Assignment("previous", finished.id, "2026-09-01T00:00:00Z", "2026-09-30T00:00:00Z", "assigned",
                latestAttemptId = "finished-attempt", latestAttemptStatus = "graded"),
        )
        override suspend fun listAssessments(courseId: String) = listOf(active, finished)
        override suspend fun getAssessment(assessmentId: String) = listOf(active, finished).first { it.id == assessmentId }
        override suspend fun startAttempt(assignmentId: String, command: StartAttemptCommand) =
            AssessmentAttempt("active-attempt", assignmentId, "in_progress", "2026-10-08T00:40:00Z", 0)
        override suspend fun getAttemptContent(attemptId: String) = AssessmentContent(attemptId, active.id,
            "2026-10-08T00:40:00Z", null, listOf(
                ContentSection("section", "reading", 10, listOf(
                    ContentItem("question", "multiple_choice", "reading", 1.0, true, "An chào thế nào?",
                        listOf(ContentOption("a", "Chào buổi sáng"), ContentOption("b", "Chào buổi tối")),
                        ContentStimulus("text", "An gặp bạn vào buổi sáng.", null), null),
                )),
            ))
        override suspend fun saveResponse(attemptId: String, itemId: String, command: SaveResponseCommand): AssessmentResponseSaved =
            AssessmentResponseSaved(attemptId, itemId, command.expectedVersion + 1, "2026-10-08T00:02:00Z")
        override suspend fun submitAttempt(attemptId: String, command: SubmitAttemptCommand): AssessmentAttempt =
            AssessmentAttempt(attemptId, "assignment", "pending_review", "2026-10-08T00:40:00Z", 1)
        override suspend fun getResult(attemptId: String): AssessmentResult = error("Result route is outside this test")
        override suspend fun requestReview(attemptId: String, command: RequestReviewCommand): Receipt =
            error("Review route is outside this test")
    }

    private object UnusedMedia : MediaUploadQueue {
        override fun enqueue(userId: String, filePath: String, durationMs: Long, purpose: MediaPurpose): String =
            error("The test has no audio response")
        override fun status(uploadId: String): Flow<MediaUploadStatus> = error("The test has no audio response")
        override fun cancel(uploadId: String) = Unit
    }

    private class MemoryStore : AssessmentAttemptStore {
        private val attempts = mutableMapOf<String, StoredAttempt>()
        override suspend fun read(userId: String, assignmentId: String) = attempts[assignmentId]
        override suspend fun write(userId: String, assignmentId: String, attempt: StoredAttempt) {
            attempts[assignmentId] = attempt
        }
    }
}

package com.example.languagelearning

import com.example.languagelearning.data.assessment.AssessmentCriterionScoreDto
import com.example.languagelearning.data.assessment.AssessmentResultDto
import com.example.languagelearning.data.assessment.AssessmentSectionResultDto
import com.example.languagelearning.data.assessment.toDomain
import com.example.languagelearning.domain.model.Assessment
import com.example.languagelearning.domain.model.AssessmentAttempt
import com.example.languagelearning.domain.model.AssessmentContent
import com.example.languagelearning.domain.model.AssessmentCriterionScore
import com.example.languagelearning.domain.model.AssessmentResponseSaved
import com.example.languagelearning.domain.model.AssessmentResult
import com.example.languagelearning.domain.model.AssessmentSectionResult
import com.example.languagelearning.domain.model.Assignment
import com.example.languagelearning.domain.model.Paged
import com.example.languagelearning.domain.model.Receipt
import com.example.languagelearning.domain.model.RequestReviewCommand
import com.example.languagelearning.domain.model.SaveResponseCommand
import com.example.languagelearning.domain.model.StartAttemptCommand
import com.example.languagelearning.domain.model.SubmitAttemptCommand
import com.example.languagelearning.domain.repository.AssessmentRepository
import com.example.languagelearning.feature.assessment.ResultViewModel
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AssessmentResultRubricTest {
    @Before fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun resultDtoMapsRubricCriteriaScoresAndFeedback() {
        val dto = AssessmentResultDto(
            attemptId = "att-1",
            assignmentId = "asg-1",
            status = "graded",
            scoresHidden = false,
            canRetake = false,
            totalScore = 82.5,
            passed = true,
            sections = listOf(
                AssessmentSectionResultDto(skill = "reading", score = 90.0),
                AssessmentSectionResultDto(
                    skill = "writing",
                    score = 75.0,
                    criteriaScores = listOf(
                        AssessmentCriterionScoreDto("Hoàn thành yêu cầu", 4, 5),
                        AssessmentCriterionScoreDto("Mạch lạc", 4, 5),
                        AssessmentCriterionScoreDto("Từ vựng", 3, 5),
                        AssessmentCriterionScoreDto("Ngữ pháp", 4, 5),
                    ),
                    feedback = "Bài viết rõ ý, cần thêm từ nối.",
                    gradedBy = "ai",
                ),
            ),
        )
        val result = dto.toDomain()
        assertEquals(82.5, result.totalScore!!, 0.001)
        assertEquals(emptyList<AssessmentCriterionScore>(), result.sections[0].criteriaScores)
        assertNull(result.sections[0].feedback)
        assertEquals(4, result.sections[1].criteriaScores.size)
        assertEquals(4, result.sections[1].criteriaScores[0].score)
        assertEquals("Bài viết rõ ý, cần thêm từ nối.", result.sections[1].feedback)
        assertEquals("ai", result.sections[1].gradedBy)
    }

    @Test
    fun refreshPendingTransitionsSilentlyFromPendingToGraded() = runTest {
        val responses = ArrayDeque<Result<AssessmentResult>>()
        responses += Result.success(
            AssessmentResult(
                attemptId = "att-1",
                assignmentId = "asg-1",
                status = "pending_review",
                scoresHidden = true,
                sections = listOf(
                    AssessmentSectionResult("writing", null),
                    AssessmentSectionResult("speaking", null),
                ),
            ),
        )
        responses += Result.failure(IOException("transient"))
        responses += Result.success(
            AssessmentResult(
                attemptId = "att-1",
                assignmentId = "asg-1",
                status = "graded",
                scoresHidden = false,
                totalScore = 80.0,
                passed = true,
                sections = listOf(
                    AssessmentSectionResult(
                        skill = "writing",
                        score = 80.0,
                        criteriaScores = listOf(AssessmentCriterionScore("Hoàn thành", 4, 5)),
                        feedback = "Rất tốt.",
                        gradedBy = "ai",
                    ),
                ),
            ),
        )

        val repo = object : AssessmentRepository {
            override suspend fun listAssignments(): List<Assignment> = emptyList()
            override suspend fun listAssessments(courseId: String): List<Assessment> = emptyList()
            override suspend fun getAssessment(assessmentId: String): Assessment = error("unused")
            override suspend fun startAttempt(assignmentId: String, command: StartAttemptCommand): AssessmentAttempt = error("unused")
            override suspend fun getAttemptContent(attemptId: String): AssessmentContent = error("unused")
            override suspend fun saveResponse(attemptId: String, itemId: String, command: SaveResponseCommand): AssessmentResponseSaved = error("unused")
            override suspend fun submitAttempt(attemptId: String, command: SubmitAttemptCommand): AssessmentAttempt = error("unused")
            override suspend fun getResult(attemptId: String): AssessmentResult = responses.removeFirst().getOrThrow()
            override suspend fun requestReview(attemptId: String, command: RequestReviewCommand): Receipt = error("unused")
        }

        val vm = ResultViewModel(repo)
        vm.open("att-1", "Cuối mô-đun 1")
        advanceUntilIdle()
        assertFalse(vm.state.value.graded)
        assertEquals("pending_review", vm.state.value.result?.status)

        // Transient error during silent poll must not wipe the screen or show error.
        assertFalse(vm.refreshPending())
        assertNull(vm.state.value.error)
        assertEquals("pending_review", vm.state.value.result?.status)

        // Next poll receives graded result with AI feedback.
        assertTrue(vm.refreshPending())
        assertTrue(vm.state.value.graded)
        assertEquals("Rất tốt.", vm.state.value.result?.sections?.first()?.feedback)
    }
}

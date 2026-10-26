package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface AssessmentRepository {
    suspend fun listAssignments(): List<Assignment>
    suspend fun listAssessments(courseId: String, limit: Int?, cursor: String?): List<Assessment>
    suspend fun getAssessment(assessmentId: String): Assessment
    suspend fun startAttempt(assignmentId: String, command: StartAttemptCommand): AssessmentAttempt
    suspend fun saveResponse(attemptId: String, itemId: String, command: SaveResponseCommand): AssessmentResponseSaved
    suspend fun submitAttempt(attemptId: String, command: SubmitAttemptCommand): AssessmentAttempt
    suspend fun getResult(attemptId: String): AssessmentResult
    suspend fun assignReviewer(attemptId: String, command: AssignReviewerCommand): Unit
    suspend fun submitRubricScore(attemptId: String, command: SubmitRubricScoreCommand): AssessmentResult
    suspend fun requestReview(attemptId: String, command: RequestReviewCommand): com.example.languagelearning.domain.model.Receipt
}

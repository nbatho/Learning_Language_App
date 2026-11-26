package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface AssessmentRepository {
    /** Assignments of the signed-in learner, any course. */
    suspend fun listAssignments(): List<Assignment>
    /** Published assessments of a course, all pages. */
    suspend fun listAssessments(courseId: String): List<Assessment>
    suspend fun getAssessment(assessmentId: String): Assessment
    /** Opens the attempt, reopens the unfinished one, or replays the one created with this clientRequestId. */
    suspend fun startAttempt(assignmentId: String, command: StartAttemptCommand): AssessmentAttempt
    /** Sections, items and saved answers of an in-progress attempt that has not timed out. */
    suspend fun getAttemptContent(attemptId: String): AssessmentContent
    /** Autosave of one item; 409 when [SaveResponseCommand.expectedVersion] is stale or time is up. */
    suspend fun saveResponse(attemptId: String, itemId: String, command: SaveResponseCommand): AssessmentResponseSaved
    suspend fun pendingResponses(attemptId: String): Map<String, SaveResponseCommand> = emptyMap()
    suspend fun submitAttempt(attemptId: String, command: SubmitAttemptCommand): AssessmentAttempt
    /** Section scores as they are graded; total and pass only when every section is. */
    suspend fun getResult(attemptId: String): AssessmentResult
    /**
     * Asks for a final result to be looked at again, within the review period. The same reason while that
     * request is open returns it again; a different one is a 409. Reviewer and rubric tools are not in the learner app.
     */
    suspend fun requestReview(attemptId: String, command: RequestReviewCommand): Receipt
}

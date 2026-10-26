package com.example.languagelearning.domain.model

data class Assessment(
    val id: String,
    val courseId: String,
    val title: String,
    val type: String,
    val durationMinutes: Int,
    val sectionCount: Int,
    val status: String,
)

data class AssessmentAttempt(
    val id: String,
    val assignmentId: String,
    val status: String,
    val expiresAt: String,
    val version: Int,
    val responses: List<AssessmentResponse>? = null,
)

data class AssessmentResponse(
    val itemId: String,
    val value: com.example.languagelearning.domain.model.AnswerValue,
)

data class AssessmentResponseSaved(
    val attemptId: String,
    val itemId: String,
    val version: Int,
    val savedAt: String,
)

data class AssessmentResult(
    val attemptId: String,
    val status: String,
    val totalScore: Double? = null,
    val passed: Boolean? = null,
    val sections: List<AssessmentSectionResult>,
)

data class AssessmentSectionResult(
    val skill: String,
    val score: Double? = null,
)

data class AssignReviewerCommand(
    val reviewerId: String,
    val sectionId: String,
)

data class Assignment(
    val id: String,
    val assessmentId: String,
    val opensAt: String,
    val dueAt: String,
    val status: String,
)

data class RequestReviewCommand(
    val reason: String,
)

data class RubricCriterionScore(
    val criterionId: String,
    val score: Int,
)

data class SaveResponseCommand(
    val value: com.example.languagelearning.domain.model.AnswerValue,
    val expectedVersion: Int,
    val clientRequestId: String,
)

data class StartAttemptCommand(
    val clientRequestId: String,
)

data class SubmitAttemptCommand(
    val clientRequestId: String,
)

data class SubmitRubricScoreCommand(
    val sectionId: String,
    val criteria: List<RubricCriterionScore>,
    val expectedVersion: Int,
    val changeReason: String? = null,
)

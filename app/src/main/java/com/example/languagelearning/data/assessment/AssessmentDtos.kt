package com.example.languagelearning.data.assessment


data class AssessmentAttemptDto(
    val id: String? = null,
    val assignmentId: String? = null,
    val status: String? = null,
    val expiresAt: String? = null,
    val version: Int? = null,
    val responses: List<AssessmentResponseDto?>? = null,
)


data class AssessmentDto(
    val id: String? = null,
    val courseId: String? = null,
    val title: String? = null,
    val type: String? = null,
    val durationMinutes: Int? = null,
    val sectionCount: Int? = null,
    val status: String? = null,
)


data class AssessmentResponseDto(
    val itemId: String? = null,
    val value: com.google.gson.JsonElement? = null,
)


data class AssessmentResponseSavedDto(
    val attemptId: String? = null,
    val itemId: String? = null,
    val version: Int? = null,
    val savedAt: String? = null,
)


data class AssessmentResultDto(
    val attemptId: String? = null,
    val status: String? = null,
    val totalScore: Double? = null,
    val passed: Boolean? = null,
    val sections: List<AssessmentSectionResultDto?>? = null,
)


data class AssessmentSectionResultDto(
    val skill: String? = null,
    val score: Double? = null,
)


data class AssignReviewerRequest(
    val reviewerId: String,
    val sectionId: String,
)


data class AssignmentDto(
    val id: String? = null,
    val assessmentId: String? = null,
    val opensAt: String? = null,
    val dueAt: String? = null,
    val status: String? = null,
)


data class RequestReviewRequest(
    val reason: String,
)


data class RubricCriterionScore(
    val criterionId: String,
    val score: Int,
)


data class SaveResponseRequest(
    val value: com.google.gson.JsonElement,
    val expectedVersion: Int,
    val clientRequestId: String,
)


data class StartAttemptRequest(
    val clientRequestId: String,
)


data class SubmitAttemptRequest(
    val clientRequestId: String,
)


data class SubmitRubricScoreRequest(
    val sectionId: String,
    val criteria: List<RubricCriterionScore?>,
    val expectedVersion: Int,
    val changeReason: String? = null,
)

package com.example.languagelearning.data.assessment

/** Response shape from the backend contract. */
data class AssessmentAttemptDto(
    val id: String? = null,
    val assignmentId: String? = null,
    val status: String? = null,
    val expiresAt: String? = null,
    val version: Int? = null,
    val responses: List<AssessmentResponseDto?>? = null,
)

/** Response shape from the backend contract. */
data class AssessmentDto(
    val id: String? = null,
    val courseId: String? = null,
    val title: String? = null,
    val type: String? = null,
    val durationMinutes: Int? = null,
    val sectionCount: Int? = null,
    val status: String? = null,
)

/** Response shape from the backend contract. */
data class AssessmentResponseDto(
    val itemId: String? = null,
    val value: com.google.gson.JsonElement? = null,
)

/** Response shape from the backend contract. */
data class AssessmentResponseSavedDto(
    val attemptId: String? = null,
    val itemId: String? = null,
    val version: Int? = null,
    val savedAt: String? = null,
)

/** Response shape from the backend contract. */
data class AssessmentResultDto(
    val attemptId: String? = null,
    val status: String? = null,
    val totalScore: Double? = null,
    val passed: Boolean? = null,
    val sections: List<AssessmentSectionResultDto?>? = null,
)

/** Response shape from the backend contract. */
data class AssessmentSectionResultDto(
    val skill: String? = null,
    val score: Double? = null,
)

/** Request shape from the backend contract. */
data class AssignReviewerRequest(
    val reviewerId: String,
    val sectionId: String,
)

/** Response shape from the backend contract. */
data class AssignmentDto(
    val id: String? = null,
    val assessmentId: String? = null,
    val opensAt: String? = null,
    val dueAt: String? = null,
    val status: String? = null,
)

/** Request shape from the backend contract. */
data class RequestReviewRequest(
    val reason: String,
)

/** Request shape from the backend contract. */
data class RubricCriterionScore(
    val criterionId: String,
    val score: Int,
)

/** Request shape from the backend contract. */
data class SaveResponseRequest(
    val value: com.google.gson.JsonElement,
    val expectedVersion: Int,
    val clientRequestId: String,
)

/** Request shape from the backend contract. */
data class StartAttemptRequest(
    val clientRequestId: String,
)

/** Request shape from the backend contract. */
data class SubmitAttemptRequest(
    val clientRequestId: String,
)

/** Request shape from the backend contract. */
data class SubmitRubricScoreRequest(
    val sectionId: String,
    val criteria: List<RubricCriterionScore?>,
    val expectedVersion: Int,
    val changeReason: String? = null,
)

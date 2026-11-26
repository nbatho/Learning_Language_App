package com.example.languagelearning.data.assessment


data class AssessmentAttemptDto(
    val id: String? = null,
    val assignmentId: String? = null,
    val status: String? = null,
    val expiresAt: String? = null,
    val version: Int? = null,
    val responses: List<AssessmentResponseDto?>? = null,
)


/** Content of an in-progress attempt; each saved [AssessmentItemDto.response] carries the version to send as expectedVersion. */
data class AssessmentContentDto(
    val attemptId: String? = null,
    val assessmentId: String? = null,
    val expiresAt: String? = null,
    val listeningMaxPlays: Int? = null,
    val sections: List<AssessmentContentSectionDto?>? = null,
)


data class AssessmentContentSectionDto(
    val id: String? = null,
    val skill: String? = null,
    val durationMinutes: Int? = null,
    val items: List<AssessmentItemDto?>? = null,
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


/** answerable=false marks item types without an answer format yet (true_false_not_given, matching, short_answer). */
data class AssessmentItemDto(
    val id: String? = null,
    val type: String? = null,
    val skill: String? = null,
    val points: Double? = null,
    val answerable: Boolean? = null,
    val prompt: String? = null,
    val options: List<AssessmentOptionDto?>? = null,
    val stimulus: AssessmentStimulusDto? = null,
    val response: AssessmentItemResponseDto? = null,
)


/** value is an option ID, an array of option IDs or text; speaking items carry mediaId instead. */
data class AssessmentItemResponseDto(
    val value: com.google.gson.JsonElement? = null,
    val mediaId: String? = null,
    val version: Int? = null,
)


data class AssessmentOptionDto(
    val id: String? = null,
    val text: String? = null,
    val pinyin: String? = null,
)


data class AssessmentResponseDto(
    val itemId: String? = null,
    val value: com.google.gson.JsonElement? = null,
    val mediaId: String? = null,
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


data class AssessmentStimulusDto(
    val type: String? = null,
    val text: String? = null,
    val mediaUrl: String? = null,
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


/** Send [value] for choice/ordering/writing items, or [mediaId] (uploaded with purpose=assessment) for speaking. */
data class SaveResponseRequest(
    val value: com.google.gson.JsonElement? = null,
    val mediaId: String? = null,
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

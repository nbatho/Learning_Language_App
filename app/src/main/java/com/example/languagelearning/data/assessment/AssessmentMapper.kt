package com.example.languagelearning.data.assessment

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun AssessmentAttemptDto.toDomain(): AssessmentAttempt = AssessmentAttempt(
    id = id.requireField("AssessmentAttempt.id"),
    assignmentId = assignmentId.requireField("AssessmentAttempt.assignmentId"),
    status = status.requireField("AssessmentAttempt.status"),
    expiresAt = expiresAt.requireField("AssessmentAttempt.expiresAt").requireInstant("AssessmentAttempt.expiresAt"),
    version = version.requireField("AssessmentAttempt.version"),
    responses = responses?.mapRequired { it.toDomain() },
)

fun AssessmentDto.toDomain(): Assessment = Assessment(
    id = id.requireField("Assessment.id"),
    courseId = courseId.requireField("Assessment.courseId"),
    title = title.requireField("Assessment.title"),
    type = type.requireField("Assessment.type"),
    durationMinutes = durationMinutes.requireField("Assessment.durationMinutes"),
    sectionCount = sectionCount.requireField("Assessment.sectionCount"),
    status = status.requireField("Assessment.status"),
)

fun AssessmentResponseDto.toDomain(): AssessmentResponse = AssessmentResponse(
    itemId = itemId.requireField("AssessmentResponse.itemId"),
    value = value?.takeUnless { it.isJsonNull }?.toAnswerValue(),
    mediaId = mediaId,
)

/** Choice items store an option ID, ordering an array of option IDs, writing the text. */
fun com.google.gson.JsonElement.toAnswerValue(): AnswerValue = when {
    isJsonArray -> AnswerValue.Options(asJsonArray.map { if (it.isJsonPrimitive && it.asJsonPrimitive.isString) it.asString else throw invalidResponse("response.value") })
    isJsonPrimitive && asJsonPrimitive.isString -> AnswerValue.Text(asString)
    else -> throw invalidResponse("response.value")
}

fun AssessmentResponseSavedDto.toDomain(): AssessmentResponseSaved = pendingIntegration("mapper:assessment.AssessmentResponseSaved")

fun AssessmentResultDto.toDomain(): AssessmentResult = pendingIntegration("mapper:assessment.AssessmentResult")

fun AssessmentSectionResultDto.toDomain(): AssessmentSectionResult = pendingIntegration("mapper:assessment.AssessmentSectionResult")

fun AssignReviewerCommand.toRequest(): AssignReviewerRequest = pendingIntegration("mapper:assessment.AssignReviewerCommand")

fun AssignmentDto.toDomain(): Assignment = Assignment(
    id = id.requireField("Assignment.id"),
    assessmentId = assessmentId.requireField("Assignment.assessmentId"),
    opensAt = opensAt.requireField("Assignment.opensAt").requireInstant("Assignment.opensAt"),
    dueAt = dueAt.requireField("Assignment.dueAt").requireInstant("Assignment.dueAt"),
    status = status.requireField("Assignment.status"),
)

fun RequestReviewCommand.toRequest(): RequestReviewRequest = pendingIntegration("mapper:assessment.RequestReviewCommand")

fun com.example.languagelearning.domain.model.RubricCriterionScore.toRequest(): com.example.languagelearning.data.assessment.RubricCriterionScore = pendingIntegration("mapper:assessment.RubricCriterionScore")

fun SaveResponseCommand.toRequest(): SaveResponseRequest = pendingIntegration("mapper:assessment.SaveResponseCommand")

fun StartAttemptCommand.toRequest(): StartAttemptRequest = StartAttemptRequest(clientRequestId = clientRequestId)

fun SubmitAttemptCommand.toRequest(): SubmitAttemptRequest = pendingIntegration("mapper:assessment.SubmitAttemptCommand")

fun SubmitRubricScoreCommand.toRequest(): SubmitRubricScoreRequest = pendingIntegration("mapper:assessment.SubmitRubricScoreCommand")

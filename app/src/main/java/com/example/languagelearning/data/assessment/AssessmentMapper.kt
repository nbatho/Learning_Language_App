package com.example.languagelearning.data.assessment

import com.example.languagelearning.core.network.*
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

fun AssessmentResponseSavedDto.toDomain(): AssessmentResponseSaved = AssessmentResponseSaved(
    attemptId = attemptId.requireField("AssessmentResponseSaved.attemptId"),
    itemId = itemId.requireField("AssessmentResponseSaved.itemId"),
    version = version.requireField("AssessmentResponseSaved.version"),
    savedAt = savedAt.requireField("AssessmentResponseSaved.savedAt").requireInstant("AssessmentResponseSaved.savedAt"),
)

fun AssessmentResultDto.toDomain(): AssessmentResult {
    val status = status.requireField("AssessmentResult.status")
    val graded = status == "graded"
    // Totals belong to a graded attempt only; anything else would show a provisional score as final.
    if (!graded && (totalScore != null || passed != null)) throw invalidResponse("AssessmentResult.totalScore")
    return AssessmentResult(
        attemptId = attemptId.requireField("AssessmentResult.attemptId"),
        status = status,
        totalScore = if (graded) totalScore.requireField("AssessmentResult.totalScore") else null,
        passed = if (graded) passed.requireField("AssessmentResult.passed") else null,
        sections = sections.requireField("AssessmentResult.sections").mapRequired { it.toDomain() },
    )
}

fun AssessmentSectionResultDto.toDomain(): AssessmentSectionResult =
    AssessmentSectionResult(skill = skill.requireField("AssessmentSectionResult.skill"), score = score)

fun AssignmentDto.toDomain(): Assignment = Assignment(
    id = id.requireField("Assignment.id"),
    assessmentId = assessmentId.requireField("Assignment.assessmentId"),
    opensAt = opensAt.requireField("Assignment.opensAt").requireInstant("Assignment.opensAt"),
    dueAt = dueAt.requireField("Assignment.dueAt").requireInstant("Assignment.dueAt"),
    status = status.requireField("Assignment.status"),
)

fun RequestReviewCommand.toRequest(): RequestReviewRequest =
    RequestReviewRequest(reason = reason.trim().also { require(it.isNotEmpty()) { "Reason must not be blank" } })

fun SaveResponseCommand.toRequest(): SaveResponseRequest {
    require((value == null) != (mediaId == null)) { "Send exactly one of value and mediaId" }
    return SaveResponseRequest(value = value?.toJson(), mediaId = mediaId, expectedVersion = expectedVersion, clientRequestId = clientRequestId)
}

/** multiple_choice: one option ID; ordering: an array of option IDs; writing: the text. */
fun AnswerValue.toJson(): com.google.gson.JsonElement = when (this) {
    is AnswerValue.Text -> com.google.gson.JsonPrimitive(text)
    is AnswerValue.Options -> com.google.gson.JsonArray().apply { optionIds.forEach(::add) }
}

fun AssessmentContentDto.toDomain(): AssessmentContent = AssessmentContent(
    attemptId = attemptId.requireField("AssessmentContent.attemptId"),
    assessmentId = assessmentId.requireField("AssessmentContent.assessmentId"),
    expiresAt = expiresAt.requireField("AssessmentContent.expiresAt").requireInstant("AssessmentContent.expiresAt"),
    listeningMaxPlays = listeningMaxPlays,
    sections = sections.requireField("AssessmentContent.sections").mapRequired { section ->
        ContentSection(
            id = section.id.requireField("section.id"),
            skill = section.skill.requireField("section.skill"),
            durationMinutes = section.durationMinutes.requireField("section.durationMinutes"),
            items = section.items.requireField("section.items").mapRequired { it.toDomain() },
        )
    },
).also { content -> if (content.items.map { it.id }.distinct().size != content.items.size) throw invalidResponse("AssessmentContent.items") }

fun AssessmentItemDto.toDomain(): ContentItem = ContentItem(
    id = id.requireField("item.id"),
    type = type.requireField("item.type"),
    skill = skill.requireField("item.skill"),
    points = points.requireField("item.points"),
    answerable = answerable.requireField("item.answerable"),
    prompt = prompt.requireField("item.prompt"),
    options = options.requireField("item.options").mapRequired { ContentOption(it.id.requireField("option.id"), it.text.requireField("option.text"), it.pinyin) },
    stimulus = stimulus?.let { ContentStimulus(it.type.requireField("stimulus.type"), it.text, it.mediaUrl) },
    response = response?.let { SavedResponse(it.value?.takeUnless { v -> v.isJsonNull }?.toAnswerValue(), it.mediaId, it.version.requireField("response.version")) },
)

fun StartAttemptCommand.toRequest(): StartAttemptRequest = StartAttemptRequest(clientRequestId = clientRequestId)

fun SubmitAttemptCommand.toRequest(): SubmitAttemptRequest = SubmitAttemptRequest(clientRequestId = clientRequestId)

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

/** Choice items store an option ID, ordering an array of option IDs, matching an object, text items the text. */
fun com.google.gson.JsonElement.toAnswerValue(): AnswerValue = when {
    isJsonArray -> AnswerValue.Options(asJsonArray.map { if (it.isJsonPrimitive && it.asJsonPrimitive.isString) it.asString else throw invalidResponse("response.value") })
    isJsonPrimitive && asJsonPrimitive.isString -> AnswerValue.Text(asString)
    isJsonObject -> AnswerValue.Pairs(asJsonObject.entrySet().associate { (prompt, option) ->
        prompt to (if (option.isJsonPrimitive && option.asJsonPrimitive.isString) option.asString else throw invalidResponse("response.value"))
    })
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
    val hidden = scoresHidden.requireField("AssessmentResult.scoresHidden")
    val sections = sections.requireField("AssessmentResult.sections").mapRequired { it.toDomain() }
    // Hidden means withheld: a score next to the flag would leak what the policy keeps back.
    if (hidden && (graded || sections.any { it.score != null })) throw invalidResponse("AssessmentResult.scoresHidden")
    return AssessmentResult(
        attemptId = attemptId.requireField("AssessmentResult.attemptId"),
        status = status,
        totalScore = if (graded) totalScore.requireField("AssessmentResult.totalScore") else null,
        passed = if (graded) passed.requireField("AssessmentResult.passed") else null,
        sections = sections,
        assignmentId = assignmentId.requireField("AssessmentResult.assignmentId"),
        scoresHidden = hidden,
        canRetake = canRetake.requireField("AssessmentResult.canRetake"),
        rubrics = rubrics?.mapRequired(AssessmentRubricDto::toDomain).orEmpty(),
    )
}

fun AssessmentSectionResultDto.toDomain(): AssessmentSectionResult = AssessmentSectionResult(
    skill = skill.requireField("AssessmentSectionResult.skill"),
    score = score,
    criteriaScores = criteriaScores?.mapRequired { item ->
        AssessmentCriterionScore(
            title = item.title.requireField("AssessmentCriterionScore.title"),
            score = item.score.requireField("AssessmentCriterionScore.score"),
            maxScore = item.maxScore ?: 5,
        )
    }.orEmpty(),
    feedback = feedback?.trim()?.takeIf { it.isNotEmpty() },
    gradedBy = gradedBy?.trim()?.takeIf { it.isNotEmpty() },
)

private fun AssessmentRubricDto.toDomain() = AssessmentRubric(
    skill.requireField("AssessmentRubric.skill"),
    criteria.requireField("AssessmentRubric.criteria").mapRequired {
        AssessmentCriterion(it.title.requireField("AssessmentCriterion.title"), it.description, it.levels?.filterNotNull().orEmpty())
    },
)

fun AssignmentDto.toDomain(): Assignment = Assignment(
    id = id.requireField("Assignment.id"),
    assessmentId = assessmentId.requireField("Assignment.assessmentId"),
    opensAt = opensAt.requireField("Assignment.opensAt").requireInstant("Assignment.opensAt"),
    dueAt = dueAt.requireField("Assignment.dueAt").requireInstant("Assignment.dueAt"),
    status = status.requireField("Assignment.status"),
    kind = kind.requireField("Assignment.kind"),
    attemptCount = attemptCount.requireField("Assignment.attemptCount"),
    maxAttempts = maxAttempts.requireField("Assignment.maxAttempts"),
    latestAttemptId = latestAttemptId,
    latestAttemptStatus = latestAttemptStatus,
    latestAttemptExpiresAt = latestAttemptExpiresAt?.requireInstant("Assignment.latestAttemptExpiresAt"),
    latestAttemptTimedOut = latestAttemptTimedOut == true,
    canRetake = canRetake.requireField("Assignment.canRetake"),
    latestScore = latestScore,
    comparisonKey = comparisonKey,
)

fun RequestReviewCommand.toRequest(): RequestReviewRequest =
    RequestReviewRequest(reason = reason.trim().also { require(it.isNotEmpty()) { "Reason must not be blank" } })

fun SaveResponseCommand.toRequest(): SaveResponseRequest {
    require((value == null) != (mediaId == null)) { "Send exactly one of value and mediaId" }
    return SaveResponseRequest(value = value?.toJson(), mediaId = mediaId, expectedVersion = expectedVersion, clientRequestId = clientRequestId)
}

/** multiple_choice, true_false_not_given: one option ID; ordering: option IDs; matching: { promptId: optionId }; text items: the text. */
fun AnswerValue.toJson(): com.google.gson.JsonElement = when (this) {
    is AnswerValue.Text -> com.google.gson.JsonPrimitive(text)
    is AnswerValue.Options -> com.google.gson.JsonArray().apply { optionIds.forEach(::add) }
    is AnswerValue.Pairs -> com.google.gson.JsonObject().apply { pairs.forEach { (prompt, option) -> addProperty(prompt, option) } }
}

fun AssessmentContentDto.toDomain(): AssessmentContent = AssessmentContent(
    attemptId = attemptId.requireField("AssessmentContent.attemptId"),
    assessmentId = assessmentId.requireField("AssessmentContent.assessmentId"),
    expiresAt = expiresAt.requireField("AssessmentContent.expiresAt").requireInstant("AssessmentContent.expiresAt"),
    listeningMaxPlays = listeningMaxPlays,
    rubrics = rubrics?.mapRequired(AssessmentRubricDto::toDomain).orEmpty(),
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
    prompts = prompts.orEmpty().mapRequired { ContentOption(it.id.requireField("prompt.id"), it.text.requireField("prompt.text"), it.pinyin) },
    stimulus = stimulus?.let { ContentStimulus(it.type.requireField("stimulus.type"), it.text, it.mediaUrl) },
    response = response?.let { SavedResponse(it.value?.takeUnless { v -> v.isJsonNull }?.toAnswerValue(), it.mediaId, it.version.requireField("response.version")) },
)

fun StartAttemptCommand.toRequest(): StartAttemptRequest = StartAttemptRequest(clientRequestId = clientRequestId)

fun SubmitAttemptCommand.toRequest(): SubmitAttemptRequest = SubmitAttemptRequest(clientRequestId = clientRequestId)

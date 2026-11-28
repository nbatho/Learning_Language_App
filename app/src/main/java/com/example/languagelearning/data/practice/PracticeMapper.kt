package com.example.languagelearning.data.practice

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.model.*

fun PracticePromptDto.toDomain(): PracticePrompt = PracticePrompt(
    id = id.requireField("PracticePrompt.id"),
    lessonId = lessonId.requireField("PracticePrompt.lessonId"),
    skill = skill.requireField("PracticePrompt.skill"),
    prompt = prompt.requireField("PracticePrompt.prompt"),
    guidance = guidance,
)

/** A page whose prompts are not all of [skill] is a broken response, not mixed content. */
fun Page<PracticePromptDto>.toPromptPage(skill: SelfPracticeSkill): PracticePromptPage {
    val prompts = items.requireField("items").mapRequired { it.toDomain() }
    if (prompts.any { it.skill != skill.code }) throw invalidResponse("PracticePrompt.skill")
    return PracticePromptPage(prompts, nextCursor?.also { if (it.isBlank()) throw invalidResponse("nextCursor") })
}

fun PracticeSessionDto.toDomain(): PracticeSession = PracticeSession(
    id = id.requireField("PracticeSession.id"),
    lessonId = lessonId.requireField("PracticeSession.lessonId"),
    contentVersion = contentVersion.requireField("PracticeSession.contentVersion"),
    status = status.requireField("PracticeSession.status"),
    exerciseIds = exerciseIds.requireField("PracticeSession.exerciseIds").mapRequired { it },
    answeredExerciseIds = answeredExerciseIds.requireField("PracticeSession.answeredExerciseIds").mapRequired { it },
    correctCount = correctCount.requireField("PracticeSession.correctCount"),
    totalCount = totalCount.requireField("PracticeSession.totalCount"),
    latestAnswerIds = latestAnswerIds.orEmpty().mapValues { it.value.requireField("PracticeSession.latestAnswerIds") },
)

fun RecordSelfPracticeCommand.toRequest(): RecordSelfPracticeRequest = RecordSelfPracticeRequest(
    promptId = promptId, skill = skill, practicedAt = practicedAt, durationSeconds = durationSeconds, clientRequestId = clientRequestId)

fun StartPracticeCommand.toRequest(): StartPracticeRequest = StartPracticeRequest(lessonId = lessonId, contentVersion = contentVersion, clientRequestId = clientRequestId)

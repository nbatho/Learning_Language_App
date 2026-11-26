package com.example.languagelearning.data.exercise

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.model.AnswerSubmission
import com.example.languagelearning.domain.model.AnswerValue
import com.example.languagelearning.domain.model.ExerciseAnswer
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive

fun AnswerResultDto.toDomain(): AnswerResult = AnswerResult(
    answerId = answerId.requireField("AnswerResult.answerId"),
    sessionId = sessionId.requireField("AnswerResult.sessionId"),
    exerciseId = exerciseId.requireField("AnswerResult.exerciseId"),
    correct = correct.requireField("AnswerResult.correct"),
    completedSentence = completedSentence,
    explanation = explanation,
    answeredCount = answeredCount.requireField("AnswerResult.answeredCount"),
    totalCount = totalCount.requireField("AnswerResult.totalCount"),
    sessionStatus = sessionStatus.requireField("AnswerResult.sessionStatus"),
)

fun AnswerValue.toJson(): JsonElement = when (this) {
    is AnswerValue.Text -> JsonPrimitive(text)
    is AnswerValue.Options -> JsonArray().apply { optionIds.forEach { add(it) } }
    is AnswerValue.Pairs -> com.google.gson.JsonObject().apply { pairs.forEach { (prompt, option) -> addProperty(prompt, option) } }
}

private fun ExerciseAnswer.value(): JsonElement = when (type) {
    "multiple_choice" -> {
        if (optionIds.size != 1) throw AppException("INVALID_ANSWER", "Chọn một đáp án.")
        JsonPrimitive(optionIds.single())
    }
    "ordering" -> JsonArray().apply { optionIds.forEach { add(it) } }
    else -> throw AppException("UNSUPPORTED_EXERCISE", "Dạng bài tập này chưa hỗ trợ trong luồng làm bài hiện tại.")
}

fun AnswerSubmission.toRequest() = SubmitAnswerRequest(
    sessionId, contentVersion, answer.value(), clientRequestId, retryOfAnswerId,
)

fun ExerciseAnswer.toSubmittedExercise() = SubmittedExercise(exerciseId, value())

fun ExerciseDto.toDomain(): Exercise = Exercise(
    id = id.requireField("Exercise.id"),
    lessonId = lessonId.requireField("Exercise.lessonId"),
    type = type.requireField("Exercise.type"),
    skill = skill.requireField("Exercise.skill"),
    prompt = prompt.requireField("Exercise.prompt"),
    options = options?.let { it.mapRequired { it.toDomain() } },
    guidance = guidance,
)

fun ExerciseOptionDto.toDomain(): ExerciseOption = ExerciseOption(
    id = id.requireField("ExerciseOption.id"),
    text = text.requireField("ExerciseOption.text"),
    pinyin = pinyin,
)

fun LessonAttemptDto.toDomain(): LessonAttempt = LessonAttempt(
    id = id.requireField("LessonAttempt.id"),
    lessonId = lessonId.requireField("LessonAttempt.lessonId"),
    correctItems = correctItems.requireField("LessonAttempt.correctItems"),
    totalItems = totalItems.requireField("LessonAttempt.totalItems"),
    score = score.requireField("LessonAttempt.score"),
    submittedAt = submittedAt.requireField("LessonAttempt.submittedAt"),
)

fun LessonSubmissionResultDto.toDomain(): LessonSubmissionResult = LessonSubmissionResult(
    attemptId = attemptId.requireField("LessonSubmissionResult.attemptId"),
    correctItems = correctItems.requireField("LessonSubmissionResult.correctItems"),
    totalItems = totalItems.requireField("LessonSubmissionResult.totalItems"),
    score = score.requireField("LessonSubmissionResult.score"),
    completedAt = completedAt.requireField("LessonSubmissionResult.completedAt"),
)

fun SubmitExerciseAnswerCommand.toRequest(): SubmitAnswerRequest = SubmitAnswerRequest(sessionId = sessionId, contentVersion = contentVersion, value = value.toJson(), clientRequestId = clientRequestId, retryOfAnswerId = retryOfAnswerId)

fun SubmitLessonCommand.toRequest(): SubmitLessonRequest = SubmitLessonRequest(contentVersion = contentVersion, clientRequestId = clientRequestId, answers = answers.map { it.toRequest() })

fun com.example.languagelearning.domain.model.SubmittedExercise.toRequest(): com.example.languagelearning.data.exercise.SubmittedExercise = com.example.languagelearning.data.exercise.SubmittedExercise(exerciseId = exerciseId, value = value.toJson())

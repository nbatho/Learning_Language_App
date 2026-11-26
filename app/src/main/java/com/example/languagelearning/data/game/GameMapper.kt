package com.example.languagelearning.data.game

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.model.*

fun GameOptionDto.toDomain(): GameOption = GameOption(id.requireField("GameOption.id"), text.requireField("GameOption.text"))

fun GameQuestionDto.toDomain(): GameQuestion = GameQuestion(
    id = id.requireField("GameQuestion.id"),
    prompt = prompt.requireField("GameQuestion.prompt"),
    options = options.requireField("GameQuestion.options").mapRequired { it.toDomain() },
    answer = answer?.let { GameAnswer(it.selectedId.requireField("answer.selectedId"), it.correct.requireField("answer.correct")) },
    correctId = correctId,
).also { q ->
    if (q.options.isEmpty() || q.options.map { it.id }.distinct().size != q.options.size) throw invalidResponse("GameQuestion.options")
    if (q.answer != null && q.options.none { it.id == q.answer.selectedId }) throw invalidResponse("GameQuestion.answer")
    if (q.correctId != null && q.options.none { it.id == q.correctId }) throw invalidResponse("GameQuestion.correctId")
}

fun GameSessionDto.toDomain(): GameSession = GameSession(
    id = id.requireField("GameSession.id"),
    mode = mode.requireField("GameSession.mode"),
    status = status.requireField("GameSession.status"),
    expiresAt = expiresAt.requireField("GameSession.expiresAt").requireInstant("GameSession.expiresAt"),
    score = score.requireField("GameSession.score"),
    questions = questions.requireField("GameSession.questions").mapRequired { it.toDomain() },
).also {
    if (it.mode !in GameMode.entries.map { mode -> mode.code }) throw invalidResponse("GameSession.mode")
    if (it.status !in setOf("in_progress", "completed", "expired")) throw invalidResponse("GameSession.status")
    if (it.score !in 0..100) throw invalidResponse("GameSession.score")
    if (it.questions.isEmpty() || it.questions.map { q -> q.id }.distinct().size != it.questions.size) throw invalidResponse("GameSession.questions")
}

fun StartSessionCommand.toRequest(): StartSessionRequest = StartSessionRequest(courseId = courseId, mode = mode, clientRequestId = clientRequestId)

fun SubmitGameAnswerCommand.toRequest(): SubmitAnswerRequest = SubmitAnswerRequest(questionId = questionId, selectedId = selectedId, clientRequestId = clientRequestId)

fun SubmitAnswerResultDto.toDomain(): SubmitAnswerResult = SubmitAnswerResult(
    questionId = questionId.requireField("SubmitAnswerResult.questionId"),
    correct = correct.requireField("SubmitAnswerResult.correct"),
    score = score.requireField("SubmitAnswerResult.score"),
    remainingQuestions = remainingQuestions.requireField("SubmitAnswerResult.remainingQuestions"),
).also { if (it.score !in 0..100 || it.remainingQuestions < 0) throw invalidResponse("SubmitAnswerResult") }

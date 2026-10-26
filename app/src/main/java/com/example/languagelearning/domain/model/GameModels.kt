package com.example.languagelearning.domain.model

data class GameOption(
    val id: String,
    val text: String,
)

data class GameQuestion(
    val id: String,
    val prompt: String,
    val options: List<GameOption>,
)

data class GameSession(
    val id: String,
    val mode: String,
    val status: String,
    val expiresAt: String,
    val score: Int,
    val questions: List<GameQuestion>,
)

data class StartSessionCommand(
    val courseId: String,
    val mode: String,
    val clientRequestId: String,
)

data class SubmitGameAnswerCommand(
    val questionId: String,
    val selectedId: String,
    val clientRequestId: String,
)

data class SubmitAnswerResult(
    val questionId: String,
    val correct: Boolean,
    val score: Int,
    val remainingQuestions: Int,
)

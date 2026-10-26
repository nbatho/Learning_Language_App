package com.example.languagelearning.data.game

/** Response shape from the backend contract. */
data class GameOptionDto(
    val id: String? = null,
    val text: String? = null,
)

/** Response shape from the backend contract. */
data class GameQuestionDto(
    val id: String? = null,
    val prompt: String? = null,
    val options: List<GameOptionDto?>? = null,
)

/** Response shape from the backend contract. */
data class GameSessionDto(
    val id: String? = null,
    val mode: String? = null,
    val status: String? = null,
    val expiresAt: String? = null,
    val score: Int? = null,
    val questions: List<GameQuestionDto?>? = null,
)

/** Request shape from the backend contract. */
data class StartSessionRequest(
    val courseId: String,
    val mode: String,
    val clientRequestId: String,
)

/** Request shape from the backend contract. */
data class SubmitAnswerRequest(
    val questionId: String,
    val selectedId: String,
    val clientRequestId: String,
)

/** Response shape from the backend contract. */
data class SubmitAnswerResultDto(
    val questionId: String? = null,
    val correct: Boolean? = null,
    val score: Int? = null,
    val remainingQuestions: Int? = null,
)

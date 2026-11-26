package com.example.languagelearning.data.game


data class GameAnswerDto(
    val selectedId: String? = null,
    val correct: Boolean? = null,
)


data class GameOptionDto(
    val id: String? = null,
    val text: String? = null,
)


/** answer holds the first accepted answer (null before that); correctId is only returned once the session is completed or expired. */
data class GameQuestionDto(
    val id: String? = null,
    val prompt: String? = null,
    val options: List<GameOptionDto?>? = null,
    val answer: GameAnswerDto? = null,
    val correctId: String? = null,
)


data class GameSessionDto(
    val id: String? = null,
    val mode: String? = null,
    val status: String? = null,
    val expiresAt: String? = null,
    val score: Int? = null,
    val questions: List<GameQuestionDto?>? = null,
)


data class StartSessionRequest(
    val courseId: String,
    val mode: String,
    val clientRequestId: String,
)


data class SubmitAnswerRequest(
    val questionId: String,
    val selectedId: String,
    val clientRequestId: String,
)


data class SubmitAnswerResultDto(
    val questionId: String? = null,
    val correct: Boolean? = null,
    val score: Int? = null,
    val remainingQuestions: Int? = null,
)

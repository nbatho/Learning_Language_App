package com.example.languagelearning.domain.model

data class GameOption(
    val id: String,
    val text: String,
)

/** The first answer the backend accepted for a question. */
data class GameAnswer(val selectedId: String, val correct: Boolean)

/** [correctId] is only known once the session is completed or expired. */
data class GameQuestion(
    val id: String,
    val prompt: String,
    val options: List<GameOption>,
    val answer: GameAnswer? = null,
    val correctId: String? = null,
)

enum class GameMode(val code: String) { MATCHING("matching"), QUIZ("quiz") }

/** status: in_progress | completed | expired. The whole session shares one deadline, [expiresAt]. */
data class GameSession(
    val id: String,
    val mode: String,
    val status: String,
    val expiresAt: String,
    val score: Int,
    val questions: List<GameQuestion>,
) {
    val open: Boolean get() = status == "in_progress"
    val answered: Int get() = questions.count { it.answer != null }
    val correct: Int get() = questions.count { it.answer?.correct == true }
}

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

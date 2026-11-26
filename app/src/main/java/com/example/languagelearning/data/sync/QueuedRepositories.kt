package com.example.languagelearning.data.sync

import com.example.languagelearning.data.assessment.*
import com.example.languagelearning.data.game.*
import com.example.languagelearning.data.practice.*
import com.example.languagelearning.data.review.*
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.*

/** Writes use the same Retrofit request bodies on the immediate path and on replay. */
internal class QueuedRepositories(
    private val writes: QueuedWrites,
    private val rawReview: DefaultReviewRepository,
    private val rawPractice: DefaultPracticeRepository,
    private val rawGame: DefaultGameRepository,
    private val rawAssessment: DefaultAssessmentRepository,
    private val accountId: () -> String?,
) {
    val review: ReviewRepository = object : ReviewRepository by rawReview {
        override suspend fun submitReview(command: SubmitReviewCommand) = writes.submit(
            queuedWrite(WriteKind.REVIEW, command.clientRequestId, command.toRequest(), command.cardId),
            send = ::sendReview,
        )
    }
    val practice: PracticeRepository = object : PracticeRepository by rawPractice {
        override suspend fun recordSelfPractice(command: RecordSelfPracticeCommand) = writes.submit(
            queuedWrite(WriteKind.SELF_PRACTICE, command.clientRequestId, command.toRequest(), command.promptId),
            send = ::sendPractice,
        )
    }
    val game: GameRepository = object : GameRepository by rawGame {
        override suspend fun submitAnswer(sessionId: String, command: SubmitGameAnswerCommand) = writes.submit(
            queuedWrite(WriteKind.GAME_ANSWER, command.clientRequestId, command.toRequest(), sessionId, command.questionId),
            send = ::sendGame,
        )
    }
    val assessment: AssessmentRepository = object : AssessmentRepository by rawAssessment {
        override suspend fun saveResponse(attemptId: String, itemId: String, command: SaveResponseCommand) = writes.submit(
            queuedWrite(WriteKind.ASSESSMENT_RESPONSE, command.clientRequestId, command.toRequest(), attemptId, itemId),
            version = AssessmentResponseSaved::version, send = ::sendAssessment,
        )

        override suspend fun pendingResponses(attemptId: String): Map<String, SaveResponseCommand> {
            val user = accountId() ?: return emptyMap()
            return writes.pending(user, WriteKind.ASSESSMENT_RESPONSE).filter { it.target[0] == attemptId }.associate { write ->
                val body = write.body(SaveResponseRequest::class.java)
                val value = body.value?.let { json ->
                    if (json.isJsonArray) AnswerValue.Options(json.asJsonArray.map { it.asString }) else AnswerValue.Text(json.asString)
                }
                write.target[1] to SaveResponseCommand(value, body.mediaId, body.expectedVersion, body.clientRequestId)
            }
        }
    }

    suspend fun deliver(write: PendingWrite): Int? = when (write.kind) {
        WriteKind.REVIEW -> { sendReview(write); null }
        WriteKind.SELF_PRACTICE -> { sendPractice(write); null }
        WriteKind.GAME_ANSWER -> { sendGame(write); null }
        WriteKind.ASSESSMENT_RESPONSE -> sendAssessment(write).version
    }

    private suspend fun sendReview(write: PendingWrite) = rawReview.sendReview(write.body(SubmitReviewRequest::class.java))
    private suspend fun sendPractice(write: PendingWrite) = rawPractice.sendSelfPractice(write.body(RecordSelfPracticeRequest::class.java))
    private suspend fun sendGame(write: PendingWrite) = rawGame.sendAnswer(write.target[0], write.body(SubmitAnswerRequest::class.java))
    private suspend fun sendAssessment(write: PendingWrite) = rawAssessment.sendResponse(write.target[0], write.target[1],
        write.body(SaveResponseRequest::class.java))
}

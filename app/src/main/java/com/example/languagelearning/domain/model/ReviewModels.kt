package com.example.languagelearning.domain.model

data class AddCardsFromTopicCommand(
    val courseId: String? = null,
)

data class AddCardsResult(
    val addedCount: Int,
    val existingCount: Int,
)

data class ReviewCard(
    val id: String,
    val lexemeId: String,
    val dueAt: String,
    val version: Int,
    val ease: Double,
    val intervalDays: Int? = null,
    /** Sent with every card the server reads; null for an unpublished word or a replayed old result. */
    val lexeme: Lexeme? = null,
) {
    val mastered: Boolean get() = (intervalDays ?: 0) >= MASTERED_DAYS

    companion object {
        /** Same threshold as the backend filter state=mastered. */
        const val MASTERED_DAYS = 21
    }
}

data class ReviewSchedule(
    val dueCount: Int,
    val nextDueAt: String? = null,
    val cards: List<ReviewCard>,
)

data class SubmitReviewCommand(
    val cardId: String,
    val rating: Int,
    val expectedVersion: Int,
    val clientRequestId: String,
    val courseId: String? = null,
)

/** Filters of GET /reviews/cards; null shows every card. */
enum class ReviewCardState(val wire: String) { DUE("due"), LEARNING("learning"), MASTERED("mastered") }

data class AddReviewCardCommand(
    val lexemeId: String,
    val courseId: String? = null,
)

data class AddReviewCardResult(
    val card: ReviewCard,
    val created: Boolean,
)

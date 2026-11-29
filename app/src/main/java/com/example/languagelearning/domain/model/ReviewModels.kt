package com.example.languagelearning.domain.model

import java.time.LocalDate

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
    val dailyCounts: List<ReviewDayCount> = emptyList(),
    val matchingCount: Int? = null,
    val savedCount: Int? = null,
)

data class ReviewDayCount(val date: String, val count: Int) {
    val localDate: LocalDate get() = LocalDate.parse(date)
}

data class ReviewFilterOption(val id: String, val title: String)

data class ReviewFilterOptions(val courses: List<ReviewFilterOption>, val topics: List<ReviewFilterOption>)

enum class ReviewFilterStatus(val wire: String) { DUE("due"), NEW("new"), ALL("all") }

data class ReviewFilter(
    val course: ReviewFilterOption? = null,
    val topic: ReviewFilterOption? = null,
    val status: ReviewFilterStatus = ReviewFilterStatus.DUE,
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

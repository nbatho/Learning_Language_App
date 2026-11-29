package com.example.languagelearning.data.review

import com.example.languagelearning.data.vocabulary.LexemeDto


data class AddCardsFromTopicRequest(
    val courseId: String? = null,
)


data class AddCardsResultDto(
    val addedCount: Int? = null,
    val existingCount: Int? = null,
)


data class ReviewCardDto(
    val id: String? = null,
    val lexemeId: String? = null,
    val dueAt: String? = null,
    val version: Int? = null,
    val ease: Double? = null,
    val intervalDays: Int? = null,
    /** The word in the learner's explanation locale; null when it is no longer published. */
    val lexeme: LexemeDto? = null,
)


data class ReviewScheduleDto(
    val dueCount: Int? = null,
    val nextDueAt: String? = null,
    val cards: List<ReviewCardDto?>? = null,
    val dailyCounts: List<ReviewDayCountDto?>? = null,
    val matchingCount: Int? = null,
    val savedCount: Int? = null,
)

data class ReviewDayCountDto(val date: String? = null, val count: Int? = null)

data class ReviewFilterOptionDto(val id: String? = null, val title: String? = null)

data class ReviewFilterOptionsDto(
    val courses: List<ReviewFilterOptionDto?>? = null,
    val topics: List<ReviewFilterOptionDto?>? = null,
)


data class SubmitReviewRequest(
    val cardId: String,
    val rating: Int,
    val expectedVersion: Int,
    val clientRequestId: String,
    val courseId: String? = null,
)


data class AddReviewCardRequest(
    val lexemeId: String,
    val courseId: String? = null,
)


data class AddReviewCardResultDto(
    val card: ReviewCardDto? = null,
    val created: Boolean? = null,
)

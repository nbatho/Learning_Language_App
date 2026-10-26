package com.example.languagelearning.data.review

/** Request shape from the backend contract. */
data class AddCardsFromTopicRequest(
    val courseId: String? = null,
)

/** Response shape from the backend contract. */
data class AddCardsResultDto(
    val addedCount: Int? = null,
    val existingCount: Int? = null,
)

/** Response shape from the backend contract. */
data class ReviewCardDto(
    val id: String? = null,
    val lexemeId: String? = null,
    val dueAt: String? = null,
    val version: Int? = null,
    val ease: Double? = null,
)

/** Response shape from the backend contract. */
data class ReviewScheduleDto(
    val dueCount: Int? = null,
    val nextDueAt: String? = null,
    val cards: List<ReviewCardDto?>? = null,
)

/** Request shape from the backend contract. */
data class SubmitReviewRequest(
    val cardId: String,
    val rating: Int,
    val expectedVersion: Int,
    val clientRequestId: String,
    val courseId: String? = null,
)

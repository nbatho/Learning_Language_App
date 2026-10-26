package com.example.languagelearning.data.review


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
)


data class ReviewScheduleDto(
    val dueCount: Int? = null,
    val nextDueAt: String? = null,
    val cards: List<ReviewCardDto?>? = null,
)


data class SubmitReviewRequest(
    val cardId: String,
    val rating: Int,
    val expectedVersion: Int,
    val clientRequestId: String,
    val courseId: String? = null,
)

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
)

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

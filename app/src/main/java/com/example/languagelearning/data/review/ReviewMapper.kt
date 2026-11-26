package com.example.languagelearning.data.review

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.vocabulary.toDomain
import com.example.languagelearning.domain.model.*

fun AddCardsFromTopicCommand.toRequest(): AddCardsFromTopicRequest = AddCardsFromTopicRequest(courseId = courseId?.trim())

fun AddCardsResultDto.toDomain(): AddCardsResult = AddCardsResult(
    addedCount = addedCount.requireField("AddCardsResult.addedCount"),
    existingCount = existingCount.requireField("AddCardsResult.existingCount"),
)

fun ReviewCardDto.toDomain(): ReviewCard = ReviewCard(
    id = id.requireField("ReviewCard.id"),
    lexemeId = lexemeId.requireField("ReviewCard.lexemeId"),
    dueAt = dueAt.requireField("ReviewCard.dueAt").requireInstant("ReviewCard.dueAt"),
    version = version.requireField("ReviewCard.version"),
    ease = ease.requireField("ReviewCard.ease"),
    intervalDays = intervalDays,
    lexeme = lexeme?.toDomain(),
)

fun ReviewScheduleDto.toDomain(): ReviewSchedule = ReviewSchedule(
    dueCount = dueCount.requireField("ReviewSchedule.dueCount"),
    nextDueAt = nextDueAt?.requireInstant("ReviewSchedule.nextDueAt"),
    cards = cards.requireField("ReviewSchedule.cards").mapRequired { it.toDomain() },
)

fun SubmitReviewCommand.toRequest(): SubmitReviewRequest = SubmitReviewRequest(
    cardId = cardId.trim(),
    rating = rating,
    expectedVersion = expectedVersion,
    clientRequestId = clientRequestId,
    courseId = courseId?.trim(),
)

fun AddReviewCardCommand.toRequest(): AddReviewCardRequest = AddReviewCardRequest(lexemeId.trim(), courseId?.trim())

fun AddReviewCardResultDto.toDomain(): AddReviewCardResult = AddReviewCardResult(
    card = card.requireField("AddReviewCardResult.card").toDomain(),
    created = created.requireField("AddReviewCardResult.created"),
)

fun Page<ReviewCardDto>.toCards(): Paged<ReviewCard> =
    Paged(items.requireField("items").mapRequired { it.toDomain() }, nextCursor?.takeIf { it.isNotBlank() })

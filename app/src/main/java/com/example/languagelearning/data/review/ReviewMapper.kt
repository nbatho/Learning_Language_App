package com.example.languagelearning.data.review

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.vocabulary.toDomain
import com.example.languagelearning.domain.model.*
import java.time.LocalDate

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
    dailyCounts = dailyCounts?.mapRequired {
        val day = runCatching { LocalDate.parse(it.date) }.getOrNull().requireField("ReviewSchedule.date")
        ReviewDayCount(day.toString(), it.count?.takeIf { count -> count >= 0 }.requireField("ReviewSchedule.count"))
    }?.let { days ->
        days.takeIf { it.size == 7 && it.zipWithNext().all { (a, b) -> a.localDate.plusDays(1) == b.localDate } }
            .requireField("ReviewSchedule.dailyCounts")
    }.orEmpty(),
    matchingCount = matchingCount,
    savedCount = savedCount,
)

fun ReviewFilterOptionsDto.toDomain() = ReviewFilterOptions(
    courses.requireField("ReviewFilterOptions.courses").mapRequired { it.toDomain() },
    topics.requireField("ReviewFilterOptions.topics").mapRequired { it.toDomain() },
)

private fun ReviewFilterOptionDto.toDomain() =
    ReviewFilterOption(id.requireField("ReviewFilterOption.id"), title.requireField("ReviewFilterOption.title"))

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

package com.example.languagelearning.data.review

import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun AddCardsFromTopicCommand.toRequest(): AddCardsFromTopicRequest = pendingIntegration("mapper:review.AddCardsFromTopicCommand")

fun AddCardsResultDto.toDomain(): AddCardsResult = pendingIntegration("mapper:review.AddCardsResult")

fun ReviewCardDto.toDomain(): ReviewCard = pendingIntegration("mapper:review.ReviewCard")

fun ReviewScheduleDto.toDomain(): ReviewSchedule = pendingIntegration("mapper:review.ReviewSchedule")

fun SubmitReviewCommand.toRequest(): SubmitReviewRequest = pendingIntegration("mapper:review.SubmitReviewCommand")

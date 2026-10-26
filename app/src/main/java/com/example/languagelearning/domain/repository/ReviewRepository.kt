package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface ReviewRepository {
    suspend fun listDueCards(languageCode: String, courseId: String?, limit: Int?): List<ReviewCard>
    suspend fun getReviewSchedule(languageCode: String, courseId: String?): ReviewSchedule
    suspend fun submitReview(command: SubmitReviewCommand): ReviewCard
    suspend fun addCardsFromTopic(topicId: String, command: AddCardsFromTopicCommand): AddCardsResult
}

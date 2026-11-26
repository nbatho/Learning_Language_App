package com.example.languagelearning.data.review

import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.ReviewRepository

/** Registered in AppContainer; methods throw API_NOT_INTEGRATED until the feature is integrated. */
class DefaultReviewRepository(
    private val api: ReviewApi,
    private val session: SessionManager,
) : ReviewRepository {
    override suspend fun listDueCards(languageCode: String, courseId: String?, limit: Int?): List<ReviewCard> =
        pendingIntegration("/api/v2/reviews/due")

    override suspend fun getReviewSchedule(languageCode: String, courseId: String?): ReviewSchedule =
        pendingIntegration("/api/v2/reviews/schedule")

    override suspend fun submitReview(command: SubmitReviewCommand): ReviewCard =
        pendingIntegration("/api/v2/reviews")

    override suspend fun addCardsFromTopic(topicId: String, command: AddCardsFromTopicCommand): AddCardsResult =
        pendingIntegration("/api/v2/reviews/topics/:topicId/cards")
}

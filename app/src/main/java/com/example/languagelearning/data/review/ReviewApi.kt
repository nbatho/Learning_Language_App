package com.example.languagelearning.data.review

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface ReviewApi {
    /** GET /api/v2/reviews/due; authenticated; scaffold only. */
    @GET("reviews/due")
    suspend fun listDueCards(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String,
        @Query("courseId") courseId: String? = null,
        @Query("limit") limit: Int? = 100
    ): ApiResponse<List<ReviewCardDto?>>

    /** GET /api/v2/reviews/schedule; authenticated; scaffold only. */
    @GET("reviews/schedule")
    suspend fun getReviewSchedule(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String,
        @Query("courseId") courseId: String? = null
    ): ApiResponse<ReviewScheduleDto>

    /** POST /api/v2/reviews; authenticated; scaffold only. */
    @POST("reviews")
    suspend fun submitReview(
        @Header("Authorization") bearer: String,
        @Body body: SubmitReviewRequest
    ): ApiResponse<ReviewCardDto>

    /** POST /api/v2/reviews/topics/:topicId/cards; authenticated; scaffold only. */
    @POST("reviews/topics/{topicId}/cards")
    suspend fun addCardsFromTopic(
        @Header("Authorization") bearer: String,
        @Path("topicId") topicId: String,
        @Body body: AddCardsFromTopicRequest
    ): ApiResponse<AddCardsResultDto>
}

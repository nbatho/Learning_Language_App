package com.example.languagelearning.data.review

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface ReviewApi {

    @GET("reviews/due")
    suspend fun listDueCards(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String,
        @Query("courseId") courseId: String? = null,
        @Query("limit") limit: Int? = 100,
        @Query("topicId") topicId: String? = null,
        @Query("state") state: String? = null
    ): ApiResponse<List<ReviewCardDto?>>


    @GET("reviews/schedule")
    suspend fun getReviewSchedule(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String,
        @Query("courseId") courseId: String? = null,
        @Query("topicId") topicId: String? = null,
        @Query("state") state: String? = null,
        @Query("summaryOnly") summaryOnly: Boolean? = null
    ): ApiResponse<ReviewScheduleDto>

    @GET("reviews/filters")
    suspend fun getFilterOptions(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String,
    ): ApiResponse<ReviewFilterOptionsDto>


    @POST("reviews")
    suspend fun submitReview(
        @Header("Authorization") bearer: String,
        @Body body: SubmitReviewRequest
    ): ApiResponse<ReviewCardDto>


    @POST("reviews/topics/{topicId}/cards")
    suspend fun addCardsFromTopic(
        @Header("Authorization") bearer: String,
        @Path("topicId") topicId: String,
        @Body body: AddCardsFromTopicRequest
    ): ApiResponse<AddCardsResultDto>


    /** Newest cards first; state is due, learning or mastered. */
    @GET("reviews/cards")
    suspend fun listCards(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String,
        @Query("courseId") courseId: String? = null,
        @Query("state") state: String? = null,
        @Query("limit") limit: Int? = 20,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<ReviewCardDto>>


    /** Adding a word that already has a card returns that card (created = false) and keeps its schedule. */
    @POST("reviews/cards")
    suspend fun addCard(
        @Header("Authorization") bearer: String,
        @Body body: AddReviewCardRequest
    ): ApiResponse<AddReviewCardResultDto>


    @DELETE("reviews/cards/{cardId}")
    suspend fun deleteCard(
        @Header("Authorization") bearer: String,
        @Path("cardId") cardId: String
    ): ApiResponse<ConfirmationDto>
}

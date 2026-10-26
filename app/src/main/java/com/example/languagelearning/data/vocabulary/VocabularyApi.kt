package com.example.languagelearning.data.vocabulary

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface VocabularyApi {
    /** GET /api/v2/vocabulary/search; authenticated; scaffold only. */
    @GET("vocabulary/search")
    suspend fun searchLexemes(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String,
        @Query("q") q: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<LexemeDto>>

    /** GET /api/v2/vocabulary/topics; authenticated; scaffold only. */
    @GET("vocabulary/topics")
    suspend fun listTopics(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String
    ): ApiResponse<List<TopicDto?>>

    /** GET /api/v2/vocabulary/topics/:topicId/lexemes; authenticated; scaffold only. */
    @GET("vocabulary/topics/{topicId}/lexemes")
    suspend fun listTopicLexemes(
        @Header("Authorization") bearer: String,
        @Path("topicId") topicId: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<LexemeDto>>

    /** GET /api/v2/vocabulary/lessons/:lessonId/lexemes; authenticated; scaffold only. */
    @GET("vocabulary/lessons/{lessonId}/lexemes")
    suspend fun listLessonLexemes(
        @Header("Authorization") bearer: String,
        @Path("lessonId") lessonId: String
    ): ApiResponse<List<LexemeDto?>>

    /** GET /api/v2/vocabulary/:lexemeId; authenticated; scaffold only. */
    @GET("vocabulary/{lexemeId}")
    suspend fun getLexeme(
        @Header("Authorization") bearer: String,
        @Path("lexemeId") lexemeId: String
    ): ApiResponse<LexemeDto>
}

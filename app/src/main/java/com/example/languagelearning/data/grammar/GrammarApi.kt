package com.example.languagelearning.data.grammar

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface GrammarApi {
    /** GET /api/v2/grammar/incorrect-exercises; authenticated; scaffold only. */
    @GET("grammar/incorrect-exercises")
    suspend fun listIncorrectGrammarExercises(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<com.example.languagelearning.data.exercise.ExerciseDto>>

    /** GET /api/v2/grammar; authenticated; scaffold only. */
    @GET("grammar")
    suspend fun listGrammarPoints(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String,
        @Query("level") level: String? = null,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<GrammarPointDto>>

    /** GET /api/v2/grammar/:grammarPointId/exercises; authenticated; scaffold only. */
    @GET("grammar/{grammarPointId}/exercises")
    suspend fun listGrammarExercises(
        @Header("Authorization") bearer: String,
        @Path("grammarPointId") grammarPointId: String
    ): ApiResponse<List<com.example.languagelearning.data.exercise.ExerciseDto?>>

    /** GET /api/v2/grammar/:grammarPointId; authenticated; scaffold only. */
    @GET("grammar/{grammarPointId}")
    suspend fun getGrammarPoint(
        @Header("Authorization") bearer: String,
        @Path("grammarPointId") grammarPointId: String
    ): ApiResponse<GrammarPointDto>
}

package com.example.languagelearning.data.handwriting

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface HandwritingApi {
    @GET("handwriting/study-content")
    suspend fun getStudyContent(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String,
    ): ApiResponse<HanziStudyContentDto>

    @GET("handwriting/guides")
    suspend fun listStrokeGuides(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<RadicalSummaryDto>>


    @GET("handwriting/guides/{character}")
    suspend fun getStrokeGuide(
        @Header("Authorization") bearer: String,
        @Path("character") character: String,
        @Query("languageCode") languageCode: String? = null
    ): ApiResponse<RadicalGuideDto>
}

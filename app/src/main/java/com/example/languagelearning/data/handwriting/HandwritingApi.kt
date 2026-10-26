package com.example.languagelearning.data.handwriting

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface HandwritingApi {
    /** GET /api/v2/handwriting/guides; authenticated; scaffold only. */
    @GET("handwriting/guides")
    suspend fun listStrokeGuides(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<RadicalSummaryDto>>

    /** GET /api/v2/handwriting/guides/:character; authenticated; scaffold only. */
    @GET("handwriting/guides/{character}")
    suspend fun getStrokeGuide(
        @Header("Authorization") bearer: String,
        @Path("character") character: String,
        @Query("languageCode") languageCode: String? = null
    ): ApiResponse<RadicalGuideDto>
}

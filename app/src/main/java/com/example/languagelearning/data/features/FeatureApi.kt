package com.example.languagelearning.data.features

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface FeatureApi {

    @GET("features/courses/{courseId}")
    suspend fun getAvailableFeatures(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<FeatureFlagsDto>
}

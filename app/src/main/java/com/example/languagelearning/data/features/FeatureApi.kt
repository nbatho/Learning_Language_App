package com.example.languagelearning.data.features

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface FeatureApi {
    /** GET /api/v2/features/courses/:courseId; authenticated; scaffold only. */
    @GET("features/courses/{courseId}")
    suspend fun getAvailableFeatures(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<FeatureFlagsDto>

    /** PATCH /api/v2/features/languages/:languageCode; roles: content_admin; scaffold only. */
    @BackendRoles("content_admin")
    @PATCH("features/languages/{languageCode}")
    suspend fun updateLanguageFeatures(
        @Header("Authorization") bearer: String,
        @Path("languageCode") languageCode: String,
        @Body body: UpdateLanguageFeaturesRequest
    ): ApiResponse<FeatureFlagsDto>

    /** PATCH /api/v2/features/courses/:courseId; roles: content_admin; scaffold only. */
    @BackendRoles("content_admin")
    @PATCH("features/courses/{courseId}")
    suspend fun updateCourseFeatures(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String,
        @Body body: UpdateCourseFeaturesRequest
    ): ApiResponse<FeatureFlagsDto>
}

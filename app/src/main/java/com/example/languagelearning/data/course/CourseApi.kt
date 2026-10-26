package com.example.languagelearning.data.course

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface CourseApi {
    /** GET /api/v2/courses/languages; authenticated. */
    @GET("courses/languages")
    suspend fun listLanguages(
        @Header("Authorization") bearer: String
    ): ApiResponse<List<LearningLanguageDto?>>

    /** GET /api/v2/courses/me/enrollments; authenticated. */
    @GET("courses/me/enrollments")
    suspend fun listEnrollments(
        @Header("Authorization") bearer: String
    ): ApiResponse<List<CourseDto?>>

    /** GET /api/v2/courses; authenticated. */
    @GET("courses")
    suspend fun listCourses(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String? = null,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<CourseDto>>

    /** GET /api/v2/courses/:courseId; authenticated. */
    @GET("courses/{courseId}")
    suspend fun getCourse(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<CourseDto>

    /** GET /api/v2/courses/:courseId/units; authenticated. */
    @GET("courses/{courseId}/units")
    suspend fun listUnits(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<List<CourseUnitDto?>>

    /** POST /api/v2/courses/:courseId/enrollments; authenticated. */
    @POST("courses/{courseId}/enrollments")
    suspend fun enrollCourse(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<EnrollmentDto>
}

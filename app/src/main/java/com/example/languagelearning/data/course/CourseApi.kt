package com.example.languagelearning.data.course

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface CourseApi {

    @GET("courses/languages")
    suspend fun listLanguages(
        @Header("Authorization") bearer: String
    ): ApiResponse<List<LearningLanguageDto?>>


    @GET("courses/me/enrollments")
    suspend fun listEnrollments(
        @Header("Authorization") bearer: String
    ): ApiResponse<List<CourseDto?>>


    @GET("courses")
    suspend fun listCourses(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String? = null,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<CourseDto>>


    @GET("courses/{courseId}")
    suspend fun getCourse(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<CourseDto>


    @GET("courses/{courseId}/units")
    suspend fun listUnits(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<List<CourseUnitDto?>>


    @POST("courses/{courseId}/enrollments")
    suspend fun enrollCourse(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<EnrollmentDto>
}

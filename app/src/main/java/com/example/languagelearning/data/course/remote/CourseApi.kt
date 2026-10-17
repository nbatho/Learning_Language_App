package com.example.languagelearning.data.course.remote

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.model.*
import retrofit2.http.*

/** Learner endpoints from courses.contract.js; the base URL already includes /api/v2/. */
interface CourseApi {
    @GET("courses/languages") suspend fun listLanguages(@Header("Authorization") bearer: String): ApiResponse<List<LearningLanguage>>
    @GET("courses") suspend fun listCourses(@Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String? = null, @Query("cursor") cursor: String? = null,
        @Query("limit") limit: Int = 100): ApiResponse<Page<Course>>
    @GET("courses/{courseId}") suspend fun getCourse(@Header("Authorization") bearer: String, @Path("courseId") courseId: String): ApiResponse<Course>
    @GET("courses/{courseId}/units") suspend fun listUnits(@Header("Authorization") bearer: String, @Path("courseId") courseId: String): ApiResponse<List<CourseUnit>>
    @POST("courses/{courseId}/enrollments") suspend fun enrollCourse(@Header("Authorization") bearer: String, @Path("courseId") courseId: String): ApiResponse<Enrollment>
    @GET("courses/me/enrollments") suspend fun listEnrollments(@Header("Authorization") bearer: String): ApiResponse<List<Course>>
}

package com.example.languagelearning.data.lesson

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface LessonApi {

    @GET("lessons")
    suspend fun listLessons(
        @Header("Authorization") bearer: String,
        @Query("courseId") courseId: String,
        @Query("unitId") unitId: String? = null,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<LessonDto>>


    @GET("lessons/{lessonId}")
    suspend fun getLesson(
        @Header("Authorization") bearer: String,
        @Path("lessonId") lessonId: String
    ): ApiResponse<LessonDto>


    @GET("lessons/{lessonId}/progress")
    suspend fun getLessonProgress(
        @Header("Authorization") bearer: String,
        @Path("lessonId") lessonId: String
    ): ApiResponse<com.example.languagelearning.data.progress.LessonProgressDto>


    @BackendRoles("content_admin")
    @POST("lessons/{lessonId}/publish")
    suspend fun publishLesson(
        @Header("Authorization") bearer: String,
        @Path("lessonId") lessonId: String,
        @Body body: PublishLessonRequest
    ): ApiResponse<LessonDto>
}

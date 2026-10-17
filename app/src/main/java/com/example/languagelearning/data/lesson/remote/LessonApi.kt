package com.example.languagelearning.data.lesson.remote

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.model.*
import retrofit2.http.*

/** Learner endpoints from lessons.contract.js. Publication is an administrator operation. */
interface LessonApi {
    @GET("lessons") suspend fun listLessons(@Header("Authorization") bearer: String,
        @Query("courseId") courseId: String, @Query("unitId") unitId: String? = null,
        @Query("cursor") cursor: String? = null, @Query("limit") limit: Int = 100): ApiResponse<Page<Lesson>>
    @GET("lessons/{lessonId}") suspend fun getLesson(@Header("Authorization") bearer: String, @Path("lessonId") lessonId: String): ApiResponse<Lesson>
    @GET("lessons/{lessonId}/progress") suspend fun getLessonProgress(@Header("Authorization") bearer: String, @Path("lessonId") lessonId: String): ApiResponse<LessonProgress>
}

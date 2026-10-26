package com.example.languagelearning.data.progress

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface ProgressApi {

    @GET("progress/courses/{courseId}")
    suspend fun getCourseProgress(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<CourseProgressDto>


    @GET("progress/lessons/{lessonId}")
    suspend fun getLessonProgress(
        @Header("Authorization") bearer: String,
        @Path("lessonId") lessonId: String
    ): ApiResponse<LessonProgressDto>


    @GET("progress/stats/weekly")
    suspend fun getWeeklyStats(
        @Header("Authorization") bearer: String,
        @Query("courseId") courseId: String? = null,
        @Query("from") from: String,
        @Query("timezone") timezone: String
    ): ApiResponse<PersonalStatsDto>


    @GET("progress/stats/monthly")
    suspend fun getMonthlyStats(
        @Header("Authorization") bearer: String,
        @Query("courseId") courseId: String? = null,
        @Query("from") from: String,
        @Query("timezone") timezone: String
    ): ApiResponse<PersonalStatsDto>


    @POST("progress/study-sessions")
    suspend fun startStudySession(
        @Header("Authorization") bearer: String,
        @Body body: StartStudySessionRequest
    ): ApiResponse<StudySessionDto>


    @POST("progress/study-sessions/{sessionId}/heartbeat")
    suspend fun heartbeatStudySession(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String,
        @Body body: HeartbeatStudySessionRequest
    ): ApiResponse<StudySessionDto>


    @POST("progress/study-sessions/{sessionId}/end")
    suspend fun endStudySession(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String
    ): ApiResponse<StudySessionDto>
}

package com.example.languagelearning.data.progress

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface ProgressApi {
    /** GET /api/v2/progress/courses/:courseId; authenticated; scaffold only. */
    @GET("progress/courses/{courseId}")
    suspend fun getCourseProgress(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<CourseProgressDto>

    /** GET /api/v2/progress/lessons/:lessonId; authenticated; scaffold only. */
    @GET("progress/lessons/{lessonId}")
    suspend fun getLessonProgress(
        @Header("Authorization") bearer: String,
        @Path("lessonId") lessonId: String
    ): ApiResponse<LessonProgressDto>

    /** GET /api/v2/progress/stats/weekly; authenticated. */
    @GET("progress/stats/weekly")
    suspend fun getWeeklyStats(
        @Header("Authorization") bearer: String,
        @Query("courseId") courseId: String? = null,
        @Query("from") from: String,
        @Query("timezone") timezone: String
    ): ApiResponse<PersonalStatsDto>

    /** GET /api/v2/progress/stats/monthly; authenticated. */
    @GET("progress/stats/monthly")
    suspend fun getMonthlyStats(
        @Header("Authorization") bearer: String,
        @Query("courseId") courseId: String? = null,
        @Query("from") from: String,
        @Query("timezone") timezone: String
    ): ApiResponse<PersonalStatsDto>

    /** POST /api/v2/progress/study-sessions; authenticated; scaffold only. */
    @POST("progress/study-sessions")
    suspend fun startStudySession(
        @Header("Authorization") bearer: String,
        @Body body: StartStudySessionRequest
    ): ApiResponse<StudySessionDto>

    /** POST /api/v2/progress/study-sessions/:sessionId/heartbeat; authenticated; scaffold only. */
    @POST("progress/study-sessions/{sessionId}/heartbeat")
    suspend fun heartbeatStudySession(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String,
        @Body body: HeartbeatStudySessionRequest
    ): ApiResponse<StudySessionDto>

    /** POST /api/v2/progress/study-sessions/:sessionId/end; authenticated; scaffold only. */
    @POST("progress/study-sessions/{sessionId}/end")
    suspend fun endStudySession(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String
    ): ApiResponse<StudySessionDto>
}

package com.example.languagelearning.data.planner

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface PlannerApi {
    /** GET /api/v2/planner/tasks; authenticated; scaffold only. */
    @GET("planner/tasks")
    suspend fun listTasks(
        @Header("Authorization") bearer: String,
        @Query("courseId") courseId: String,
        @Query("from") from: String,
        @Query("to") to: String
    ): ApiResponse<List<PlanTaskDto?>>

    /** GET /api/v2/planner/plans/:courseId; authenticated; scaffold only. */
    @GET("planner/plans/{courseId}")
    suspend fun getPlan(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<StudyPlanDto>

    /** PUT /api/v2/planner/plans/:courseId/goals; authenticated; scaffold only. */
    @PUT("planner/plans/{courseId}/goals")
    suspend fun saveGoals(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String,
        @Body body: SaveGoalsRequest
    ): ApiResponse<StudyPlanDto>

    /** PUT /api/v2/planner/plans/:courseId/availability; authenticated; scaffold only. */
    @PUT("planner/plans/{courseId}/availability")
    suspend fun updateAvailability(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String,
        @Body body: UpdateAvailabilityRequest
    ): ApiResponse<StudyPlanDto>

    /** POST /api/v2/planner/plans/:courseId/tasks/generate; authenticated; scaffold only. */
    @POST("planner/plans/{courseId}/tasks/generate")
    suspend fun generateTasks(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String,
        @Body body: GenerateTasksRequest
    ): ApiResponse<List<PlanTaskDto?>>

    /** POST /api/v2/planner/tasks/:taskId/reschedule; authenticated; scaffold only. */
    @POST("planner/tasks/{taskId}/reschedule")
    suspend fun rescheduleTask(
        @Header("Authorization") bearer: String,
        @Path("taskId") taskId: String,
        @Body body: RescheduleTaskRequest
    ): ApiResponse<PlanTaskDto>

    /** POST /api/v2/planner/plans/:courseId/pause; authenticated; scaffold only. */
    @POST("planner/plans/{courseId}/pause")
    suspend fun pausePlan(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<StudyPlanDto>

    /** POST /api/v2/planner/plans/:courseId/resume; authenticated; scaffold only. */
    @POST("planner/plans/{courseId}/resume")
    suspend fun resumePlan(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<StudyPlanDto>
}

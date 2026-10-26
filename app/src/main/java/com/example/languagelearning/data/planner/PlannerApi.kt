package com.example.languagelearning.data.planner

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface PlannerApi {

    @GET("planner/tasks")
    suspend fun listTasks(
        @Header("Authorization") bearer: String,
        @Query("courseId") courseId: String,
        @Query("from") from: String,
        @Query("to") to: String
    ): ApiResponse<List<PlanTaskDto?>>


    @GET("planner/plans/{courseId}")
    suspend fun getPlan(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<StudyPlanDto>


    @PUT("planner/plans/{courseId}/goals")
    suspend fun saveGoals(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String,
        @Body body: SaveGoalsRequest
    ): ApiResponse<StudyPlanDto>


    @PUT("planner/plans/{courseId}/availability")
    suspend fun updateAvailability(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String,
        @Body body: UpdateAvailabilityRequest
    ): ApiResponse<StudyPlanDto>


    @POST("planner/plans/{courseId}/tasks/generate")
    suspend fun generateTasks(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String,
        @Body body: GenerateTasksRequest
    ): ApiResponse<List<PlanTaskDto?>>


    @POST("planner/tasks/{taskId}/reschedule")
    suspend fun rescheduleTask(
        @Header("Authorization") bearer: String,
        @Path("taskId") taskId: String,
        @Body body: RescheduleTaskRequest
    ): ApiResponse<PlanTaskDto>


    @POST("planner/plans/{courseId}/pause")
    suspend fun pausePlan(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<StudyPlanDto>


    @POST("planner/plans/{courseId}/resume")
    suspend fun resumePlan(
        @Header("Authorization") bearer: String,
        @Path("courseId") courseId: String
    ): ApiResponse<StudyPlanDto>
}

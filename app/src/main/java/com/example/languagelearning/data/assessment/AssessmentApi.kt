package com.example.languagelearning.data.assessment

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface AssessmentApi {

    @GET("assessments/assignments/me")
    suspend fun listAssignments(
        @Header("Authorization") bearer: String
    ): ApiResponse<List<AssignmentDto?>>


    @GET("assessments")
    suspend fun listAssessments(
        @Header("Authorization") bearer: String,
        @Query("courseId") courseId: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<AssessmentDto>>


    @GET("assessments/{assessmentId}")
    suspend fun getAssessment(
        @Header("Authorization") bearer: String,
        @Path("assessmentId") assessmentId: String
    ): ApiResponse<AssessmentDto>


    @POST("assessments/assignments/{assignmentId}/attempts")
    suspend fun startAttempt(
        @Header("Authorization") bearer: String,
        @Path("assignmentId") assignmentId: String,
        @Body body: StartAttemptRequest
    ): ApiResponse<AssessmentAttemptDto>


    @GET("assessments/attempts/{attemptId}/content")
    suspend fun getAttemptContent(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String
    ): ApiResponse<AssessmentContentDto>


    @PUT("assessments/attempts/{attemptId}/responses/{itemId}")
    suspend fun saveResponse(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String,
        @Path("itemId") itemId: String,
        @Body body: SaveResponseRequest
    ): ApiResponse<AssessmentResponseSavedDto>


    @POST("assessments/attempts/{attemptId}/submit")
    suspend fun submitAttempt(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String,
        @Body body: SubmitAttemptRequest
    ): ApiResponse<AssessmentAttemptDto>


    @GET("assessments/attempts/{attemptId}/result")
    suspend fun getResult(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String
    ): ApiResponse<AssessmentResultDto>


    @BackendRoles("content_admin")
    @POST("assessments/attempts/{attemptId}/reviewer")
    suspend fun assignReviewer(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String,
        @Body body: AssignReviewerRequest
    ): ApiResponse<ConfirmationDto>


    @BackendRoles("reviewer")
    @POST("assessments/attempts/{attemptId}/rubric")
    suspend fun submitRubricScore(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String,
        @Body body: SubmitRubricScoreRequest
    ): ApiResponse<AssessmentResultDto>


    @POST("assessments/attempts/{attemptId}/review-requests")
    suspend fun requestReview(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String,
        @Body body: RequestReviewRequest
    ): ApiResponse<ReceiptDto>
}

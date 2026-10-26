package com.example.languagelearning.data.assessment

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface AssessmentApi {
    /** GET /api/v2/assessments/assignments/me; authenticated; scaffold only. */
    @GET("assessments/assignments/me")
    suspend fun listAssignments(
        @Header("Authorization") bearer: String
    ): ApiResponse<List<AssignmentDto?>>

    /** GET /api/v2/assessments; authenticated; scaffold only. */
    @GET("assessments")
    suspend fun listAssessments(
        @Header("Authorization") bearer: String,
        @Query("courseId") courseId: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<AssessmentDto>>

    /** GET /api/v2/assessments/:assessmentId; authenticated; scaffold only. */
    @GET("assessments/{assessmentId}")
    suspend fun getAssessment(
        @Header("Authorization") bearer: String,
        @Path("assessmentId") assessmentId: String
    ): ApiResponse<AssessmentDto>

    /** POST /api/v2/assessments/assignments/:assignmentId/attempts; authenticated; scaffold only. */
    @POST("assessments/assignments/{assignmentId}/attempts")
    suspend fun startAttempt(
        @Header("Authorization") bearer: String,
        @Path("assignmentId") assignmentId: String,
        @Body body: StartAttemptRequest
    ): ApiResponse<AssessmentAttemptDto>

    /** PUT /api/v2/assessments/attempts/:attemptId/responses/:itemId; authenticated; scaffold only. */
    @PUT("assessments/attempts/{attemptId}/responses/{itemId}")
    suspend fun saveResponse(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String,
        @Path("itemId") itemId: String,
        @Body body: SaveResponseRequest
    ): ApiResponse<AssessmentResponseSavedDto>

    /** POST /api/v2/assessments/attempts/:attemptId/submit; authenticated; scaffold only. */
    @POST("assessments/attempts/{attemptId}/submit")
    suspend fun submitAttempt(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String,
        @Body body: SubmitAttemptRequest
    ): ApiResponse<AssessmentAttemptDto>

    /** GET /api/v2/assessments/attempts/:attemptId/result; authenticated; scaffold only. */
    @GET("assessments/attempts/{attemptId}/result")
    suspend fun getResult(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String
    ): ApiResponse<AssessmentResultDto>

    /** POST /api/v2/assessments/attempts/:attemptId/reviewer; roles: content_admin; scaffold only. */
    @BackendRoles("content_admin")
    @POST("assessments/attempts/{attemptId}/reviewer")
    suspend fun assignReviewer(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String,
        @Body body: AssignReviewerRequest
    ): ApiResponse<ConfirmationDto>

    /** POST /api/v2/assessments/attempts/:attemptId/rubric; roles: reviewer; scaffold only. */
    @BackendRoles("reviewer")
    @POST("assessments/attempts/{attemptId}/rubric")
    suspend fun submitRubricScore(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String,
        @Body body: SubmitRubricScoreRequest
    ): ApiResponse<AssessmentResultDto>

    /** POST /api/v2/assessments/attempts/:attemptId/review-requests; authenticated; scaffold only. */
    @POST("assessments/attempts/{attemptId}/review-requests")
    suspend fun requestReview(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String,
        @Body body: RequestReviewRequest
    ): ApiResponse<ReceiptDto>
}

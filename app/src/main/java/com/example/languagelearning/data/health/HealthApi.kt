package com.example.languagelearning.data.health

import com.example.languagelearning.core.network.ApiResponse
import retrofit2.http.GET

interface HealthApi {
    /** GET /health; public; scaffold only. */
    @GET("/health")
    suspend fun live(): ApiResponse<LivenessDto>

    /** GET /health/ready; public; scaffold only. */
    @GET("/health/ready")
    suspend fun ready(): ApiResponse<ReadinessDto>
}

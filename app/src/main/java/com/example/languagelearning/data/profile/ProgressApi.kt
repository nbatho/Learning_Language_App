package com.example.languagelearning.data.profile

import com.example.languagelearning.core.network.ApiResponse
import com.example.languagelearning.domain.model.PersonalStats
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface ProgressApi {
    @GET("progress/stats/weekly")
    suspend fun weekly(@Header("Authorization") bearer: String, @Query("from") from: String,
        @Query("timezone") timezone: String): ApiResponse<PersonalStats>
    @GET("progress/stats/monthly")
    suspend fun monthly(@Header("Authorization") bearer: String, @Query("from") from: String,
        @Query("timezone") timezone: String): ApiResponse<PersonalStats>
}

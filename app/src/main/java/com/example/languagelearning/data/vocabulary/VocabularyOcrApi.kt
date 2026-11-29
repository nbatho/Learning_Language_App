package com.example.languagelearning.data.vocabulary

import com.example.languagelearning.core.network.ApiResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

data class ScanImageDto(val languageCode: String, val courseId: String?, val image: String)
data class OcrRegionDto(val text: String?)
data class OcrRecognitionDto(val text: String?, val regions: List<OcrRegionDto?>?)

interface VocabularyOcrApi {
    @POST("vocabulary/ocr")
    suspend fun scanImage(@Header("Authorization") bearer: String, @Body image: ScanImageDto): ApiResponse<OcrRecognitionDto>
}

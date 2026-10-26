package com.example.languagelearning.data.handwriting


data class CoordinateSystemDto(
    val viewBox: String? = null,
    val transform: String? = null,
)


data class RadicalGuideDto(
    val guideId: String? = null,
    val languageCode: String? = null,
    val radicalNumber: Int? = null,
    val character: String? = null,
    val symbol: String? = null,
    val strokeCount: Int? = null,
    val variants: List<String?>? = null,
    val guidance: List<String?>? = null,
    val coordinateSystem: CoordinateSystemDto? = null,
    val strokes: List<RadicalStrokeDto?>? = null,
)


data class RadicalStrokeDto(
    val order: Int? = null,
    val nextOrder: Int? = null,
    val instruction: String? = null,
    val startPoint: List<Double?>? = null,
    val endPoint: List<Double?>? = null,
    val path: String? = null,
    val median: List<List<Double?>?>? = null,
)


data class RadicalSummaryDto(
    val guideId: String? = null,
    val languageCode: String? = null,
    val radicalNumber: Int? = null,
    val character: String? = null,
    val symbol: String? = null,
    val strokeCount: Int? = null,
    val variants: List<String?>? = null,
)

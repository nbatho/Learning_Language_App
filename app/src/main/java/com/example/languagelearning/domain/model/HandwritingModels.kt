package com.example.languagelearning.domain.model

data class CoordinateSystem(
    val viewBox: String,
    val transform: String,
)

data class DrawingPoint(val x: Double, val y: Double)

data class RadicalGuide(
    val guideId: String,
    val languageCode: String,
    val radicalNumber: Int,
    val character: String,
    val symbol: String,
    val strokeCount: Int,
    val variants: List<String>,
    val guidance: List<String>,
    val coordinateSystem: CoordinateSystem,
    val strokes: List<RadicalStroke>,
)

data class RadicalStroke(
    val order: Int,
    val nextOrder: Int? = null,
    val instruction: String,
    val startPoint: com.example.languagelearning.domain.model.DrawingPoint,
    val endPoint: com.example.languagelearning.domain.model.DrawingPoint,
    val path: String,
    val median: List<com.example.languagelearning.domain.model.DrawingPoint>,
)

data class RadicalSummary(
    val guideId: String,
    val languageCode: String,
    val radicalNumber: Int,
    val character: String,
    val symbol: String,
    val strokeCount: Int,
    val variants: List<String>,
)

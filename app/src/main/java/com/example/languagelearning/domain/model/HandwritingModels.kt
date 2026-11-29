package com.example.languagelearning.domain.model

data class CoordinateSystem(
    val viewBox: String,
    val transform: String,
)

data class DrawingPoint(val x: Double, val y: Double)

data class HanziStudyContent(
    val defaultCharacter: String,
    val commonRadicals: List<CommonRadical>,
    val characters: List<HanziCharacter>,
)

data class CommonRadical(val symbol: String, val strokeCount: Int, val guide: String)

data class HanziCharacter(
    val character: String,
    val pinyin: String,
    val meaning: String,
    val tone: Int,
    val radicals: List<String>,
    val strokes: List<HanziStroke>,
)

data class HanziStroke(val outline: String, val median: List<DrawingPoint>)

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

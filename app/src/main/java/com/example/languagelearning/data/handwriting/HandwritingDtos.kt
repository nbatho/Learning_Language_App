package com.example.languagelearning.data.handwriting

data class HanziStudyContentDto(
    val defaultCharacter: String? = null,
    val commonRadicals: List<CommonRadicalDto?>? = null,
    val characters: List<HanziCharacterDto?>? = null,
)

data class CommonRadicalDto(val symbol: String? = null, val strokeCount: Int? = null, val guide: String? = null)

data class HanziCharacterDto(
    val character: String? = null,
    val pinyin: String? = null,
    val meaning: String? = null,
    val tone: Int? = null,
    val radicals: List<String?>? = null,
    val strokes: List<HanziStrokeDto?>? = null,
)

data class HanziStrokeDto(val outline: String? = null, val median: List<List<Double?>?>? = null)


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

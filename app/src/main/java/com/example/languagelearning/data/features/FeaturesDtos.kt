package com.example.languagelearning.data.features

/** Response shape from the backend contract. */
data class FeatureFlagsDto(
    val vocabulary: Boolean? = null,
    val srs: Boolean? = null,
    val grammar: Boolean? = null,
    val listening: Boolean? = null,
    val reading: Boolean? = null,
    val writing: Boolean? = null,
    val speaking: Boolean? = null,
    val pronunciation: Boolean? = null,
    val ocr: Boolean? = null,
    val assessment: Boolean? = null,
    val games: Boolean? = null,
    val planner: Boolean? = null,
)

/** Request shape from the backend contract. */
data class UpdateCourseFeaturesRequest(
    val vocabulary: Boolean? = null,
    val srs: Boolean? = null,
    val grammar: Boolean? = null,
    val listening: Boolean? = null,
    val reading: Boolean? = null,
    val writing: Boolean? = null,
    val speaking: Boolean? = null,
    val pronunciation: Boolean? = null,
    val ocr: Boolean? = null,
    val assessment: Boolean? = null,
    val games: Boolean? = null,
    val planner: Boolean? = null,
)

/** Request shape from the backend contract. */
data class UpdateLanguageFeaturesRequest(
    val vocabulary: Boolean? = null,
    val srs: Boolean? = null,
    val grammar: Boolean? = null,
    val listening: Boolean? = null,
    val reading: Boolean? = null,
    val writing: Boolean? = null,
    val speaking: Boolean? = null,
    val pronunciation: Boolean? = null,
    val ocr: Boolean? = null,
    val assessment: Boolean? = null,
    val games: Boolean? = null,
    val planner: Boolean? = null,
)

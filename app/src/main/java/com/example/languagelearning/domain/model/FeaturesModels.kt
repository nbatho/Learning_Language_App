package com.example.languagelearning.domain.model

data class FeatureFlags(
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

data class UpdateCourseFeaturesCommand(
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

data class UpdateLanguageFeaturesCommand(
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

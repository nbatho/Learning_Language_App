package com.example.languagelearning.domain.model

/** Counts and percentages supplied by the server for [from, to). */
data class PersonalStats(
    val from: String, val to: String, val timezone: String,
    val activeSeconds: Int, val completedLessons: Int, val reviewedLexemes: Int,
    val accuracy: Double?,
)

data class LearningPreferences(
    val preferredLanguage: String?, val timezone: String,
    val uiLocale: String, val explanationLocale: String,
)

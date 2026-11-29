package com.example.languagelearning.domain.model

data class OcrRecognition(val text: String, val regions: List<String>)

data class Lexeme(
    val id: String,
    val languageCode: String,
    val text: String,
    val pronunciation: String? = null,
    val pronunciationType: String? = null,
    val traditional: List<String>,
    val meanings: List<LexemeMeaning>,
    val audioUrl: String? = null,
)

data class LexemeMeaning(
    val senseIndex: Int,
    val locale: String,
    val partOfSpeech: String? = null,
    val gloss: String,
    val examples: List<String>? = null,
)

data class Topic(
    val id: String,
    val languageCode: String,
    val title: String,
)

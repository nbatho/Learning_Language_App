package com.example.languagelearning.data.vocabulary


data class LexemeDto(
    val id: String? = null,
    val languageCode: String? = null,
    val text: String? = null,
    val pronunciation: String? = null,
    val pronunciationType: String? = null,
    val traditional: List<String?>? = null,
    val meanings: List<LexemeMeaningDto?>? = null,
    val audioUrl: String? = null,
)


data class LexemeMeaningDto(
    val senseIndex: Int? = null,
    val locale: String? = null,
    val partOfSpeech: String? = null,
    val gloss: String? = null,
    val examples: List<String?>? = null,
)


data class TopicDto(
    val id: String? = null,
    val languageCode: String? = null,
    val title: String? = null,
)

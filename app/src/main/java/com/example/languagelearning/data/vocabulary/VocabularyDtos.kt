package com.example.languagelearning.data.vocabulary

/** Response shape from the backend contract. */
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

/** Response shape from the backend contract. */
data class LexemeMeaningDto(
    val senseIndex: Int? = null,
    val locale: String? = null,
    val partOfSpeech: String? = null,
    val gloss: String? = null,
    val examples: List<String?>? = null,
)

/** Response shape from the backend contract. */
data class TopicDto(
    val id: String? = null,
    val languageCode: String? = null,
    val title: String? = null,
)

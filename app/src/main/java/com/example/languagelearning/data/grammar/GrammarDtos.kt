package com.example.languagelearning.data.grammar

/** Response shape from the backend contract. */
data class GrammarPointDto(
    val id: String? = null,
    val languageCode: String? = null,
    val title: String? = null,
    val level: String? = null,
    val explanation: String? = null,
    val examples: List<String?>? = null,
)

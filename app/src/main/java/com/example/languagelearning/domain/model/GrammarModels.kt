package com.example.languagelearning.domain.model

data class GrammarPoint(
    val id: String,
    val languageCode: String,
    val title: String,
    val level: String,
    val explanation: String,
    val examples: List<String>,
)

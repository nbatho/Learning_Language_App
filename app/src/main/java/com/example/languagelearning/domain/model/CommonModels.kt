package com.example.languagelearning.domain.model

sealed interface AnswerValue {
    data class Text(val text: String) : AnswerValue
    data class Options(val optionIds: List<String>) : AnswerValue
}

data class Receipt(val id: String, val status: String)

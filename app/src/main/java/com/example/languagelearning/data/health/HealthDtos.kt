package com.example.languagelearning.data.health


data class LivenessDto(
    val status: String? = null,
)

data class ReadinessDto(
    val status: String? = null,
    val database: String? = null,
)

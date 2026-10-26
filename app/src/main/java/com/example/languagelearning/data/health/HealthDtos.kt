package com.example.languagelearning.data.health

/** Response shapes from the backend health endpoints. */
data class LivenessDto(
    val status: String? = null,
)

data class ReadinessDto(
    val status: String? = null,
    val database: String? = null,
)

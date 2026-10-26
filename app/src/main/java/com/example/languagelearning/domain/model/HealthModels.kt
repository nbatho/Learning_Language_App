package com.example.languagelearning.domain.model

data class Liveness(
    val status: String,
)

data class Readiness(
    val status: String,
    val database: String,
)

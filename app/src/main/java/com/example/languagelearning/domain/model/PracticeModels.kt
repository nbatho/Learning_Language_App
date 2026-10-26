package com.example.languagelearning.domain.model

data class PracticePrompt(
    val id: String,
    val lessonId: String,
    val skill: String,
    val prompt: String,
    val guidance: String? = null,
)

data class PracticeSession(val id: String, val lessonId: String, val contentVersion: Int, val status: String,
    val exerciseIds: List<String>, val answeredExerciseIds: List<String>, val correctCount: Int, val totalCount: Int)

data class RecordSelfPracticeCommand(
    val promptId: String,
    val skill: String,
    val practicedAt: String,
    val durationSeconds: Int,
    val clientRequestId: String,
)

data class StartPracticeCommand(
    val lessonId: String,
    val contentVersion: Int,
    val clientRequestId: String,
)

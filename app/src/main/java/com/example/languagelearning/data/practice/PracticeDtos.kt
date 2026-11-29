package com.example.languagelearning.data.practice


data class PracticePromptDto(
    val id: String? = null,
    val lessonId: String? = null,
    val skill: String? = null,
    val prompt: String? = null,
    val guidance: String? = null,
)


data class PracticeSessionDto(
    val id: String? = null,
    val lessonId: String? = null,
    val contentVersion: Int? = null,
    val status: String? = null,
    val exerciseIds: List<String?>? = null,
    val answeredExerciseIds: List<String?>? = null,
    val correctCount: Int? = null,
    val totalCount: Int? = null,
    val latestAnswerIds: Map<String, String?>? = null,
)


data class RecordSelfPracticeRequest(
    val promptId: String,
    val skill: String,
    val practicedAt: String,
    val durationSeconds: Int,
    val clientRequestId: String,
)


data class StartPracticeRequest(
    val lessonId: String,
    val contentVersion: Int,
    val clientRequestId: String,
)

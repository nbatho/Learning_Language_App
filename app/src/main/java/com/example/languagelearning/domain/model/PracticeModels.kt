package com.example.languagelearning.domain.model

data class PracticePrompt(
    val id: String,
    val lessonId: String,
    val skill: String,
    val prompt: String,
    val guidance: String? = null,
)

/** Writing and speaking self-practice: prompts from the course, the work itself stays on the device. */
enum class SelfPracticeSkill(val code: String) { WRITING("writing"), SPEAKING("speaking") }

/** One page of prompts; [nextCursor] is null on the last page. */
data class PracticePromptPage(val prompts: List<PracticePrompt>, val nextCursor: String?)

data class PracticeSession(val id: String, val lessonId: String, val contentVersion: Int, val status: String,
    val exerciseIds: List<String>, val answeredExerciseIds: List<String>, val correctCount: Int, val totalCount: Int,
    val latestAnswerIds: Map<String, String> = emptyMap())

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

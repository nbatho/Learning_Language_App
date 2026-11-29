package com.example.languagelearning.domain.model

data class Lesson(val id: String, val courseId: String, val unitId: String, val title: String,
    val contentVersion: Int, val status: String, val content: LessonContent?)

data class LessonContent(
    val stimuli: List<LessonStimulus>?,
    val objective: String? = null,
    val blocks: List<LessonBlock> = emptyList(),
)
data class LessonBlock(val type: String, val text: String)

data class LessonStimulus(val type: String, val text: String?, val mediaUrl: String?)

data class PublishLessonCommand(
    val expectedVersion: Int,
)

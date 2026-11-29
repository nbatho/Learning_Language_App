package com.example.languagelearning.data.lesson


data class LessonContentDto(
    val stimuli: List<LessonStimulusDto?>? = null,
    val objective: String? = null,
    val blocks: List<LessonBlockDto?>? = null,
)

data class LessonBlockDto(val type: String? = null, val text: String? = null)


data class LessonDto(
    val id: String? = null,
    val courseId: String? = null,
    val unitId: String? = null,
    val title: String? = null,
    val contentVersion: Int? = null,
    val status: String? = null,
    val content: LessonContentDto? = null,
)


data class LessonStimulusDto(
    val type: String? = null,
    val text: String? = null,
    val mediaUrl: String? = null,
)


data class PublishLessonRequest(
    val expectedVersion: Int,
)

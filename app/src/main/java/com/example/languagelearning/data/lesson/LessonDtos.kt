package com.example.languagelearning.data.lesson

/** Response shape from the backend contract. */
data class LessonContentDto(
    val stimuli: List<LessonStimulusDto?>? = null,
)

/** Response shape from the backend contract. */
data class LessonDto(
    val id: String? = null,
    val courseId: String? = null,
    val unitId: String? = null,
    val title: String? = null,
    val contentVersion: Int? = null,
    val status: String? = null,
    val content: LessonContentDto? = null,
)

/** Response shape from the backend contract. */
data class LessonStimulusDto(
    val type: String? = null,
    val text: String? = null,
    val mediaUrl: String? = null,
)

/** Request shape from the backend contract. */
data class PublishLessonRequest(
    val expectedVersion: Int,
)

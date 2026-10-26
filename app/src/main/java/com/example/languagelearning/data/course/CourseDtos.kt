package com.example.languagelearning.data.course

/** Response shape from the backend contract. */
data class CourseDto(
    val id: String? = null,
    val languageCode: String? = null,
    val title: String? = null,
    val level: String? = null,
    val status: String? = null,
    val featureFlags: Map<String, Boolean?>? = null,
)

/** Response shape from the backend contract. */
data class CourseUnitDto(
    val id: String? = null,
    val courseId: String? = null,
    val title: String? = null,
    val order: Int? = null,
)

/** Response shape from the backend contract. */
data class EnrollmentDto(
    val courseId: String? = null,
    val enrolledAt: String? = null,
    val status: String? = null,
)

/** Response shape from the backend contract. */
data class LearningLanguageDto(
    val code: String? = null,
    val name: String? = null,
    val capabilities: Map<String, Boolean?>? = null,
)

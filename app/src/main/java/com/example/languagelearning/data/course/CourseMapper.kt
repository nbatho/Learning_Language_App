package com.example.languagelearning.data.course

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.model.*

fun CourseDto.toDomain(): Course = Course(
    id = id.requireField("Course.id"),
    languageCode = languageCode.requireField("Course.languageCode"),
    title = title.requireField("Course.title"),
    level = level.requireField("Course.level"),
    status = status.requireField("Course.status"),
    featureFlags = featureFlags.requireField("Course.featureFlags").requireFlags(),
)

fun CourseUnitDto.toDomain(): CourseUnit = CourseUnit(
    id = id.requireField("CourseUnit.id"),
    courseId = courseId.requireField("CourseUnit.courseId"),
    title = title.requireField("CourseUnit.title"),
    order = order.requireField("CourseUnit.order"),
)

fun EnrollmentDto.toDomain(): Enrollment = Enrollment(
    courseId = courseId.requireField("Enrollment.courseId"),
    enrolledAt = enrolledAt.requireField("Enrollment.enrolledAt"),
    status = status.requireField("Enrollment.status"),
)

fun LearningLanguageDto.toDomain(): LearningLanguage = LearningLanguage(
    code = code.requireField("LearningLanguage.code"),
    name = name.requireField("LearningLanguage.name"),
    capabilities = capabilities.requireField("LearningLanguage.capabilities").requireFlags(),
)

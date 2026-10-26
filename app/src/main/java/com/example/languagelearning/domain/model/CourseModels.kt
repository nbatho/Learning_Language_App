package com.example.languagelearning.domain.model

data class Course(val id: String, val languageCode: String, val title: String, val level: String,
    val status: String, val featureFlags: Map<String, Boolean>)

data class CourseUnit(val id: String, val courseId: String, val title: String, val order: Int)

data class Enrollment(val courseId: String, val enrolledAt: String, val status: String)

data class LearningLanguage(val code: String, val name: String, val capabilities: Map<String, Boolean>)

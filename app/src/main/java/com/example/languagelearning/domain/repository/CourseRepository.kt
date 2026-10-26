package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface CourseRepository {
    suspend fun listLanguages(): List<LearningLanguage>
    suspend fun listCourses(languageCode: String? = null): List<Course>
    suspend fun getCourse(courseId: String): Course
    suspend fun listUnits(courseId: String): List<CourseUnit>
    suspend fun enrollCourse(courseId: String): Enrollment
    suspend fun listEnrollments(): List<Course>
}

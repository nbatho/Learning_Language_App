package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface LessonRepository {
    suspend fun listLessons(courseId: String, unitId: String? = null): List<Lesson>
    suspend fun getLesson(lessonId: String): Lesson
    suspend fun getLessonProgress(lessonId: String): LessonProgress

    suspend fun publishLesson(lessonId: String, command: PublishLessonCommand): Lesson
}

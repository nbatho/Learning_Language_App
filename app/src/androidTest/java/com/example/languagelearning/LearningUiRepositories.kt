package com.example.languagelearning

import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.*

internal class LearningUiCourses : CourseRepository {
    val course = Course("11111111-1111-4111-8111-111111111111", "zh", "Khóa học từ API", "HSK 2", "published", emptyMap())
    val another = course.copy(id = "22222222-2222-4222-8222-222222222222", title = "Khóa thứ hai từ API")
    private val enrolledIds = mutableSetOf<String>()
    var enrolled: Boolean
        get() = course.id in enrolledIds
        set(value) { if (value) enrolledIds.add(course.id) else enrolledIds.remove(course.id) }
    var empty = false
    var error: Exception? = null
    override suspend fun listLanguages() = listOf(LearningLanguage("zh", "Tiếng Trung", emptyMap()))
    override suspend fun listCourses(languageCode: String?): List<Course> {
        error?.let { throw it }
        return if (empty) emptyList() else listOf(course, another)
    }
    override suspend fun getCourse(courseId: String) = if (courseId == another.id) another else course
    override suspend fun listUnits(courseId: String) = listOf(CourseUnit("33333333-3333-4333-8333-333333333333", courseId, "Mô-đun từ API", 1))
    override suspend fun enrollCourse(courseId: String): Enrollment {
        enrolledIds.add(courseId)
        return Enrollment(courseId, "2026-10-17T00:00:00Z", "enrolled")
    }
    override suspend fun listEnrollments() = listOf(course, another).filter { it.id in enrolledIds }
}

internal class LearningUiLessons : LessonRepository {

    override suspend fun publishLesson(lessonId: String, command: com.example.languagelearning.domain.model.PublishLessonCommand): com.example.languagelearning.domain.model.Lesson =
        com.example.languagelearning.data.pendingIntegration("/api/v2/lessons/:lessonId/publish")

    var requestedCourse: String? = null
    var requestedLesson: String? = null
    val id = "44444444-4444-4444-8444-444444444444"
    fun idFor(courseId: String) = if (courseId.startsWith("2222")) "55555555-5555-4555-8555-555555555555" else id
    private fun lesson(courseId: String) = Lesson(idFor(courseId), courseId, "33333333-3333-4333-8333-333333333333",
        "Bài học từ API", 2, "published", LessonContent(listOf(LessonStimulus("text", "Nội dung thật từ API thử nghiệm.", null))))
    override suspend fun listLessons(courseId: String, unitId: String?): List<Lesson> {
        requestedCourse = courseId
        return listOf(lesson(courseId).copy(content = null))
    }
    override suspend fun getLesson(lessonId: String): Lesson {
        requestedLesson = lessonId
        return lesson(requireNotNull(requestedCourse))
    }
    override suspend fun getLessonProgress(lessonId: String) = LessonProgress(lessonId, null, 0, null, "not_started")
}

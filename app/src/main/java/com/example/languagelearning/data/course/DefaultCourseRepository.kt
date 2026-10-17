package com.example.languagelearning.data.course

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.SessionManager
import com.example.languagelearning.data.course.remote.CourseApi
import com.example.languagelearning.domain.repository.CourseRepository

class DefaultCourseRepository(private val api: CourseApi, private val session: SessionManager) : CourseRepository {
    override suspend fun listLanguages() = apiCall { session.authorized { api.listLanguages(it).requireData() } }
    override suspend fun listCourses(languageCode: String?) = collectPages { cursor ->
        apiCall { session.authorized { api.listCourses(it, languageCode?.trim(), cursor).requireData() } }
    }
    override suspend fun getCourse(courseId: String) = apiCall(404 to "Không tìm thấy khóa học đã phát hành.") {
        session.authorized { api.getCourse(it, courseId.trim()).requireData() }
    }
    override suspend fun listUnits(courseId: String) = apiCall(404 to "Không tìm thấy khóa học đã phát hành.") {
        session.authorized { api.listUnits(it, courseId.trim()).requireData() }
    }.sortedBy { it.order }
    override suspend fun enrollCourse(courseId: String) = apiCall(404 to "Khóa học không còn khả dụng để ghi danh.") {
        session.authorized { api.enrollCourse(it, courseId.trim()).requireData() }
    }
    override suspend fun listEnrollments() = apiCall { session.authorized { api.listEnrollments(it).requireData() } }
}

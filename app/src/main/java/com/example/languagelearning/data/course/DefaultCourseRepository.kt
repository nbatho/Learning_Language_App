package com.example.languagelearning.data.course

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.repository.CourseRepository

class DefaultCourseRepository(private val api: CourseApi, private val session: SessionManager) : CourseRepository {
    override suspend fun listLanguages() = apiCall { session.authorized { api.listLanguages(it).mapData { list -> list.mapRequired { dto -> dto.toDomain() } } } }
    override suspend fun listCourses(languageCode: String?) = collectPages { cursor ->
        apiCall { session.authorized { api.listCourses(it, languageCode?.trim(), cursor = cursor).mapData { page ->
            Page(page.items.requireField("items").mapRequired { dto -> dto.toDomain() }, page.nextCursor)
        } } }
    }
    override suspend fun getCourse(courseId: String) = apiCall(404 to "Không tìm thấy khóa học đã phát hành.") {
        session.authorized { api.getCourse(it, courseId.trim()).mapData { dto -> dto.toDomain() } }
    }
    override suspend fun listUnits(courseId: String) = apiCall(404 to "Không tìm thấy khóa học đã phát hành.") {
        session.authorized { api.listUnits(it, courseId.trim()).mapData { list -> list.mapRequired { dto -> dto.toDomain() } } }
    }.sortedBy { it.order }
    override suspend fun enrollCourse(courseId: String) = apiCall(404 to "Khóa học không còn khả dụng để ghi danh.") {
        session.authorized { api.enrollCourse(it, courseId.trim()).mapData { dto -> dto.toDomain() } }
    }
    override suspend fun listEnrollments() = apiCall { session.authorized { api.listEnrollments(it).mapData { list -> list.mapRequired { dto -> dto.toDomain() } } } }
}

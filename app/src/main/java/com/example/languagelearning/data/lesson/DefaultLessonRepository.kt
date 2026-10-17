package com.example.languagelearning.data.lesson

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.SessionManager
import com.example.languagelearning.data.lesson.remote.LessonApi
import com.example.languagelearning.domain.repository.LessonRepository

class DefaultLessonRepository(private val api: LessonApi, private val session: SessionManager) : LessonRepository {
    override suspend fun listLessons(courseId: String, unitId: String?) = collectPages { cursor ->
        apiCall(404 to "Không tìm thấy khóa học đã phát hành.") {
            session.authorized { api.listLessons(it, courseId.trim(), unitId?.trim(), cursor).requireData() }
        }
    }
    override suspend fun getLesson(lessonId: String) = apiCall(
        403 to "Bạn cần ghi danh, hoàn thành bài tiên quyết hoặc chờ chức năng được mở để học bài này.",
        404 to "Không tìm thấy bài học đã phát hành.") {
        session.authorized { api.getLesson(it, lessonId.trim()).requireData() }
    }
    override suspend fun getLessonProgress(lessonId: String) = apiCall(
        403 to "Bạn chưa có quyền xem tiến độ bài học này.", 404 to "Không tìm thấy tiến độ bài học.") {
        session.authorized { api.getLessonProgress(it, lessonId.trim()).requireData() }
    }
}

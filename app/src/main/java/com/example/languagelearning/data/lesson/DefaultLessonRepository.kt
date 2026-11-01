package com.example.languagelearning.data.lesson

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.progress.toDomain
import com.example.languagelearning.domain.repository.LessonRepository

class DefaultLessonRepository(private val api: LessonApi, private val session: SessionManager) : LessonRepository {

    override suspend fun publishLesson(lessonId: String, command: com.example.languagelearning.domain.model.PublishLessonCommand) = apiCall(
        403 to "Bạn cần quyền quản trị nội dung để phát hành bài học.",
        404 to "Không tìm thấy bài học trong khóa đã phát hành.",
        409 to "Phiên bản bài học đã thay đổi. Hãy tải lại trước khi phát hành.",
        422 to "Học liệu chưa đủ điều kiện phát hành.") {
        session.authorized { api.publishLesson(it, lessonId.trim(), command.toRequest()).mapData { dto -> dto.toDomain() } }
    }

    override suspend fun listLessons(courseId: String, unitId: String?) = collectPages { cursor ->
        apiCall(404 to "Không tìm thấy khóa học đã phát hành.") {
            session.authorized { api.listLessons(it, courseId.trim(), unitId?.trim(), cursor = cursor).mapData { page ->
                Page(page.items.requireField("items").mapRequired { dto -> dto.toDomain() }, page.nextCursor)
            } }
        }
    }
    override suspend fun getLesson(lessonId: String) = apiCall(
        403 to "Bạn cần ghi danh, hoàn thành bài tiên quyết hoặc chờ chức năng được mở để học bài này.",
        404 to "Không tìm thấy bài học đã phát hành.") {
        session.authorized { api.getLesson(it, lessonId.trim()).mapData { dto -> dto.toDomain() } }
    }
    override suspend fun getLessonProgress(lessonId: String) = apiCall(
        403 to "Bạn chưa có quyền xem tiến độ bài học này.", 404 to "Không tìm thấy tiến độ bài học.") {
        session.authorized { api.getLessonProgress(it, lessonId.trim()).mapData { dto -> dto.toDomain() } }
    }
}

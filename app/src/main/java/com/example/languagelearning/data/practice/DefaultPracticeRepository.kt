package com.example.languagelearning.data.practice

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.SessionManager
import com.example.languagelearning.data.practice.remote.*
import com.example.languagelearning.domain.repository.PracticeRepository

private val practiceErrors = arrayOf(
    403 to "Bạn chưa có quyền luyện bài học này. Kiểm tra ghi danh, bài tiên quyết và kỹ năng được mở.",
    404 to "Không tìm thấy phiên luyện hoặc bài học có thể truy cập.",
    409 to "Trạng thái phiên hoặc phiên bản bài học đã thay đổi. Hãy đồng bộ lại phiên.",
    422 to "Bài học chưa có bài tập khách quan phù hợp để mở phiên luyện.")

class DefaultPracticeRepository(private val api: PracticeApi, private val session: SessionManager) : PracticeRepository {
    override suspend fun startPracticeSession(lessonId: String, contentVersion: Int, clientRequestId: String) = apiCall(*practiceErrors) {
        session.authorized { api.startPracticeSession(it, StartPracticeRequest(lessonId.trim(), contentVersion, clientRequestId)).requireData() }
    }
    override suspend fun getPracticeSession(sessionId: String) = apiCall(*practiceErrors) {
        session.authorized { api.getPracticeSession(it, sessionId.trim()).requireData() }
    }
    override suspend fun abandonPracticeSession(sessionId: String) = apiCall(*practiceErrors) {
        session.authorized { api.abandonPracticeSession(it, sessionId.trim()).requireData() }
    }
}

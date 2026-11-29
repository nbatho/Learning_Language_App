package com.example.languagelearning.data.vocabulary

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.VocabularyRepository

private const val FEATURE_OFF = "Tra từ vựng chưa được mở cho ngôn ngữ hoặc khóa học này."

class DefaultVocabularyRepository(
    private val api: VocabularyApi,
    private val session: SessionManager,
    private val ocr: VocabularyOcrApi? = null,
) : VocabularyRepository {
    override suspend fun recognizeImage(languageCode: String, courseId: String?, imageBase64: String): OcrRecognition =
        apiCall(400 to "Không đọc được ảnh. Hãy thử một ảnh khác.",
            403 to "Nhận dạng ảnh chưa được mở cho ngôn ngữ hoặc khóa học này.",
            413 to "Ảnh quá lớn. Hãy thử một ảnh khác.",
            503 to "Dịch vụ nhận dạng ảnh đang bận hoặc chưa sẵn sàng. Vui lòng thử lại.") {
            val client = checkNotNull(ocr)
            session.authorized { bearer ->
                client.scanImage(bearer, ScanImageDto(languageCode, courseId, imageBase64)).mapData {
                    OcrRecognition(requireNotNull(it.text), it.regions.orEmpty().mapNotNull { region -> region?.text })
                }
            }
        }

    override suspend fun searchLexemes(languageCode: String, q: String, limit: Int?, cursor: String?): Paged<Lexeme> =
        apiCall(403 to FEATURE_OFF) {
            session.authorized { api.searchLexemes(it, languageCode, q.trim(), limit, cursor).mapData { page -> page.toLexemes() } }
        }

    override suspend fun listTopics(languageCode: String): List<Topic> = apiCall(403 to FEATURE_OFF) {
        session.authorized { api.listTopics(it, languageCode).mapData { list -> list.mapRequired { dto -> dto.toDomain() } } }
    }

    override suspend fun listTopicLexemes(topicId: String, limit: Int?, cursor: String?): Paged<Lexeme> =
        apiCall(403 to FEATURE_OFF, 404 to "Không tìm thấy chủ đề này.") {
            session.authorized { api.listTopicLexemes(it, topicId.trim(), limit, cursor).mapData { page -> page.toLexemes() } }
        }

    override suspend fun listLessonLexemes(lessonId: String): List<Lexeme> =
        apiCall(403 to "Hãy ghi danh khóa học và bật từ vựng để xem từ của bài này.", 404 to "Không tìm thấy bài học.") {
            session.authorized { api.listLessonLexemes(it, lessonId.trim()).mapData { list -> list.mapRequired { dto -> dto.toDomain() } } }
        }

    override suspend fun getLexeme(lexemeId: String): Lexeme = apiCall(403 to FEATURE_OFF, 404 to "Không tìm thấy từ này.") {
        session.authorized { api.getLexeme(it, lexemeId.trim()).mapData { dto -> dto.toDomain() } }
    }
}

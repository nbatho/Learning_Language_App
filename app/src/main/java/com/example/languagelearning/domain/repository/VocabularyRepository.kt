package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface VocabularyRepository {
    suspend fun recognizeImage(languageCode: String, courseId: String?, imageBase64: String): OcrRecognition =
        throw UnsupportedOperationException("OCR is unavailable")

    suspend fun searchLexemes(languageCode: String, q: String, limit: Int?, cursor: String?): Paged<Lexeme>
    suspend fun listTopics(languageCode: String): List<Topic>
    suspend fun listTopicLexemes(topicId: String, limit: Int?, cursor: String?): Paged<Lexeme>
    suspend fun listLessonLexemes(lessonId: String): List<Lexeme>
    suspend fun getLexeme(lexemeId: String): Lexeme
}

package com.example.languagelearning.core.ui.error

import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.LearningFeature
import java.io.IOException

fun errorMessage(error: Throwable): String = when (error) {
    is AppException -> error.message
    is IOException -> "Không kết nối được máy chủ. Kiểm tra mạng rồi thử lại."
    else -> "Không thể hoàn tất. Vui lòng thử lại."
}

fun featureLabel(feature: LearningFeature): String = when (feature) {
    LearningFeature.VOCABULARY -> "Từ vựng"
    LearningFeature.SRS -> "Ôn tập"
    LearningFeature.GRAMMAR -> "Ngữ pháp"
    LearningFeature.LISTENING -> "Nghe"
    LearningFeature.READING -> "Đọc"
    LearningFeature.WRITING -> "Viết"
    LearningFeature.SPEAKING -> "Nói"
    LearningFeature.PRONUNCIATION -> "Phát âm"
    LearningFeature.OCR -> "Quét chữ"
    LearningFeature.ASSESSMENT -> "Kiểm tra"
    LearningFeature.GAMES -> "Trò chơi"
    LearningFeature.PLANNER -> "Kế hoạch học"
}

/** Shown instead of a generic error when a course feature is switched off. */
fun featureLockedMessage(feature: LearningFeature): String =
    "Chức năng ${featureLabel(feature)} chưa mở cho khóa học này."

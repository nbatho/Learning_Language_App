package com.example.languagelearning.core.ui.error

import com.example.languagelearning.domain.error.AppException
import java.io.IOException

fun errorMessage(error: Throwable): String = when (error) {
    is AppException -> error.message
    is IOException -> "Không kết nối được máy chủ. Kiểm tra mạng rồi thử lại."
    else -> "Không thể hoàn tất. Vui lòng thử lại."
}

package com.example.languagelearning.data

import com.example.languagelearning.domain.error.AppException

/** A scaffold never sends HTTP or fabricates a successful domain result. */
fun pendingIntegration(endpoint: String): Nothing = throw AppException(
    "API_NOT_INTEGRATED", "Ứng dụng chưa tích hợp chức năng này: $endpoint",
)

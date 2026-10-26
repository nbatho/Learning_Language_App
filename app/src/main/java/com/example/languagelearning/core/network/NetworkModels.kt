package com.example.languagelearning.core.network

/** Transport envelope. Repositories expose only mapped domain models. */
data class ApiResponse<T>(val data: T?, val requestId: String?)

data class Page<T>(val items: List<T?>?, val nextCursor: String?)

data class ConfirmationDto(val success: Boolean?)

data class ReceiptDto(val id: String?, val status: String?)

data class ApiErrorDto(val error: ErrorBodyDto?, val requestId: String?)

data class ErrorBodyDto(val code: String?, val message: String?, val details: List<FieldViolationDto?>?)

data class FieldViolationDto(val field: String?, val message: String?)

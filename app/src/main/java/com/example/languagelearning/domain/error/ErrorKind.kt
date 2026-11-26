package com.example.languagelearning.domain.error

import java.io.IOException

/**
 * Error category derived from the HTTP status, which the backend maps to exactly one code
 * (403 FORBIDDEN, 409 CONFLICT, 422 VALIDATION_ERROR, ...). The backend message never decides the
 * category: 403 covers missing role, enrollment, locked lesson and disabled feature alike, so the
 * caller supplies the meaning from the route it called.
 *
 * [retryable] means the same request (same clientRequestId and payload) may be sent again later.
 */
enum class ErrorKind(val retryable: Boolean) {
    /** No response: offline, DNS, connection reset or timeout. The request may have reached the server. */
    NETWORK(true),
    UNAUTHORIZED(false),
    /** 403: missing role, unverified email, not enrolled, locked lesson or disabled feature. */
    FORBIDDEN(false),
    NOT_FOUND(false),
    /** 409: version or state conflict, or a reused clientRequestId with a different payload. Reload first. */
    CONFLICT(false),
    /** 422: see [AppException.details] for the offending fields. */
    VALIDATION(false),
    RATE_LIMITED(true),
    UNAVAILABLE(true),
    /** Unexpected 5xx other than 501/503. */
    SERVER(true),
    INVALID_RESPONSE(false),
    /** The app has not wired this endpoint yet (API_NOT_INTEGRATED). */
    NOT_INTEGRATED(false),
    /** 400, 413, 501 and client-side checks that need a different input, not a retry. */
    OTHER(false);

    companion object {
        fun of(status: Int?, code: String?): ErrorKind = when (status) {
            401 -> UNAUTHORIZED
            403 -> FORBIDDEN
            404 -> NOT_FOUND
            409 -> CONFLICT
            422 -> VALIDATION
            429 -> RATE_LIMITED
            503 -> UNAVAILABLE
            501 -> OTHER
            in 500..599 -> SERVER
            null -> when (code) {
                "INVALID_RESPONSE" -> INVALID_RESPONSE
                "API_NOT_INTEGRATED" -> NOT_INTEGRATED
                "NO_SESSION", "REFRESH_UNCERTAIN" -> UNAUTHORIZED
                else -> OTHER
            }
            else -> OTHER
        }
    }
}

/** Network failures stay IOExceptions so callers keep a pending write; both map to one category here. */
val Throwable.errorKind: ErrorKind
    get() = when (this) {
        is AppException -> kind
        is IOException -> ErrorKind.NETWORK
        else -> ErrorKind.OTHER
    }

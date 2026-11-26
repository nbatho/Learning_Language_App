package com.example.languagelearning.domain.error

data class FieldViolation(val field: String, val message: String) {
    /** Field name without the backend's body./params./query. prefix, e.g. "email" for "body.email". */
    val name: String get() = this.field.removePrefixes("body.", "params.", "query.")
}

private fun String.removePrefixes(vararg prefixes: String): String =
    prefixes.firstOrNull { startsWith(it) }?.let { removePrefix(it) } ?: this

/** Error contract independent of Android, Retrofit and serialization. */
class AppException(
    val code: String,
    override val message: String,
    val requestId: String? = null,
    val status: Int? = null,
    val details: List<FieldViolation> = emptyList(),
    cause: Throwable? = null,
    /** From the Retry-After header of 429/503 responses, when the server sends one. */
    val retryAfterSeconds: Long? = null,
) : Exception(message, cause) {
    /** Branch on this (or [status]); [message] is for display only. */
    val kind: ErrorKind get() = ErrorKind.of(status, code)

    /** First violation message per field name, for showing errors next to form inputs. */
    val fieldErrors: Map<String, String> get() = details.groupBy { it.name }.mapValues { it.value.first().message }
}

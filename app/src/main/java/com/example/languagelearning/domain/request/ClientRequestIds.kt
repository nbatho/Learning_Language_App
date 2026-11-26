package com.example.languagelearning.domain.request

import com.example.languagelearning.domain.error.errorKind
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException

/**
 * Holds one clientRequestId per logical write, so a retry replays the same ID and the backend
 * returns the original result instead of applying the write twice.
 *
 * Keys name the operation and its target, e.g. `"reviews.submit:$cardId"` or
 * `"assessments.save:$attemptId:$itemId"`. The ID is kept while the outcome is unknown or worth
 * retrying (network failure, timeout, cancellation, 429, 503, 5xx) and released once the backend
 * answers definitively (success or another error), so the next attempt starts fresh.
 *
 * The backend rejects a reused ID with a different payload (409), so an ID is bound to the payload
 * it was first used with: passing a different payload for the same key starts a new ID.
 *
 * IDs live for the process; a write that must survive process death also persists its ID with the
 * payload (as the exercise draft does).
 */
class ClientRequestIds(private val newId: () -> String = { UUID.randomUUID().toString() }) {
    private data class Entry(val id: String, val payload: Any?)

    private val entries = mutableMapOf<String, Entry>()

    /** ID to send for [key]; the same value until [release] or until [payload] changes. */
    fun idFor(key: String, payload: Any? = null): String = synchronized(entries) {
        entries[key]?.takeIf { it.payload == payload }?.id ?: newId().also { entries[key] = Entry(it, payload) }
    }

    fun release(key: String) {
        synchronized(entries) { entries.remove(key) }
    }

    /** Runs [block] with the ID for [key], releasing it unless the failure leaves the outcome open. */
    suspend fun <T> run(key: String, payload: Any? = null, block: suspend (clientRequestId: String) -> T): T {
        val id = idFor(key, payload)
        val result = try {
            block(id)
        } catch (error: Throwable) {
            if (error !is CancellationException && !error.errorKind.retryable) releaseIfCurrent(key, id)
            throw error
        }
        releaseIfCurrent(key, id)
        return result
    }

    // A newer payload may have replaced the entry while this request was in flight.
    private fun releaseIfCurrent(key: String, id: String) {
        synchronized(entries) { if (entries[key]?.id == id) entries.remove(key) }
    }
}

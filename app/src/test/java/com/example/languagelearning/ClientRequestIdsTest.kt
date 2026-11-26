package com.example.languagelearning

import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.request.ClientRequestIds
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ClientRequestIdsTest {
    private var counter = 0
    private val ids = ClientRequestIds { "id-${++counter}" }

    private suspend fun attempt(key: String, payload: Any?, error: Throwable?): String {
        var sent = ""
        runCatching { ids.run(key, payload) { id -> sent = id; error?.let { throw it } } }
        return sent
    }

    @Test fun keepsTheIdWhileTheOutcomeIsUnknownOrRetryable() = runBlocking {
        val sent = listOf(
            attempt("reviews.submit:card", "rating=4", IOException("timeout")),
            attempt("reviews.submit:card", "rating=4", CancellationException("screen closed")),
            attempt("reviews.submit:card", "rating=4", AppException("TOO_MANY_REQUESTS", "", status = 429)),
            attempt("reviews.submit:card", "rating=4", AppException("SERVICE_UNAVAILABLE", "", status = 503)),
            attempt("reviews.submit:card", "rating=4", AppException("INTERNAL_ERROR", "", status = 500)),
            attempt("reviews.submit:card", "rating=4", null),
        )
        assertEquals(List(6) { "id-1" }, sent)
        assertEquals("id-2", ids.idFor("reviews.submit:card", "rating=4"))
    }

    @Test fun releasesTheIdAfterADefinitiveRejection() = runBlocking {
        for (status in listOf(400, 401, 403, 404, 409, 422)) {
            val first = attempt("games.answer:q1", "a", AppException("X", "", status = status))
            assertNotEquals("status $status", first, ids.idFor("games.answer:q1", "a"))
            ids.release("games.answer:q1")
        }
    }

    @Test fun aChangedPayloadNeverReusesAnIdTheBackendBoundToTheOldOne() {
        val first = ids.idFor("assessments.save:a:i", "draft 1")
        assertEquals(first, ids.idFor("assessments.save:a:i", "draft 1"))
        assertNotEquals(first, ids.idFor("assessments.save:a:i", "draft 2"))
        assertNotEquals(ids.idFor("assessments.save:a:other", "draft 1"), ids.idFor("assessments.save:a:i", "draft 2"))
    }

    @Test fun aFinishedOldRequestDoesNotReleaseTheIdOfANewerPayload() = runBlocking {
        var newer: String? = null
        ids.run("plan.goals", "v1") { newer = ids.idFor("plan.goals", "v2") }
        assertEquals(newer, ids.idFor("plan.goals", "v2"))
    }
}

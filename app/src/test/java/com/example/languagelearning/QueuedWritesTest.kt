package com.example.languagelearning

import com.example.languagelearning.data.assessment.SaveResponseRequest
import com.example.languagelearning.data.sync.*
import com.example.languagelearning.domain.error.AppException
import com.google.gson.JsonPrimitive
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class QueuedWritesTest {
    @get:Rule val files = TemporaryFolder()

    @Test fun allWriteTypesSurviveRestartAndRetryWithTheirOriginalIds() = runBlocking {
        val root = files.root
        var owner: String? = "user"
        val delivered = mutableListOf<PendingWrite>()
        val scheduled = mutableListOf<String>()
        fun queue() = QueuedWrites(WriteJournal(root), { owner }, { scheduled += it }) { write ->
            delivered += write
            if (write.kind == WriteKind.ASSESSMENT_RESPONSE) 1 else null
        }
        val first = queue()
        val writes = WriteKind.entries.map { kind -> queuedWrite(kind, "id-$kind",
            mapOf("clientRequestId" to "id-$kind", "text" to "large " + "漢".repeat(5000)), "resource") }
        for (write in writes) {
            val error = runCatching { first.submit<Unit>(write) { throw IOException("offline") } }.exceptionOrNull()
            assertTrue(error is IOException)
        }
        assertEquals(List(4) { "user" }, scheduled)
        owner = "other"
        assertFalse(queue().flush("user"))
        assertTrue(delivered.isEmpty())
        owner = "user"
        assertFalse(queue().flush("user"))
        assertEquals(writes, delivered)
        assertFalse(queue().flush("user"))
        assertEquals(4, delivered.size)
    }

    @Test fun queuedAssessmentEditsUseThePreviousResponseVersionBeforeFirstSend() = runBlocking {
        val journal = WriteJournal(files.root)
        val sent = mutableListOf<SaveResponseRequest>()
        val queue = QueuedWrites(journal, { "user" }, {}) { write ->
            val body = write.body(SaveResponseRequest::class.java)
            sent += body
            body.expectedVersion + 1
        }
        queue.stage("user", response("first", "old text"))
        queue.stage("user", response("second", "new text"))
        assertFalse(queue.flush("user"))
        assertEquals(listOf("first", "second"), sent.map { it.clientRequestId })
        assertEquals(listOf(0, 1), sent.map { it.expectedVersion })
        assertEquals("new text", sent.last().value!!.asString)
        assertTrue(journal.read("user").isEmpty())
    }

    @Test fun definitiveConflictDropsDependentDraftsAndKeepsIndependentWork() = runBlocking {
        val journal = WriteJournal(files.root)
        val seen = mutableListOf<String>()
        val queue = QueuedWrites(journal, { "user" }, {}) { entry ->
            seen += entry.requestId
            if (entry.requestId == "first") throw AppException("CONFLICT", "Stale", status = 409)
            null
        }
        queue.stage("user", response("first", "old"))
        queue.stage("user", response("second", "new"))
        queue.stage("user", queuedWrite(WriteKind.REVIEW, "review", mapOf("rating" to 5), "card"))
        assertFalse(queue.flush("user"))
        assertEquals(listOf("first", "review"), seen)
        assertTrue(journal.read("user").isEmpty())
    }

    private fun response(id: String, value: String) = queuedWrite(WriteKind.ASSESSMENT_RESPONSE, id,
        SaveResponseRequest(JsonPrimitive(value), null, 0, id), "attempt", "item")
}

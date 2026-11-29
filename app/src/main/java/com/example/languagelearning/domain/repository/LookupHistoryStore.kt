package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.Lexeme

data class LookupHistoryEntry(val query: String, val searchedAtMillis: Long? = null, val word: Lexeme? = null)

/** Search history kept on the device only, per account and learning language; newest first. */
interface LookupHistoryStore {
    suspend fun read(userId: String, languageCode: String): List<String>
    suspend fun write(userId: String, languageCode: String, queries: List<String>)

    suspend fun readEntries(userId: String, languageCode: String): List<LookupHistoryEntry> =
        read(userId, languageCode).map { LookupHistoryEntry(it) }

    suspend fun writeEntries(userId: String, languageCode: String, entries: List<LookupHistoryEntry>) =
        write(userId, languageCode, entries.map { it.query })
}

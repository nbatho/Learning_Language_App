package com.example.languagelearning.domain.repository

/** Search history kept on the device only, per account and learning language; newest first. */
interface LookupHistoryStore {
    suspend fun read(userId: String, languageCode: String): List<String>
    suspend fun write(userId: String, languageCode: String, queries: List<String>)
}

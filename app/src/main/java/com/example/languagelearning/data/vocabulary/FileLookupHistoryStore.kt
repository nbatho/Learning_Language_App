package com.example.languagelearning.data.vocabulary

import android.content.Context
import android.util.AtomicFile
import com.example.languagelearning.domain.repository.LookupHistoryEntry
import com.example.languagelearning.domain.repository.LookupHistoryStore
import com.google.gson.Gson
import com.google.gson.JsonParser
import java.io.File
import java.io.FileNotFoundException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Kept under the user's private folder, which LocalUserData removes on logout and account deletion. */
class FileLookupHistoryStore(context: Context) : LookupHistoryStore {
    private val filesDir = context.filesDir
    private val gson = Gson()
    private val guard = Any()

    private fun file(userId: String, languageCode: String): AtomicFile {
        require(userId.matches(Regex("[A-Za-z0-9_-]+")) && languageCode.matches(Regex("[a-z]{2}")))
        return AtomicFile(File(filesDir, "users/$userId/lookup/history-$languageCode.json"))
    }

    override suspend fun read(userId: String, languageCode: String): List<String> =
        readEntries(userId, languageCode).map { it.query }

    override suspend fun readEntries(userId: String, languageCode: String): List<LookupHistoryEntry> = withContext(Dispatchers.IO) {
        synchronized(guard) {
            try {
                val saved = file(userId, languageCode).openRead().bufferedReader().use { JsonParser.parseReader(it) }
                if (!saved.isJsonArray) return@synchronized emptyList()
                saved.asJsonArray.mapNotNull { item ->
                    when {
                        item.isJsonPrimitive && item.asJsonPrimitive.isString -> LookupHistoryEntry(item.asString)
                        item.isJsonObject -> gson.fromJson(item, LookupHistoryEntry::class.java)
                        else -> null
                    }?.takeIf { !it.query.isNullOrBlank() }
                }
            } catch (_: FileNotFoundException) { emptyList() }
        }
    }

    override suspend fun write(userId: String, languageCode: String, queries: List<String>) =
        writeEntries(userId, languageCode, queries.map { LookupHistoryEntry(it) })

    override suspend fun writeEntries(userId: String, languageCode: String, entries: List<LookupHistoryEntry>) = withContext(Dispatchers.IO) {
        synchronized(guard) {
            val target = file(userId, languageCode)
            target.baseFile.parentFile?.mkdirs()
            val output = target.startWrite()
            try { output.write(gson.toJson(entries).toByteArray(Charsets.UTF_8)); target.finishWrite(output) }
            catch (error: Exception) { target.failWrite(output); throw error }
        }
    }
}

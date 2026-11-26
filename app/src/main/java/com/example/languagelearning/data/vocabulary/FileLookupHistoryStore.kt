package com.example.languagelearning.data.vocabulary

import android.content.Context
import android.util.AtomicFile
import com.example.languagelearning.domain.repository.LookupHistoryStore
import com.google.gson.Gson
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

    override suspend fun read(userId: String, languageCode: String): List<String> = withContext(Dispatchers.IO) {
        synchronized(guard) {
            try {
                file(userId, languageCode).openRead().bufferedReader().use { gson.fromJson(it, Array<String>::class.java) }
                    ?.filter { it.isNotBlank() }.orEmpty()
            } catch (_: FileNotFoundException) { emptyList() }
        }
    }

    override suspend fun write(userId: String, languageCode: String, queries: List<String>) = withContext(Dispatchers.IO) {
        synchronized(guard) {
            val target = file(userId, languageCode)
            target.baseFile.parentFile?.mkdirs()
            val output = target.startWrite()
            try { output.write(gson.toJson(queries).toByteArray(Charsets.UTF_8)); target.finishWrite(output) }
            catch (error: Exception) { target.failWrite(output); throw error }
        }
    }
}

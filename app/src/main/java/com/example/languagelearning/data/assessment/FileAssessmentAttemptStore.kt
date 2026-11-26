package com.example.languagelearning.data.assessment

import android.content.Context
import android.util.AtomicFile
import com.example.languagelearning.domain.model.StoredAttempt
import com.example.languagelearning.domain.repository.AssessmentAttemptStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileNotFoundException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * One JSON file per account under users/<id>/, so clearing local data, signing out and deleting the
 * account remove it together with that account's other files.
 */
class FileAssessmentAttemptStore(context: Context) : AssessmentAttemptStore {
    private val filesDir = context.filesDir
    private val gson = Gson()
    private val type = object : TypeToken<Map<String, StoredAttempt>>() {}.type
    private val guard = Any()

    private fun file(userId: String): AtomicFile {
        require(userId.matches(Regex("[A-Za-z0-9_-]+")))
        return AtomicFile(File(filesDir, "users/$userId/assessment-attempts.json"))
    }

    private fun readAll(userId: String): Map<String, StoredAttempt> = try {
        file(userId).openRead().bufferedReader().use { gson.fromJson<Map<String, StoredAttempt>>(it, type) }.orEmpty()
    } catch (_: FileNotFoundException) { emptyMap() }

    override suspend fun read(userId: String, assignmentId: String): StoredAttempt? = withContext(Dispatchers.IO) {
        synchronized(guard) { readAll(userId)[assignmentId] }
    }

    override suspend fun write(userId: String, assignmentId: String, attempt: StoredAttempt) = withContext(Dispatchers.IO) {
        synchronized(guard) {
            val target = file(userId)
            target.baseFile.parentFile?.mkdirs()
            val output = target.startWrite()
            try {
                output.write(gson.toJson(readAll(userId) + (assignmentId to attempt)).toByteArray(Charsets.UTF_8))
                target.finishWrite(output)
            } catch (error: Exception) { target.failWrite(output); throw error }
        }
    }
}

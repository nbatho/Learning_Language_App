package com.example.languagelearning.data.review

import android.content.Context
import android.util.AtomicFile
import com.example.languagelearning.domain.model.SubmitReviewCommand
import com.example.languagelearning.domain.repository.PendingReviewStore
import com.google.gson.Gson
import java.io.File
import java.io.FileNotFoundException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Written before each POST /reviews, so a result survives going offline or the app being killed. */
class FilePendingReviewStore(context: Context) : PendingReviewStore {
    private val filesDir = context.filesDir
    private val gson = Gson()
    private val guard = Any()

    private fun file(userId: String): AtomicFile {
        require(userId.matches(Regex("[A-Za-z0-9_-]+")))
        return AtomicFile(File(filesDir, "users/$userId/reviews/pending.json"))
    }

    override suspend fun read(userId: String): List<SubmitReviewCommand> = withContext(Dispatchers.IO) {
        synchronized(guard) {
            try {
                file(userId).openRead().bufferedReader().use { gson.fromJson(it, Array<SubmitReviewCommand>::class.java) }?.toList().orEmpty()
            } catch (_: FileNotFoundException) { emptyList() }
        }
    }

    override suspend fun write(userId: String, pending: List<SubmitReviewCommand>) = withContext(Dispatchers.IO) {
        synchronized(guard) {
            val target = file(userId)
            if (pending.isEmpty()) { target.delete(); return@synchronized }
            target.baseFile.parentFile?.mkdirs()
            val output = target.startWrite()
            try { output.write(gson.toJson(pending).toByteArray(Charsets.UTF_8)); target.finishWrite(output) }
            catch (error: Exception) { target.failWrite(output); throw error }
        }
    }
}

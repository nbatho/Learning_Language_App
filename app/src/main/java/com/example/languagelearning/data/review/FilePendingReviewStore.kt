package com.example.languagelearning.data.review

import android.content.Context
import android.util.AtomicFile
import com.example.languagelearning.domain.model.SubmitReviewCommand
import com.google.gson.Gson
import java.io.File
import java.io.FileNotFoundException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Reads older review data for migration into the shared write queue. */
internal class FilePendingReviewStore(context: Context) {
    private val filesDir = context.filesDir
    private val gson = Gson()
    private val guard = Any()

    private fun file(userId: String): AtomicFile {
        require(userId.matches(Regex("[A-Za-z0-9_-]+")))
        return AtomicFile(File(filesDir, "users/$userId/reviews/pending.json"))
    }

    suspend fun read(userId: String): List<SubmitReviewCommand> = withContext(Dispatchers.IO) {
        synchronized(guard) {
            try {
                file(userId).openRead().bufferedReader().use { gson.fromJson(it, Array<SubmitReviewCommand>::class.java) }?.toList().orEmpty()
            } catch (_: FileNotFoundException) { emptyList() }
        }
    }

    suspend fun clear(userId: String) = withContext(Dispatchers.IO) {
        synchronized(guard) { file(userId).delete() }
    }
}

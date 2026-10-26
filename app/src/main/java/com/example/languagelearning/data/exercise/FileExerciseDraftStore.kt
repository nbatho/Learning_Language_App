package com.example.languagelearning.data.exercise

import android.content.Context
import android.util.AtomicFile
import com.example.languagelearning.domain.model.ExerciseDraft
import com.example.languagelearning.domain.repository.ExerciseDraftStore
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileNotFoundException

/** Private user storage is already excluded from backup and removed by LocalUserData on logout. */
class FileExerciseDraftStore(context: Context) : ExerciseDraftStore {
    private val filesDir = context.filesDir
    private val gson = Gson()
    private val guard = Any()
    private var accountId: String? = null
    override fun useAccount(userId: String?) { synchronized(guard) { accountId = userId } }
    private fun checkAccount(userId: String) {
        if (accountId != userId) throw CancellationException("Account changed")
    }
    private fun file(userId: String, lessonId: String): AtomicFile {
        require(userId.matches(Regex("[A-Za-z0-9_-]+")) && lessonId.matches(Regex("[A-Za-z0-9_-]+")))
        return AtomicFile(File(filesDir, "users/$userId/exercises/$lessonId.json"))
    }
    override suspend fun read(userId: String, lessonId: String): ExerciseDraft? = withContext(Dispatchers.IO) {
        synchronized(guard) {
            checkAccount(userId)
            try { file(userId, lessonId).openRead().bufferedReader().use { gson.fromJson(it, ExerciseDraft::class.java) } }
            catch (_: FileNotFoundException) { null }
        }
    }
    override suspend fun write(userId: String, draft: ExerciseDraft) = withContext(Dispatchers.IO) {
        synchronized(guard) {
            checkAccount(userId)
            val target = file(userId, draft.lessonId)
            val output = target.startWrite()
            try { output.write(gson.toJson(draft).toByteArray(Charsets.UTF_8)); target.finishWrite(output) }
            catch (error: Exception) { target.failWrite(output); throw error }
        }
    }
    override suspend fun remove(userId: String, lessonId: String) = withContext(Dispatchers.IO) {
        synchronized(guard) { checkAccount(userId); file(userId, lessonId).delete() }
    }
}

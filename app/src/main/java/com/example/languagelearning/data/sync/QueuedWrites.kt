package com.example.languagelearning.data.sync

import com.example.languagelearning.data.auth.ExpectedAccount
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.error.errorKind
import com.google.gson.Gson
import com.google.gson.JsonObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.*
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal enum class WriteKind { REVIEW, SELF_PRACTICE, GAME_ANSWER, ASSESSMENT_RESPONSE }

internal data class PendingWrite(
    val kind: WriteKind,
    val requestId: String,
    val target: List<String>,
    val payload: JsonObject,
    val after: String? = null,
    val retryAfterMillis: Long = 0,
) {
    fun <T> body(type: Class<T>): T = gson.fromJson(payload, type)
}

internal fun queuedWrite(kind: WriteKind, requestId: String, body: Any, vararg target: String) =
    PendingWrite(kind, requestId, target.toList(), gson.toJsonTree(body).asJsonObject)

private val gson = Gson()

/** Persists the payload before sending it; foreground and background share one delivery lock per account. */
internal class QueuedWrites(
    private val journal: WriteJournal,
    private val accountId: () -> String?,
    private val schedule: (String) -> Unit,
    private val deliver: suspend (PendingWrite) -> Int?,
) {
    private val locks = ConcurrentHashMap<String, Mutex>()
    private fun lock(user: String) = locks.getOrPut(user) { Mutex() }

    suspend fun stage(user: String, write: PendingWrite) {
        persist(user, write)
        schedule(user)
    }

    suspend fun pending(user: String, kind: WriteKind): List<PendingWrite> = withContext(Dispatchers.IO) {
        checked(user)
        journal.read(user).filter { it.kind == kind }
    }

    suspend fun <T> submit(write: PendingWrite, version: (T) -> Int? = { null }, send: suspend (PendingWrite) -> T): T {
        val user = accountId() ?: throw AppException("NO_SESSION", "Vui lòng đăng nhập để tiếp tục.")
        return lock(user).withLock {
            persist(user, write)
            schedule(user)
            var current = read(user, write)
            // Earlier autosaves may have reached the server. Replay them before sending the newer draft.
            while (current.after != null) {
                val previous = withContext(Dispatchers.IO) { journal.read(user).firstOrNull { it.kind == write.kind && it.target == write.target } }
                    ?: throw IOException("Missing predecessor for queued write")
                deliverOne(user, previous, { it }, deliver)
                current = read(user, write)
            }
            deliverOne(user, current, version, send)
        }
    }

    /** Returns true if WorkManager should retry. Definitive failures are discarded. */
    suspend fun flush(user: String): Boolean = lock(user).withLock {
        if (accountId() != user) return@withLock false
        val first = withContext(Dispatchers.IO) { journal.read(user) }
        var retry = false
        for (write in first) {
            if (accountId() != user) return@withLock false
            val entry = withContext(Dispatchers.IO) { journal.read(user).firstOrNull { it.sameRequest(write) } } ?: continue
            if (entry.after != null) continue
            try { deliverOne(user, entry, { it }, deliver) }
            catch (error: CancellationException) { throw error }
            catch (error: Exception) { retry = retry || error.shouldRetry() }
        }
        retry
    }

    fun clear(user: String) { journal.clear(user) }

    private suspend fun persist(user: String, write: PendingWrite) = withContext(Dispatchers.IO) {
        journal.update(user) { all ->
            checked(user)
            val saved = all.firstOrNull { it.sameRequest(write) }
            if (saved != null) {
                fun comparison(entry: PendingWrite) = entry.payload.deepCopy().apply {
                    if (entry.kind == WriteKind.ASSESSMENT_RESPONSE) remove("expectedVersion")
                }
                if (saved.target != write.target || comparison(saved) != comparison(write))
                    throw AppException("CONFLICT", "Mã yêu cầu đã dùng cho nội dung khác.", status = 409)
                all
            } else {
                val previous = all.lastOrNull { write.kind == WriteKind.ASSESSMENT_RESPONSE && it.kind == write.kind && it.target == write.target }
                all + write.copy(after = previous?.requestId)
            }
        }
    }

    private suspend fun read(user: String, write: PendingWrite) = withContext(Dispatchers.IO) {
        checked(user)
        journal.read(user).firstOrNull { it.sameRequest(write) }
            ?: throw AppException("CONFLICT", "Một lần lưu trước đó đã xung đột. Hãy tải lại câu trả lời.", status = 409)
    }

    private suspend fun <T> deliverOne(user: String, write: PendingWrite, version: (T) -> Int?, send: suspend (PendingWrite) -> T): T {
        checked(user)
        val remaining = write.retryAfterMillis - System.currentTimeMillis()
        if (remaining > 0) throw AppException("SERVICE_UNAVAILABLE", "Máy chủ yêu cầu chờ trước khi gửi lại.",
            status = 503, retryAfterSeconds = (remaining + 999) / 1000)
        val result = try { withContext(ExpectedAccount(user)) { send(write) } }
        catch (error: CancellationException) { throw error }
        catch (error: Exception) {
            if (!error.shouldRetry()) acknowledge(user, write, null)
            else (error as? AppException)?.retryAfterSeconds?.takeIf { it > 0 }?.let { seconds ->
                val next = System.currentTimeMillis() + seconds.coerceAtMost(86_400) * 1000
                withContext(Dispatchers.IO) {
                    journal.update(user) { all -> all.map { if (it.sameRequest(write)) it.copy(retryAfterMillis = next) else it } }
                }
            }
            throw error
        }
        acknowledge(user, write, version(result))
        return result
    }

    private suspend fun acknowledge(user: String, write: PendingWrite, version: Int?) = withContext(Dispatchers.IO) {
        journal.update(user) { all ->
            if (accountId() != user) return@update all
            all.mapNotNull { entry ->
                when {
                    entry.sameRequest(write) -> null
                    write.kind != WriteKind.ASSESSMENT_RESPONSE || entry.kind != write.kind || entry.target != write.target -> entry
                    // A definitive rejection invalidates all unsent edits based on that response.
                    version == null -> null
                    entry.after == write.requestId -> entry.copy(after = null, payload = entry.payload.deepCopy().apply {
                        addProperty("expectedVersion", version)
                    })
                    else -> entry
                }
            }
        }
    }

    private fun checked(user: String) {
        if (accountId() != user) throw AppException("SESSION_CHANGED", "Phiên tài khoản đã thay đổi.")
    }

    private fun PendingWrite.sameRequest(other: PendingWrite) = kind == other.kind && requestId == other.requestId
    private fun Exception.shouldRetry() = errorKind.retryable || errorKind == ErrorKind.UNAUTHORIZED
}

internal class WriteJournal(private val files: File) {
    @Synchronized fun read(user: String): List<PendingWrite> {
        val file = file(user)
        if (!file.isFile) return emptyList()
        return file.bufferedReader().use { gson.fromJson(it, Array<PendingWrite>::class.java).toList() }
    }

    @Synchronized fun update(user: String, change: (List<PendingWrite>) -> List<PendingWrite>) {
        val existing = read(user)
        val next = change(existing)
        if (next == existing) return
        val file = file(user)
        if (next.isEmpty()) { Files.deleteIfExists(file.toPath()); return }
        file.parentFile?.mkdirs()
        val temp = File(file.parentFile, "pending-writes.tmp")
        FileOutputStream(temp).use { stream ->
            stream.write(gson.toJson(next).toByteArray(Charsets.UTF_8))
            stream.fd.sync()
        }
        Files.move(temp.toPath(), file.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
    }

    @Synchronized fun clear(user: String) {
        val file = file(user)
        Files.deleteIfExists(file.toPath())
        Files.deleteIfExists(File(file.parentFile, "pending-writes.tmp").toPath())
    }

    private fun file(user: String): File {
        require(user.matches(Regex("[A-Za-z0-9_-]+")))
        return File(files, "users/$user/pending-writes.json")
    }
}

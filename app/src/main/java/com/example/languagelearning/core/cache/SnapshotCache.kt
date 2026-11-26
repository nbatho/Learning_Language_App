package com.example.languagelearning.core.cache

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.File

/**
 * Last data a screen showed, kept on the device so the next launch draws it at once while the
 * network refreshes it (stale-while-revalidate). A snapshot is only a hint: every caller still
 * loads from the backend and replaces it, and a missing or unreadable snapshot is simply a miss.
 */
interface SnapshotCache {
    fun <T : Any> read(userId: String, name: String, type: Class<T>): T?
    fun write(userId: String, name: String, value: Any)
}

/**
 * Snapshots live in `cacheDir/users/<userId>/snapshots`, inside the folder [LocalUserData] clears
 * on sign-out, so one account's data is never shown to the next. [build] tags every file: a new
 * install or update invalidates them all, so a snapshot is always read by the code that wrote it.
 */
class FileSnapshotCache(private val root: File, private val build: String, private val gson: Gson = Gson()) : SnapshotCache {
    constructor(context: Context) : this(context.cacheDir, installStamp(context))

    @Synchronized override fun <T : Any> read(userId: String, name: String, type: Class<T>): T? {
        val file = file(userId, name) ?: return null
        if (!file.isFile) return null
        return try {
            val envelope = JsonParser.parseString(file.readText()).asJsonObject
            if (envelope.get("build")?.asString != build) null else gson.fromJson(envelope.get("data"), type)
        } catch (_: Exception) {
            null
        } ?: run { file.delete(); null } // Stale build or unreadable: drop it.
    }

    @Synchronized override fun write(userId: String, name: String, value: Any) {
        val file = file(userId, name) ?: return
        try {
            file.parentFile?.mkdirs()
            val envelope = JsonObject().apply { addProperty("build", build); add("data", gson.toJsonTree(value)) }
            // Write then rename, so a crash mid-write never leaves half a snapshot behind.
            val temp = File(file.parentFile, "${file.name}.tmp")
            temp.writeText(envelope.toString())
            if (!temp.renameTo(file)) { file.delete(); temp.renameTo(file) }
        } catch (_: Exception) {
            // A snapshot is only an optimisation; failing to save one never fails the screen.
        }
    }

    private fun file(userId: String, name: String): File? {
        if (!userId.matches(ACCOUNT) || !name.matches(NAME)) return null
        return File(root, "users/$userId/snapshots/$name.json")
    }

    private companion object {
        val ACCOUNT = Regex("[A-Za-z0-9_-]+") // Same rule as LocalUserData, so clearing it removes these.
        val NAME = Regex("""[A-Za-z0-9_-]+(\.[A-Za-z0-9_-]+)*""")
        fun installStamp(context: Context): String = try {
            @Suppress("DEPRECATION")
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            "${info.lastUpdateTime}"
        } catch (_: Exception) { "unknown" }
    }
}

package com.example.languagelearning.core.files

import android.content.Context
import java.io.File

data class LocalDataInfo(val writingSessions: Int = 0, val files: Int = 0, val bytes: Long = 0)

class LocalUserData(private val context: Context) {
    private fun roots(userId: String): List<File> {
        require(userId.matches(Regex("[A-Za-z0-9_-]+")))
        return listOf(File(context.filesDir, "users/$userId"), File(context.cacheDir, "users/$userId"))
    }
    fun info(userId: String): LocalDataInfo {
        val files = roots(userId).flatMap { root -> if (root.exists()) root.walkTopDown().filter { it.isFile }.toList() else emptyList() }
        val prefs = context.getSharedPreferences("writing_ui_$userId", Context.MODE_PRIVATE)
        val prefsFile = File(context.applicationInfo.dataDir, "shared_prefs/writing_ui_$userId.xml")
        return LocalDataInfo(prefs.all.size, files.size, files.sumOf { it.length() } + prefsFile.length())
    }
    fun clear(userId: String) {
        roots(userId).forEach { root ->
            val parent = if (root.path.startsWith(context.filesDir.path)) context.filesDir else context.cacheDir
            check(root.canonicalPath.startsWith(parent.canonicalPath + File.separator))
            if (root.exists()) check(root.deleteRecursively())
        }
        check(context.getSharedPreferences("writing_ui_$userId", Context.MODE_PRIVATE).edit().clear().commit())
    }
}

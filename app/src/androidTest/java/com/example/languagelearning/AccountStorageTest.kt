package com.example.languagelearning

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.languagelearning.core.files.LocalUserData
import com.example.languagelearning.core.preferences.*
import com.example.languagelearning.core.security.*
import org.junit.Assert.*
import org.junit.Test

class AccountStorageTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    @Test fun refreshTokenIsEncryptedAndSurvivesReopeningStore() {
        val store = SecureTokenStore(context)
        store.clear()
        try {
            val value = StoredToken("refresh-secret", "user-a", refreshPending = true)
            store.write(value)
            val disk = context.getSharedPreferences("secure_session", 0).getString("token", null)!!
            assertFalse(disk.contains("refresh-secret"))
            assertEquals(value, SecureTokenStore(context).read())
            context.getSharedPreferences("secure_session", 0).edit().putString("token", "corrupted").commit()
            assertNull(SecureTokenStore(context).read())
        } finally { store.clear() }
    }
    @Test fun clearingOneAccountPreservesOtherAccountSessionAndSettings() {
        val data = LocalUserData(context)
        val settings = AppSettings(context)
        val store = SecureTokenStore(context)
        val oldTheme = settings.theme.value
        try {
            for (userId in listOf("test-a", "test-b")) {
                java.io.File(context.filesDir, "users/$userId/exercises/lesson.json").apply {
                    parentFile?.mkdirs()
                    writeText("{}")
                }
            }
            store.write(StoredToken("test-refresh", "test-a"))
            settings.setTheme(AppTheme.Dark)
            settings.saveReminder("test-a", ReminderSettings(enabled = true))
            assertEquals(1, data.info("test-a").writingSessions)
            data.clear("test-a")
            assertEquals(0, data.info("test-a").writingSessions)
            assertEquals(1, data.info("test-b").writingSessions)
            assertEquals("test-refresh", store.read()?.refreshToken)
            assertTrue(AppSettings(context).reminder("test-a").enabled)
            assertEquals(AppTheme.Dark, AppSettings(context).theme.value)
        } finally {
            data.clear("test-a"); data.clear("test-b"); settings.removeReminder("test-a")
            settings.setTheme(oldTheme); store.clear()
        }
    }
}

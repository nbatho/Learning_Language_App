package com.example.languagelearning.core.preferences

import android.content.Context
import com.example.languagelearning.domain.repository.AccountSecurityStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppTheme { System, Light, Dark }
data class ReminderSettings(val enabled: Boolean = false, val time: String = "19:00", val quietStart: String = "22:00", val quietEnd: String = "07:00")

class AppSettings(private val context: Context) : AccountSecurityStore {
    private val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
    private val mutablePasswordless = MutableStateFlow(prefs.getStringSet(PASSWORDLESS, emptySet()).orEmpty().toSet())
    override val passwordlessAccounts = mutablePasswordless.asStateFlow()
    override fun markPasswordless(userId: String, passwordless: Boolean) {
        val next = if (passwordless) mutablePasswordless.value + userId else mutablePasswordless.value - userId
        if (next == mutablePasswordless.value) return
        check(prefs.edit().putStringSet(PASSWORDLESS, next).commit())
        mutablePasswordless.value = next
    }
    private val mutableTheme = MutableStateFlow(runCatching { AppTheme.valueOf(prefs.getString("theme", "System")!!) }.getOrDefault(AppTheme.System))
    val theme = mutableTheme.asStateFlow()
    fun setTheme(value: AppTheme) {
        check(prefs.edit().putString("theme", value.name).commit())
        mutableTheme.value = value
    }
    fun reminder(userId: String): ReminderSettings {
        val p = reminderPrefs(userId)
        return ReminderSettings(p.getBoolean("enabled", false), p.getString("time", "19:00")!!,
            p.getString("quietStart", "22:00")!!, p.getString("quietEnd", "07:00")!!)
    }
    fun saveReminder(userId: String, value: ReminderSettings) {
        check(reminderPrefs(userId).edit().putBoolean("enabled", value.enabled).putString("time", value.time)
            .putString("quietStart", value.quietStart).putString("quietEnd", value.quietEnd).commit())
    }
    fun reminderPrefs(userId: String) = context.getSharedPreferences("reminder_$userId", Context.MODE_PRIVATE)
    fun removeReminder(userId: String) { check(reminderPrefs(userId).edit().clear().commit()) }

    private companion object { const val PASSWORDLESS = "passwordless_accounts" }
}

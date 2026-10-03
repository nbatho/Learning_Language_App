package com.example.languagelearning.core.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import com.example.languagelearning.LearningApplication
import com.example.languagelearning.MainActivity
import com.example.languagelearning.R
import com.example.languagelearning.core.preferences.ReminderSettings
import java.time.*
import java.util.concurrent.TimeUnit

fun inQuietHours(time: LocalTime, start: LocalTime, end: LocalTime): Boolean = when {
    start == end -> false
    start < end -> time >= start && time < end
    else -> time >= start || time < end
}

fun nextReminder(now: ZonedDateTime, settings: ReminderSettings): ZonedDateTime {
    val time = LocalTime.parse(settings.time)
    var next = now.toLocalDate().atTime(time).atZone(now.zone)
    if (!next.isAfter(now)) next = next.plusDays(1)
    val start = LocalTime.parse(settings.quietStart)
    val end = LocalTime.parse(settings.quietEnd)
    if (inQuietHours(next.toLocalTime(), start, end)) {
        if (start > end && next.toLocalTime() >= start) next = next.plusDays(1)
        next = next.toLocalDate().atTime(end).atZone(now.zone)
    }
    return next
}

class ReminderScheduler(private val context: Context) {
    private val work get() = WorkManager.getInstance(context)
    private val active = context.getSharedPreferences("active_reminder", Context.MODE_PRIVATE)
    val userId: String? get() = active.getString("userId", null)
    fun hasPermission(): Boolean {
        val channel = context.getSystemService(NotificationManager::class.java).getNotificationChannel("study_reminder")
        return channel?.importance != NotificationManager.IMPORTANCE_NONE && NotificationManagerCompat.from(context).areNotificationsEnabled() &&
            (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
    }
    fun schedule(userId: String, settings: ReminderSettings) {
        active.edit().putString("userId", userId).apply()
        enqueue(userId, settings, ExistingWorkPolicy.REPLACE)
    }
    fun next(userId: String, settings: ReminderSettings) = enqueue(userId, settings, ExistingWorkPolicy.APPEND_OR_REPLACE)
    private fun enqueue(userId: String, settings: ReminderSettings, policy: ExistingWorkPolicy) {
        if (!settings.enabled || !hasPermission()) { work.cancelUniqueWork("daily_reminder"); return }
        val now = ZonedDateTime.now()
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInputData(workDataOf("userId" to userId))
            .setInitialDelay(Duration.between(now, nextReminder(now, settings)).toMillis(), TimeUnit.MILLISECONDS).build()
        work.enqueueUniqueWork("daily_reminder", policy, request)
    }
    fun cancel(userId: String) {
        if (this.userId == userId) {
            active.edit().clear().apply()
            work.cancelUniqueWork("daily_reminder")
            NotificationManagerCompat.from(context).cancel(1)
        }
    }
}

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as LearningApplication).container
        val userId = inputData.getString("userId") ?: return Result.success()
        if (container.reminders.userId != userId) return Result.success()
        val settings = container.settings.reminder(userId)
        val now = ZonedDateTime.now()
        val prefs = container.settings.reminderPrefs(userId)
        val quiet = inQuietHours(now.toLocalTime(), LocalTime.parse(settings.quietStart), LocalTime.parse(settings.quietEnd))
        if (settings.enabled && container.reminders.hasPermission() && !quiet && prefs.getString("lastDate", null) != now.toLocalDate().toString()) {
            val manager = applicationContext.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel("study_reminder", "Nhắc học", NotificationManager.IMPORTANCE_DEFAULT))
            val intent = Intent(applicationContext, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            val pending = PendingIntent.getActivity(applicationContext, 1, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            val notification = NotificationCompat.Builder(applicationContext, "study_reminder")
                .setSmallIcon(R.drawable.ic_notification).setContentTitle("Học một chút mỗi ngày")
                .setContentText("Đến giờ học rồi. Tiếp tục hành trình của bạn nhé!")
                .setContentIntent(pending).setAutoCancel(true).build()
            try {
                manager.notify(1, notification)
                check(prefs.edit().putString("lastDate", now.toLocalDate().toString()).commit())
            } catch (_: SecurityException) { /* Permission can be revoked between check and notify. */ }
        }
        if (container.reminders.userId == userId) container.reminders.next(userId, settings)
        return Result.success()
    }
}

class ReminderTimeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val container = (context.applicationContext as LearningApplication).container
        container.reminders.userId?.let { container.reminders.schedule(it, container.settings.reminder(it)) }
    }
}

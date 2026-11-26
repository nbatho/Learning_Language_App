package com.example.languagelearning.core.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import com.example.languagelearning.BuildConfig
import com.example.languagelearning.LearningApplication
import com.example.languagelearning.MainActivity
import com.example.languagelearning.R
import com.example.languagelearning.data.auth.ExpectedAccount
import com.example.languagelearning.domain.error.errorKind
import com.example.languagelearning.domain.model.RegisterDeviceTokenCommand
import com.example.languagelearning.domain.repository.NotificationRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.Gson
import java.time.Instant
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal data class PushTaskAlert(
    val userId: String, val taskId: String, val eventKey: String,
    val scheduledAt: String, val expiresAt: String,
) {
    companion object {
        fun parse(data: Map<String, String>, currentUser: String?, now: Instant): PushTaskAlert? {
            val user = data["userId"]?.takeIf { it == currentUser } ?: return null
            val task = data["taskId"]?.takeIf { UUID_PATTERN.matches(it) } ?: return null
            val type = data["type"]?.takeIf { it in setOf("study_reminder", "due_reminder", "overdue_reminder") } ?: return null
            val key = data["eventKey"]?.takeIf { it.startsWith("$user/$task/$type/") && it.length <= 200 } ?: return null
            val scheduled = data["scheduledAt"]?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return null
            val expires = data["expiresAt"]?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return null
            if (!expires.isAfter(now) || !expires.isAfter(scheduled)) return null
            return PushTaskAlert(user, task, key, scheduled.toString(), expires.toString())
        }
    }
}

internal class PushNotifications(
    private val context: Context,
    private val repository: NotificationRepository,
    private val accountId: () -> String?,
) {
    private val prefs = context.getSharedPreferences("planner_push", Context.MODE_PRIVATE)
    private val lock = Mutex()
    private val gson = Gson()
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val work get() = WorkManager.getInstance(context)
    private val guard = Any()

    val configured = listOf(BuildConfig.FIREBASE_APP_ID, BuildConfig.FIREBASE_PROJECT_ID,
        BuildConfig.FIREBASE_API_KEY, BuildConfig.FIREBASE_SENDER_ID).all(String::isNotBlank)

    fun initialize() {
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "Nhắc lịch học", NotificationManager.IMPORTANCE_DEFAULT))
        // Remove alarms and posted reminders from builds before backend-managed reminders.
        work.cancelUniqueWork("daily_reminder")
        context.getSharedPreferences("active_reminder", Context.MODE_PRIVATE).edit().clear().apply()
        manager.cancel(1)
        if (!configured) return
        if (FirebaseApp.getApps(context).isEmpty()) FirebaseApp.initializeApp(context, FirebaseOptions.Builder()
            .setApplicationId(BuildConfig.FIREBASE_APP_ID).setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
            .setApiKey(BuildConfig.FIREBASE_API_KEY).setGcmSenderId(BuildConfig.FIREBASE_SENDER_ID).build())
        FirebaseMessaging.getInstance().isAutoInitEnabled = true
    }

    fun hasPermission(): Boolean = NotificationManagerCompat.from(context).areNotificationsEnabled() &&
        manager.getNotificationChannel(CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE &&
        (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)

    fun enqueue() {
        val user = accountId() ?: return
        if (!configured) return
        work.enqueueUniqueWork("push-device:$user", ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<PushRegistrationWorker>()
                .setInputData(workDataOf("userId" to user))
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS).build())
    }

    suspend fun register(user: String) = lock.withLock {
        if (!configured || accountId() != user) return@withLock
        val token = suspendCancellableCoroutine { continuation ->
            FirebaseMessaging.getInstance().token.addOnSuccessListener { continuation.resume(it) }
                .addOnFailureListener { continuation.resumeWithException(it) }
                .addOnCanceledListener { continuation.cancel() }
        }
        if (accountId() != user) return@withLock
        val installation = prefs.getString("installationId", null) ?: UUID.randomUUID().toString().also {
            check(prefs.edit().putString("installationId", it).commit())
        }
        val device = withContext(ExpectedAccount(user)) {
            repository.registerDeviceToken(RegisterDeviceTokenCommand(installation, "android", token))
        }
        if (accountId() == user) prefs.edit().putString("device:$user", device.id).apply()
    }

    suspend fun revokeBeforeDeletion(block: suspend () -> Unit) = lock.withLock {
        val user = accountId()
        val device = prefs.getString("device:$user", null)
        if (device != null) {
            try { repository.revokeDeviceToken(device) }
            catch (error: CancellationException) { throw error }
            catch (_: Exception) { /* Account deletion also invalidates every server session. */ }
        }
        try {
            block()
            if (user != null) clearUser(user, forgetAlerts = true)
        } finally { if (device != null && accountId() == user) enqueue() }
    }

    fun clearUser(user: String, forgetAlerts: Boolean = false) = synchronized(guard) {
        work.cancelUniqueWork("push-device:$user")
        val edit = prefs.edit().remove("device:$user")
        for ((ticket, alert) in alerts()) if (alert.userId == user) {
            manager.cancel(ticket, 0)
            // On sign-out the event key still deduplicates any replay after the user signs back in.
            if (forgetAlerts) edit.remove("alert:$ticket")
        }
        edit.apply()
    }

    fun receive(data: Map<String, String>) = synchronized(guard) {
        val now = Instant.now()
        val alert = PushTaskAlert.parse(data, accountId(), now) ?: return@synchronized
        if (!hasPermission()) return@synchronized
        val existing = alerts()
        val edit = prefs.edit()
        existing.filterValues { !Instant.parse(it.expiresAt).isAfter(now) }.keys.forEach { edit.remove("alert:$it") }
        if (existing.values.any { it.eventKey == alert.eventKey }) return@synchronized
        val ticket = UUID.randomUUID().toString()
        if (!edit.putString("alert:$ticket", gson.toJson(alert)).commit()) return@synchronized
        if (accountId() != alert.userId) return@synchronized
        val intent = Intent(context, MainActivity::class.java)
            .setData(Uri.parse("learninglanguage://planner/event/$ticket"))
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val pending = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification).setContentTitle("Nhắc lịch học")
            .setContentText("Mở lịch để xem buổi học của bạn.").setAutoCancel(true).setContentIntent(pending)
            .setTimeoutAfter(Instant.parse(alert.expiresAt).toEpochMilli() - now.toEpochMilli()).build()
        try { manager.notify(ticket, 0, notification) }
        catch (_: SecurityException) { prefs.edit().remove("alert:$ticket").apply() }
    }

    fun open(uri: Uri): PushTaskAlert? {
        if (uri.scheme != "learninglanguage" || uri.host != "planner" || uri.pathSegments.firstOrNull() != "event") return null
        val ticket = uri.lastPathSegment?.takeIf { UUID_PATTERN.matches(it) } ?: return null
        return alerts()[ticket]?.takeIf { it.userId == accountId() && Instant.parse(it.expiresAt).isAfter(Instant.now()) }
    }

    private fun alerts(): Map<String, PushTaskAlert> = prefs.all.mapNotNull { (key, value) ->
        if (key.startsWith("alert:") && value is String) runCatching {
            key.removePrefix("alert:") to gson.fromJson(value, PushTaskAlert::class.java)
        }.getOrNull() else null
    }.toMap()

    private companion object { const val CHANNEL = "planner_reminders" }
}

class PlannerMessagingService : FirebaseMessagingService() {
    private val push get() = (application as LearningApplication).pushNotifications
    override fun onNewToken(token: String) { push.enqueue() }
    override fun onMessageReceived(message: RemoteMessage) { push.receive(message.data) }
}

class PushRegistrationWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val user = inputData.getString("userId") ?: return Result.failure()
        val push = (applicationContext as LearningApplication).pushNotifications
        return try { push.register(user); Result.success() }
        catch (error: CancellationException) { throw error }
        catch (error: Exception) { if (error.errorKind.retryable) Result.retry() else Result.failure() }
    }
}

private val UUID_PATTERN = Regex("[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}")

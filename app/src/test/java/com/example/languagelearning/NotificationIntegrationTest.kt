package com.example.languagelearning

import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.notification.PushTaskAlert
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.notification.DefaultNotificationRepository
import com.example.languagelearning.data.notification.NotificationApi
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.model.*
import com.google.gson.JsonParser
import java.time.Instant
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

class NotificationIntegrationTest {
    @Test fun preferencesDeviceAndHistoryUseTheSignedInSession() = runBlocking {
        for (language in listOf("zh", "en")) MockWebServer().use { server ->
            val retrofit = createRetrofit(server.url("/api/v2/").toString())
            val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
                override fun read(): StoredToken? = null
                override fun write(token: StoredToken) = Unit
                override fun clear() = Unit
            })
            session.accept(AuthSession("access-$language", "refresh", Instant.now().plusSeconds(600).toString(),
                User("user-$language", "An", null, preferredLanguage = language)), session.version)
            val repository = DefaultNotificationRepository(retrofit.create(NotificationApi::class.java), session)
            fun enqueue(data: String) = server.enqueue(MockResponse().setHeader("Content-Type", "application/json")
                .setBody("""{"data":$data}"""))
            fun preferences(enabled: Boolean, version: Int, lead: Int = 15) =
                """{"enabled":$enabled,"timezone":"Asia/Ho_Chi_Minh","quietStart":"22:00","quietEnd":"07:00","reminderLeadMinutes":$lead,"version":$version}"""
            enqueue(preferences(false, 1))
            val stored = repository.getPreferences()
            assertFalse(stored.enabled)
            assertEquals(15, stored.reminderLeadMinutes)
            assertEquals("Bearer access-$language", server.takeRequest().getHeader("Authorization"))
            enqueue(preferences(true, 2))
            assertEquals(2, repository.updatePreferences(UpdateNotificationPreferencesCommand(true, "Asia/Ho_Chi_Minh", "22:00", "07:00")).version)
            val kept = JsonParser.parseString(server.takeRequest().body.readUtf8()).asJsonObject
            assertEquals("22:00", kept["quietStart"].asString)
            assertFalse("Không gửi thời gian nhắc thì máy chủ giữ giá trị cũ", kept.has("reminderLeadMinutes"))
            enqueue(preferences(true, 3, lead = 30))
            assertEquals(30, repository.updatePreferences(UpdateNotificationPreferencesCommand(true, "Asia/Ho_Chi_Minh", "22:00", "07:00", 30)).reminderLeadMinutes)
            assertEquals(30, JsonParser.parseString(server.takeRequest().body.readUtf8()).asJsonObject["reminderLeadMinutes"].asInt)
            assertTrue("Giá trị ngoài danh sách bị chặn trước khi gửi", runCatching {
                repository.updatePreferences(UpdateNotificationPreferencesCommand(true, "Asia/Ho_Chi_Minh", "22:00", "07:00", 7))
            }.isFailure)
            enqueue("""{"id":"device","status":"active"}""")
            val receipt = repository.registerDeviceToken(RegisterDeviceTokenCommand("installation", "android", "token"))
            assertEquals("installation", JsonParser.parseString(server.takeRequest().body.readUtf8()).asJsonObject["installationId"].asString)
            enqueue("""{"items":[{"id":"event","type":"study_reminder","scheduledAt":"2026-11-25T10:00:00Z","status":"completed"}],"nextCursor":"more"}""")
            val page = repository.listEvents(20, null)
            assertEquals("completed", page.items.single().status)
            assertEquals("more", page.nextCursor)
            assertEquals("/api/v2/notifications/events?limit=20", server.takeRequest().path)
            enqueue("""{"items":[],"nextCursor":null}""")
            assertNull(repository.listEvents(20, page.nextCursor).nextCursor)
            assertEquals("more", server.takeRequest().requestUrl!!.queryParameter("cursor"))
            enqueue("""{"success":true}""")
            repository.revokeDeviceToken(receipt.id)
            val revoke = server.takeRequest()
            assertEquals("DELETE", revoke.method)
            assertEquals("/api/v2/notifications/devices/device", revoke.path)
        }
    }

    @Test fun dataOnlyAlertsRejectWrongAccountExpiredEventsAndUnrelatedKeys() {
        val now = Instant.parse("2026-11-26T12:00:00Z")
        val task = "d0bafddd-8035-450a-8869-bd8049419b60"
        val data = mapOf("userId" to "user", "taskId" to task, "type" to "study_reminder",
            "eventKey" to "user/$task/study_reminder/1", "scheduledAt" to "2026-11-26T11:58:00Z", "expiresAt" to "2026-11-26T12:20:00Z")
        assertEquals(task, PushTaskAlert.parse(data, "user", now)?.taskId)
        assertNull(PushTaskAlert.parse(data, "different", now))
        assertNull(PushTaskAlert.parse(data, null, now))
        assertNull(PushTaskAlert.parse(data, "user", now.plusSeconds(1200)))
        assertNull(PushTaskAlert.parse(data + ("eventKey" to "another"), "user", now))
    }
}

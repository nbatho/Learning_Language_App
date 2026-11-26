package com.example.languagelearning

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.*
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.profile.*
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.data.progress.DefaultProgressRepository
import com.example.languagelearning.data.progress.ProgressApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.google.gson.JsonParser
import java.time.Instant
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.*
import org.junit.Assert.*
import org.junit.Test

class PersonalRepositoriesTest {
    private val user = """{"id":"user","displayName":"Tên server","email":null,"preferredLanguage":"en","timezone":"Europe/Paris","uiLocale":"vi","explanationLocale":"en","roles":[]}"""
    private fun response(body: String, status: Int = 200) = MockResponse().setResponseCode(status).setHeader("Content-Type", "application/json").setBody(body)
    private fun session(server: MockWebServer): SessionManager {
        val retrofit = createRetrofit(server.url("/api/v2/").toString())
        return SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), object : TokenStore {
            override fun read(): StoredToken? = null
            override fun write(token: StoredToken) = Unit
            override fun clear() = Unit
        }).apply { accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "An", null)), version) }
    }
    @Test fun preferencesSendOnlyAllowedFieldsAndUpdateSessionWithServerProfile() = runBlocking {
        MockWebServer().use { server ->
            val retrofit = createRetrofit(server.url("/api/v2/").toString())
            val session = session(server)
            val repository = DefaultProfileRepository(retrofit.create(UserApi::class.java), retrofit.create(AuthApi::class.java), session)
            server.enqueue(response("""{"data":$user}"""))
            val result = repository.savePreferences(LearningPreferences("en", "Europe/Paris", "vi", "en"))
            val request = server.takeRequest()
            assertEquals("PATCH", request.method)
            // PATCH /users/me, so the backend can retire /users/me/preferences (decisions-pending.md §13).
            assertEquals("/api/v2/users/me", request.path)
            assertEquals("Bearer access", request.getHeader("Authorization"))
            val json = JsonParser.parseString(request.body.readUtf8()).asJsonObject
            assertEquals(setOf("preferredLanguage", "timezone", "uiLocale", "explanationLocale"), json.keySet())
            assertEquals("Europe/Paris", json["timezone"].asString)
            assertEquals("en", result.preferredLanguage)
            assertEquals(result, session.state.value.user)
            server.enqueue(response("""{"data":$user}"""))
            repository.savePreferences(LearningPreferences(null, "Europe/Paris", "vi", "en"))
            assertFalse(JsonParser.parseString(server.takeRequest().body.readUtf8()).asJsonObject.has("preferredLanguage"))
        }
    }
    @Test fun statsUseCalendarQueryAndKeepNullAccuracyInsteadOfInventingZero() = runBlocking {
        MockWebServer().use { server ->
            val retrofit = createRetrofit(server.url("/api/v2/").toString())
            val repo = DefaultProgressRepository(retrofit.create(ProgressApi::class.java), session(server))
            for (monthly in listOf(false, true)) {
                server.enqueue(response("""{"data":{"from":"2026-10-01","to":"2026-11-01","timezone":"Asia/Ho_Chi_Minh","activeSeconds":120,"completedLessons":2,"reviewedLexemes":7,"accuracy":null}}"""))
                val stats = repo.stats(monthly, "2026-10-01", "Asia/Ho_Chi_Minh")
                assertEquals(2, stats.completedLessons); assertNull(stats.accuracy)
                val request = server.takeRequest()
                assertEquals("GET", request.method)
                assertEquals("/api/v2/progress/stats/${if (monthly) "monthly" else "weekly"}", request.requestUrl!!.encodedPath)
                assertEquals("2026-10-01", request.requestUrl!!.queryParameter("from"))
                assertEquals("Asia/Ho_Chi_Minh", request.requestUrl!!.queryParameter("timezone"))
                assertNull(request.requestUrl!!.queryParameter("userId"))
                assertEquals("Bearer access", request.getHeader("Authorization"))
            }
        }
    }
    @Test fun errorsAndMissingDataNeverTurnIntoSampleStatsOrSuccessfulPreferenceSave() = runBlocking {
        MockWebServer().use { server ->
            val retrofit = createRetrofit(server.url("/api/v2/").toString())
            val session = session(server)
            val repo = DefaultProgressRepository(retrofit.create(ProgressApi::class.java), session)
            val profile = DefaultProfileRepository(retrofit.create(UserApi::class.java), retrofit.create(AuthApi::class.java), session)
            for (status in listOf(403, 422, 501, 503)) {
                server.enqueue(response("""{"error":{"code":"FAIL"}}""", status))
                assertEquals(status, (runCatching { repo.stats(false, "2026-10-01", "UTC") }.exceptionOrNull() as AppException).status)
            }
            server.enqueue(response("{}"))
            assertEquals("INVALID_RESPONSE", (runCatching { repo.stats(false, "2026-10-01", "UTC") }.exceptionOrNull() as AppException).code)
            server.enqueue(response("""{"error":{"code":"VALIDATION_ERROR"}}""", 422))
            assertTrue(runCatching { profile.savePreferences(LearningPreferences("en", "UTC", "vi", "vi")) }.isFailure)
            assertEquals("An", session.state.value.user!!.displayName)
        }
    }
}

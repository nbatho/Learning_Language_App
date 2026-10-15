package com.example.languagelearning

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.*
import com.example.languagelearning.data.auth.ApiAuthRepository
import com.example.languagelearning.domain.model.*
import kotlinx.coroutines.*
import okhttp3.mockwebserver.*
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.time.Instant
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class SessionManagerTest {
    private class MemoryStore(var token: StoredToken? = null) : TokenStore {
        override fun read() = token
        override fun write(token: StoredToken) { this.token = token }
        override fun clear() { token = null }
    }
    private fun api(server: MockWebServer) = Retrofit.Builder().baseUrl(server.url("/api/v2/"))
        .addConverterFactory(GsonConverterFactory.create()).build().create(LearningApi::class.java)
    private val user = User("user-a", "An", "an@example.com")
    private fun session(expired: Boolean = false) = AuthSession("old", "refresh-old",
        Instant.now().plusSeconds(if (expired) -10 else 3600).toString(), user)
    private fun tokensJson() = """{"data":{"accessToken":"new","refreshToken":"refresh-new","expiresAt":"${Instant.now().plusSeconds(3600)}"}}"""
    private fun json(body: String, status: Int = 200) = MockResponse().setResponseCode(status).setHeader("Content-Type", "application/json").setBody(body)

    @Test fun concurrent401RequestsRotateOnlyOnce() = runBlocking {
        MockWebServer().use { server ->
            val refreshes = AtomicInteger()
            server.dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse = when {
                    request.path!!.endsWith("token/refresh") -> { refreshes.incrementAndGet(); json(tokensJson()).setBodyDelay(100, TimeUnit.MILLISECONDS) }
                    request.getHeader("Authorization") == "Bearer old" -> json("{}", 401)
                    else -> json("""{"data":{"id":"user-a","displayName":"An","email":"an@example.com"}}""")
                }
            }
            val api = api(server)
            val store = MemoryStore()
            val manager = SessionManager(api, store)
            manager.accept(session(), manager.version)
            coroutineScope { List(10) { async(Dispatchers.Default) { manager.authorized { api.profile(it).data } } }.awaitAll() }
            assertEquals(1, refreshes.get())
            assertEquals("refresh-new", store.token?.refreshToken)
            assertFalse(store.token!!.refreshPending)
        }
    }

    @Test fun invalidRefreshClearsSessionAndOwnedData() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(json("""{"error":{"code":"INVALID_REFRESH_TOKEN"}}""", 401))
            val store = MemoryStore(StoredToken("old-refresh", "user-a"))
            val cleared = mutableListOf<String>()
            val manager = SessionManager(api(server), store, cleared::add)
            manager.restore()
            assertNull(store.token)
            assertNull(manager.state.value.user)
            assertEquals(listOf("user-a"), cleared)
        }
    }

    @Test fun serverUnavailableKeepsRefreshForExplicitRetry() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(json("""{"error":{"code":"AUTH_NOT_CONFIGURED"}}""", 503))
            val store = MemoryStore(StoredToken("old-refresh", "user-a"))
            val manager = SessionManager(api(server), store)
            manager.restore()
            assertEquals("old-refresh", store.token?.refreshToken)
            assertFalse(store.token!!.refreshPending)
            assertNotNull(manager.state.value.error)
        }
    }

    @Test fun ambiguousRefreshNeverReplaysAfterProcessRestart() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))
            val store = MemoryStore(StoredToken("old-refresh", "user-a"))
            val manager = SessionManager(api(server), store)
            manager.restore()
            assertTrue(store.token!!.refreshPending)
            SessionManager(api(server), store).restore()
            assertEquals(1, server.requestCount)
        }
    }

    @Test fun responseArrivingAfterLogoutCannotRestoreSession() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(json("""{"data":{"accessToken":"late","refreshToken":"late-refresh","expiresAt":"${Instant.now().plusSeconds(3600)}","user":{"id":"user-a","displayName":"An","email":"an@example.com"}}}""").setBodyDelay(200, TimeUnit.MILLISECONDS))
            val store = MemoryStore()
            val manager = SessionManager(api(server), store)
            val repository = ApiAuthRepository(api(server), manager)
            val login = async(Dispatchers.Default) { runCatching { repository.login("an@example.com", "password") } }
            withContext(Dispatchers.IO) { server.takeRequest(2, TimeUnit.SECONDS) }
            manager.clear()
            assertTrue(login.await().isFailure)
            assertNull(store.token)
            assertNull(manager.state.value.user)
        }
    }

    @Test fun expiredAccessIsRefreshedOnlyToRevokeOnLogout() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(json(tokensJson()))
            server.enqueue(json("""{"data":{"success":true}}"""))
            val store = MemoryStore()
            val manager = SessionManager(api(server), store)
            manager.accept(session(expired = true), manager.version)
            assertTrue(manager.logout())
            assertNull(store.token)
            assertEquals("/api/v2/auth/token/refresh", server.takeRequest().path)
            assertEquals("Bearer new", server.takeRequest().getHeader("Authorization"))
        }
    }
}

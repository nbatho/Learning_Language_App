package com.example.languagelearning

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.*
import com.example.languagelearning.data.auth.*
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.profile.DefaultProfileRepository
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import java.io.IOException
import java.time.Instant
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.*
import okhttp3.mockwebserver.*
import org.junit.Assert.*
import org.junit.Test

class SessionManagerTest {
    private class MemoryStore(var token: StoredToken? = null) : TokenStore {
        override fun read() = token
        override fun write(token: StoredToken) { this.token = token }
        override fun clear() { token = null }
    }
    private fun retrofit(server: MockWebServer) = createRetrofit(server.url("/api/v2/").toString())
    private fun authApi(server: MockWebServer) = retrofit(server).create(AuthApi::class.java)
    private fun userApi(server: MockWebServer) = retrofit(server).create(UserApi::class.java)
    private fun manager(server: MockWebServer, store: TokenStore, onClear: (String) -> Unit = {}) =
        SessionManager(authApi(server), userApi(server), store, onClear = onClear)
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
            val users = userApi(server)
            val store = MemoryStore()
            val manager = manager(server, store)
            manager.accept(session(), manager.version)
            coroutineScope { List(10) { async(Dispatchers.Default) { manager.authorized { users.getProfile(it).requireData() } } }.awaitAll() }
            assertEquals(1, refreshes.get())
            assertEquals("refresh-new", store.token?.refreshToken)
            assertFalse(store.token!!.refreshPending)
        }
    }

    @Test fun invalidRefreshClearsSessionAndOwnedData() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(json("""{"error":{"code":"UNAUTHORIZED"}}""", 401))
            val store = MemoryStore(StoredToken("old-refresh", "user-a"))
            val cleared = mutableListOf<String>()
            val manager = manager(server, store, cleared::add)
            manager.restore()
            assertNull(store.token)
            assertNull(manager.state.value.user)
            assertEquals(listOf("user-a"), cleared)
        }
    }

    @Test fun serverUnavailableKeepsRefreshForExplicitRetry() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(json("""{"error":{"code":"SERVICE_UNAVAILABLE"}}""", 503))
            val store = MemoryStore(StoredToken("old-refresh", "user-a"))
            val manager = manager(server, store)
            manager.restore()
            assertEquals("old-refresh", store.token?.refreshToken)
            assertFalse(store.token!!.refreshPending)
            assertNotNull(manager.state.value.error)
        }
    }

    @Test fun savedProfileOpensTheAppWhileTheSessionIsConfirmed() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(json(tokensJson()).setBodyDelay(300, TimeUnit.MILLISECONDS))
            server.enqueue(json("""{"data":{"id":"user-a","displayName":"An mới","email":"an@example.com","timezone":"UTC","uiLocale":"vi","explanationLocale":"vi","roles":[]}}"""))
            val cache = com.example.languagelearning.core.cache.FileSnapshotCache(java.nio.file.Files.createTempDirectory("session").toFile(), "1")
            cache.write("user-a", "session.user", user)
            val manager = SessionManager(authApi(server), userApi(server), MemoryStore(StoredToken("old-refresh", "user-a")), snapshots = cache)
            val restoring = async(Dispatchers.Default) { manager.restore() }
            withTimeout(2_000) { while (manager.state.value.user == null) delay(10) }
            assertFalse(manager.state.value.loading)
            assertEquals("An", manager.state.value.user!!.displayName)
            restoring.await()
            assertEquals("An mới", manager.state.value.user!!.displayName)
            assertEquals("An mới", cache.read("user-a", "session.user", User::class.java)!!.displayName)
        }
    }

    @Test fun savedProfileStaysAvailableWhenTheSessionCannotBeConfirmed() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(json("""{"error":{"code":"SERVICE_UNAVAILABLE"}}""", 503))
            val cache = com.example.languagelearning.core.cache.FileSnapshotCache(java.nio.file.Files.createTempDirectory("session").toFile(), "1")
            cache.write("user-a", "session.user", user)
            val manager = SessionManager(authApi(server), userApi(server), MemoryStore(StoredToken("old-refresh", "user-a")), snapshots = cache)
            manager.restore()
            assertEquals(user, manager.state.value.user)
            assertNotNull(manager.state.value.error)
        }
    }

    @Test fun ambiguousRefreshNeverReplaysAfterProcessRestart() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))
            val store = MemoryStore(StoredToken("old-refresh", "user-a"))
            val manager = manager(server, store)
            manager.restore()
            assertTrue(store.token!!.refreshPending)
            manager(server, store).restore()
            assertEquals(1, server.requestCount)
        }
    }

    @Test fun responseArrivingAfterLogoutCannotRestoreSession() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(json("""{"data":{"accessToken":"late","refreshToken":"late-refresh","expiresAt":"${Instant.now().plusSeconds(3600)}","user":{"id":"user-a","displayName":"An","email":"an@example.com"}}}""").setBodyDelay(200, TimeUnit.MILLISECONDS))
            val store = MemoryStore()
            val manager = manager(server, store)
            val repository = DefaultAuthRepository(authApi(server), manager)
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
            val manager = manager(server, store)
            manager.accept(session(expired = true), manager.version)
            assertTrue(manager.logout())
            assertNull(store.token)
            assertEquals("/api/v2/auth/token/refresh", server.takeRequest().path)
            assertEquals("Bearer new", server.takeRequest().getHeader("Authorization"))
        }
    }

    @Test fun rejectedGoogleTokenOnLinkKeepsSession() = runBlocking {
        MockWebServer().use { server ->
            server.dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse =
                    if (request.path!!.endsWith("token/refresh")) json(tokensJson()) else json("""{"error":{"code":"UNAUTHORIZED"}}""", 401)
            }
            val store = MemoryStore()
            val manager = manager(server, store)
            manager.accept(session(), manager.version)
            val error = runCatching { DefaultProfileRepository(userApi(server), authApi(server), manager).linkGoogle("bad-id-token") }.exceptionOrNull()
            assertEquals(GOOGLE_REJECTED, (error as AppException).message)
            assertEquals(user, manager.state.value.user)
            assertNotNull(store.token)
        }
    }

    @Test fun loginErrorsAreExplainedByStatus() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(json("""{"error":{"code":"UNAUTHORIZED"}}""", 401))
            server.enqueue(json("""{"error":{"code":"FORBIDDEN"}}""", 403))
            server.enqueue(json("""{"requestId":"r1"}"""))
            val repository = DefaultAuthRepository(authApi(server), manager(server, MemoryStore()))
            suspend fun failure() = runCatching { repository.login("an@example.com", "password") }.exceptionOrNull() as AppException
            assertEquals("Email hoặc mật khẩu chưa đúng.", failure().message)
            assertEquals("EMAIL_NOT_VERIFIED", failure().code)
            assertEquals("INVALID_RESPONSE", failure().code)
        }
    }

    @Test fun linkingUsesThePasswordSessionAndPersistsItOnlyOnSuccess() = runBlocking {
        for (linkStatus in listOf(200, 409)) {
            MockWebServer().use { server ->
                server.enqueue(json("""{"data":{"accessToken":"password-session","refreshToken":"refresh","expiresAt":"${Instant.now().plusSeconds(3600)}","user":{"id":"user-a","displayName":"An","email":"an@example.com","timezone":"Asia/Ho_Chi_Minh","uiLocale":"vi","explanationLocale":"vi","roles":[]}}}"""))
                server.enqueue(if (linkStatus == 200) json("""{"data":{"success":true}}""") else
                    json("""{"error":{"code":"CONFLICT"}}""", linkStatus))
                server.enqueue(json("""{"data":{"success":true}}"""))
                val store = MemoryStore()
                val manager = manager(server, store)
                val repository = DefaultAuthRepository(authApi(server), manager)
                val result = runCatching { repository.loginAndLinkGoogle(GoogleCredential("an@example.com", "google-token"), "password123") }

                assertEquals("/api/v2/auth/login", server.takeRequest(2, TimeUnit.SECONDS)?.path)
                val link = checkNotNull(server.takeRequest(2, TimeUnit.SECONDS)) { "Missing link request: ${result.exceptionOrNull()}" }
                assertEquals("/api/v2/auth/google/link", link.path)
                assertEquals("Bearer password-session", link.getHeader("Authorization"))
                assertEquals("""{"idToken":"google-token"}""", link.body.readUtf8())
                if (linkStatus == 200) {
                    result.getOrThrow()
                    assertEquals(user, manager.state.value.user)
                    assertEquals("refresh", store.token?.refreshToken)
                } else {
                    assertEquals(409, (result.exceptionOrNull() as AppException).status)
                    assertNull(manager.state.value.user)
                    assertNull(store.token)
                    val logout = checkNotNull(server.takeRequest(2, TimeUnit.SECONDS))
                    assertEquals("/api/v2/auth/logout", logout.path)
                    assertEquals("Bearer password-session", logout.getHeader("Authorization"))
                }
            }
        }
    }
}

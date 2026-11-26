package com.example.languagelearning

import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.error.errorKind
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.model.AuthSession
import com.example.languagelearning.domain.model.User
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.Assert.*
import org.junit.Test

class LogoutAllTest {
    private class MemoryStore : TokenStore {
        var token: StoredToken? = null
        override fun read() = token
        override fun write(token: StoredToken) { this.token = token }
        override fun clear() { token = null }
    }

    private class Fixture(server: MockWebServer) {
        private val retrofit = createRetrofit(server.url("/api/v2/").toString())
        val store = MemoryStore()
        val cleared = mutableListOf<String>()
        val manager = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), store,
            onClear = { cleared += it }).apply {
            accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user-a", "An", null)), version)
        }
    }

    private fun json(body: String, status: Int = 200) = MockResponse().setResponseCode(status)
        .setHeader("Content-Type", "application/json").setBody(body)

    @Test fun confirmedRevocationClearsTheLocalSessionAndItsData() = runBlocking {
        MockWebServer().use { server ->
            val f = Fixture(server)
            server.enqueue(json("""{"data":{"success":true}}"""))
            f.manager.logoutAll()
            val request = server.takeRequest()
            assertEquals("POST", request.method)
            assertEquals("/api/v2/auth/logout-all", request.path)
            assertEquals("Bearer access", request.getHeader("Authorization"))
            assertNull(f.manager.state.value.user)
            assertNull(f.store.token)
            assertEquals(listOf("user-a"), f.cleared)
        }
    }

    @Test fun unconfirmedRevocationKeepsTheAccountSignedIn() = runBlocking {
        MockWebServer().use { server ->
            val f = Fixture(server)
            server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))
            val lost = runCatching { f.manager.logoutAll() }.exceptionOrNull()
            assertTrue(lost is IOException)
            server.enqueue(json("""{"error":{"code":"SERVICE_UNAVAILABLE","message":"Database unavailable.","details":[]}}""", 503))
            val unavailable = runCatching { f.manager.logoutAll() }.exceptionOrNull() as AppException
            assertEquals(ErrorKind.UNAVAILABLE, unavailable.errorKind)
            server.enqueue(json("""{"data":{"success":false}}"""))
            assertEquals("INVALID_RESPONSE", (runCatching { f.manager.logoutAll() }.exceptionOrNull() as AppException).code)
            assertEquals("user-a", f.manager.state.value.user?.id)
            assertNotNull(f.store.token)
            assertTrue(f.cleared.isEmpty())
        }
    }
}

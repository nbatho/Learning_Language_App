package com.example.languagelearning

import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.profile.DefaultProfileRepository
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.model.AuthSession
import com.example.languagelearning.domain.model.User
import com.google.gson.JsonParser
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.Assert.*
import org.junit.Test

class DeleteAccountTest {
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
        val session = SessionManager(retrofit.create(AuthApi::class.java), retrofit.create(UserApi::class.java), store,
            onClear = { cleared += it }).apply {
            accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user-a", "An", null)), version)
        }
        val profile = DefaultProfileRepository(retrofit.create(UserApi::class.java), retrofit.create(AuthApi::class.java), session)
        fun signedIn() = session.state.value.user != null && store.token != null && cleared.isEmpty()
    }

    private fun json(body: String, status: Int = 200) = MockResponse().setResponseCode(status)
        .setHeader("Content-Type", "application/json").setBody(body)
    private val ok = """{"data":{"success":true}}"""

    @Test fun passwordConfirmationDeletesThenClearsTheDevice() = runBlocking {
        MockWebServer().use { server ->
            val f = Fixture(server)
            server.enqueue(json(ok))
            f.profile.deleteAccount(password = "secret-pass")
            val request = server.takeRequest()
            assertEquals("DELETE", request.method)
            assertEquals("/api/v2/users/me", request.path)
            assertEquals("Bearer access", request.getHeader("Authorization"))
            assertEquals("Chỉ gửi một cách xác nhận", JsonParser.parseString("""{"password":"secret-pass"}"""), JsonParser.parseString(request.body.readUtf8()))
            assertNull(f.session.state.value.user)
            assertNull(f.store.token)
            assertEquals("Dữ liệu cục bộ của tài khoản bị xóa", listOf("user-a"), f.cleared)
        }
    }

    @Test fun googleConfirmationSendsOnlyTheIdToken() = runBlocking {
        MockWebServer().use { server ->
            val f = Fixture(server)
            server.enqueue(json(ok))
            f.profile.deleteAccount(idToken = "google-id-token")
            assertEquals(JsonParser.parseString("""{"idToken":"google-id-token"}"""), JsonParser.parseString(server.takeRequest().body.readUtf8()))
            assertNull(f.session.state.value.user)
        }
    }

    @Test fun nothingLocalIsRemovedUnlessTheBackendConfirms() = runBlocking {
        MockWebServer().use { server ->
            val f = Fixture(server)
            server.enqueue(json("""{"error":{"code":"FORBIDDEN","message":"Could not confirm this account.","details":[]}}""", 403))
            val wrong = runCatching { f.profile.deleteAccount(password = "wrong") }.exceptionOrNull() as AppException
            assertEquals(ErrorKind.FORBIDDEN, wrong.kind)
            assertEquals("Chưa xác nhận được tài khoản. Kiểm tra mật khẩu hoặc chọn đúng tài khoản Google.", wrong.message)
            server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))
            assertTrue(runCatching { f.profile.deleteAccount(password = "secret-pass") }.exceptionOrNull() is IOException)
            server.enqueue(json("""{"data":{"success":false}}"""))
            assertEquals("INVALID_RESPONSE", (runCatching { f.profile.deleteAccount(password = "secret-pass") }.exceptionOrNull() as AppException).code)
            assertTrue(f.signedIn())
        }
    }

    @Test fun exactlyOneConfirmationIsRequired() = runBlocking {
        MockWebServer().use { server ->
            val f = Fixture(server)
            assertTrue(runCatching { f.profile.deleteAccount() }.exceptionOrNull() is IllegalArgumentException)
            assertTrue(runCatching { f.profile.deleteAccount("p", "t") }.exceptionOrNull() is IllegalArgumentException)
            assertEquals(0, server.requestCount)
            assertTrue(f.signedIn())
        }
    }
}

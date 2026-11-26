package com.example.languagelearning

import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.DefaultAuthRepository
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.profile.DefaultProfileRepository
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.error.FieldViolation
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.AccountSecurityStore
import com.example.languagelearning.domain.repository.ProfileRepository
import com.example.languagelearning.domain.validation.AccountValidationError
import com.example.languagelearning.domain.validation.AccountValidator
import com.example.languagelearning.feature.profile.ChangePasswordViewModel
import com.google.gson.JsonParser
import java.time.Instant
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChangePasswordTest {
    private fun json(body: String, status: Int = 200) = MockResponse().setResponseCode(status)
        .setHeader("Content-Type", "application/json").setBody(body)
    private fun failure(status: Int, code: String, details: String = "[]") =
        json("""{"error":{"code":"$code","message":"backend text","details":$details},"requestId":"r"}""", status)

    private fun session(server: MockWebServer): Pair<SessionManager, AuthApi> {
        val retrofit = createRetrofit(server.url("/api/v2/").toString())
        val auth = retrofit.create(AuthApi::class.java)
        val session = SessionManager(auth, retrofit.create(UserApi::class.java), object : TokenStore {
            override fun read(): StoredToken? = null
            override fun write(token: StoredToken) = Unit
            override fun clear() = Unit
        })
        session.accept(AuthSession("access", "refresh", Instant.now().plusSeconds(3600).toString(), User("user", "An", null)), session.version)
        return session to auth
    }

    @Test fun validatorMirrorsTheBackendRules() {
        assertTrue(AccountValidator.passwordChange("old-pass", "new-pass-1", "new-pass-1").valid)
        assertEquals(AccountValidationError.LOGIN_PASSWORD, AccountValidator.passwordChange("", "new-pass-1", "new-pass-1").current)
        assertEquals(AccountValidationError.PASSWORD_SHORT, AccountValidator.passwordChange("old", "short", "short").new)
        // 24 three-byte characters = 72 bytes is the limit; one more is rejected.
        assertNull(AccountValidator.passwordChange("old", "ệ".repeat(24), "ệ".repeat(24)).new)
        assertEquals(AccountValidationError.PASSWORD_BYTES, AccountValidator.passwordChange("old", "ệ".repeat(25), "ệ".repeat(25)).new)
        assertEquals(AccountValidationError.PASSWORD_SAME, AccountValidator.passwordChange("same-pass", "same-pass", "same-pass").new)
        assertEquals(AccountValidationError.PASSWORD_MISMATCH, AccountValidator.passwordChange("old", "new-pass-1", "new-pass-2").confirmation)
    }

    @Test fun repositorySendsTheContractBodyAndMapsEachRejection() = runBlocking {
        MockWebServer().use { server ->
            val (session, auth) = session(server)
            val profile = DefaultProfileRepository(createRetrofit(server.url("/api/v2/").toString()).create(UserApi::class.java), auth, session)
            server.enqueue(json("""{"data":{"success":true}}"""))
            profile.changePassword("old-pass", "new-pass-1")
            val request = server.takeRequest()
            assertEquals("POST", request.method)
            assertEquals("/api/v2/auth/password/change", request.path)
            assertEquals("Bearer access", request.getHeader("Authorization"))
            assertEquals(JsonParser.parseString("""{"currentPassword":"old-pass","newPassword":"new-pass-1"}"""), JsonParser.parseString(request.body.readUtf8()))

            suspend fun rejected(response: MockResponse): AppException {
                server.enqueue(response)
                return runCatching { profile.changePassword("old-pass", "new-pass-1") }.exceptionOrNull() as AppException
            }
            // The backend answers a wrong current password with 403, not 401, so the session is not refreshed or dropped.
            val wrong = rejected(failure(403, "FORBIDDEN"))
            assertEquals(ErrorKind.FORBIDDEN, wrong.kind)
            assertEquals("Mật khẩu hiện tại chưa đúng.", wrong.message)
            assertNotNull(session.state.value.user)
            val google = rejected(failure(409, "CONFLICT"))
            assertEquals("Tài khoản này đăng nhập bằng Google nên chưa có mật khẩu để đổi.", google.message)
            val same = rejected(failure(422, "VALIDATION_ERROR", """[{"field":"body.newPassword","message":"Must differ"}]"""))
            assertEquals(setOf("newPassword"), same.fieldErrors.keys)
            assertEquals(4, server.requestCount)
        }
    }

    @Test fun passwordSignInProvesTheAccountHasAPassword() = runBlocking {
        MockWebServer().use { server ->
            val (session, auth) = session(server)
            val signedIn = mutableListOf<String>()
            val repository = DefaultAuthRepository(auth, session) { signedIn += it }
            server.enqueue(json("""{"data":{"accessToken":"a","refreshToken":"r","expiresAt":"${Instant.now().plusSeconds(3600)}","user":{"id":"user-2","displayName":"Bình","email":"b@example.com","preferredLanguage":"zh","timezone":"Asia/Ho_Chi_Minh","uiLocale":"vi","explanationLocale":"vi","roles":["learner"],"createdAt":"2026-11-01T00:00:00Z","updatedAt":"2026-11-01T00:00:00Z"}}}"""))
            repository.login("b@example.com", "secret-pass")
            assertEquals(listOf("user-2"), signedIn)
        }
    }

    private class FakeProfile : ProfileRepository {
        var error: Exception? = null
        val calls = mutableListOf<Pair<String, String>>()
        var gate: CompletableDeferred<Unit>? = null
        override suspend fun changePassword(currentPassword: String, newPassword: String) {
            calls += currentPassword to newPassword
            gate?.await()
            error?.let { throw it }
        }
        override suspend fun load(): User = throw UnsupportedOperationException()
        override suspend fun saveName(name: String): User = throw UnsupportedOperationException()
        override suspend fun savePreferences(preferences: LearningPreferences): User = throw UnsupportedOperationException()
        override suspend fun linkGoogle(idToken: String) = throw UnsupportedOperationException()
        override suspend fun deleteAccount(password: String?, idToken: String?) = throw UnsupportedOperationException()
        override suspend fun listRoles(userId: String): List<String> = throw UnsupportedOperationException()
        override suspend fun assignRole(command: AssignRoleCommand) = throw UnsupportedOperationException()
        override suspend fun revokeRole(role: String, userId: String) = throw UnsupportedOperationException()
    }

    private class MemorySecurity : AccountSecurityStore {
        override val passwordlessAccounts = MutableStateFlow(emptySet<String>())
        override fun markPasswordless(userId: String, passwordless: Boolean) {
            passwordlessAccounts.value = if (passwordless) passwordlessAccounts.value + userId else passwordlessAccounts.value - userId
        }
    }

    private fun run(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try { block() } finally { Dispatchers.resetMain() }
    }

    private fun ChangePasswordViewModel.fill(current: String, new: String, confirmation: String = new) {
        current(current); new(new); confirmation(confirmation)
    }

    @Test fun invalidFormIsNotSentAndSuccessClearsThePasswords() = run {
        val profile = FakeProfile()
        val model = ChangePasswordViewModel(profile, MemorySecurity()).apply { initialize("user") }
        model.fill("old-pass", "short", "other")
        model.submit(); advanceUntilIdle()
        assertTrue(profile.calls.isEmpty())
        assertEquals("Mật khẩu cần ít nhất 8 ký tự.", model.state.value.newError)
        assertEquals("Mật khẩu nhập lại chưa khớp.", model.state.value.confirmationError)

        model.fill("old-pass", "new-pass-1")
        profile.gate = CompletableDeferred()
        model.submit(); model.submit(); runCurrent()
        assertTrue(model.state.value.busy)
        profile.gate!!.complete(Unit); advanceUntilIdle()
        assertEquals("Chỉ gửi một lần", listOf("old-pass" to "new-pass-1"), profile.calls)
        val state = model.state.value
        assertTrue(state.done)
        assertEquals("", state.current + state.new + state.confirmation)
    }

    @Test fun wrongCurrentPasswordClearsOnlyThatField() = run {
        val profile = FakeProfile().apply { error = AppException("FORBIDDEN", "Mật khẩu hiện tại chưa đúng.", status = 403) }
        val model = ChangePasswordViewModel(profile, MemorySecurity()).apply { initialize("user") }
        model.fill("bad-pass", "new-pass-1")
        model.submit(); advanceUntilIdle()
        assertEquals("Mật khẩu hiện tại chưa đúng.", model.state.value.currentError)
        assertEquals("", model.state.value.current)
        assertEquals("new-pass-1", model.state.value.new)
        assertFalse(model.state.value.done)
    }

    @Test fun googleOnlyAccountIsRememberedAndTheFormIsWithdrawn() = run {
        val security = MemorySecurity()
        val profile = FakeProfile().apply { error = AppException("CONFLICT", "Tài khoản này đăng nhập bằng Google nên chưa có mật khẩu để đổi.", status = 409) }
        val model = ChangePasswordViewModel(profile, security).apply { initialize("user") }
        model.fill("anything", "new-pass-1")
        model.submit(); advanceUntilIdle()
        assertEquals(setOf("user"), security.passwordlessAccounts.value)
        assertTrue(model.state.value.passwordless)
        assertEquals("", model.state.value.new)
        model.submit(); advanceUntilIdle()
        assertEquals(1, profile.calls.size)
        // Another account on the same device is not affected.
        model.initialize("other")
        assertFalse(model.state.value.passwordless)
    }

    @Test fun backendValidationLandsOnTheNamedField() = run {
        val profile = FakeProfile().apply {
            error = AppException("VALIDATION_ERROR", "Mật khẩu mới chưa hợp lệ hoặc trùng mật khẩu hiện tại.", status = 422,
                details = listOf(FieldViolation("body.newPassword", "Must differ")))
        }
        val model = ChangePasswordViewModel(profile, MemorySecurity()).apply { initialize("user") }
        model.fill("old-pass", "new-pass-1")
        model.submit(); advanceUntilIdle()
        assertEquals("Mật khẩu mới chưa hợp lệ hoặc trùng mật khẩu hiện tại.", model.state.value.newError)
        assertNull(model.state.value.currentError)
    }
}

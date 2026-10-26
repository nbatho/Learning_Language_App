package com.example.languagelearning

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.StoredToken
import com.example.languagelearning.core.security.TokenStore
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.DefaultAuthRepository
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.auth.TokensDto
import com.example.languagelearning.data.auth.toDomain
import com.example.languagelearning.data.course.CourseApi
import com.example.languagelearning.data.course.toDomain
import com.example.languagelearning.data.exercise.AnswerResultDto
import com.example.languagelearning.data.exercise.toDomain
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.error.AppException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

class NetworkInfrastructureTest {
    private class MemoryStore : TokenStore {
        var token: StoredToken? = null
        override fun read() = token
        override fun write(token: StoredToken) { this.token = token }
        override fun clear() { token = null }
    }

    private fun json(body: String, status: Int = 200) = MockResponse().setResponseCode(status)
        .setHeader("Content-Type", "application/json").setBody(body)

    @Test fun requiredFieldsRetainRequestIdAndDoNotInventBooleanFalse() {
        val dto = AnswerResultDto("a", "s", "e", null, null, null, 1, 2, "in_progress")
        val error = runCatching { ApiResponse(dto, "request-42").mapData { it.toDomain() } }.exceptionOrNull() as AppException
        assertEquals("INVALID_RESPONSE", error.code)
        assertEquals("request-42", error.requestId)
        assertFalse(ApiResponse(dto.copy(correct = false), null).mapData { it.toDomain() }.correct)
        assertNull(dto.copy(correct = false).toDomain().explanation)
    }

    @Test fun missingAndFalseConfirmationsAreNeverSuccessful() {
        for (data in listOf(null, ConfirmationDto(null), ConfirmationDto(false))) {
            val error = runCatching { ApiResponse(data, "confirmation").requireConfirmation() }.exceptionOrNull() as AppException
            assertEquals("INVALID_RESPONSE", error.code)
            assertEquals("confirmation", error.requestId)
        }
        ApiResponse(ConfirmationDto(true), null).requireConfirmation()
    }

    @Test fun malformedPagesAndCursorCyclesCannotSilentlyTruncateLists() = runBlocking {
        MockWebServer().use { server ->
            val api = createRetrofit(server.url("/api/v2/").toString()).create(CourseApi::class.java)
            for (body in listOf("{broken", "{\"data\":{\"items\":[]}}", "{\"data\":{\"items\":null,\"nextCursor\":null}}")) {
                server.enqueue(json(body))
                val error = runCatching { apiCall { api.listCourses("Bearer test").requireData() } }.exceptionOrNull() as AppException
                assertEquals("INVALID_RESPONSE", error.code)
            }
        }
        val error = runCatching { collectPages { Page(emptyList<String>(), "same") } }.exceptionOrNull() as AppException
        assertEquals("INVALID_RESPONSE", error.code)
    }

    @Test fun httpMappingKeepsStatusCodeRequestIdAndFieldDetails() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(json("""{"error":{"code":"VALIDATION_ERROR","message":"raw server message","details":[{"field":"body.email","message":"Invalid email"}]},"requestId":"validation-1"}""", 422))
            val api = createRetrofit(server.url("/api/v2/").toString()).create(AuthApi::class.java)
            val error = runCatching { apiCall(422 to "Thông báo riêng") { api.requestOtp(com.example.languagelearning.data.auth.EmailRequest("bad")) } }.exceptionOrNull() as AppException
            assertEquals(422, error.status)
            assertEquals("VALIDATION_ERROR", error.code)
            assertEquals("Thông báo riêng", error.message)
            assertEquals("validation-1", error.requestId)
            assertEquals("body.email", error.details.single().field)
        }
        val cancellation = CancellationException("cancel")
        assertSame(cancellation, runCatching { apiCall<Unit> { throw cancellation } }.exceptionOrNull())
    }

    @Test fun authSuccessPassesThroughDtoMapperAndInvalidConfirmationDoesNotCompleteAction() = runBlocking {
        MockWebServer().use { server ->
            val retrofit = createRetrofit(server.url("/api/v2/").toString())
            val auth = retrofit.create(AuthApi::class.java)
            val session = SessionManager(auth, retrofit.create(UserApi::class.java), MemoryStore())
            val repo = DefaultAuthRepository(auth, session)
            server.enqueue(json("""{"data":{"accessToken":"access","refreshToken":"refresh","expiresAt":"2026-12-01T00:00:00Z","user":{"id":"user","displayName":"An","email":null,"preferredLanguage":null,"timezone":"Asia/Ho_Chi_Minh","uiLocale":"vi","explanationLocale":"vi","roles":["learner"]}}}"""))
            repo.login(" an@example.com ", "password")
            assertEquals("An", session.state.value.user!!.displayName)
            assertNull(session.state.value.user!!.email)
            assertTrue(server.takeRequest().body.readUtf8().contains("an@example.com"))
            server.enqueue(json("{\"data\":{\"success\":false},\"requestId\":\"reset\"}"))
            assertEquals("INVALID_RESPONSE", (runCatching { repo.requestReset("an@example.com") }.exceptionOrNull() as AppException).code)
            assertEquals("user", session.state.value.user!!.id)
        }
    }

    @Test fun malformedExpirationCannotEnterSessionState() {
        val error = runCatching { ApiResponse(TokensDto("a", "r", "not-a-date"), "tokens").mapData { it.toDomain() } }.exceptionOrNull() as AppException
        assertEquals("INVALID_RESPONSE", error.code)
        assertEquals("tokens", error.requestId)
    }
}

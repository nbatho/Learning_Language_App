package com.example.languagelearning

import androidx.lifecycle.SavedStateHandle

import com.example.languagelearning.core.ui.error.*
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.GoogleCredential
import com.example.languagelearning.domain.repository.AuthRepository
import com.example.languagelearning.feature.auth.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    private class FakeAuth : AuthRepository {

        val calls = mutableListOf<String>()
        var loginError: Exception? = null
        var googleError: Exception? = null
        override suspend fun register(name: String, email: String, password: String) { calls += "register" }
        override suspend fun requestOtp(email: String) { calls += "resend" }
        override suspend fun verifyOtp(email: String, code: String) { calls += "verify" }
        override suspend fun login(email: String, password: String) { calls += "login"; loginError?.let { throw it } }
        override suspend fun googleLogin(idToken: String) { calls += "google"; googleError?.let { throw it } }
        override suspend fun loginAndLinkGoogle(credential: GoogleCredential, password: String) {
            calls += "link:${credential.email}"
            loginError?.let { throw it }
        }
        override suspend fun requestReset(email: String) { calls += "requestReset" }
        override suspend fun reset(token: String, password: String) { calls += "reset" }
    }
    @Test fun vietnamesePasswordUsesUtf8Limit() {
        assertNull(passwordError("a".repeat(72)))
        assertNotNull(passwordError("ắ".repeat(25)))
        assertNotNull(passwordError("short"))
        assertNotNull(nameError(" "))
        assertNotNull(emailError("invalid"))
    }
    @Test fun registerVerifyAndResetOnlyNavigateAfterSuccess() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = FakeAuth()
            val verification = SavedStateHandle()
            val vm = AuthViewModel(repo, verification)
            vm.name("An"); vm.email("an@example.com"); vm.password("password123")
            vm.register(); vm.register()
            assertTrue(vm.state.value.busy)
            assertNull(vm.state.value.destination)
            advanceUntilIdle()
            assertEquals(listOf("register"), repo.calls)
            assertEquals("AUTH-04", vm.state.value.destination)
            assertEquals("", vm.state.value.password)
            val restored = AuthViewModel(repo, verification)
            assertEquals("an@example.com", restored.state.value.email)
            restored.resend(); advanceUntilIdle()
            assertEquals(listOf("register"), repo.calls)
            vm.navigated(); vm.code("123456"); vm.verify(); advanceUntilIdle()
            assertEquals("AUTH-05", vm.state.value.destination)
            vm.openReset("reset-token"); vm.password("password456"); vm.confirm("different"); vm.reset()
            assertFalse(repo.calls.contains("reset"))
            vm.confirm("password456"); vm.reset(); advanceUntilIdle()
            assertTrue(repo.calls.contains("reset"))
            assertEquals("AUTH-05", vm.state.value.destination)
            assertEquals("", vm.state.value.password)
        } finally { Dispatchers.resetMain() }
    }
    @Test fun unverifiedEmailAndGoogleCancellationKeepUserInAuth() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = FakeAuth().apply { loginError = AppException("EMAIL_NOT_VERIFIED", "Xác minh email") }
            val vm = AuthViewModel(repo)
            vm.email("an@example.com"); vm.password("password123"); vm.login(); advanceUntilIdle()
            assertEquals("AUTH-04", vm.state.value.destination)
            assertEquals(listOf("login", "resend"), repo.calls)
            vm.navigated(); vm.google { null }; advanceUntilIdle()
            assertFalse(repo.calls.contains("google"))
            assertNull(vm.state.value.error)
            assertFalse(vm.state.value.busy)
        } finally { Dispatchers.resetMain() }
    }

    @Test fun googleConflictLinksOnlyAfterExplicitPasswordConfirmation() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = FakeAuth().apply { googleError = AppException("CONFLICT", "Email trùng", status = 409) }
            val vm = AuthViewModel(repo)
            val google = GoogleCredential("an@example.com", "google-token")
            vm.email("other@example.com")
            vm.password("other-password")
            vm.google { google }; advanceUntilIdle()
            assertEquals(google.email, vm.state.value.googleLinkEmail)
            assertEquals("", vm.state.value.password)
            assertEquals(listOf("google"), repo.calls)

            vm.cancelGoogleLink()
            vm.confirmGoogleLink()
            assertNull(vm.state.value.googleLinkEmail)
            assertEquals(listOf("google"), repo.calls)

            vm.google { google }; advanceUntilIdle()
            vm.password("password123")
            vm.confirmGoogleLink(); advanceUntilIdle()
            assertEquals(listOf("google", "google", "link:an@example.com"), repo.calls)
            assertNull(vm.state.value.googleLinkEmail)
            assertEquals("", vm.state.value.password)
        } finally { Dispatchers.resetMain() }
    }
}

package com.example.languagelearning.core.security

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import java.time.Instant

data class SessionState(val loading: Boolean = true, val user: User? = null, val error: String? = null)

class SessionManager(
    private val api: LearningApi,
    private val store: TokenStore,
    private val onClear: (String) -> Unit = {},
) {
    private val mutableState = MutableStateFlow(SessionState())
    val state = mutableState.asStateFlow()
    private val refreshLock = Mutex()
    private var tokens: Tokens? = null
    private var stored: StoredToken? = store.read()
    @Volatile private var generation = 0
    val version get() = generation

    suspend fun restore() {
        if (tokens != null && mutableState.value.user != null) return
        if (stored == null) { mutableState.value = SessionState(loading = false); return }
        val expected = generation
        mutableState.value = SessionState()
        try {
            val user = apiCall { authorized { api.profile(it).data } }
            ensureCurrent(expected)
            mutableState.value = SessionState(loading = false, user = user)
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            if (generation == expected) mutableState.value = SessionState(loading = false, error = errorMessage(error))
        }
    }

    fun accept(session: AuthSession, expected: Int) {
        ensureCurrent(expected)
        val saved = StoredToken(session.refreshToken, session.user.id)
        store.write(saved)
        generation++
        stored = saved
        tokens = Tokens(session.accessToken, session.refreshToken, session.expiresAt)
        mutableState.value = SessionState(loading = false, user = session.user)
    }

    fun updateUser(user: User) {
        if (mutableState.value.user?.id == user.id) mutableState.value = SessionState(loading = false, user = user)
    }

    fun clear() {
        generation++
        val userId = stored?.userId
        tokens = null
        stored = null
        store.clear()
        mutableState.value = SessionState(loading = false)
        if (userId != null) onClear(userId)
    }

    suspend fun logout(): Boolean {
        val current = tokens
        val saved = stored
        clear() // Invalidate in-flight results before waiting for the network.
        return try {
            val access = current?.takeIf { Instant.parse(it.expiresAt).isAfter(Instant.now()) }?.accessToken
                ?: saved?.takeUnless { it.refreshPending }?.let { api.refresh(mapOf("refreshToken" to it.refreshToken)).data.accessToken }
                ?: return false
            api.logout("Bearer $access"); true
        }
        catch (error: Exception) { if (error is CancellationException) throw error; false }
    }

    suspend fun <T> authorized(block: suspend (String) -> T): T {
        val expected = generation
        val first = refreshLock.withLock {
            ensureCurrent(expected)
            tokens?.takeIf { Instant.parse(it.expiresAt).isAfter(Instant.now().plusSeconds(30)) } ?: refresh(expected)
        }
        val result = try { block("Bearer ${first.accessToken}") } catch (error: HttpException) {
            if (error.code() != 401) throw error
            val next = refreshLock.withLock {
                ensureCurrent(expected)
                // Another request may already have rotated the same expired token.
                tokens?.takeIf { it.accessToken != first.accessToken } ?: refresh(expected)
            }
            try { block("Bearer ${next.accessToken}") } catch (retry: HttpException) {
                if (retry.code() == 401 && generation == expected) clear()
                throw retry
            }
        }
        ensureCurrent(expected)
        return result
    }

    private suspend fun refresh(expected: Int): Tokens {
        ensureCurrent(expected)
        val saved = stored ?: throw ApiError("NO_SESSION", "Vui lòng đăng nhập để tiếp tục.")
        if (saved.refreshPending) throw ApiError("REFRESH_UNCERTAIN", "Chưa xác nhận được lần làm mới phiên trước. Vui lòng đăng nhập lại.")
        // Persist before sending: a timeout/process death must never replay a consumed token.
        val pending = saved.copy(refreshPending = true)
        store.write(pending)
        stored = pending
        try {
            val next = apiCall { api.refresh(mapOf("refreshToken" to saved.refreshToken)).data }
            ensureCurrent(expected)
            val rotated = StoredToken(next.refreshToken, saved.userId)
            store.write(rotated)
            stored = rotated
            tokens = next
            return next
        } catch (error: Exception) {
            if (generation == expected) {
                if (error is ApiError && (error.status == 401 || error.code == "INVALID_REFRESH_TOKEN")) clear()
                // HTTP rejection is definitive; transport failures have unknown server outcome.
                else if (error is ApiError) { stored = saved; store.write(saved) }
            }
            throw error
        }
    }

    private fun ensureCurrent(expected: Int) {
        if (expected != generation) throw ApiError("SESSION_CHANGED", "Phiên tài khoản đã thay đổi.")
    }
}

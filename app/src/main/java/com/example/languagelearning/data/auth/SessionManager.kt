package com.example.languagelearning.data.auth

import com.example.languagelearning.core.cache.SnapshotCache
import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.*
import com.example.languagelearning.data.profile.*
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.SessionRepository
import java.time.Clock
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.coroutineContext

internal class ExpectedAccount(val userId: String) : AbstractCoroutineContextElement(Key) {
    companion object Key : CoroutineContext.Key<ExpectedAccount>
}

class SessionManager(
    private val authApi: AuthApi,
    private val userApi: UserApi,
    private val store: TokenStore,
    private val clock: Clock = Clock.systemUTC(),
    /** Last profile per account, so a cold start opens the app without waiting for the network. */
    private val snapshots: SnapshotCache? = null,
    private val onClear: (String) -> Unit = {},
) : SessionRepository {
    @Volatile private var stored: StoredToken? = store.read()
    private val mutableState = MutableStateFlow(SessionState(loading = stored != null))
    override val state = mutableState.asStateFlow()
    private val refreshLock = Mutex()
    private val restoreLock = Mutex()
    private var tokens: Tokens? = null
    val currentAccountId: String? get() = stored?.userId
    @Volatile private var generation = 0
    val version get() = generation

    override suspend fun restore() = restoreLock.withLock {
        if (tokens != null && mutableState.value.user != null && mutableState.value.error == null) return@withLock
        val saved = stored
        if (saved == null) {
            mutableState.value = mutableState.value.copy(loading = false)
            return@withLock
        }
        val expected = generation
        val cached = mutableState.value.user ?: snapshots?.let { cache ->
            withContext(Dispatchers.IO) { cache.read(saved.userId, USER_SNAPSHOT, User::class.java) }
        }?.takeIf { it.id == saved.userId }
        if (generation != expected) return@withLock
        mutableState.value = if (cached != null) mutableState.value.copy(loading = false, user = cached) else SessionState()
        try {
            val user = apiCall { authorized { userApi.getProfile(it).mapData { dto -> dto.toDomain() } } }
            ensureCurrent(expected)
            mutableState.value = SessionState(loading = false, user = user)
            saveSnapshot(user)
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            if (generation == expected) {
                if (error is AppException && error.status == 401) clearSession(expired = true)
                else mutableState.value = SessionState(loading = false, user = cached, error = error)
            }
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
        saveSnapshot(session.user)
    }

    fun updateUser(user: User) {
        if (mutableState.value.user?.id == user.id) {
            mutableState.value = SessionState(loading = false, user = user)
            saveSnapshot(user)
        }
    }

    private fun saveSnapshot(user: User) { if (stored?.userId == user.id) snapshots?.write(user.id, USER_SNAPSHOT, user) }

    override fun clear() = clearSession(expired = false)

    override fun requireSignIn() = clearSession(expired = true)

    private fun clearSession(expired: Boolean) {
        generation++
        val userId = stored?.userId
        tokens = null
        stored = null
        store.clear()
        mutableState.value = SessionState(loading = false, expiredUserId = userId.takeIf { expired })
        if (userId != null) onClear(userId)
    }

    override suspend fun logout(): Boolean {
        val current = tokens
        val saved = stored
        clear() // Invalidate in-flight results before waiting for the network.
        return try {
            val access = current?.takeIf { Instant.parse(it.expiresAt).isAfter(Instant.now(clock)) }?.accessToken
                ?: saved?.takeUnless { it.refreshPending }?.let { authApi.refreshToken(RefreshTokenRequest(it.refreshToken)).mapData { dto -> dto.toDomain() }.accessToken }
                ?: return false
            authApi.logout("Bearer $access").requireConfirmation(); true
        }
        catch (error: Exception) { if (error is CancellationException) throw error; false }
    }

    override suspend fun logoutAll() {
        apiCall { authorized { authApi.logoutAll(it).requireConfirmation() } }
        clear()
    }

    suspend fun <T> authorized(block: suspend (String) -> T): T {
        val expected = generation
        val owner = coroutineContext[ExpectedAccount]?.userId
        val first = refreshLock.withLock {
            ensureCurrent(expected)
            if (owner != null && owner != currentAccountId) throw AppException("SESSION_CHANGED", "Phiên tài khoản đã thay đổi.")
            tokens?.takeIf { Instant.parse(it.expiresAt).isAfter(Instant.now(clock).plusSeconds(30)) } ?: refresh(expected)
        }
        val result = try { block("Bearer ${first.accessToken}") } catch (error: HttpException) {
            if (error.code() != 401) throw error
            val next = refreshLock.withLock {
                ensureCurrent(expected)
                // Another request may already have rotated the same expired token.
                tokens?.takeIf { it.accessToken != first.accessToken } ?: refresh(expected)
            }
            // A 401 with a fresh token comes from the request itself (e.g. a rejected Google ID token on
            // /auth/google/link), not the session: a revoked session is cleared by the next refresh instead.
            block("Bearer ${next.accessToken}")
        }
        ensureCurrent(expected)
        return result
    }

    private suspend fun refresh(expected: Int): Tokens {
        ensureCurrent(expected)
        val saved = stored ?: throw AppException("NO_SESSION", "Vui lòng đăng nhập để tiếp tục.")
        if (saved.refreshPending) throw AppException("REFRESH_UNCERTAIN", "Chưa xác nhận được lần làm mới phiên trước. Vui lòng đăng nhập lại.")
        // Persist before sending: a timeout/process death must never replay a consumed token.
        val pending = saved.copy(refreshPending = true)
        store.write(pending)
        stored = pending
        try {
            val next = apiCall { authApi.refreshToken(RefreshTokenRequest(saved.refreshToken)).mapData { dto -> dto.toDomain() } }
            ensureCurrent(expected)
            val rotated = StoredToken(next.refreshToken, saved.userId)
            store.write(rotated)
            stored = rotated
            tokens = next
            return next
        } catch (error: Exception) {
            if (generation == expected) {
                if (error is AppException && error.status == 401) clearSession(expired = true)
                // HTTP rejection is definitive; transport failures and 2xx bodies without data
                // (status == null) have unknown server outcome.
                else if (error is AppException && error.status != null ||
                    error is java.net.UnknownHostException || error is java.net.NoRouteToHostException ||
                    error is java.net.ConnectException) {
                    stored = saved
                    store.write(saved)
                }
            }
            throw error
        }
    }

    private companion object { const val USER_SNAPSHOT = "session.user" }

    private fun ensureCurrent(expected: Int) {
        if (expected != generation) throw AppException("SESSION_CHANGED", "Phiên tài khoản đã thay đổi.")
    }
}

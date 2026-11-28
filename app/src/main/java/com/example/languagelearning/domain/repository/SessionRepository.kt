package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.SessionState
import kotlinx.coroutines.flow.StateFlow

interface SessionRepository {
    val state: StateFlow<SessionState>
    suspend fun restore()
    fun clear()
    fun requireSignIn()
    suspend fun logout(): Boolean
    /**
     * Revokes every session of the account, this one included, then clears it locally. Unlike
     * [logout] the local session is kept when the backend has not confirmed, so a failure never
     * looks like the other devices were signed out.
     */
    suspend fun logoutAll()
}

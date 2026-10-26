package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.SessionState
import kotlinx.coroutines.flow.StateFlow

interface SessionRepository {
    val state: StateFlow<SessionState>
    suspend fun restore()
    fun clear()
    suspend fun logout(): Boolean
}

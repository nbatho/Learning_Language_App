package com.example.languagelearning.data.profile

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.SessionManager
import com.example.languagelearning.domain.repository.ProfileRepository

class ApiProfileRepository(private val api: LearningApi, private val session: SessionManager) : ProfileRepository {
    override suspend fun load() = apiCall { session.authorized { api.profile(it).data } }.also(session::updateUser)
    override suspend fun saveName(name: String) = apiCall {
        session.authorized { api.updateProfile(it, mapOf("displayName" to name.trim())).data }
    }.also(session::updateUser)
    override suspend fun linkGoogle(idToken: String) {
        apiCall { session.authorized { api.linkGoogle(it, mapOf("idToken" to idToken)) } }
    }
}

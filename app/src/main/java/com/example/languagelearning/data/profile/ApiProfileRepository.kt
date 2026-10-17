package com.example.languagelearning.data.profile

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.SessionManager
import com.example.languagelearning.data.auth.GOOGLE_CONFLICT
import com.example.languagelearning.data.auth.GOOGLE_REJECTED
import com.example.languagelearning.domain.repository.ProfileRepository
import com.example.languagelearning.domain.model.LearningPreferences

class ApiProfileRepository(private val users: UserApi, private val auth: AuthApi, private val session: SessionManager) : ProfileRepository {
    override suspend fun load() = apiCall { session.authorized { users.getProfile(it).requireData() } }.also(session::updateUser)

    override suspend fun saveName(name: String) = apiCall {
        session.authorized { users.updateProfile(it, UpdateProfileRequest(displayName = name.trim())).requireData() }
    }.also(session::updateUser)

    override suspend fun linkGoogle(idToken: String) {
        apiCall(401 to GOOGLE_REJECTED, 409 to GOOGLE_CONFLICT) { session.authorized { auth.linkGoogle(it, IdTokenRequest(idToken)) } }
    }

    override suspend fun savePreferences(preferences: LearningPreferences) = apiCall {
        session.authorized { users.updatePreferences(it, preferences).requireData() }
    }.also(session::updateUser)
}

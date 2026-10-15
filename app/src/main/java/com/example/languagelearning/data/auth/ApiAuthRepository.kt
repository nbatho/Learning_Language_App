package com.example.languagelearning.data.auth

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.SessionManager
import com.example.languagelearning.domain.repository.AuthRepository

class ApiAuthRepository(private val api: LearningApi, private val session: SessionManager) : AuthRepository {
    override suspend fun register(name: String, email: String, password: String) {
        try { apiCall { api.register(mapOf("displayName" to name.trim(), "email" to email.trim(), "password" to password)) } }
        catch (error: ApiError) {
            if (error.code == "IDENTITY_CONFLICT") throw ApiError(error.code, "Email đã đăng ký. Hãy đăng nhập hoặc gửi lại mã xác minh.", error.requestId, error.status)
            throw error
        }
    }
    override suspend fun requestOtp(email: String) { apiCall { api.requestOtp(mapOf("email" to email.trim())) } }
    override suspend fun verifyOtp(email: String, code: String) { apiCall { api.verifyOtp(mapOf("email" to email.trim(), "code" to code)) } }
    override suspend fun login(email: String, password: String) {
        val version = session.version
        val result = apiCall { api.login(mapOf("email" to email.trim(), "password" to password)).data }
        session.accept(result, version)
    }
    override suspend fun googleLogin(idToken: String) {
        val version = session.version
        session.accept(apiCall { api.googleLogin(mapOf("idToken" to idToken)).data }, version)
    }
    override suspend fun requestReset(email: String) { apiCall { api.requestReset(mapOf("email" to email.trim())) } }
    override suspend fun reset(token: String, password: String) {
        val version = session.version
        apiCall { api.reset(mapOf("token" to token, "newPassword" to password)) }
        if (session.version == version) session.clear()
    }
}

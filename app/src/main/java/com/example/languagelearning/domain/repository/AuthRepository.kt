package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface AuthRepository {
    suspend fun register(name: String, email: String, password: String)
    suspend fun requestOtp(email: String)
    suspend fun verifyOtp(email: String, code: String)
    suspend fun login(email: String, password: String)
    suspend fun googleLogin(idToken: String)
    suspend fun requestReset(email: String)
    suspend fun reset(token: String, password: String)

    suspend fun googleAuthorize(): com.example.languagelearning.domain.model.OAuthRedirect
    suspend fun googleCallback(state: String, code: String?, error: String?, error_description: String?, scope: String?, authuser: String?, prompt: String?, hd: String?): AuthSession
}

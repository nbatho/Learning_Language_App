package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.User

interface ProfileRepository {
    suspend fun load(): User
    suspend fun saveName(name: String): User
    suspend fun linkGoogle(idToken: String)
}

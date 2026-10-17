package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.User
import com.example.languagelearning.domain.model.LearningPreferences

interface ProfileRepository {
    suspend fun load(): User
    suspend fun saveName(name: String): User
    suspend fun savePreferences(preferences: LearningPreferences): User
    suspend fun linkGoogle(idToken: String)
}

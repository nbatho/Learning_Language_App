package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.model.LearningPreferences
import com.example.languagelearning.domain.model.User

interface ProfileRepository {
    suspend fun load(): User
    suspend fun saveName(name: String): User
    suspend fun savePreferences(preferences: LearningPreferences): User
    suspend fun linkGoogle(idToken: String)

    suspend fun listRoles(userId: String): List<String>
    suspend fun assignRole(command: AssignRoleCommand): Unit
    suspend fun revokeRole(role: String, userId: String): Unit
}

package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.model.LearningPreferences
import com.example.languagelearning.domain.model.User

interface ProfileRepository {
    suspend fun load(): User
    suspend fun saveName(name: String): User
    suspend fun savePreferences(preferences: LearningPreferences): User
    suspend fun linkGoogle(idToken: String)
    /**
     * Keeps this device signed in and signs every other device out. Fails with 403 for a wrong
     * current password and 409 when the account signs in with Google only and has no password.
     */
    suspend fun changePassword(currentPassword: String, newPassword: String)
    /**
     * Deletes the account after confirming it with its password or a fresh Google ID token, then
     * clears the local session and the account's data on this device. Nothing local is removed
     * unless the backend confirms the deletion.
     */
    suspend fun deleteAccount(password: String? = null, idToken: String? = null)

    suspend fun listRoles(userId: String): List<String>
    suspend fun assignRole(command: AssignRoleCommand): Unit
    suspend fun revokeRole(role: String, userId: String): Unit
}

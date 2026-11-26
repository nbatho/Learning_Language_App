package com.example.languagelearning.data.profile

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.*
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.GOOGLE_CONFLICT
import com.example.languagelearning.data.auth.GOOGLE_REJECTED
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.model.IdTokenCommand
import com.example.languagelearning.domain.model.LearningPreferences
import com.example.languagelearning.domain.model.UpdateProfileCommand
import com.example.languagelearning.domain.repository.ProfileRepository

internal const val WRONG_CURRENT_PASSWORD = "Mật khẩu hiện tại chưa đúng."
internal const val DELETE_NOT_CONFIRMED = "Chưa xác nhận được tài khoản. Kiểm tra mật khẩu hoặc chọn đúng tài khoản Google."
internal const val NO_PASSWORD = "Tài khoản này đăng nhập bằng Google nên chưa có mật khẩu để đổi."

class DefaultProfileRepository(private val users: UserApi, private val auth: AuthApi, private val session: SessionManager,
    private val deleteWithDeviceRevoked: suspend (suspend () -> Unit) -> Unit = { delete -> delete() },
) : ProfileRepository {

    override suspend fun listRoles(userId: String): List<String> =
        com.example.languagelearning.data.pendingIntegration("/api/v2/users/roles")

    override suspend fun assignRole(command: com.example.languagelearning.domain.model.AssignRoleCommand): Unit =
        com.example.languagelearning.data.pendingIntegration("/api/v2/users/roles")

    override suspend fun revokeRole(role: String, userId: String): Unit =
        com.example.languagelearning.data.pendingIntegration("/api/v2/users/roles/:role")

    override suspend fun load() = apiCall { session.authorized { users.getProfile(it).mapData { dto -> dto.toDomain() } } }.also(session::updateUser)

    override suspend fun saveName(name: String) = apiCall {
        session.authorized { users.updateProfile(it, UpdateProfileCommand(displayName = name.trim()).toRequest()).mapData { dto -> dto.toDomain() } }
    }.also(session::updateUser)

    override suspend fun linkGoogle(idToken: String) {
        apiCall(401 to GOOGLE_REJECTED, 409 to GOOGLE_CONFLICT) { session.authorized { auth.linkGoogle(it, IdTokenCommand(idToken).toRequest()).requireConfirmation() } }
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String) {
        apiCall(403 to WRONG_CURRENT_PASSWORD, 409 to NO_PASSWORD, 422 to "Mật khẩu mới chưa hợp lệ hoặc trùng mật khẩu hiện tại.") {
            session.authorized { auth.changePassword(it, ChangePasswordRequest(currentPassword, newPassword)).requireConfirmation() }
        }
    }

    override suspend fun deleteAccount(password: String?, idToken: String?) {
        require((password != null) != (idToken != null)) { "Confirm with exactly one of password or idToken" }
        deleteWithDeviceRevoked {
            apiCall(401 to GOOGLE_REJECTED, 403 to DELETE_NOT_CONFIRMED) {
                session.authorized { users.deleteAccount(it, DeleteAccountRequest(password, idToken)).requireConfirmation() }
            }
            session.clear()
        }
    }

    override suspend fun savePreferences(preferences: LearningPreferences) = apiCall {
        session.authorized { users.updateProfile(it, preferences.toRequest()).mapData { dto -> dto.toDomain() } }
    }.also(session::updateUser)
}
